package aoc.solutions.y2015

import aoc.runner.Puzzle
import aoc.runner.PuzzleInput
import aoc.helpers.geometry.Point2
import aoc.helpers.geometry.Direction4
import aoc.helpers.grid.Grid
import aoc.helpers.grid.MutableGrid

class Day06 : Puzzle {
    val regex = Regex("""(turn on|turn off|toggle) (\d+),(\d+) through (\d+),(\d+)""")
    
    private enum class Action(
        val text: String,
        val binaryTransform: (Boolean) -> Boolean,
        val brightnessTransform: (Int) -> Int
    ) {
        TURN_ON("turn on", { true }, { it + 1 }),
        TURN_OFF("turn off", { false }, { (it - 1).coerceAtLeast(0) }),
        TOGGLE("toggle", { !it }, { it + 2 });

        companion object {
            fun fromText(text: String): Action =
                entries.first { it.text == text }
        }
    }

    private data class Instruction(
        val action: Action,
        val from: Point2,
        val to: Point2
    )
    
    override fun part1(input: PuzzleInput): Long {
        val grid = MutableGrid.of(1000, 1000) { false }

        parseInstructions(input).forEach { (action, from, to) ->
            grid.updateRegion(from, to, action.binaryTransform)
        }

        return grid.count { it }.toLong()
    }

    override fun part2(input: PuzzleInput): Long {
        val grid = MutableGrid.of(1000, 1000) { 0 }

        parseInstructions(input).forEach { (action, from, to) ->
            grid.updateRegion(from, to, action.brightnessTransform)
        }

        return grid.sumOf { it.toLong() }
    }
    
    private fun parseInstructions(input: PuzzleInput): Sequence<Instruction> =
        input.raw.lineSequence()
            .filter { it.isNotBlank() }
            .map { line ->
                val (action, x1, y1, x2, y2) =
                    regex.matchEntire(line)!!.destructured

                Instruction(
                    action = Action.fromText(action),
                    from = Point2(x1.toInt(), y1.toInt()),
                    to = Point2(x2.toInt(), y2.toInt())
                )
            }
}