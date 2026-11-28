# Framework-free Kotlin implementation plan

## Build status

The initial framework-free build is now implemented: **JDK 25 (Temurin 25.0.2), Kotlin 2.3.20, Gradle 9.1.0** with a checksum-pinned wrapper and internal Artifactory registries.

- Milestone 0 (research): complete at the accepted public Part 1 boundary.
- Milestone 1 (foundation): implemented and tested, including CLI, input/parsing, coordinates/directions, grids, counting, combinations/permutations, and positive modulo.
- Milestone 2 (search): implemented and tested, including multi-source/goal-directed BFS and Dijkstra with optional optimal predecessor sets.
- Milestone 3: inclusive interval operations are implemented and tested. Union-find, topological sorting, and generic DAG counting remain deferred.
- Milestone 4: gcd/lcm are implemented; other specialized tools remain deferred until justified.
- 2015 Day 1 is registered but intentionally unimplemented. A synthetic demo validates the runner without supplying puzzle solutions.
- Initial validation: **48 Kotlin/JUnit tests passed** on JDK 25; the installed demo and list commands succeeded. See the [helper guide](helper-guide.md).
- Follow-up: solution registration now uses convention-based discovery (`aoc.solutions.yYEAR.DayNN`), with lazy instantiation and no additional dependencies. Explicit registration remains available for tests. **58 Kotlin/JUnit tests passed**, and the installed launcher automatically listed the existing Day01 and Day02 classes.
- Follow-up: `--input` is optional; puzzle input paths are inferred as `inputs/YEAR/dayNN.txt`, with an explicit override retained for samples. Demo input behavior is unchanged. **62 Kotlin/JUnit tests passed**, including inference, overrides, and missing-default-file diagnostics; no personal puzzle inputs were read during verification.
- Follow-up: omitting `--part` now runs both parts and skips unimplemented ones, succeeding when at least one completes. Explicit selections remain strict; a puzzle with neither part implemented or a real solution error still fails. **66 Kotlin/JUnit tests passed**; the installed demo still runs both parts successfully.
- Follow-up: missing default inputs now download through JDK HttpClient and cache locally, using exported `AOC_SESSION_ID` and `AOC_USER_AGENT`. Explicit overrides remain local-only. Responses are validated, redirects are disabled, and cache publication never replaces an existing file. **86 Kotlin/JUnit tests and 4 research-tool tests passed**; the installed demo/help commands succeeded. Testing used synthetic transports, never real credentials or live authenticated downloads.
- Follow-up: network errors now distinguish certificate trust, TLS negotiation, DNS, timeouts, and connection failures by exception type without exposing cause messages. An unauthenticated public-page check reproduced a JDK 25 certificate-chain failure and succeeded with Target's documented macOS system-keychain configuration. No real session key was read or sent; no JDK/truststore files were modified.

The design sections below retain planned API intent; the source and helper guide describe the implemented interfaces.

## Goal and defaults

Build a single-module Kotlin/JVM command-line application with a small tested helper library. No Spring, Micronaut, dependency injection, database, or web server.

Confirmed user decisions:

- **JDK 25 and Gradle 9**. Use Gradle Kotlin DSL and a checked-in wrapper; select a Gradle 9.x patch release and Kotlin release verified to support the chosen JDK/runtime and JVM target when scaffolding. Do not assume Gradle 9.0 supports every later JDK.
- Practice starts with **2015**, the first event, in calendar order.
- Algorithm hints for older puzzles are allowed.
- **Finish the archive survey before building the application.** All 262 public Part 1 pages are now inventoried. The user has accepted this research boundary; a full Part 2 survey is not required before implementation.
- The authorized read-only review of selected examples in `../adventofcode-kotlin` is now complete. See [existing Kotlin examples](existing-kotlin-examples.md) for counting, search, grid, and coordinate observations. Directory access now works; no changes were made there.

Remaining recommended defaults:

- Kotlin standard library plus `kotlin.test` on JUnit 5 for tests. No runtime algorithm libraries initially.
- Pure Kotlin source for algorithms; the JVM priority queue is appropriate for Dijkstra.
- Local inputs with opt-in credential configuration: missing default files can download using an exported session cookie and descriptive user agent. Explicit overrides remain local-only.
- Convention-based solution discovery uses standard JVM reflection for known class names; no classpath-scanning library, framework, or code generation is required.

Dependencies and plugins are configured for Target's internal Artifactory mirrors; the Gradle distribution uses the internal mirror as well. No registry credentials are stored in project configuration.

## Proposed layout

