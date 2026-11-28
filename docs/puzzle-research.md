# Initial Advent of Code research

Research date: November 27, 2026.

**Follow-up:** the [completed public archive survey](archive-survey.md) now covers all 262 released Part 1 pages, with a [per-day inventory](archive-inventory.tsv). The 27-page sample below is retained as the initial deeper research pass, not the current coverage limit.

## Event scope and source constraints

- Advent of Code began in 2015. The completed events from **2015–2024 each have 25 days**, not 31.
- **2025 has 12 days**. The official FAQ explains that the shorter schedule reduces the creator's workload after ten years.
- **2026 has not opened yet**: its calendar says the first puzzles unlock December 1 at midnight EST (UTC−5). Do not treat forthcoming puzzles as researched.
- The completed archive therefore contains **262 puzzle days** through 2025.
- This first pass directly read **27 public puzzle pages**: 15 selected historical days spanning all ten older events, plus every day of 2025.
- Each fetched puzzle page exposed one article: **Part 1 only**. Part 2 unlocks after solving Part 1 on an authenticated account. This survey does not claim Part 2 coverage.
- Historical selection deliberately samples useful algorithm families; it is not random. Priority recommendations below are engineering judgments, not measured archive-wide frequencies.
- Only original classifications and links are retained here. Puzzle text and inputs are not copied into the repository.

Official references:

