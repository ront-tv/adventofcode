# Kotlin puzzle practice

A framework-free Kotlin/JVM command-line application and tested helper toolbox for practicing Advent of Code. No Spring, Micronaut, HTTP server, or answer submission. Missing personal inputs can be downloaded with your session cookie and cached locally.

**Toolchain:** JDK **25**, Kotlin **2.3.20**, Gradle **9.1.0**. Practice starts with **2015**. Solution classes are discovered automatically by package and class name.

## Get started

Select the installed JDK with SDKMAN:

```sh
sdk use java 25.0.2-tem
```

Alternatively, `sdk env` selects the version in `.sdkmanrc`. Without SDKMAN, set `JAVA_HOME` to a local JDK 25 installation. Gradle is supplied by the checked-in wrapper; no system Gradle is required. Toolchain auto-download is disabled, so a missing JDK 25 produces an error rather than a silent fallback.

```sh
./gradlew test
./gradlew run --args='--demo'
./gradlew run --args='--list'
./gradlew run --args='--help'
```

The synthetic demo produces `24` (sum) and `134` (sum of squares). It is independently authored and is not an Advent of Code puzzle.

Run tests for a particular solution using its test class:

```sh
./gradlew test --tests 'aoc.solutions.y2015.Day01Test'
```

`--tests` filters tests; `--year` and `--day` are application arguments for `run`, not the `test` task. On Windows, use `.\gradlew.bat` instead of `./gradlew`.

Dependencies/plugins and the Gradle distribution resolve through Target's internal Artifactory mirrors. The wrapper distribution has a pinned SHA-256 checksum. Access to those mirrors is required for the initial download; no credentials are embedded in project files.

## Your first exercise

