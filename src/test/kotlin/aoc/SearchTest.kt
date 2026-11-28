package aoc

import aoc.helpers.geometry.Direction4
import aoc.helpers.geometry.Point2
import aoc.helpers.search.WeightedEdge
import aoc.helpers.search.bfsDistances
import aoc.helpers.search.bfsShortestDistance
import aoc.helpers.search.dijkstraSearch
import aoc.helpers.search.dijkstraShortestDistance
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class SearchTest {
    @Test fun `BFS handles cycles duplicate sources and disconnected nodes`() {
        val graph = mapOf("a" to listOf("b"), "b" to listOf("a", "c"), "c" to emptyList())
        assertEquals(mapOf("a" to 0, "b" to 1, "c" to 2), bfsDistances(listOf("a", "a")) { graph[it].orEmpty() })
        assertEquals(mapOf("a" to 0, "c" to 0, "b" to 1), bfsDistances(listOf("a", "c")) { graph[it].orEmpty() })
        assertEquals(emptyMap(), bfsDistances(emptyList<String>()) { emptyList() })
        assertEquals(0, bfsShortestDistance("a", { it == "a" }) { graph[it].orEmpty() })
        assertNull(bfsShortestDistance("a", { it == "missing" }) { graph[it].orEmpty() })
    }

    @Test fun `BFS can bound an infinite implicit graph`() {
        assertNull(bfsShortestDistance(0, { it < 0 }, maxDistance = 10) { listOf(it + 1) })
        assertEquals(10, bfsShortestDistance(0, { it == 10 }, maxDistance = 10) { listOf(it + 1) })
        assertFailsWith<IllegalArgumentException> { bfsShortestDistance(0, { false }, -1) { emptyList() } }
    }

    @Test fun `Dijkstra finds a cheaper detour and skips stale queue entries`() {
        val graph = mapOf(
            "a" to listOf(WeightedEdge("b", 20), WeightedEdge("c", 2)),
            "c" to listOf(WeightedEdge("b", 3)),
            "b" to listOf(WeightedEdge("d", 4)),
        )
        assertEquals(9L, dijkstraShortestDistance("a", { it == "d" }) { graph[it].orEmpty() })
        assertEquals(mapOf("a" to 0L, "b" to 5L, "c" to 2L, "d" to 9L),
            dijkstraSearch(listOf("a")) { graph[it].orEmpty() }.distances)
        assertNull(dijkstraShortestDistance("a", { it == "missing" }) { graph[it].orEmpty() })
    }

    @Test fun `all optimal predecessors survive ties and better-route replacement`() {
        val graph = mapOf(
            "a" to listOf(WeightedEdge("d", 9), WeightedEdge("b", 1), WeightedEdge("c", 1)),
            "b" to listOf(WeightedEdge("d", 1)),
            "c" to listOf(WeightedEdge("d", 1)),
        )
        val result = dijkstraSearch(listOf("a"), trackPredecessors = true) { graph[it].orEmpty() }
        assertEquals(2L, result.distances["d"])
        assertEquals(setOf("b", "c"), result.predecessors["d"])
        assertEquals(setOf("a", "b", "c", "d"), result.statesOnOptimalRoutesTo(listOf("d")))
        assertFailsWith<IllegalArgumentException> { result.statesOnOptimalRoutesTo(listOf("missing")) }
        val distancesOnly = dijkstraSearch(listOf("a")) { graph[it].orEmpty() }
        assertFailsWith<IllegalStateException> { distancesOnly.statesOnOptimalRoutesTo(listOf("d")) }
    }

    @Test fun `zero-cost predecessor cycles terminate in reverse traversal`() {
        val graph = mapOf(
            "a" to listOf(WeightedEdge("b", 0)),
            "b" to listOf(WeightedEdge("a", 0), WeightedEdge("c", 1)),
        )
        val result = dijkstraSearch(listOf("a"), true) { graph[it].orEmpty() }
        assertEquals(setOf("a", "b", "c"), result.statesOnOptimalRoutesTo(listOf("c")))
        assertEquals(0L, dijkstraShortestDistance("a", { it == "a" }) { graph[it].orEmpty() })
    }

    @Test fun `Dijkstra supports empty duplicate and multiple sources`() {
        val result = dijkstraSearch(listOf(0, 0, 3)) { state ->
            if (state < 3) listOf(WeightedEdge(state + 1, 2)) else emptyList()
        }
        assertEquals(mapOf(0 to 0L, 1 to 2L, 2 to 4L, 3 to 0L), result.distances)
        assertEquals(emptyMap(), dijkstraSearch(emptyList<Int>()) { emptyList() }.distances)
    }

    @Test fun `negative and overflowing costs fail but maximum representable distance is valid`() {
        assertFailsWith<IllegalArgumentException> { WeightedEdge(1, -1) }
        assertEquals(Long.MAX_VALUE, dijkstraShortestDistance(0, { it == 1 }) {
            if (it == 0) listOf(WeightedEdge(1, Long.MAX_VALUE)) else emptyList()
        })
        assertFailsWith<ArithmeticException> {
            dijkstraSearch(listOf(0)) {
                when (it) {
                    0 -> listOf(WeightedEdge(1, Long.MAX_VALUE))
                    1 -> listOf(WeightedEdge(2, 1))
                    else -> emptyList()
                }
            }
        }
    }

    @Test fun `composite state supports turn-in-place at a dead end`() {
        data class State(val position: Point2, val heading: Direction4)
        val start = State(Point2(1, 0), Direction4.EAST)
        val distance = dijkstraShortestDistance(start, { it.position == Point2.ORIGIN }) { state ->
            buildList {
                add(WeightedEdge(state.copy(heading = state.heading.turnClockwise()), 10))
                add(WeightedEdge(state.copy(heading = state.heading.turnCounterClockwise()), 10))
                val next = state.position.move(state.heading)
                if (next.y == 0 && next.x in 0..1) add(WeightedEdge(state.copy(position = next), 1))
            }
        }
        assertEquals(21L, distance)
    }

    @Test fun `random unit-cost graphs agree between BFS and Dijkstra`() {
        val random = Random(1516)
        repeat(100) {
            val graph = List(8) { (0 until 8).filter { random.nextInt(4) == 0 } }
            val bfs = bfsDistances(listOf(0)) { graph[it] }
            val dijkstra = dijkstraSearch(listOf(0)) { graph[it].map { next -> WeightedEdge(next, 1) } }
            assertEquals(bfs.mapValues { it.value.toLong() }, dijkstra.distances)
        }
    }
}