- [All events](https://adventofcode.com/2025/events)
- [2024 calendar: 25 days](https://adventofcode.com/2024)
- [2025 calendar: 12 days](https://adventofcode.com/2025)
- [2026 calendar](https://adventofcode.com/2026)
- [About and FAQ](https://adventofcode.com/2025/about), particularly number of days, copying/redistribution, and the purpose of human practice.

## Historical sample: directly inspected Part 1

The techniques listed are reasonable solution approaches inferred from the statements, not requirements prescribed by the site.

| Puzzle | Observed problem family | Reusable support |
| --- | --- | --- |
| [2015/06](https://adventofcode.com/2015/day/6) | Apply ordered rectangular updates to a bounded light grid | Structured parsing, dense grid, inclusive bounds |
| [2016/13](https://adventofcode.com/2016/day/13) | Shortest route through an implicitly generated maze | Coordinates, bit counts, BFS over generated neighbors |
| [2017/14](https://adventofcode.com/2017/day/14) | Derive a bitmap from hashes and count occupied cells | Bit/hex conversion, grid; keep knot hash event-specific |
| [2018/07](https://adventofcode.com/2018/day/7) | Order tasks subject to dependencies and alphabetical tie-breaking | Directed graph, deterministic topological sort |
| [2019/09](https://adventofcode.com/2019/day/9) | Execute an extensible instruction machine with sparse memory | Separate reusable 2019 Intcode module; Long values |
| [2020/17](https://adventofcode.com/2020/day/17) | Simultaneous local updates in an unbounded 3D space | Sparse coordinate set, 26-neighbor offsets, neighbor histograms |
| [2021/15](https://adventofcode.com/2021/day/15) | Lowest-cost route through a digit grid | Digit parsing, cardinal neighbors, Dijkstra |
| [2021/22](https://adventofcode.com/2021/day/22) | Ordered cuboid updates within a bounded initialization region | 3D coordinates, clipping/intersection; bounded storage is viable for this part |
| [2022/16](https://adventofcode.com/2022/day/16) | Optimize actions in a graph under a time budget | BFS distance preprocessing, bitmasks, explicit memoized state |
| [2022/18](https://adventofcode.com/2022/day/18) | Count exposed faces of a set of occupied cubes | Sparse Point3 set, six face-neighbors |
| [2023/05](https://adventofcode.com/2023/day/5) | Transform numbers through piecewise interval mappings | Blank-line sections, Long arithmetic, interval membership |
| [2023/12](https://adventofcode.com/2023/day/12) | Count strings consistent with run-length constraints | Explicit DP state, memoization, large counts |
| [2023/17](https://adventofcode.com/2023/day/17) | Lowest-cost route with directional and run-length constraints | Dijkstra over composite state, not position alone |
| [2024/16](https://adventofcode.com/2024/day/16) | Maze routing with different movement and turning costs | Position-plus-heading state, weighted search |
| [2024/23](https://adventofcode.com/2024/day/23) | Find triangles in an undirected network | Adjacency sets, intersections, unique combinations |

## Latest completed event: all 2025 Part 1 pages

| Day | Observed problem family | Reusable support |
| --- | --- | --- |
| [01](https://adventofcode.com/2025/day/1) | Circular dial simulation | Instruction parsing, positive modulo |
| [02](https://adventofcode.com/2025/day/2) | Detect repeated digit patterns within numeric intervals | Range parsing, Long values, string operations |
| [03](https://adventofcode.com/2025/day/3) | Select an ordered digit subsequence with maximum value | Digit parsing; greedy selection remains solution-specific |
| [04](https://adventofcode.com/2025/day/4) | Classify occupied cells by nearby occupancy | Character grid, bounded eight-neighbor iteration |
| [05](https://adventofcode.com/2025/day/5) | Test IDs against overlapping freshness intervals | Input sections, inclusive interval membership and union |
| [06](https://adventofcode.com/2025/day/6) | Read a column-oriented arithmetic worksheet | Whitespace-preserving input, column access, Long aggregation |
| [07](https://adventofcode.com/2025/day/7) | Propagate and merge beams through a grid | Frontier sets, grid traversal, deterministic simulation |
| [08](https://adventofcode.com/2025/day/8) | Join 3D points by shortest pair distances and inspect component sizes | Squared distance, pair enumeration, union-find |
| [09](https://adventofcode.com/2025/day/9) | Maximize tile-inclusive rectangle area from coordinate pairs | Point2, combinations, inclusive width/height, Long area |
| [10](https://adventofcode.com/2025/day/10) | Minimum button presses to reach a light configuration | Structured parsing, XOR bitmask state, BFS or subset enumeration |
| [11](https://adventofcode.com/2025/day/11) | Count routes through directed device connections | Adjacency map, DAG-aware counting/memoization; verify acyclicity before using DAG algorithms |
| [12](https://adventofcode.com/2025/day/12) | Pack rotatable/reflected shapes into rectangular regions | Shape transforms, sparse cells/bitsets, bounds checks, puzzle-specific search/pruning |

Two useful distinctions from this event:

1. Day 8 is not simply “perform 1000 successful unions”: the prescribed shortest pairs can already be in the same component. Pair processing and union success must stay separate concepts.
2. Day 12's area check can reject impossible packings, but area alone does not generally prove shapes fit. Avoid baking an unproven shortcut into a helper.

## Emerging themes and library priorities

### First: parsing and representation

Almost every inspected puzzle needs some combination of records, numbers, delimiters, or coordinates. The highest-value work is eliminating repeated plumbing without hiding the input grammar.

- Preserve raw text, spaces, and blank-line boundaries.
- Provide distinct strict numeric-token parsing and permissive number extraction.
- Use named coordinate types rather than nested Pair/Triple values.
- Make coordinate and boundary conventions explicit.
- Prefer Kotlin's existing `map`, `filter`, `fold`, `sumOf`, `windowed`, `zipWithNext`, `groupingBy`, sets, maps, and ranges over wrappers with no added semantics.

### Second: grids and graphs are connected, but not identical

A grid can supply neighbors to a generic search algorithm. There is no need to convert every grid into a stored graph or make every graph fit a grid class.

- Dense rectangular storage for small, bounded maps.
- `Set<Point2>`/`Set<Point3>` for occupied cells in sparse or unbounded spaces.
- Cuboid/range arithmetic when enumerating every coordinate is too expensive.
- Arbitrary search states: position, direction, run length, time, inventory, or opened-valve mask as needed.
- BFS for equal-cost transitions; Dijkstra for nonnegative weighted transitions.
- Components, union-find, topological sorting, and path counting solve different problems and deserve separate contracts.

### Third: count or compress instead of enumerating

Many hard problems become practical by changing representation rather than optimizing a brute-force loop.

- Frequency maps instead of one object per item.
- Memoized state instead of redoing overlapping subproblems.
- Interval sets instead of enumerating every integer.
- Bitmasks instead of repeatedly copying small sets of switches or visited items.
- Cycle detection instead of simulating an enormous number of repeated states, when a complete state key is available.

Frequency maps, memoization, and bitmasks have direct support in this sample. The expanded survey now also directly supports cycle detection through examples such as [2017/06](https://adventofcode.com/2017/day/6) and [2019/24](https://adventofcode.com/2019/day/24).

### Fourth: specialized tools should be earned

Potential later modules include A*, polygon/lattice geometry, rational arithmetic, modular congruences, advanced graph algorithms, and branch-and-bound. Further statement coverage and actual solution experience should determine their priority.

Intcode is valuable when working through 2019 but belongs under that event's support code, not in the core helper library. Similarly, do not invent a universal puzzle interpreter or universal dynamic-programming framework.

## Original expansion plan and current follow-up

Steps 1–3 and the archive-wide tag counting in step 6 have now been completed for public Part 1 pages. The remaining work is Part 2 coverage and later validation through exercises. Archive-wide collection used rule-oriented triage excerpts with selected fuller inspection, rather than claiming a line-by-line reading or verified solution for every statement.

1. Inventory all 262 released days using year/day URLs; never probe unreleased 2026 days.
2. Read the remaining **235 Part 1 pages** in small sequential batches. Cache privately, use a descriptive User-Agent, back off on rate limits/errors, and check current site automation guidance before expanding the crawl. No automated answer submission is needed.
3. Record only original metadata: year, day, URL, part inspected, tags, relevant representation, candidate technique, helper relevance, and uncertainty.
4. Treat Part 2 as a separate coverage field. Review user-provided authorized local material privately, or have the user inspect unlocked parts and supply their own descriptions of the new constraints. Do not request a session cookie in chat.
5. Distinguish statement facts from inferred algorithms and input-dependent observations. Keep multiple tags per part; percentages will not necessarily sum to 100%.
6. Once coverage is adequate, calculate tag counts with explicit denominators. Do not extrapolate frequencies from the deliberately selected historical sample.
7. Revisit helper priorities against both parts and validate each proposed abstraction with at least two unrelated synthetic use cases before promoting it to the shared library.

## Decisions from the user

- JDK 25 and Gradle 9.
- Start practice with 2015, the first event.
- Include algorithm hints for older puzzles.
- Complete the archive survey before implementation.
- The user offered session access for unlocked Part 2 pages. Prefer private local exports or user-authored constraint descriptions so no credential needs to be handled in chat.
