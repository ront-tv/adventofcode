package aoc.solutions.y2015

import aoc.runner.PuzzleInput
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class Day01Test {
    private val puzzle = Day01()

    @Test fun `sample input gives final floor and first basement position`() {
        val input = PuzzleInput("(())())\n")

        assertEquals(-1L, puzzle.part1(input))
        assertEquals(7L, puzzle.part2(input))
    }

    @Test fun `part two fails when the basement is never reached`() {
        assertFailsWith<IllegalStateException> {
            puzzle.part2(PuzzleInput("((("))
        }
    }
}

