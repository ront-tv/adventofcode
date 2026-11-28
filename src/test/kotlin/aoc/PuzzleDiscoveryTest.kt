package aoc

import aoc.runner.Puzzle
import aoc.runner.PuzzleId
import aoc.runner.PuzzleInput
import aoc.runner.PuzzleRegistry
import aoc.solutions.y2080.ConstructionCounts
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class PuzzleDiscoveryTest {
    @Test fun `convention finds classes in order and skips absent days`() {
        val registry = PuzzleRegistry.discover(2080..2080)
        assertEquals(listOf(PuzzleId(2080, 1), PuzzleId(2080, 3)), registry.ids())
        assertNull(registry.find(PuzzleId(2080, 2)))
        assertEquals("third", registry.find(PuzzleId(2080, 3))?.part1(PuzzleInput("")))
    }

    @Test fun `listing does not construct puzzles and lookup caches only the requested instance`() {
        ConstructionCounts.first = 0
        ConstructionCounts.third = 0
        val registry = PuzzleRegistry.discover(2080..2080)
        registry.ids()
        assertEquals(0, ConstructionCounts.first)
        assertEquals(0, ConstructionCounts.third)
        val first = registry.find(PuzzleId(2080, 1))
        assertSame(first, registry.find(PuzzleId(2080, 1)))
        assertEquals(1, ConstructionCounts.first)
        assertEquals(0, ConstructionCounts.third)
    }

    @Test fun `empty ranges and years without classes produce an empty registry`() {
        assertEquals(emptyList(), PuzzleRegistry.discover(2087..2087).ids())
        assertEquals(emptyList(), PuzzleRegistry.discover(2015..2014).ids())
        assertFailsWith<IllegalArgumentException> { PuzzleRegistry.discover(2014..2015) }
    }

    @Test fun `non-puzzle classes report the offending class`() {
        val error = assertFailsWith<IllegalArgumentException> { PuzzleRegistry.discover(2081..2081) }
        assertTrue("aoc.solutions.y2081.Day01" in error.message.orEmpty())
        assertTrue("implement Puzzle" in error.message.orEmpty())
    }

    @Test fun `missing or private no-arg constructors and singleton objects fail clearly`() {
        for (year in listOf(2082, 2085, 2086)) {
            val error = assertFailsWith<IllegalArgumentException> { PuzzleRegistry.discover(year..year) }
            assertTrue("aoc.solutions.y$year.Day01" in error.message.orEmpty())
            assertTrue("public no-argument constructor" in error.message.orEmpty())
        }
    }

    @Test fun `abstract classes fail before instantiation`() {
        val error = assertFailsWith<IllegalArgumentException> { PuzzleRegistry.discover(2084..2084) }
        assertTrue("public, concrete class" in error.message.orEmpty())
    }

    @Test fun `constructor failures are lazy and report their underlying cause`() {
        val registry = PuzzleRegistry.discover(2083..2083)
        assertEquals(listOf(PuzzleId(2083, 1)), registry.ids())
        val error = assertFailsWith<IllegalArgumentException> { registry.find(PuzzleId(2083, 1)) }
        assertTrue("aoc.solutions.y2083.Day01" in error.message.orEmpty())
        assertTrue("Synthetic constructor failure" in error.message.orEmpty())
        assertTrue(error.cause is IllegalStateException)
    }

    @Test fun `manual registration remains available and cannot overwrite discoveries`() {
        val registry = PuzzleRegistry.discover(2080..2080)
        val extra = object : Puzzle {}
        registry.register(PuzzleId(2080, 2), extra)
        assertSame(extra, registry.find(PuzzleId(2080, 2)))
        assertFailsWith<IllegalArgumentException> { registry.register(PuzzleId(2080, 1), extra) }
    }

    @Test fun `CLI reports construction errors instead of a reflection stack trace`() {
        val registry = PuzzleRegistry.discover(2083..2083)
        val err = StringBuilder()
        assertEquals(1, runCli(arrayOf("--year", "2083", "--day", "1", "--input", "unused"),
            registry = registry, out = StringBuilder(), err = err))
        assertTrue("Cannot create solution aoc.solutions.y2083.Day01" in err.toString())
    }

    @Test fun `default discovery sees existing solution classes without importing them into main`() {
        assertTrue(PuzzleId(2015, 1) in defaultRegistry().ids())
        assertTrue(PuzzleId(2015, 2) in defaultRegistry().ids())
    }
}
