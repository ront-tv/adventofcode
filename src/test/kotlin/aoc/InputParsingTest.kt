package aoc

import aoc.helpers.parsing.delimitedLongs
import aoc.helpers.parsing.extractInts
import aoc.helpers.parsing.extractLongs
import aoc.helpers.parsing.whitespaceInts
import aoc.helpers.parsing.whitespaceLongs
import aoc.runner.PuzzleInput
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class InputParsingTest {
    @Test fun `raw input is preserved while line endings normalize`() {
        val raw = "  ab  \r\ncd\r\nef\r"
        val input = PuzzleInput(raw)
        assertEquals(raw, input.raw)
        assertEquals(listOf("  ab  ", "cd", "ef"), input.lines)
    }

    @Test fun `remove only one terminal newline and preserve blank lines`() {
        assertEquals(emptyList(), PuzzleInput("").lines)
        assertEquals(listOf(""), PuzzleInput("\n").lines)
        assertEquals(listOf("a", ""), PuzzleInput("a\n\n").lines)
        assertEquals(listOf("a", "", ""), PuzzleInput("a\n\n\n").lines)
        assertEquals(listOf("a"), PuzzleInput("a").lines)
    }

    @Test fun `sections collapse empty separators without trimming content`() {
        val input = PuzzleInput("\n a \n\n\nb\n\n")
        assertEquals(listOf(listOf(" a "), listOf("b")), input.sections())
        assertEquals(emptyList(), PuzzleInput("\n\n").sections())
    }

    @Test fun `whitespace-only section separators are explicit`() {
        val input = PuzzleInput("a\n  \nb\n")
        assertEquals(listOf(listOf("a", "  ", "b")), input.sections())
        assertEquals(listOf(listOf("a"), listOf("b")), input.sections(whitespaceSeparators = true))
    }

    @Test fun `extract signed values from text and reject overflow`() {
        assertEquals(listOf(-12L, 7L, 0L), "x=-12, y=+7, z=0".extractLongs())
        assertEquals(listOf(-12, 7, 0), "x=-12, y=+7, z=0".extractInts())
        assertEquals(emptyList(), "no numbers".extractLongs())
        assertFailsWith<NumberFormatException> { "2147483648".extractInts() }
        assertFailsWith<NumberFormatException> { "9223372036854775808".extractLongs() }
    }

    @Test fun `extraction is deliberately not a range parser`() {
        assertEquals(listOf(3L, -5L), "3-5".extractLongs())
    }

    @Test fun `strict whitespace tokens support signs and blanks but reject junk`() {
        assertEquals(listOf(4L, -2L, 9L), " 4\t-2\n+9 ".whitespaceLongs())
        assertEquals(listOf(4, -2, 9), "4 -2 +9".whitespaceInts())
        assertEquals(emptyList(), " \n\t".whitespaceLongs())
        assertFailsWith<NumberFormatException> { "4 bad 9".whitespaceLongs() }
    }

    @Test fun `delimiter parsing rejects empty fields`() {
        assertEquals(listOf(4L, -2L, 9L), "4, -2, +9".delimitedLongs())
        assertEquals(listOf(4L, 9L), "4::9".delimitedLongs("::"))
        for (input in listOf("", "4,", ",4", "4,,9")) {
            assertFailsWith<NumberFormatException> { input.delimitedLongs() }
        }
        assertFailsWith<IllegalArgumentException> { "4".delimitedLongs("") }
    }
}
