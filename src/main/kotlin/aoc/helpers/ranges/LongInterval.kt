package aoc.helpers.ranges

/** Nonempty inclusive integer interval; arithmetic throws instead of overflowing. */
data class LongInterval(val start: Long, val endInclusive: Long) {
    init {
        require(start <= endInclusive) { "Interval start must not exceed its end." }
    }

    operator fun contains(value: Long): Boolean = value >= start && value <= endInclusive
    operator fun contains(other: LongInterval): Boolean = other.start >= start && other.endInclusive <= endInclusive
    val size: Long get() = Math.addExact(Math.subtractExact(endInclusive, start), 1)

    fun intersection(other: LongInterval): LongInterval? {
        val left = maxOf(start, other.start)
        val right = minOf(endInclusive, other.endInclusive)
        return if (left <= right) LongInterval(left, right) else null
    }

    /** Remaining pieces, ordered left to right; no overlap returns this interval. */
    fun subtract(other: LongInterval): List<LongInterval> {
        val overlap = intersection(other) ?: return listOf(this)
        return buildList {
            if (start < overlap.start) add(LongInterval(start, overlap.start - 1))
            if (overlap.endInclusive < endInclusive) add(LongInterval(overlap.endInclusive + 1, endInclusive))
        }
    }
}

/** Sorted union of inclusive intervals. Adjacent integer intervals merge by default. */
fun Iterable<LongInterval>.mergeIntervals(mergeAdjacent: Boolean = true): List<LongInterval> {
    val sorted = sortedWith(compareBy({ it.start }, { it.endInclusive }))
    if (sorted.isEmpty()) return emptyList()
    val result = mutableListOf<LongInterval>()
    var current = sorted.first()
    for (next in sorted.drop(1)) {
        val adjacent = mergeAdjacent && current.endInclusive != Long.MAX_VALUE && next.start == current.endInclusive + 1
        if (next.start <= current.endInclusive || adjacent) {
            current = LongInterval(current.start, maxOf(current.endInclusive, next.endInclusive))
        } else {
            result.add(current)
            current = next
        }
    }
    result.add(current)
    return result.toList()
}
