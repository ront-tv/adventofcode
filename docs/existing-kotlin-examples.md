# Existing Kotlin solution examples

Read-only reference review of `../adventofcode-kotlin`. No source files, inputs, credentials, or Micronaut configuration were copied or modified. These are static observations, not results from running the old application.

All source paths below are relative to that sibling repository.

## Useful patterns already present

- `src/main/kotlin/com/ront/service/year2024/Day11Solver2024.kt:11–40`: caches descendant counts by `(number, remainingIterations)` and sums them without materializing the growing population. Both parts use the same recurrence with different iteration counts (25 and 75). This directly illustrates the user's scaling point. Keep recurrence rules local to the puzzle and make caches local to a run where possible.
- `src/main/kotlin/com/ront/service/year2024/Day10Solver2024.kt:20–37`: Part 1 counts distinct reachable endpoints; Part 2 counts trails. The existing helpers implement specialized increasing-digit traversal. The new toolbox should distinguish reachability, shortest distance, and route counting instead of offering one ambiguous `bfs`/`dfs` result. A height-ordered DP can count trails without constructing every path.
- `src/main/kotlin/com/ront/service/year2024/Day16Solver2024.kt:39–145`: distance storage includes heading; equal-cost relaxations retain multiple predecessors, and reverse traversal collects coordinates on optimal routes. This supports generic weighted-state search with optional all-optimal predecessor tracking.
- `src/main/kotlin/com/ront/util/Grid.kt`: already separates read-only and mutable grid interfaces and provides bounds-aware reads, indexed access, traversal, and rendering. These concepts can be retained without framework dependencies.
- `src/main/kotlin/com/ront/model/GridPoint.kt` and `src/main/kotlin/com/ront/model/Direction.kt`: coordinate arithmetic and quarter-turn/opposite operations are good candidates for small, independent value types.
- `src/main/kotlin/com/ront/service/DaySolver.kt`: the solver interface itself is only a plain Kotlin interface. The new application can remain similarly simple, while accepting input data rather than coupling solutions to resource filenames.

The repository contains solver files for 2023 and 2024, but file presence does not prove completion. For example, the inspected `year2023/Day5Solver2023.kt` returns not-implemented markers for both parts.

## Contracts to improve rather than copy blindly

1. **Coordinate convention:** `Grid.kt` describes positive y upward and reverses input rows; `GridPoint.UP` is `(0, -1)`, while `Direction.kt`'s move operation increases y for Up. `Util.kt` also uses row/column pairs in its grid helpers. Adopt the new plan's single top-left, y-down convention and test non-square maps and all four directions.
2. **Bounds and equality:** the old mutable-grid setter indexes the flattened backing list without checking x/y separately; an invalid x can alias another row. Grid equality compares contents without dimensions. Test coordinate bounds and shape-aware equality in the new implementation.
3. **Parsing:** `Util.extractNumbers` handles unsigned Int values only. Separate signed/unsigned extraction, strict tokens, and Long values; a generic regex is not a range parser.
4. **Arithmetic:** the old lcm multiplies Int operands before division. Divide before multiplying where valid and check overflow; clarify negative and zero inputs.
5. **State transitions:** the inspected maze solver combines turns with movement rather than modeling turn-in-place edges. The new search helper must let the puzzle provide transitions, including pure turns; do not bake this restriction into Dijkstra. A dead-end turnaround is a useful synthetic test.
6. **Path enumeration:** the old digit-trail DFS builds sets of complete path cells. For monotone heights, that can work as a puzzle-specific representation, but it should not become generic route identity. Ordered paths and counting DP require different contracts.
7. **Framework removal:** do not carry over singleton annotations, controllers, HTTP clients, all-open/KSP/AOT plugins, or server startup. Preserve useful algorithm ideas, not the old application wiring.

## Resulting priority adjustment

Keep parsing, coordinates, grids, and a minimal runner first for 2015 practice. Treat compressed counting, composite search state, optional optimal predecessors, and consistent coordinate semantics as explicit design requirements. Add these capabilities when an exercise justifies them, rather than implementing every abstraction before Day 1.
