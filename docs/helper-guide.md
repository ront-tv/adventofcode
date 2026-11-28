# Helper guide

The toolbox removes repeated mechanics while leaving puzzle rules and state models visible. Functions are top-level extensions where appropriate; classes represent coordinates, grids, intervals, or search results. No dependency injection is needed.

## Automatic solution discovery

`PuzzleRegistry.discover()` finds public, concrete `Puzzle` classes named `aoc.solutions.yYEAR.DayNN`, for years 2015 through the current year and zero-padded days 01–25. Add a class such as `aoc.solutions.y2015.Day03` with a public no-argument constructor; no imports or registration edits in Main are needed.

Discovery probes known names with standard JVM reflection, so it needs no classpath-scanning dependency and works with packaged JARs. Listing validates class metadata but does not initialize or construct solutions. `find(id)` lazily creates and caches that solution in the registry. Missing classes return no registration; malformed classes produce a diagnostic naming the class. Kotlin `object` solutions are not supported by this constructor-based convention.

`PuzzleRegistry()` still creates an empty registry for explicit registration in tests. Custom discovery ranges and a class loader can be supplied when needed. Puzzle constructors should be lightweight; actual input parsing belongs in the part methods. Rebuild installed distributions after adding new source files.

## Input and parsing

CLI input acquisition is separate from parsing. `aoc.input.InputProvider` reads existing files first and permits a download only for missing default paths. `AdventOfCodeClient` handles fixed-host HTTPS authentication, timeouts, response validation, and safe diagnostics. Successful raw text is cached exactly as received; `PuzzleInput` supplies the parsing views below.

The downloader reads exported `AOC_SESSION_ID` and `AOC_USER_AGENT` only when needed, never loads `.env` itself, and does not follow redirects or retry. Explicit input overrides remain local-only. See the README's automatic-download setup instructions. Tests inject synthetic responses and use private temporary cache directories; no real credentials or website inputs are needed for verification.

```kotlin
val input = PuzzleInput("  4 -2\r\n\r\n9\r\n")
val sections = input.sections() // [["  4 -2"], ["9"]]
val numbers = sections.first().single().whitespaceLongs() // [4, -2]
```

- `raw` is unchanged. `lines` normalizes CRLF/CR and removes exactly one terminal line ending, preserving remaining blank lines and all spaces.
- `sections()` collapses empty separator lines. Whitespace-only separators require `whitespaceSeparators = true`.
- `extractLongs()`/`extractInts()` find signed decimal substrings in text; they are permissive extraction, not a grammar parser. In particular, `"3-5"` extracts `3` and `-5`, not an interval.
- `whitespaceLongs()`/`whitespaceInts()` require every token to be numeric; blank input returns an empty list.
- `delimitedLongs()` rejects empty fields, including trailing delimiters. Numeric overflow throws.

Use dedicated parsing for structured ranges or instructions rather than hiding the grammar in a catch-all regex.

## Coordinates, directions, and grids

```kotlin
val grid = Grid.chars(listOf("..#", "..."))
val start = Point2(0, 0)
val next = start.move(Direction4.EAST)
val neighbors = grid.neighbors4(start) // east, south at this corner
val working = grid.toMutableGrid()
working[next] = 'x'
val frozen = working.snapshot()
```

- `Point2` uses Int coordinates and checked plus/minus/scaling. Its Manhattan distance is Long, promoting **before subtraction**.
- `Point3` supports six face-neighbors and 26 surrounding neighbors. Squared Euclidean distance avoids square roots and rejects Long overflow.
- `Direction4` has stable clockwise order N/E/S/W, opposite, and turns. North decreases y.
- Coordinate neighborhoods exclude the center and reject arithmetic overflow. Grid neighborhoods require an in-bounds center and clip out-of-bounds neighbors.
- `Grid` is rectangular and nonempty, with independent container storage, shape-aware equality, row-major positions, rows/columns, and rendering. `Grid.digits` rejects non-digits.
- `MutableGrid` checks both coordinates before flattening an index. `copy()` and `snapshot()` own independent containers. Neither deep-copies mutable element objects.
- Mutable grids use identity equality. Do not use mutable puzzle state as a content-based hash key. Read-only grids are safe as content keys only when their elements are stable too.
- Sparse worlds use `Set<Point2>`/`Set<Point3>` or coordinate maps directly; there is no special sparse-grid class to learn.

## Unit-cost search

```kotlin
val distance = bfsShortestDistance(
    start = Point2(0, 0),
    isGoal = { it == Point2(2, 1) },
) { position ->
    grid.neighbors4(position).filter { grid[it] != '#' }
}
```

