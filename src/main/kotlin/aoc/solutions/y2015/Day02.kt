package aoc.solutions.y2015

import aoc.helpers.parsing.delimitedLongs
import aoc.runner.Puzzle
import aoc.runner.PuzzleInput

class Day02 : Puzzle {
    override fun part1(input: PuzzleInput): Long =
        input.lines.sumOf { line ->
            val (smallest, middle, largest) = dimensions(line)

            val face1 = smallest * middle
            val face2 = middle * largest
            val face3 = largest * smallest

            2L * (face1 + face2 + face3) + face1
        }

    override fun part2(input: PuzzleInput): Long =
        input.lines.sumOf { line ->
            val (smallest, middle, largest) = dimensions(line)

            val perimeter = 2L * (smallest + middle)
            val volume = smallest * middle * largest

            perimeter + volume
        }

    private fun dimensions(line: String): List<Long> {
        val values = line.delimitedLongs("x")

        require(values.size == 3) {
            "Expected three dimensions: $line"
        }
        require(values.all { it > 0 }) {
            "Dimensions must be positive: $line"
        }

        return values.sorted()
    }
}