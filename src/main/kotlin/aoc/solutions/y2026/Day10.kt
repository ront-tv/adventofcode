package aoc.solutions.y2026

import aoc.helpers.geometry.Point2
import aoc.helpers.search.bfsDistances
import aoc.runner.Puzzle
import aoc.runner.PuzzleInput
import java.util.PriorityQueue

class Day10 : Puzzle {

    override fun part1(input: PuzzleInput): Long =
        parseRegions(input).fold(1L) { product, mazes ->
            product * mazes.sumOf { it.shortestDistance }
        }

    override fun part2(input: PuzzleInput): Long =
        parseRegions(input).fold(1L) { product, mazes ->
            product * minBroadcastInstructions(mazes)
        }

    private fun minBroadcastInstructions(mazes: List<Maze>): Int {
        val start = mazes.map { it.start }

        if (mazes.size <= 3) {
            return buildPattern(mazes, mazes.indices.toList())
                .distance(start)
        }

        val patterns = buildList {
            for (a in mazes.indices)
                for (b in a + 1 until mazes.size)
                    for (c in b + 1 until mazes.size)
                        add(buildPattern(mazes, listOf(a, b, c)))
        }

        fun heuristic(positions: List<Int>): Int {
            var max = 0

            for (pattern in patterns) {
                val distance = pattern.distance(positions)
                if (distance == -1) return Int.MAX_VALUE
                max = maxOf(max, distance)
            }

            return max
        }

        val queue = PriorityQueue(
            compareBy<State> { it.steps + it.remaining }
                .thenByDescending { it.steps }
        )

        val best = mutableMapOf(start to 0)
        val initialDistance = heuristic(start)

        check(initialDistance != Int.MAX_VALUE)
        queue.add(State(start, 0, initialDistance))

        while (queue.isNotEmpty()) {
            val (positions, steps, remaining) = queue.remove()

            if (best[positions] != steps) continue
            if (remaining == 0) return steps

            for (direction in directions.indices) {
                val next = mazes.indices.map {
                    mazes[it].moves[direction][positions[it]]
                }

                val cost = steps + 1

                if (cost >= best.getOrDefault(next, Int.MAX_VALUE)) {
                    continue
                }

                val h = heuristic(next)
                if (h == Int.MAX_VALUE) continue

                best[next] = cost
                queue.add(State(next, cost, h))
            }
        }

        error("No solution")
    }

    private fun buildPattern(
        mazes: List<Maze>,
        robots: List<Int>
    ): Pattern {
        val group = robots.map { mazes[it] }

        var size = 1
        val strides = IntArray(group.size) { i ->
            size.also { size *= group[i].size }
        }

        val distances = IntArray(size) { -1 }
        val goal = group.indices.sumOf {
            group[it].goal * strides[it]
        }

        val queue = IntArray(size)
        var head = 0
        var tail = 0

        queue[tail++] = goal
        distances[goal] = 0

        val positions = IntArray(group.size)

        fun visit(
            i: Int,
            state: Int,
            direction: Int,
            distance: Int
        ) {
            if (i == group.size) {
                if (distances[state] == -1) {
                    distances[state] = distance
                    queue[tail++] = state
                }
                return
            }

            for (previous in group[i].previous[direction][positions[i]]) {
                visit(
                    i + 1,
                    state + previous * strides[i],
                    direction,
                    distance
                )
            }
        }

        while (head < tail) {
            val state = queue[head++]

            for (i in group.indices) {
                positions[i] = state / strides[i] % group[i].size
            }

            for (direction in directions.indices) {
                visit(0, 0, direction, distances[state] + 1)
            }
        }

        return Pattern(robots, strides, distances)
    }

    private fun parseRegions(input: PuzzleInput): List<List<Maze>> =
        input.raw.trim()
            .split(Regex("\\r?\\n\\s*\\r?\\n"))
            .map(::parseMazes)

    private fun parseMazes(region: String): List<Maze> {
        val grid = buildMap {
            region.lines().forEachIndexed { y, row ->
                row.forEachIndexed { x, tile ->
                    if (tile in ".@S") {
                        put(Point2(x, y), tile)
                    }
                }
            }
        }

        return grid.filterValues { it == '@' }.keys.map { robot ->
            val distances = bfsDistances(listOf(robot)) { point ->
                point.neighbors4().filter { it in grid }
            }

            val tiles = distances.keys.toList()
            check(tiles.count { grid[it] == '@' } == 1)
            val shelter = tiles.single { grid[it] == 'S' }

            val ids = tiles.withIndex()
                .associate { (i, point) -> point to i }

            val moves = Array(directions.size) { d ->
                IntArray(tiles.size) { i ->
                    ids[tiles[i] + directions[d]] ?: i
                }
            }

            val previous = Array(directions.size) { d ->
                val incoming = Array(tiles.size) {
                    mutableListOf<Int>()
                }

                moves[d].forEachIndexed { from, to ->
                    incoming[to].add(from)
                }

                Array(tiles.size) {
                    incoming[it].toIntArray()
                }
            }

            Maze(
                start = ids.getValue(robot),
                goal = ids.getValue(shelter),
                shortestDistance = distances.getValue(shelter),
                moves = moves,
                previous = previous
            )
        }
    }

    private data class State(
        val positions: List<Int>,
        val steps: Int,
        val remaining: Int
    )

    private data class Maze(
        val start: Int,
        val goal: Int,
        val shortestDistance: Int,
        val moves: Array<IntArray>,
        val previous: Array<Array<IntArray>>
    ) {
        val size get() = moves[0].size
    }

    private data class Pattern(
        val robots: List<Int>,
        val strides: IntArray,
        val distances: IntArray
    ) {
        fun distance(positions: List<Int>): Int =
            distances[robots.indices.sumOf {
                positions[robots[it]] * strides[it]
            }]
    }

    companion object {
        private val directions = listOf(
            Point2(0, -1),
            Point2(0, 1),
            Point2(-1, 0),
            Point2(1, 0)
        )
    }
}