Use BFS only when every transition has equal cost. The result is a shortest distance, or null when the explored graph/bound has no goal. `maxDistance` bounds implicit infinite graphs; without a bound, an unreachable goal in an infinite graph can run forever.

`bfsDistances(starts, neighbors)` returns finalized distances to all reachable nodes in a **finite** graph. It supports multiple sources and suppresses duplicates/cycles on enqueue. Reachability counts, distinct endpoint counts, and route counts are not interchangeable.

## Weighted search

```kotlin
data class State(val position: Point2, val heading: Direction4)

val result = dijkstraSearch(listOf(startState), trackPredecessors = true) { state ->
    legalMoves(state).map { move -> WeightedEdge(move.destination, move.cost) }
}
val best = goalStates.mapNotNull { result.distances[it] }.minOrNull()
val bestGoals = goalStates.filter { best != null && result.distances[it] == best }
val optimalStates = result.statesOnOptimalRoutesTo(bestGoals)
```

`startState`, `goalStates`, and `legalMoves` above are puzzle-defined. Position, heading, run length, time phase, inventory, or opened-item masks belong in your state when they affect future legal moves.

- `WeightedEdge` rejects negative costs; accumulated Long overflow throws.
- `dijkstraShortestDistance(start, isGoal, neighbors)` exits only when a goal is finalized. It returns only the goal distance, not an incomplete distance map.
- `dijkstraSearch` explores the complete reachable finite graph. Optional predecessor tracking retains **all** equal-cost parents and replaces them on improvement.
- `statesOnOptimalRoutesTo` handles predecessor cycles with a visited set and requires predecessor tracking/reachable goals. It returns a union of states, **not a route count or path enumeration**. Zero-cost cycles can make the set of optimal walks infinite; this helper still returns the finite state union.
- Search states must be stable hash keys. Queue tie order is not a puzzle tie-breaking policy; if a puzzle needs a specific route among ties, model that requirement explicitly.

## Counting and combinatorics

```kotlin
val counts = listOf("red", "blue", "red").frequencies()
val next = mutableMapOf<String, Long>()
for ((kind, count) in counts) {
    next.addCount(transform(kind), count)
}

val pairs = listOf(2, 5, 8).unorderedPairs()
val choices = listOf(2, 5, 8).combinations(2)
```

`transform` is your rule. Count propagation represents multiplicity without allocating one item per copy. Both increments and existing counts must be nonnegative; zero increments do nothing and overflow throws before mutation.

Pairs, combinations, and permutations are lazy, snapshot input containers, and select by **index**. Equal values are not deduplicated, which matters for distinct equal-capacity containers. Each emitted combination/permutation is a separate list. Choosing zero items or permuting an empty list emits one empty list.

Lazy output does not make exponential/factorial algorithms cheap: use memoized counting or compressed state when the question asks for a count rather than actual arrangements. Deep recursive combinatorics are intended for small AoC selections, not arbitrary huge lists.

## Intervals and integer math

```kotlin
val ranges = listOf(LongInterval(2, 6), LongInterval(5, 9)).mergeIntervals()
val remaining = LongInterval(2, 9).subtract(LongInterval(4, 6))
// [2..3, 7..9], no enumeration of individual IDs
val wrapped = (-7).positiveMod(5) // 3
```

- `LongInterval` is nonempty and **inclusive**, with checked `size`. Disjoint intersection returns null; subtraction returns zero, one, or two intervals.
- `mergeIntervals()` sorts, merges overlap, and joins adjacent integer ranges by default. Set `mergeAdjacent = false` to retain adjacent pieces.
- Endpoint extremes are supported; cardinalities that exceed Long are rejected rather than wrapped.
- `positiveMod` requires a positive modulus. `gcd`/`lcm` return nonnegative Long values and define zero cases. They use standard-JDK BigInteger intermediates to avoid overflow, then require the result to fit in Long.

## Build/test status

Verified using **Temurin 25.0.2, Kotlin 2.3.20, and Gradle 9.1.0**:

- Main source compiled to JVM class-file major version **69** (Java 25).
- **48 Kotlin/JUnit tests passed**, with no failures, errors, or skips in the initial run.
- The installed CLI ran the synthetic demo and listed the registered 2015 Day 1 exercise.
- All puzzle fixtures are independently authored; no real inputs were read or copied.

After adding convention-based discovery, **58 Kotlin/JUnit tests passed**, and the installed launcher automatically listed the existing 2015 Day01 and Day02 classes. Discovery tests cover missing classes, lazy/cached construction, invalid types and constructors, abstract/singleton classes, and clear constructor-failure diagnostics. The user's solution files were not modified.
