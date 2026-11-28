package aoc

import aoc.helpers.collections.addCount
import aoc.helpers.collections.frequencies
import aoc.helpers.combinatorics.combinations
import aoc.helpers.combinatorics.permutations
import aoc.helpers.combinatorics.unorderedPairs
import aoc.helpers.math.gcd
import aoc.helpers.math.lcm
import aoc.helpers.math.positiveMod
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class CollectionsMathTest {
    @Test fun `frequency counts retain multiplicity and support large increments`() {
        assertEquals(mapOf("a" to 2L, "b" to 1L), listOf("a", "b", "a").frequencies())
        val counts = mutableMapOf<String, Long>()
        counts.addCount("a", 3_000_000_000L)
        counts.addCount("a")
        counts.addCount("missing", 0)
        assertEquals(3_000_000_001L, counts["a"])
        assertFalse("missing" in counts)
    }

    @Test fun `count errors do not mutate the previous value`() {
        val counts = mutableMapOf("a" to Long.MAX_VALUE)
        assertFailsWith<ArithmeticException> { counts.addCount("a") }
        assertEquals(Long.MAX_VALUE, counts["a"])
        assertFailsWith<IllegalArgumentException> { counts.addCount("a", -1) }
    }

    @Test fun `unordered pairs are index-distinct`() {
        assertEquals(listOf(1 to 2, 1 to 3, 2 to 3), listOf(1, 2, 3).unorderedPairs().toList())
        assertEquals(3, listOf(1, 1, 2).unorderedPairs().count())
        assertEquals(emptyList(), emptyList<Int>().unorderedPairs().toList())
        val mutable = mutableListOf(1, 2)
        val pairs = mutable.unorderedPairs()
        mutable[0] = 9
        assertEquals(listOf(1 to 2), pairs.toList())
    }

    @Test fun `combinations handle zero overlarge and repeated values`() {
        assertEquals(listOf(listOf(1, 2), listOf(1, 3), listOf(2, 3)), listOf(1, 2, 3).combinations(2).toList())
        assertEquals(listOf(emptyList()), listOf(1, 2).combinations(0).toList())
        assertEquals(emptyList(), listOf(1, 2).combinations(3).toList())
        assertEquals(3, listOf(1, 1, 2).combinations(2).count())
        assertFailsWith<IllegalArgumentException> { listOf(1).combinations(-1) }
    }

    @Test fun `permutations are lazy snapshots with explicit duplicate semantics`() {
        val output = listOf(1, 2, 3).permutations().toList()
        assertEquals(6, output.size)
        assertEquals(6, output.toSet().size)
        assertEquals(listOf(emptyList()), emptyList<Int>().permutations().toList())
        assertEquals(6, listOf(1, 1, 2).permutations().count())
        assertEquals(listOf((1..30).toList()), (1..30).toList().permutations().take(1).toList())
    }

    @Test fun `positive modulo handles negatives and extreme values`() {
        assertEquals(3, (-7).positiveMod(5))
        assertEquals(0, 10.positiveMod(5))
        assertEquals(1L, Long.MIN_VALUE.positiveMod(3))
        assertFailsWith<IllegalArgumentException> { 3.positiveMod(0) }
        assertFailsWith<IllegalArgumentException> { 3L.positiveMod(-2) }
    }

    @Test fun `gcd and lcm define signs zeros and overflow`() {
        assertEquals(6L, gcd(-18, 24))
        assertEquals(0L, gcd(0, 0))
        assertEquals(2L, gcd(Long.MIN_VALUE, 2))
        assertEquals(72L, lcm(-18, 24))
        assertEquals(0L, lcm(0, Long.MIN_VALUE))
        assertEquals(Long.MAX_VALUE, lcm(Long.MAX_VALUE, Long.MAX_VALUE))
        assertFailsWith<ArithmeticException> { gcd(Long.MIN_VALUE, 0) }
        assertFailsWith<ArithmeticException> { lcm(Long.MAX_VALUE, 2) }
    }
}
