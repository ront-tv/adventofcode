package aoc.solutions.y2015

import aoc.runner.Puzzle
import aoc.runner.PuzzleInput

/**
 * Your first practice exercise: https://adventofcode.com/2015/day/1
 * Override part1/part2 when ready. No puzzle solution is supplied here.
 */
class Day01 : Puzzle {
    private fun Char.floorChange(): Long = when (this) {
        '(' -> 1L
        ')' -> -1L
        else -> throw IllegalArgumentException("Unexpected character: $this")
    }
    
    override fun part1(input: PuzzleInput): Long =
        input.raw.trim().sumOf { it.floorChange() }

    override fun part2(input: PuzzleInput): Long {
        var floor = 0L

        for ((index, character) in input.raw.trim().withIndex()) {
            floor += character.floorChange()
            if (floor < 0) return index + 1L
        }

        throw IllegalStateException("Never entered the basement")
    }
}

