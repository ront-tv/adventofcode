package aoc.solutions.y2026

import aoc.helpers.parsing.delimitedLongs
import aoc.runner.Puzzle
import aoc.runner.PuzzleInput

class Day02 : Puzzle {
    private val colors = "roygbv"
    private val cycle = colors.length

    override fun part1(input: PuzzleInput): Long {
        return ("r" + input.raw.trim())
            .zipWithNext { from, to ->
                forwardDistance(from, to).toLong()
            }
            .sum()
    }

    override fun part2(input: PuzzleInput): Long {
        val program = input.raw.trim()
        val distanceLost = program.maxOf {
            cycle - forwardDistance('r', it)
        }

        return program.length * cycle.toLong() - distanceLost
    }

    private fun forwardDistance(from: Char, to: Char): Int {
        return (colors.indexOf(to) - colors.indexOf(from) + cycle - 1) % cycle + 1
    }
}