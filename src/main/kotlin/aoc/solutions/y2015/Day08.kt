package aoc.solutions.y2015

import aoc.runner.Puzzle
import aoc.runner.PuzzleInput
import aoc.helpers.geometry.Point2
import aoc.helpers.geometry.Direction4

class Day08 : Puzzle {
    override fun part1(input: PuzzleInput) =
        input.raw.lineSequence()
            .filter { it.isNotBlank() }
            .sumOf { it.length - memoryLength(it) }
            .toLong()
    

    override fun part2(input: PuzzleInput): Long =
        input.raw.lineSequence()
            .filter { it.isNotBlank() }
            .sumOf { line -> 2L + line.count { it == '"' || it == '\\' } }

    private fun memoryLength(value: String): Int {
        var length = 0
        var i = 1

        while (i < value.lastIndex) {
            i += when {
                value[i] != '\\' -> 1
                value[i + 1] == 'x' -> 4
                else -> 2
            }

            length++
        }

        return length
    }
}