package aoc

import aoc.helpers.ranges.LongInterval
import aoc.helpers.ranges.mergeIntervals
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IntervalsTest {
    @Test fun `inclusive membership cardinality and intersection`() {
        val interval = LongInterval(-2, 4)
        assertEquals(7L, interval.size)
        assertTrue(-2L in interval)
        assertTrue(4L in interval)
        assertFalse(5L in interval)
        assertTrue(LongInterval(0, 4) in interval)
        assertEquals(LongInterval(3, 4), interval.intersection(LongInterval(3, 7)))
        assertNull(interval.intersection(LongInterval(5, 7)))
        assertFailsWith<IllegalArgumentException> { LongInterval(4, 3) }
    }

    @Test fun `subtraction can retain zero one or two pieces`() {
        val interval = LongInterval(2, 8)
        assertEquals(listOf(LongInterval(2, 3), LongInterval(7, 8)), interval.subtract(LongInterval(4, 6)))
        assertEquals(listOf(LongInterval(5, 8)), interval.subtract(LongInterval(0, 4)))
        assertEquals(emptyList(), interval.subtract(LongInterval(0, 10)))
        assertEquals(listOf(interval), interval.subtract(LongInterval(9, 10)))
    }

    @Test fun `merge is sorted idempotent and optionally joins adjacency`() {
        val intervals = listOf(LongInterval(5, 7), LongInterval(1, 3), LongInterval(2, 4))
        assertEquals(listOf(LongInterval(1, 7)), intervals.mergeIntervals())
        val separate = listOf(LongInterval(1, 4), LongInterval(5, 7))
        assertEquals(separate, intervals.mergeIntervals(mergeAdjacent = false))
        assertEquals(intervals.mergeIntervals(), intervals.mergeIntervals().mergeIntervals())
        assertEquals(emptyList(), emptyList<LongInterval>().mergeIntervals())
    }

    @Test fun `extreme endpoints do not overflow subtraction or adjacency`() {
        val entire = LongInterval(Long.MIN_VALUE, Long.MAX_VALUE)
        assertEquals(listOf(LongInterval(Long.MIN_VALUE + 1, Long.MAX_VALUE)),
            entire.subtract(LongInterval(Long.MIN_VALUE, Long.MIN_VALUE)))
        assertEquals(listOf(LongInterval(Long.MIN_VALUE, Long.MAX_VALUE - 1)),
            entire.subtract(LongInterval(Long.MAX_VALUE, Long.MAX_VALUE)))
        assertEquals(1L, LongInterval(Long.MAX_VALUE, Long.MAX_VALUE).size)
        assertFailsWith<ArithmeticException> { entire.size }
        assertEquals(listOf(entire), listOf(entire, LongInterval(0, 1)).mergeIntervals())
    }

    @Test fun `random small-domain operations agree with integer sets`() {
        val random = Random(518)
        fun interval(): LongInterval {
            val a = random.nextLong(-10, 11)
            val b = random.nextLong(-10, 11)
            return LongInterval(minOf(a, b), maxOf(a, b))
        }
        fun LongInterval.values(): Set<Long> = (start..endInclusive).toSet()
        repeat(200) {
            val a = interval()
            val b = interval()
            assertEquals(a.values() intersect b.values(), a.intersection(b)?.values().orEmpty())
            assertEquals(a.values() - b.values(), a.subtract(b).flatMap { it.values() }.toSet())
            val intervals = List(5) { interval() }
            assertEquals(intervals.flatMap { it.values() }.toSet(), intervals.mergeIntervals().flatMap { it.values() }.toSet())
        }
    }
}
