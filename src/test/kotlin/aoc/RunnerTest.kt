package aoc

import aoc.runner.Puzzle
import aoc.runner.PuzzleId
import aoc.runner.PuzzleInput
import aoc.runner.PuzzleRegistry
import aoc.input.InputDownloadException
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import java.nio.file.NoSuchFileException
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class RunnerTest {
    @TempDir lateinit var directory: Path

    @Test fun `synthetic demo runs both parts without files or registration`() {
        val out = StringBuilder()
        val err = StringBuilder()
        assertEquals(0, runCli(arrayOf("--demo"), out = out, err = err))
        assertEquals("demo part 1: 24\ndemo part 2: 134\n", out.toString())
        assertEquals("", err.toString())
    }

    @Test fun `help and listing are useful before solutions are implemented`() {
        val help = StringBuilder()
        assertEquals(0, runCli(emptyArray(), out = help))
        assertTrue("--year YEAR" in help.toString())
        val list = StringBuilder()
        assertEquals(0, runCli(arrayOf("--list"), out = list))
        assertTrue("2015/day01" in list.toString())
    }

    @Test fun `local input paths containing spaces and part selection work`() {
        val path = directory.resolve("toy numbers.txt")
        path.writeText("2 3\n")
        val out = StringBuilder()
        assertEquals(0, runCli(arrayOf("--demo", "--input", path.toString(), "--part", "2"), out = out))
        assertEquals("demo part 2: 13\n", out.toString())
    }

    @Test fun `registered puzzle receives exact input and both parts independently`() {
        val path = directory.resolve("toy.txt")
        path.writeText(" a \n")
        val registry = PuzzleRegistry().register(PuzzleId(2015, 2), object : Puzzle {
            override fun part1(input: PuzzleInput): Any = input.raw.length
            override fun part2(input: PuzzleInput): Any = input.lines.single().length
        })
        val out = StringBuilder()
        assertEquals(0, runCli(arrayOf("--year", "2015", "--day", "2", "--input", path.toString()), registry, out))
        assertEquals("2015/day02 part 1: 4\n2015/day02 part 2: 3\n", out.toString())
    }

    @Test fun `omitting part runs the implemented part and skips an unimplemented part`() {
        val path = directory.resolve("toy.txt")
        path.writeText("toy")
        val registry = PuzzleRegistry().register(PuzzleId(2015, 2), object : Puzzle {
            override fun part1(input: PuzzleInput): Any = 7
        })
        val out = StringBuilder()
        val err = StringBuilder()
        assertEquals(0, runCli(arrayOf("--year", "2015", "--day", "2", "--input", path.toString()), registry, out, err))
        assertTrue("part 1: 7" in out.toString())
        assertTrue("part 2: not implemented (skipped)" in out.toString())
        assertEquals("", err.toString())
    }

    @Test fun `malformed arguments return failures without running a puzzle`() {
        val invalid = listOf(
            arrayOf("--unknown"), arrayOf("--year"), arrayOf("--year", "bad"),
            arrayOf("--demo", "--demo"), arrayOf("--demo", "--day", "1"),
            arrayOf("--demo", "--part", "3"), arrayOf("--demo", "--part", "1", "--part", "2"),
            arrayOf("--year", "2015", "--day", "0", "--input", "unused"),
            arrayOf("--year", "2015"),
            arrayOf("--year", "2015", "--day", "1", "--input", ""),
        )
        for (args in invalid) {
            val err = StringBuilder()
            assertEquals(1, runCli(args, out = StringBuilder(), err = err), args.joinToString(" "))
            assertTrue(err.isNotEmpty())
        }
    }

    @Test fun `missing registration and missing files have distinct errors`() {
        val err = StringBuilder()
        assertEquals(1, runCli(arrayOf("--year", "2015", "--day", "3", "--input", "unused"),
            registry = PuzzleRegistry(), err = err))
        assertTrue("No solution is registered" in err.toString())
        err.clear()
        assertEquals(1, runCli(arrayOf("--demo", "--input", directory.resolve("missing").toString()), err = err))
        assertTrue("Input error" in err.toString())
    }

    @Test fun `invalid numeric input and arithmetic overflow have clear failures`() {
        val path = directory.resolve("toy.txt")
        val err = StringBuilder()
        path.writeText("not-a-number")
        assertEquals(1, runCli(arrayOf("--demo", "--input", path.toString()), err = err))
        assertTrue("Error:" in err.toString())
        err.clear()
        path.writeText("9223372036854775807 1")
        assertEquals(1, runCli(arrayOf("--demo", "--input", path.toString()), err = err))
        assertTrue("Arithmetic error" in err.toString())
    }

    @Test fun `registration rejects duplicates and lists IDs in order`() {
        val registry = PuzzleRegistry()
            .register(PuzzleId(2025, 1), object : Puzzle {})
            .register(PuzzleId(2015, 2), object : Puzzle {})
        assertEquals(listOf(PuzzleId(2015, 2), PuzzleId(2025, 1)), registry.ids())
        assertFailsWith<IllegalArgumentException> { registry.register(PuzzleId(2015, 2), object : Puzzle {}) }
        assertFailsWith<IllegalArgumentException> { PuzzleId(2014, 1) }
    }

    @Test fun `year and day infer padded input filenames without reading personal inputs`() {
        for (id in listOf(PuzzleId(2015, 1), PuzzleId(2025, 12))) {
            val registry = PuzzleRegistry().register(id, object : Puzzle {
                override fun part1(input: PuzzleInput): Any = input.raw
            })
            val out = StringBuilder()
            val paths = mutableListOf<Path>()
            assertEquals(0, runCli(
                arrayOf("--year", id.year.toString(), "--day", id.day.toString(), "--part", "1"),
                registry = registry,
                out = out,
                readInput = { path -> paths.add(path); "synthetic input" },
                downloadInput = { error("Cached input must not access credentials or the network.") },
            ))
            assertEquals(listOf(Path.of("inputs", id.year.toString(), "day${id.day.toString().padStart(2, '0')}.txt")), paths)
            assertEquals("$id part 1: synthetic input\n", out.toString())
        }
    }

    @Test fun `explicit input overrides the inferred path`() {
        val id = PuzzleId(2015, 1)
        val registry = PuzzleRegistry().register(id, object : Puzzle {
            override fun part1(input: PuzzleInput): Any = input.raw
        })
        val paths = mutableListOf<Path>()
        assertEquals(0, runCli(
            arrayOf("--year", "2015", "--day", "1", "--part", "1", "--input", "samples/my sample.txt"),
            registry = registry,
            out = StringBuilder(),
            readInput = { path -> paths.add(path); "sample input" },
        ))
        assertEquals(listOf(Path.of("samples/my sample.txt")), paths)
    }

    @Test fun `missing inferred input reports its path and a safe download diagnostic`() {
        val registry = PuzzleRegistry().register(PuzzleId(2015, 1), object : Puzzle {})
        val err = StringBuilder()
        assertEquals(1, runCli(
            arrayOf("--year", "2015", "--day", "1"),
            registry = registry,
            err = err,
            readInput = { path -> throw NoSuchFileException(path.toString()) },
            downloadInput = { throw InputDownloadException("Synthetic missing credentials") },
        ))
        assertTrue("Missing input inputs/2015/day01.txt" in err.toString())
        assertTrue("Synthetic missing credentials" in err.toString())
    }

    @Test fun `demo keeps its built-in input rather than inferring a puzzle path`() {
        assertEquals(0, runCli(
            arrayOf("--demo"),
            out = StringBuilder(),
            readInput = { error("Demo should not read a file unless --input is supplied.") },
        ))
    }

    @Test fun `omitting part also runs part two when part one is unavailable`() {
        val registry = PuzzleRegistry().register(PuzzleId(2015, 1), object : Puzzle {
            override fun part2(input: PuzzleInput): Any = 9
        })
        val out = StringBuilder()
        val err = StringBuilder()
        assertEquals(0, runCli(arrayOf("--year", "2015", "--day", "1"), registry, out, err,
            readInput = { "synthetic" }))
        assertEquals("2015/day01 part 1: not implemented (skipped)\n2015/day01 part 2: 9\n", out.toString())
        assertEquals("", err.toString())
    }

    @Test fun `explicit part requests fail when a requested part is unavailable`() {
        val registry = PuzzleRegistry().register(PuzzleId(2015, 1), object : Puzzle {
            override fun part1(input: PuzzleInput): Any = 7
        })
        for (selection in listOf("2", "both")) {
            val out = StringBuilder()
            val err = StringBuilder()
            assertEquals(1, runCli(arrayOf("--year", "2015", "--day", "1", "--part", selection),
                registry, out, err, readInput = { "synthetic" }))
            assertTrue("Part 2 is not implemented" in err.toString())
            assertTrue("skipped" !in out.toString())
            if (selection == "both") assertTrue("part 1: 7" in out.toString())
        }
        val partTwoOnly = PuzzleRegistry().register(PuzzleId(2015, 1), object : Puzzle {
            override fun part2(input: PuzzleInput): Any = 9
        })
        val err = StringBuilder()
        assertEquals(1, runCli(arrayOf("--year", "2015", "--day", "1", "--part", "1"),
            partTwoOnly, StringBuilder(), err, readInput = { "synthetic" }))
        assertTrue("Part 1 is not implemented" in err.toString())
    }

    @Test fun `omitting part fails clearly if neither part is implemented`() {
        val registry = PuzzleRegistry().register(PuzzleId(2015, 1), object : Puzzle {})
        val err = StringBuilder()
        assertEquals(1, runCli(arrayOf("--year", "2015", "--day", "1"), registry, StringBuilder(), err,
            readInput = { "synthetic" }))
        assertTrue("No implemented parts are available" in err.toString())
    }

    @Test fun `automatic part selection does not hide real solution errors`() {
        val registry = PuzzleRegistry().register(PuzzleId(2015, 1), object : Puzzle {
            override fun part1(input: PuzzleInput): Any = throw IllegalArgumentException("Synthetic invalid input")
        })
        val out = StringBuilder()
        val err = StringBuilder()
        assertEquals(1, runCli(arrayOf("--year", "2015", "--day", "1"), registry, out, err,
            readInput = { "synthetic" }))
        assertTrue("Synthetic invalid input" in err.toString())
        assertTrue("skipped" !in out.toString())
    }

    @Test fun `CLI sends the requested puzzle ID to the downloader when default input is missing`() {
        val id = PuzzleId(2015, 4)
        val registry = PuzzleRegistry().register(id, object : Puzzle {
            override fun part1(input: PuzzleInput): Any = input.raw.length
        })
        var downloads = 0
        val err = StringBuilder()
        assertEquals(1, runCli(
            arrayOf("--year", "2015", "--day", "4", "--part", "1"),
            registry = registry,
            readInput = { requested ->
                assertEquals(Path.of("inputs/2015/day04.txt"), requested)
                throw NoSuchFileException(requested.toString())
            },
            downloadInput = { requested ->
                assertEquals(id, requested)
                downloads++
                // Fail intentionally before filesystem caching in the CLI test; the
                // provider's real cache behavior is covered by InputProviderTest.
                throw InputDownloadException("Synthetic download boundary reached")
            },
            err = err,
        ))
        assertEquals(1, downloads)
        assertTrue("Synthetic download boundary reached" in err.toString())
    }

    @Test fun `CLI keeps explicit input overrides local even when they are missing`() {
        val registry = PuzzleRegistry().register(PuzzleId(2015, 4), object : Puzzle {})
        val err = StringBuilder()
        assertEquals(1, runCli(
            arrayOf("--year", "2015", "--day", "4", "--input", directory.resolve("missing.txt").toString()),
            registry = registry,
            err = err,
            downloadInput = { error("An explicit input must never download.") },
        ))
        assertTrue("Input error" in err.toString())
    }
}
