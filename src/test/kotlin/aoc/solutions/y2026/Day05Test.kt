package aoc.solutions.y2026

import aoc.runner.PuzzleInput
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class Day05Test {
    @Test
    fun `part one sums distinct values reachable in up to three presses`() {
        assertEquals(172L, Day05().part1(PuzzleInput("[1] [*2]")))
    }

    @Test
    fun `octal and backspace buttons can be combined`() {
        assertEquals(1245L, Day05().part1(PuzzleInput("[8] [oct] [bksp]")))
    }

    @Test
    fun `replacement can change zero and division rounds down`() {
        assertEquals(4L, Day05().part1(PuzzleInput("[0->3] [/2]")))
        assertEquals(566L, Day05().part1(PuzzleInput("[4] [4->1] [/2]")))
    }

    @Test
    fun `part two explores beyond three presses and stops at four digits`() {
        assertEquals(1234L, Day05().part2(PuzzleInput("[1]")))
        assertEquals(83547L, Day05().part2(PuzzleInput("[5000] [*2] [/2]")))
    }

    @Test
    fun `part two ignores results above the display limit without arithmetic overflow`() {
        assertEquals(
            9999L,
            Day05().part2(PuzzleInput("[9999] [*999999999999999999999] [0->12345678901234567890]"))
        )
        assertEquals(2468L, Day05().part2(PuzzleInput("[2] [*9223372036854775807]")))
        assertEquals(9872L, Day05().part2(PuzzleInput("[8] [/999999999999999999999]")))
    }

    @Test
    fun `part one reports results that exceed Long range`() {
        assertFailsWith<IllegalStateException> {
            Day05().part1(PuzzleInput("[999999999999999999999]"))
        }
    }

    @Test
    fun `part two handles all button types together`() {
        assertEquals(35332647L, Day05().part2(PuzzleInput("[9] [*9] [/2] [1->9] [oct] [bksp]")))
    }
}
