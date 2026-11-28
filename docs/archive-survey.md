# Completed public archive survey

Survey date: November 27, 2026. **Spoiler level: algorithm hints for historical puzzles.**

## Coverage and what “complete” means

All **262 released public puzzle pages from 2015–2025** were fetched and inventoried: 25 days in each of 2015–2024 and 12 in 2025. All returned one puzzle article, exposing **Part 1 only**. No 2026 puzzles have been released yet.

This completes the **public-page topic survey**, not a complete review of both parts and not a proof or benchmark of every proposed algorithm. The process used rule-oriented excerpts for archive-wide triage and fuller statement inspection for selected puzzles, including difficult or ambiguous classifications. Hints are original suggested approaches, not official solutions. Program-dependent puzzles cannot be fully understood without their input programs.

- [Complete per-day inventory](archive-inventory.tsv): one row per released day, manually assigned topic tags, and a Part 1 algorithm hint.
- [Initial deeper cross-year sample](puzzle-research.md): supporting examples and representation tradeoffs.
- [Updated Kotlin implementation plan](implementation-plan.md).
- Official sources: [event archive](https://adventofcode.com/2025/events), [About/FAQ](https://adventofcode.com/2025/about), and each puzzle's `https://adventofcode.com/{year}/day/{day}` page.

The inventory intentionally contains only original classifications/hints, not copied statements, examples, personal inputs, answers, or credentials.

## Frequency of assigned tags

These counts describe **our taxonomy and recommended techniques for Part 1**, not the site's official categories. A day can have multiple tags, so percentages do not sum to 100%. A different valid solution could change a technique tag. “Text” means meaningful string processing or grammar handling, not merely reading an input file; ordinary record parsing is effectively cross-cutting and was not counted as a separate topic.

| Tag | Days / 262 | Share | Meaning |
| --- | ---: | ---: | --- |
| simulation | 98 | 37.4% | Evolve ordered, turn-based, or simultaneous state |
| grid | 82 | 31.3% | Dense/sparse lattice maps, occupancy, or neighbor operations |
| text | 61 | 23.3% | Scan patterns, delimiters, escaped strings, or grammars |
| search | 57 | 21.8% | Traverse routes or candidate/state spaces |
| math | 47 | 17.9% | Number theory, algebra, modular arithmetic, or useful closed forms |
| geometry | 41 | 15.6% | Coordinates, distances, regions, segments, or spatial relations |
| sequences | 35 | 13.4% | Windows, stacks/queues, circular lists, runs, or differences |
| graph | 35 | 13.4% | Explicit connections, dependencies, or compressed graph structure |
| counting | 31 | 11.8% | Histograms, population compression, route counts, or aggregation |
| vm | 30 | 11.5% | Execute/analyze an instruction set, register machine, or circuit-like interpreter |
| constraints | 30 | 11.5% | Feasibility rules, matching, packing, or constrained optimization |
| bits | 23 | 8.8% | Bit masks, XOR, binary encoding, or bit cursors |
| combinatorics | 17 | 6.5% | Pairs, subsets, permutations, or integer allocations |
| tree | 12 | 4.6% | Recursive/nested structure |
| transforms | 12 | 4.6% | Rotation, reflection, folding, or permutation operations |
| intervals | 8 | 3.1% | Range membership, union, clipping, or piecewise mapping |
| hashing | 6 | 2.3% | Puzzle-defined hashes or digest search, not ordinary hash collections |
| cycles | 6 | 2.3% | Repeated state, periodic-state compression, or termination checks used in the suggested approach |

The small interval/cycle percentages should **not** imply low value: those abstractions can remove substantial implementation risk, and Part 2 often changes the scale or representation. No Part 2 frequencies are claimed here.

## How the years differ

| Year | Emphasis observed in Part 1 |
| --- | --- |
| 2015 | Strings, small exhaustive optimization, simulation, circuits, and an early weighted state-search problem |
| 2016 | Navigation, MD5 searches, small interpreters, state-space BFS, and modular timing |
| 2017 | Stateful simulation, circular structures, hex coordinates, stream parsing, and bit operations |
| 2018 | Detailed simulations with ordering/tie-breaking, grids, trees, spatial reasoning, and register machines |
| 2019 | **12 days directly involve Intcode**; combine a reusable event-specific VM with maps, geometry, and search |
| 2020 | Text/record validation, nested rules, sets, sparse automata, circular structures, and modular arithmetic |
| 2021 | Grid analysis, binary formats, compressed populations, 3D alignment, and constrained weighted search |
| 2022 | Grid/spatial simulation, queues and trees, interval coverage, and resource/time optimization |
| 2023 | Grid and graph traversal, piecewise mappings, DP/counting, pulse events, and exact geometry |
| 2024 | Many grid/state-search problems, digit/string processing, circuits, and compressed counting |
| 2025 | Shorter event but still varied: intervals, grids, 3D connectivity, XOR states, route counting, and shape packing |

These are descriptions, not difficulty rankings. Later day numbers are not a reliable way to infer which helper is required.

## Recommended toolbox after surveying the archive

### Core foundation: build first when implementation begins

1. **Input views and strict parsing.** Raw text, line views, blank-line groups, signed numeric tokens, regex extraction, and clear error messages. Whitespace is data in diagrams, worksheets, and maps.
2. **Coordinate types and neighborhood contracts.** Point2/Point3, cardinal headings, Manhattan distance, six/eight/26-neighbor variants, bounds, and safe Long-valued calculations.
3. **Rectangular grids and sparse sets/maps.** Indexing, rows/columns, positions, copies, and bounded neighbors. Avoid a universal N-dimensional array framework.
4. **Generic BFS and Dijkstra.** Neighbor-generation functions over arbitrary immutable states. Include goal-directed search, optional predecessor tracking, and explicit unreachable results.
5. **Collections and combinatorics that add real value.** Long-count histograms, lazy unordered pairs, combinations/permutations, and integer allocations where useful. Reuse Kotlin's standard collection operations otherwise.

### High-leverage second layer

- **Intervals:** union, intersection, subtraction, clipping, and membership without enumerating all integers.
- **Graph operations:** components/union-find and deterministic topological sort. Keep path counting separate from shortest paths.
- **Integer math:** gcd/lcm, positive modulo, checked arithmetic, integer-bound searches, and modular exponentiation.
- **Grid transforms and prefix sums:** quarter-turns/reflections, block extraction, and summed-area tables. Useful even before advanced geometry.
- **Cycle/fixed-point support:** complete immutable state keys, first-seen indices, preperiod/period accounting. A repeated position is not necessarily a repeated state.
- **Hex coordinates:** a separate axial/cube type; rectangular Point2 distance is not hex distance.
- **Bit/parse cursors:** only after two concrete uses establish a good contract. A small cursor can be clearer than repeated substring slicing.

### Keep specialized and optional

- Event-specific Intcode, assembunny, register machines, and other interpreters.
- Proper 3D rotations, cuboids, exact rational line intersections, polygon/lattice area.
- Maximum clique, minimum cut, matching, branch-and-bound, and symbolic constraint solving.
- A*, matrix-based counting, and highly optimized primitive-backed structures.

The goal is still Kotlin practice. A library should remove repeated mechanics, not conceal the state model, recurrence, or correctness argument the puzzle is teaching.

## Important traps to encode in contracts or tests

- **State is more than position:** 2016/17 uses path history; 2023/17 uses heading/run length; 2022/24 uses time phase.
- **Update order matters:** simultaneous cellular changes, cart-by-cart movement, queued pulses, and two-phase movement have different semantics.
- **Counting is not reachability:** 2024/10 counts distinct reachable peaks, while other days count distinct routes. The same graph can need different results.
- **Infinite grids need a background model:** 2021/20 cannot always be represented as just a set of lit pixels with a permanently dark exterior.
- **Tie-breaking is algorithmic:** 2018/07 and 2018/15 require deterministic choices, not arbitrary collection iteration order.
- **Optimization must preserve feasibility:** 2015/24 needs the remaining packages to partition, not merely a first subset with the target sum.
- **Do not confuse projected crossings with collisions:** 2023/24 Part 1 concerns future 2D path intersections; it does not require simultaneous arrival.
- **Data-dependent shortcuts need proof:** area-only packing, fixed-duration particle simulation, local keypad choices, and program-specific VM rewrites must not become generic assumptions.
- **Numeric width is a deliberate choice:** coordinates, volumes, products, counts, indices, and VM memory values can have different overflow risks.

## 2015-first practice sequence

Practice follows the first event in calendar order. Helpers should grow as needed rather than implementing the entire toolbox before Day 1.

| Days | Learning emphasis | Helpers likely to earn their place |
| --- | --- | --- |
| 1–5 | Folds, string predicates, simple arithmetic, sets, digest search | Input views, Point2, safe arithmetic; digest wrapper if useful |
| 6–8 | Dense grids, dependency evaluation, escape parsing | Grid, regex captures, explicit parse cursor; circuit code stays in 2015 support |
| 9–13 | Permutations, runs, validation, nested data, circular arrangements | Combinations/permutations, optional run grouping, local memoization |
| 14–18 | Periodic simulation, allocations, filtering, subset counts, automata | Integer allocations, count DP patterns, grid snapshots |
| 19–23 | Rewrites, divisors, equipment choices, weighted combat search, VM execution | Occurrence scanning, number theory, generic Dijkstra; event-specific interpreter |
| 24–25 | Partition correctness, optimization criteria, modular sequence indexing | Subset search and modular exponentiation |

These are Part 1-driven expectations. Unlocked Part 2 review can change the sequence and helper requirements before implementation begins.

## Part 2: remaining coverage and safe handoff

**Updated decision:** the user has accepted the public Part 1 inventory as sufficient to proceed. The optional export workflow below is retained for future reference, not as an implementation prerequisite. Their existing Kotlin solutions may supply practical examples of Part 2 scaling and rule changes.

No session key is needed for the completed public survey. A session key is an account credential, so do not put it in chat, source code, command arguments, logs, or committed files.

Preferred next step: export unlocked puzzle pages **locally in the user's browser**, where the account is already logged in, and place the HTML files in a private directory outside this repository. Name them by year/day, for example `2015-01.html`. Exported pages can include account/profile details, so keep them private and inspect them before sharing. The agent can parse a user-authorized directory and retain only original topic metadata in the inventory. Do not export input endpoints or share browser cookie stores.

Alternatively, provide your own short descriptions of Part 2's changed constraints, labeled with year/day. Local exports can be inspected without network access or a login token.

This only covers days where the account has unlocked Part 2; it does not expose every historical Part 2 automatically. Final-day completion stars can have special prerequisites and are not necessarily another algorithmic exercise. Record those separately rather than assuming 262 identical second parts.

The honest coverage status remains **262/262 public Part 1 pages inventoried; no Part 2 statements reviewed**. That research boundary is now accepted; application scaffolding is no longer blocked on Part 2 material.

## Reproducible collection and validation

`scripts/survey_archive.py` uses Python's standard library and the host's `curl`, with TLS verification enabled. It accepts only completed events, makes sequential requests with a default 1.5-second delay, reuses cache files, and stops on HTTP/network errors rather than retrying blindly. The site's `robots.txt` returned 404 during this session; that is not treated as blanket automation permission. The collection is deliberately bounded to released statement pages.

Example, using your own private cache location outside the repository:

```sh
python3 scripts/survey_archive.py --year 2015 --cache /path/to/private/aoc-cache
```

**The cache and printed triage excerpts contain copyrighted statements. Do not publish them or commit their output.** Metadata/hints in `archive-inventory.tsv` were authored separately rather than copied from the excerpt output.

Collection validation confirmed that the private cache had exactly the expected 262 pages, each with a nonempty title/article and one exposed article. Inventory tests verify complete, duplicate-free year/day coverage and the allowed taxonomy. These checks validate collection completeness and metadata consistency, not solution correctness.

Run the offline tests without fetching anything:

```sh
python3 -m unittest discover -s scripts -p 'test_*.py' -v
```

All four tests passed in this session. Kotlin build/toolchain compatibility has not been tested because the application has not been scaffolded.
