package aoc.helpers.search

import java.util.PriorityQueue

data class WeightedEdge<S>(val to: S, val cost: Long) {
    init {
        require(cost >= 0) { "Dijkstra requires nonnegative edge costs." }
    }
}

class DijkstraResult<S> internal constructor(
    val distances: Map<S, Long>,
    val predecessors: Map<S, Set<S>>,
    private val trackedPredecessors: Boolean,
) {
    /**
     * Reverse-reachable states on optimal routes to the supplied reachable goals.
     * Zero-cost cycles are safe to traverse here, but this is NOT a path count/enumerator.
     */
    fun statesOnOptimalRoutesTo(goals: Collection<S>): Set<S> {
        check(trackedPredecessors) { "Enable trackPredecessors when running the search." }
        require(goals.all { it in distances }) { "Goals must have been reached by the search." }
        val seen = linkedSetOf<S>()
        val queue = ArrayDeque<S>()
        for (goal in goals) if (seen.add(goal)) queue.addLast(goal)
        while (queue.isNotEmpty()) {
            for (parent in predecessors[queue.removeFirst()].orEmpty()) {
                if (seen.add(parent)) queue.addLast(parent)
            }
        }
        return seen.toSet()
    }
}

/** Complete distances for a finite graph; neighbors decide the state model and legal moves. */
fun <S> dijkstraSearch(
    starts: Collection<S>,
    trackPredecessors: Boolean = false,
    neighbors: (S) -> Iterable<WeightedEdge<S>>,
): DijkstraResult<S> = runDijkstra(starts, neighbors, trackPredecessors, null).result

/** Early exit when a goal is finalized. Does not expose partially finalized distance maps. */
fun <S> dijkstraShortestDistance(
    start: S,
    isGoal: (S) -> Boolean,
    neighbors: (S) -> Iterable<WeightedEdge<S>>,
): Long? = runDijkstra(listOf(start), neighbors, false, isGoal).goalDistance

private data class QueueEntry<S>(val state: S, val cost: Long)
private data class SearchRun<S>(val result: DijkstraResult<S>, val goalDistance: Long?)

private fun <S> runDijkstra(
    starts: Collection<S>,
    neighbors: (S) -> Iterable<WeightedEdge<S>>,
    trackPredecessors: Boolean,
    isGoal: ((S) -> Boolean)?,
): SearchRun<S> {
    val distances = linkedMapOf<S, Long>()
    val parents = linkedMapOf<S, MutableSet<S>>()
    val queue = PriorityQueue<QueueEntry<S>>(compareBy { it.cost })
    for (start in starts) if (start !in distances) {
        distances[start] = 0
        queue.add(QueueEntry(start, 0))
    }
    var goalDistance: Long? = null
    while (queue.isNotEmpty()) {
        val (state, cost) = queue.remove()
        if (distances[state] != cost) continue
        if (isGoal?.invoke(state) == true) {
            goalDistance = cost
            break
        }
        for ((next, edgeCost) in neighbors(state)) {
            val candidate = Math.addExact(cost, edgeCost)
            val previous = distances[next]
            if (previous == null || candidate < previous) {
                distances[next] = candidate
                queue.add(QueueEntry(next, candidate))
                if (trackPredecessors) parents[next] = linkedSetOf(state)
            } else if (trackPredecessors && candidate == previous) {
                parents.getOrPut(next) { linkedSetOf() }.add(state)
            }
        }
    }
    val result = DijkstraResult(
        distances.toMap(), parents.mapValues { (_, values) -> values.toSet() }, trackPredecessors,
    )
    return SearchRun(result, goalDistance)
}