```text
build.gradle.kts
settings.gradle.kts
gradlew / gradlew.bat / gradle/wrapper/...
src/main/kotlin/aoc/
  Main.kt
  runner/
    Puzzle.kt
    PuzzleId.kt
    PuzzleInput.kt
    PuzzleRegistry.kt
  helpers/
    parsing/Parsing.kt
    geometry/Point2.kt
    geometry/Point3.kt
    geometry/Direction4.kt
    grid/Grid.kt
    search/BreadthFirstSearch.kt
    search/Dijkstra.kt
    graph/TopologicalSort.kt
    graph/UnionFind.kt
    ranges/LongInterval.kt
    collections/Counting.kt
    combinatorics/Combinations.kt
    math/IntegerMath.kt
  solutions/
    y2015/Day01.kt
src/test/kotlin/aoc/...
inputs/                       # ignored, personal inputs only
docs/
```

This layout was the planning sketch. The implemented source includes the initial helpers and a synthetic demo; deferred graph/specialized modules have not been created. Day01 is the one intentional practice stub.

Use classes for meaningful types and stateful structures (`Point2`, `Grid`, `UnionFind`); use top-level functions/extensions for operations. A giant `Helpers` singleton or one helper class per function would be less idiomatic Kotlin.

## Milestone 0: archive survey before implementation

- [Public archive survey](archive-survey.md): complete, with 262 per-day metadata rows and Part 1 hints.
- The user accepted Part 1-only coverage as the research boundary. This milestone is complete; no session key or Part 2 exports are required.
- Existing user-authored solutions can illustrate Part 2 scaling changes without reproducing puzzle statements or personal inputs.
- Selected examples from the authorized sibling repository have been inspected read-only. They confirm the value of compressed counting, composite search state, optional all-optimal predecessors, and a consistent coordinate convention.

## Milestone 1: runnable foundation and first helpers

### Runner

- `PuzzleId(year, day)` identifies a solution without assuming every year has 25 days.
- `Puzzle` has independently runnable `part1(input)` and `part2(input)` methods returning printable answers. Mark unimplemented parts explicitly rather than returning a fake answer.
- `PuzzleInput` retains the original text and offers deliberate views of it.
- CLI shape: `--year 2015 --day 1 --part 1 [--input <path>]`, exposed through Gradle's application plugin; the default path is `inputs/2015/day01.txt`.
- Errors clearly distinguish malformed arguments, missing input, unregistered solution, and unimplemented part.
- No answer submission, browser-cookie access, or account login flow. Network access is limited to missing default input acquisition using user-configured environment credentials.
- Ensure Part 1 cannot mutate parsed data used by Part 2: parse separately initially, or explicitly use immutable data.

### Parsing contracts

Candidate APIs:

```kotlin
fun String.extractLongs(): List<Long>
fun String.extractInts(): List<Int>
fun String.whitespaceLongs(): List<Long>
fun PuzzleInput.sections(): List<List<String>>
```

- `extractLongs` is a convenience for signed decimal numbers embedded in prose, not a universal grammar parser. For example, range separators need dedicated parsing; blindly extracting from `3-5` can misinterpret the second endpoint as negative.
- Strict token parsing rejects malformed tokens; permissive extraction deliberately skips surrounding text. Names and documentation must distinguish these behaviors.
- Overflow throws rather than silently truncating.
- Normalize CRLF for line-oriented views without trimming spaces. Define behavior for terminal newlines and repeated blank separators.
- Blank section separators are empty lines by default; treating whitespace-only lines as separators must be an explicit option.
- Keep exact raw text available for column-sensitive inputs.

### Geometry and grids

Candidate APIs:

```kotlin
data class Point2(val x: Int, val y: Int)
data class Point3(val x: Int, val y: Int, val z: Int)
enum class Direction4 { NORTH, EAST, SOUTH, WEST }

fun Point2.neighbors4(): List<Point2>
fun Point2.neighbors8(): List<Point2>
fun Point3.faceNeighbors(): List<Point3>
fun Point3.neighbors26(): List<Point3>
fun Point2.manhattanDistanceTo(other: Point2): Long
```

- Grid convention: `x` is column, `y` is row, origin at top-left, positive `y` downward. North is `(0, -1)`.
- Neighbor order is documented and stable. Neighborhood functions exclude the original point.
- `Grid<T>` is rectangular with `width`, `height`, indexed access, bounds checks, positions, rows/columns, and bounded neighbor access.
- Reject ragged input by default. Padding column-oriented text must be a separate explicit operation.
- Character and digit parsing should be straightforward factory functions. Do not build a dimension-generic dense array library first.
- Coordinates are immutable and safe as map/set keys. Mutable grids are allowed, but provide a clear copy/snapshot operation and never use a mutable grid directly as a hash key.
- Convert to Long **before** subtracting/multiplying when calculating distance/area. Int coordinates do not imply Int-valued distances.

### Small additions

- Positive modulo for positive modulus, with negative-input tests.
- `frequencies()` and/or `addCount()` only where Kotlin's standard library does not already provide the desired Long counts.
- Unordered pairs/combinations as lazy sequences with documented allocation and combinatorial growth.

**Acceptance:** an independently authored toy puzzle runs end-to-end; parsing and geometry tests pass; no Advent of Code answers or copyrighted fixtures are needed.

