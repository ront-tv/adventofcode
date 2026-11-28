package aoc.helpers.collections

/** Long-valued frequencies, retaining first-seen key order. */
fun <T> Iterable<T>.frequencies(): Map<T, Long> {
    val counts = linkedMapOf<T, Long>()
    for (value in this) counts.addCount(value)
    return counts.toMap()
}

/** Nonnegative multiplicities only; zero is a no-op, overflow throws before mutation. */
fun <T> MutableMap<T, Long>.addCount(key: T, amount: Long = 1) {
    require(amount >= 0) { "Count increments must be nonnegative." }
    if (amount == 0L) return
    val previous = getOrDefault(key, 0L)
    require(previous >= 0) { "Existing counts must be nonnegative." }
    this[key] = Math.addExact(previous, amount)
}
