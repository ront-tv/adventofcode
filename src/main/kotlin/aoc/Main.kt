package aoc

import aoc.demo.NumberDemo
import aoc.input.AdventOfCodeClient
import aoc.input.InputProvider
import aoc.runner.PartNotImplementedException
import aoc.runner.Puzzle
import aoc.runner.PuzzleId
import aoc.runner.PuzzleInput
import aoc.runner.PuzzleRegistry
import java.io.IOException
import java.nio.file.Path
import kotlin.io.path.readText
import kotlin.system.exitProcess

private val usage = """
    Kotlin puzzle practice

    --year YEAR --day DAY [--part 1|2|both] [--input PATH]
    --demo [--input PATH] [--part 1|2|both]
    --list
    --help

    Without --part, run both parts and skip unimplemented ones.
    Explicit --part 1, 2, or both requires the selected parts to be implemented.
    Puzzle input defaults to inputs/YEAR/dayNN.txt, relative to the working directory.
    Missing default inputs are downloaded using AOC_SESSION_ID and AOC_USER_AGENT.
    --input overrides that path for local-only samples or other files.
    --demo runs a synthetic example: sum numbers and sum their squares (24 and 134).
""".trimIndent()

fun defaultRegistry(): PuzzleRegistry = PuzzleRegistry.discover()

fun main(args: Array<String>) {
    exitProcess(runCli(args))
}

/** Testable CLI boundary; expected argument/input/unimplemented errors return a nonzero code. */
fun runCli(
    args: Array<String>,
    registry: PuzzleRegistry? = null,
    out: Appendable = System.out,
    err: Appendable = System.err,
    readInput: (Path) -> String = { it.readText() },
    downloadInput: (PuzzleId) -> String = { AdventOfCodeClient().download(it) },
): Int = try {
    when (val command = parseArguments(args)) {
        Command.Help -> { out.appendLine(usage); 0 }
        Command.ListPuzzles -> {
            out.appendLine("Registered puzzles (parts may still be unimplemented):")
            (registry ?: defaultRegistry()).ids().forEach { out.appendLine(it.toString()) }
            0
        }
        is Command.Run -> {
            val id = command.id
            val puzzle = if (id == null) NumberDemo() else (registry ?: defaultRegistry()).find(id)
                ?: throw IllegalArgumentException("No solution is registered for $id.")
            val input = command.input?.let {
                PuzzleInput(InputProvider(readInput, downloadInput).read(Path.of(it), id, command.downloadIfMissing))
            } ?: NumberDemo.INPUT
            executeParts(puzzle, input, id?.toString() ?: "demo", command.parts, command.skipUnimplemented, out, err)
        }
    }
} catch (error: IOException) {
    err.appendLine("Input error: ${error.message}")
    1
} catch (error: IllegalArgumentException) {
    err.appendLine("Error: ${error.message}")
    1
} catch (error: ArithmeticException) {
    err.appendLine("Arithmetic error: ${error.message}")
    1
}

private fun executeParts(
    puzzle: Puzzle,
    input: PuzzleInput,
    label: String,
    parts: List<Int>,
    skipUnimplemented: Boolean,
    out: Appendable,
    err: Appendable,
): Int {
    var status = 0
    var completedParts = 0
    for (part in parts) {
        try {
            val answer = if (part == 1) puzzle.part1(input) else puzzle.part2(input)
            out.appendLine("$label part $part: $answer")
            completedParts++
        } catch (error: PartNotImplementedException) {
            if (skipUnimplemented) {
                out.appendLine("$label part $part: not implemented (skipped)")
            } else {
                err.appendLine("$label: ${error.message}")
                status = 1
            }
        }
    }
    if (skipUnimplemented && completedParts == 0) {
        err.appendLine("$label: No implemented parts are available.")
        return 1
    }
    return status
}

private sealed interface Command {
    data object Help : Command
    data object ListPuzzles : Command
    data class Run(
        val id: PuzzleId?,
        val input: String?,
        val parts: List<Int>,
        val skipUnimplemented: Boolean,
        val downloadIfMissing: Boolean,
    ) : Command
}

private fun parseArguments(args: Array<String>): Command {
    if (args.isEmpty() || args.toList() == listOf("--help") || args.toList() == listOf("-h")) return Command.Help
    if (args.toList() == listOf("--list")) return Command.ListPuzzles
    val options = mutableMapOf<String, String>()
    var demo = false
    var index = 0
    while (index < args.size) {
        val flag = args[index++]
        if (flag == "--demo") {
            require(!demo) { "Duplicate option: --demo." }
            demo = true
            continue
        }
        require(flag in setOf("--year", "--day", "--input", "--part")) { "Unknown option: $flag. Use --help." }
        require(flag !in options) { "Duplicate option: $flag." }
        require(index < args.size && !args[index].startsWith("--")) { "Missing value for $flag." }
        options[flag] = args[index++]
    }
    val parts = when (val selection = options["--part"] ?: "both") {
        "1" -> listOf(1)
        "2" -> listOf(2)
        "both" -> listOf(1, 2)
        else -> throw IllegalArgumentException("Invalid part: $selection. Choose 1, 2, or both.")
    }
    val skipUnimplemented = "--part" !in options
    if (demo) {
        require("--year" !in options && "--day" !in options) { "--demo cannot be combined with --year or --day." }
        return Command.Run(null, options["--input"], parts, skipUnimplemented, downloadIfMissing = false)
    }
    val year = options["--year"]?.toInt() ?: throw IllegalArgumentException("Missing --year.")
    val day = options["--day"]?.toInt() ?: throw IllegalArgumentException("Missing --day.")
    val id = PuzzleId(year, day)
    val input = options["--input"] ?: "inputs/${id.year}/day${id.day.toString().padStart(2, '0')}.txt"
    require(input.isNotBlank()) { "Input path must not be blank." }
    return Command.Run(id, input, parts, skipUnimplemented, downloadIfMissing = "--input" !in options)
}