## Milestone 2: generic state search

### BFS

Candidate shape:

```kotlin
fun <S> bfsDistances(
    starts: Collection<S>,
    neighbors: (S) -> Iterable<S>,
): Map<S, Int>
```

Also provide a goal-directed shortest-distance operation so an infinite implicit graph does not require exhaustive traversal. Document that unreachable goals in an unbounded graph may require a caller-supplied bound.

- Equal transition costs only.
- Mark visited on enqueue.
- Handle duplicate starts, cycles, start-is-goal, and unreachable nodes.
- Keep path/predecessor recording optional rather than allocating it for every traversal.

### Dijkstra

- Accept arbitrary immutable state and generated weighted neighbors.
- Use Long costs and reject negative edges; reject cost overflow instead of wrapping.
- Skip stale priority queue entries.
- Goal-directed early exit occurs only when a goal is popped at its best cost.
- Provide full distances separately from goal-directed results; a partial distance map must not be presented as finalized for every node.
- Do not assume a state is only a coordinate: heading and run length can change future legal moves/costs.
- Optional later support for all optimal predecessors must handle equal costs. Zero-cost edges can produce predecessor cycles, so path enumeration needs a stronger contract than distance computation.

**Acceptance:** synthetic graph tests cover weighted detours, ties, zero-cost edges, unreachable targets, multi-source BFS, and position-plus-heading state.

## Milestone 3: intervals, connectivity, and counting

### Intervals

- Start with a named **inclusive** `LongInterval(start, endInclusive)` because many puzzle statements use inclusive endpoints.
- Require `start <= endInclusive`; represent no overlap as null rather than an invalid interval.
- Implement contains, intersection, subtraction into zero-to-two intervals, and sorted union/merge.
- Explicitly define whether adjacent intervals merge (recommended for integer sets).
- Use checked cardinality arithmetic; not every interval of Long endpoints has a cardinality representable as Long.
- Do not calculate adjacency with unchecked `endInclusive + 1` at `Long.MAX_VALUE`.
- Add half-open intervals only if justified; use a distinct type rather than silently mixing conventions.

### Graph utilities

- Union-find with path compression, union by size/rank, component sizes, and a boolean indicating whether a union changed connectivity.
- Topological sort with cycle detection and an optional comparator for deterministic tie-breaking.
- Component traversal can reuse BFS/DFS without introducing a large graph class hierarchy.
- DAG path counting must validate the DAG precondition; cyclic-graph path questions require a different definition and algorithm.

### Counting and combinatorics

- Use explicit puzzle-state data classes and a local cache before inventing a recursive memoization abstraction.
- Count with Long initially; offer BigInteger when growth can exceed Long.
- Do not enumerate all combinations when a DP or compressed representation is required.
- Small bitmask operations may be extensions, but avoid wrapping standard Kotlin bitwise functions unnecessarily.

**Acceptance:** interval operations agree with brute-force integer-set results on small synthetic domains; union-find agrees with a reference component traversal; DAG counts agree with small explicit route enumeration.

## Milestone 4: tools justified by real exercises

Candidates, not commitments:

- Cycle detection with explicit immutable state keys and precise preperiod/period indexing.
- gcd/lcm with documented sign and overflow behavior.
- Sparse cellular updates using neighbor histograms and separate current/next states.
- Cuboid intersection/volume with checked arithmetic.
- Shape rotation/reflection with normalization and deduplication.
- Summed-area tables and separate axial/cube hex coordinates, both supported by the expanded Part 1 survey.
- Polygon area, rational arithmetic, A*, modular arithmetic, advanced graph algorithms.
- Event-specific 2019 Intcode.

Promote a helper when it removes repetition across actual exercises and has a clear standalone contract. Keep recurrence relations, movement rules, heuristics, and puzzle-specific shortcuts in solution files.

## Testing and learning approach

- Use independently authored fixtures checked by hand; do not commit copied puzzle examples.
- Test invariants: four quarter-turns restore direction, grid copies are independent, neighbor sets have no duplicates, interval union is idempotent, and distances are nonnegative.
- Use small deterministic randomized cases and brute-force reference implementations for intervals, connectivity, and search. A property-testing dependency is not needed initially.
- Keep tests for helpers separate from private local puzzle-input checks.
- Add performance tests only after identifying a real bottleneck. Prefer standard collections first; add primitive-backed storage when justified by measurements.
- Explain new helpers and Kotlin features as they are introduced. Avoid implementing actual puzzle solutions unless requested.

## Next step: practice and incremental expansion

The foundation has been scaffolded and verified. Start implementing 2015 Day 1 in this repository and grow the toolbox as exercises justify it. Do not migrate Micronaut wiring or modify the sibling repository.

JDK 25, Gradle 9, 2015-first practice, historical hints, survey-before-implementation, and proceeding without a full Part 2 survey are already settled.
