package aoc.solutions.y2015

import aoc.runner.PuzzleInput
import kotlin.test.Test
import kotlin.test.assertEquals

class Day06Test {
    private val puzzle = Day06()

    @Test
    fun `part one counts all lights turned on`() {
        assertEquals(
            1_000_000L,
            puzzle.part1(PuzzleInput("turn on 0,0 through 999,999"))
        )
    }

    @Test
    fun `part one applies inclusive ranges and toggle at grid edges`() {
        val input = PuzzleInput(
            """
                turn on 0,0 through 0,0
                toggle 0,0 through 1,0
                turn on 999,999 through 999,999
            """.trimIndent()
        )

        assertEquals(2L, puzzle.part1(input))
    }
}