1. Open [2015 Day 1](https://adventofcode.com/2015/day/1).
2. Save your personal input locally, for example `inputs/2015/day01.txt`, or configure automatic downloading below. The entire `inputs/` directory is ignored by Git.
3. Implement `part1` and later `part2` in [`src/main/kotlin/aoc/solutions/y2015/Day01.kt`](src/main/kotlin/aoc/solutions/y2015/Day01.kt). Parts receive `PuzzleInput`; use `input.raw`, `input.lines`, or `input.sections()` deliberately.
4. Run the selected part:

```sh
./gradlew run --args='--year 2015 --day 1 --part 1'
```

`--part` is optional. Without it, the CLI runs both parts, prints answers for implemented parts, and reports unimplemented parts as **skipped**. It succeeds if at least one part completes; if neither is implemented, it exits nonzero. Real solution errors are still failures, not skips.

```sh
./gradlew run --args='--year 2015 --day 1'
```

An explicit `--part 1`, `--part 2`, or `--part both` requires the selected parts to be implemented; an unavailable requested part reports an error and exits nonzero. `--list` lists registrations, not completion status.

`--input` is optional. Puzzle inputs default to **`inputs/YEAR/dayNN.txt`**, relative to your working directory; for example, year 2015/day 1 uses `inputs/2015/day01.txt`. Run from the repository root when using that layout. If the inferred file is missing, the CLI downloads and caches it when the required environment variables are configured.

To use a sample or another file, override the default:

```sh
./gradlew run --args='--year 2015 --day 1 --part 2 --input samples/day01.txt'
```

`--demo` still uses its built-in synthetic input unless you explicitly provide `--input`.

## Automatic input downloads

For a registered solution, this command uses an existing local input or downloads it once if missing:

```sh
./gradlew run --args='--year 2015 --day 4'
```

The download URL is `https://adventofcode.com/2015/day/4/input`, and the cache path is `inputs/2015/day04.txt`. Downloads use JDK HttpClient—there are no new dependencies.

### Configure credentials in your own terminal

Use [.env.example](.env.example) as a template for your private `.env`. Set:

```dotenv
AOC_SESSION_ID='your-session-cookie-value'
AOC_USER_AGENT='github.com/your-user/your-repo (contact: your-email)'
```

Provide the cookie **value only**, not `session=` or the entire Cookie header. The user agent should identify your actual application and provide real contact details. The session cookie is an account credential: keep it private, never paste it into chat, and never put it in command-line arguments or source code.

The JVM does **not** automatically read `.env`. Load a file you created and trust in your own terminal before running Gradle:

```sh
set -a
source .env
set +a
./gradlew run --args='--year 2015 --day 4'
```

Both `.env` and `inputs/` are Git-ignored; the empty template `.env.example` is intentionally shareable. The application reads only `AOC_SESSION_ID` and `AOC_USER_AGENT` from the environment when a download is needed. Existing cached inputs, help/list commands, and the built-in demo need no credentials.

### Download and cache behavior

- **Default paths only:** an explicit `--input` remains local-only, even if it names the default path. Missing samples are errors, not downloads.
- **Missing files only:** permission errors, directories, and other local read failures are not treated as a reason to replace an input. Existing files are not overwritten, including empty files.
- **Fixed HTTPS host:** the cookie is sent to Advent of Code's input endpoint, with redirects disabled, a 10-second connection timeout, and a 30-second request timeout.
- **Validated responses:** only nonempty plain-text HTTP 200 responses are cached. Error statuses, redirects, and recognizable HTML/login pages are rejected; response bodies and credentials are never logged.
- **Safe publication:** a temporary file is written in the cache directory, then published with a no-replacement hard link. A file created during the download wins. Filesystems without hard-link support report a cache-write error rather than falling back to a potentially destructive overwrite.
- **No polling/retry loop:** unreleased dates are rejected before requesting; authentication failures, unavailable inputs, rate limits, and network failures produce clear errors. Refresh an expired cookie locally or wait before retrying a rate-limited request.

This feature does not download puzzle statements, submit answers, inspect browser cookie stores, or modify your solution classes. Input files are specific to your Advent of Code account; a cached file is used as-is even if you later change accounts.

### macOS: Java certificate-trust failures

If `curl` can reach Advent of Code but Java reports **TLS certificate validation failed**, the JDK may not trust the certificate chain presented on your network. A successful curl request does not prove the Java truststore has the same certificates.

Target's documented Java configuration uses the macOS **system keychain** rather than editing each JDK's `cacerts`. Apply these options in your own terminal, preserving existing JVM options:

```sh
export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:+$JAVA_TOOL_OPTIONS }-Djavax.net.ssl.trustStoreType=KeychainStore -Djavax.net.ssl.trustStore=/Library/Keychains/System.keychain"
./gradlew run --args='--year 2015 --day 4'
```

This reaches both Gradle and its separate application JVM, and works with the installed launcher too. It changes this terminal session's JVM configuration—not your JDK installation. Keep your input-download credentials loaded separately as described above. Do **not** disable certificate/hostname validation or use a trust-all client.

To check Java connectivity without a session cookie or personal input request:

```sh
java scripts/CheckAocConnection.java
```

The diagnostic requests only a public About page, discards its response body, and prints safe exception class names/certificate reason codes. A test on Temurin 25.0.2 failed with `SSLHandshakeException`/`SunCertPathBuilderException` using the default trust configuration, then succeeded with HTTP 200 using the system-keychain properties. That test did not verify an actual session cookie or fetch an input.

References: [Target Java truststore guidance](https://gyde.prod.target.com/resources/certificates/documentation/content/instructions/targetrootca/java.md) and [Target Gradle truststore guidance](https://gyde.prod.target.com/resources/certificates/documentation/content/instructions/targetrootca/gradle.md). If system-keychain configuration still fails, use your platform's certificate-management support rather than guessing CA files or passwords.

## Add a solution—no registration required

Create a public class named `DayNN` in package `aoc.solutions.yYEAR`, implementing `Puzzle` with a public no-argument constructor. For example, `src/main/kotlin/aoc/solutions/y2015/Day03.kt`:

```kotlin
package aoc.solutions.y2015

import aoc.runner.Puzzle
import aoc.runner.PuzzleInput

class Day03 : Puzzle {
    override fun part1(input: PuzzleInput): Any {
        // Implement your solution here.
        return super.part1(input)
    }
}
```

No solution imports or registration entries are needed in `Main.kt`. `defaultRegistry()` uses `PuzzleRegistry.discover()`, which probes years **2015 through the current year** and days **01–25**. Day numbers must be zero-padded: `Day03`, not `Day3`.

Discovery works with compiled classes both through Gradle and in the installed distribution. `--list` does not instantiate solutions, and a requested solution is instantiated lazily and cached in that registry. Missing classes are skipped; classes with the expected name but the wrong type/constructor produce clear errors. Use ordinary classes, not Kotlin `object` declarations or abstract classes. For custom ranges, use `PuzzleRegistry.discover(years = 2015..2025)`.

`register()` remains available for tests and exceptional manual wiring; it rejects duplicate IDs. Each part should parse its own mutable working data from the input rather than sharing mutated state between parts. Rebuild before running an installed distribution after adding a new solution.

## Helpers

See the [helper guide](docs/helper-guide.md) for examples and contracts.

| Area | Available support |
| --- | --- |
| Input/parsing | Raw text, preserved lines, blank-line sections, signed extraction, strict numeric tokens |
| Geometry | Immutable Point2/Point3, headings/turns, checked arithmetic, Manhattan/squared distances, neighbors |
| Grids | Rectangular character/digit grids, bounded indexing, rows/columns, rendering, mutable copies and snapshots |
| Search | Multi-source BFS, bounded goal search, Dijkstra with optional all-optimal predecessors |
| Counting | Long-valued frequencies and checked count increments |
| Combinatorics | Lazy pairs, combinations, permutations, with explicit duplicate semantics |
| Intervals | Inclusive Long intervals, intersection, subtraction, sorted union/adjacency merging |
| Integer math | Positive modulo, gcd, lcm with defined sign/overflow behavior |

Convention: **x is column, y is row; origin top-left; positive y downward.** Use separate sparse coordinate sets/maps for unbounded worlds; do not allocate giant grids just because a puzzle is spatial.

Union-find, topological sorting, cycle skipping, hex coordinates, prefix sums, and advanced geometry remain planned. Puzzle-specific state models and rules belong in solution files.

## Run without Gradle startup overhead

```sh
./gradlew installDist
build/install/adventofcode-kotlin-practice/bin/adventofcode-kotlin-practice --demo
```

The installed launcher requires JDK 25 through `JAVA_HOME` or `PATH`. `./gradlew build` also produces distribution archives under `build/distributions/` and the test report under `build/reports/tests/test/index.html`.

## Research and design

- [Public archive survey](docs/archive-survey.md): all **262 released Part 1 pages**, topic counts, and a 2015-first learning sequence.
- [Per-day inventory](docs/archive-inventory.tsv): original classifications and historical algorithm hints. **Contains spoilers.**
- [Initial deeper sample](docs/puzzle-research.md).
- [Implementation plan and status](docs/implementation-plan.md).
- [Existing Kotlin examples](docs/existing-kotlin-examples.md): read-only observations from the earlier sibling repository; nothing there was changed.

The Part 1-only research boundary was accepted; a complete Part 2 survey is not required. Research collection tooling is in `scripts/survey_archive.py`; it caches public pages outside the repository. Its printed excerpts/cache contain copyrighted material and must stay private.

Do not commit Advent of Code puzzle text, copied examples, personal inputs, or authentication credentials. Tests use independently authored fixtures. Optional research-tool tests run with:

```sh
python3 -m unittest discover -s scripts -p 'test_*.py' -v
```
