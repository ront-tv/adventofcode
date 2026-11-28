package aoc.helpers.search

/** All reachable distances for a finite, unit-cost graph. States must be stable hash keys. */
fun <S> bfsDistances(starts: Collection<S>, neighbors: (S) -> Iterable<S>): Map<S, Int> {
    val distances = linkedMapOf<S, Int>()
    val queue = ArrayDeque<S>()
    for (start in starts) if (start !in distances) {
        distances[start] = 0
        queue.addLast(start)
    }
    while (queue.isNotEmpty()) {
        val state = queue.removeFirst()
        for (next in neighbors(state)) if (next !in distances) {
            distances[next] = Math.addExact(distances.getValue(state), 1)
            queue.addLast(next)
        }
    }
    return distances.toMap()
}

/**
 * Goal-directed unit-cost search; null means no goal was found within the explored graph/bound.
 * Unbounded implicit graphs need a bound if an unreachable goal could otherwise run forever.
 */
fun <S> bfsShortestDistance(
    start: S,
    isGoal: (S) -> Boolean,
    maxDistance: Int? = null,
    neighbors: (S) -> Iterable<S>,
): Int? {
    require(maxDistance == null || maxDistance >= 0) { "Distance bound must be nonnegative." }
    val distances = mutableMapOf(start to 0)
    val queue = ArrayDeque<S>()
    queue.addLast(start)
    while (queue.isNotEmpty()) {
        val state = queue.removeFirst()
        val distance = distances.getValue(state)
        if (isGoal(state)) return distance
        if (maxDistance != null && distance >= maxDistance) continue
        for (next in neighbors(state)) if (next !in distances) {
            distances[next] = Math.addExact(distance, 1)
            queue.addLast(next)
        }
    }
    return null
}
