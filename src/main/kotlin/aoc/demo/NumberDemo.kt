package aoc.demo

import aoc.helpers.collections.frequencies
import aoc.helpers.parsing.whitespaceLongs
import aoc.runner.Puzzle
import aoc.runner.PuzzleInput

/** Independently authored plumbing demo, not an Advent of Code solution. */
class NumberDemo : Puzzle {
    override fun part1(input: PuzzleInput): Long =
        input.lines.flatMap(String::whitespaceLongs).fold(0L, Math::addExact)

    override fun part2(input: PuzzleInput): Long =
        input.lines.flatMap(String::whitespaceLongs).frequencies().entries.fold(0L) { total, (number, count) ->
            Math.addExact(total, Math.multiplyExact(Math.multiplyExact(number, number), count))
        }

    companion object {
        val INPUT = PuzzleInput("4 7 4\n2 7\n")
    }
}
