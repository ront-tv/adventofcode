package aoc.solutions.y2026

import aoc.runner.Puzzle
import aoc.runner.PuzzleInput
import kotlin.math.sqrt

class Day08 : Puzzle {

    override fun part1(input: PuzzleInput): String =
        findPassword(input, 0L)

    override fun part2(input: PuzzleInput): String =
        findPassword(input, 100_000_000_000_000L)

    private fun findPassword(input: PuzzleInput, offset: Long): String {
        val (seed, start, length) = input.lines.map {
            it.substringAfter(": ").trim()
        }

        val passwordStart = start.toLong() + offset - 1

        return buildString {
            repeat(length.toInt()) {
                append(characterAt(seed, passwordStart + it))
            }
        }
    }

    private fun characterAt(seed: String, position: Long): Char {
        var index = position

        while (index >= seed.length) {
            val offset = index - seed.length
            val step = ((1 + sqrt(1 + 8.0 * offset)) / 2).toLong()
            val previousLength = seed.length + step * (step - 1) / 2

            index = 2 * step - 2 - (index - previousLength)
        }

        return seed[index.toInt()]
    }
}