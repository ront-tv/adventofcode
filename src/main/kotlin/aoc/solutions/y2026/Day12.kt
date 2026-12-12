package aoc.solutions.y2026

import aoc.runner.Puzzle
import aoc.runner.PuzzleInput
import aoc.helpers.geometry.Point2
import aoc.helpers.geometry.Direction4
import java.util.PriorityQueue

class Day12 : Puzzle {
    override fun part1(input: PuzzleInput): Long {
        val rooms = parseRooms(input)
        var size = rooms.getValue('T').mundane.size.toLong()

        var graphs = rooms.mapValues { (_, room) ->
            summarize(mundaneEdges(room.mundane), size)
        }

        repeat(9) {
            val nextSize = size * rooms.getValue('T').recursive.size

            graphs = rooms.mapValues { (_, room) ->
                summarize(expand(room.recursive, graphs, size), nextSize)
            }

            size = nextSize
        }

        return graphs.getValue('T')
            .filter { (a, b) ->
                (a.x == 0L && b.x == size - 1) ||
                    (b.x == 0L && a.x == size - 1)
            }
            .minOf { it.cost }
    }

    private data class Room(
        val recursive: List<String>,
        val mundane: List<String>
    )

    private data class Point(val x: Long, val y: Long) {
        operator fun plus(other: Point) =
            Point(x + other.x, y + other.y)

        fun isBoundary(size: Long) =
            x == 0L || y == 0L ||
                x == size - 1 || y == size - 1
    }

    private data class Edge(
        val from: Point,
        val to: Point,
        val cost: Long
    )

    private data class Step(
        val point: Point,
        val cost: Long
    )

    private fun mundaneEdges(grid: List<String>): List<Edge> = buildList {
        for (y in grid.indices) {
            for (x in grid[y].indices) {
                if (grid[y][x] != '.') continue

                val from = Point(x.toLong(), y.toLong())

                for ((dx, dy) in listOf(1 to 0, 0 to 1)) {
                    if (grid.getOrNull(y + dy)?.getOrNull(x + dx) == '.') {
                        val to = Point(
                            (x + dx).toLong(),
                            (y + dy).toLong()
                        )
                        add(Edge(from, to, 1L))
                    }
                }
            }
        }
    }

    private fun expand(
        template: List<String>,
        graphs: Map<Char, List<Edge>>,
        size: Long
    ): List<Edge> = buildList {
        for ((y, row) in template.withIndex()) {
            for ((x, room) in row.withIndex()) {
                val offset = Point(x * size, y * size)

                for ((from, to, cost) in graphs.getValue(room)) {
                    add(Edge(from + offset, to + offset, cost))
                }
            }
        }

        val points = flatMap { listOf(it.from, it.to) }.toSet()

        for (point in points) {
            val right = point + Point(1, 0)
            val down = point + Point(0, 1)

            if (point.x % size == size - 1 && right in points) {
                add(Edge(point, right, 1L))
            }

            if (point.y % size == size - 1 && down in points) {
                add(Edge(point, down, 1L))
            }
        }
    }

    private fun summarize(
        edges: List<Edge>,
        size: Long
    ): List<Edge> {
        val graph = mutableMapOf<Point, MutableList<Step>>()

        for ((from, to, cost) in edges) {
            graph.getOrPut(from) { mutableListOf() }.add(Step(to, cost))
            graph.getOrPut(to) { mutableListOf() }.add(Step(from, cost))
        }

        val doors = graph.keys.filter { it.isBoundary(size) }

        return buildList {
            for ((i, from) in doors.withIndex()) {
                val distances = shortestPaths(from, graph)

                for (j in i + 1 until doors.size) {
                    val to = doors[j]
                    val cost = distances[to] ?: continue

                    add(Edge(from, to, cost))
                }
            }
        }
    }

    private fun shortestPaths(
        start: Point,
        graph: Map<Point, List<Step>>
    ): Map<Point, Long> {
        val distances = mutableMapOf(start to 0L)
        val queue = PriorityQueue(compareBy<Step> { it.cost })

        queue.add(Step(start, 0L))

        while (queue.isNotEmpty()) {
            val (point, cost) = queue.poll()

            if (cost != distances[point]) continue

            for ((next, weight) in graph.getValue(point)) {
                val nextCost = cost + weight

                if (nextCost < distances.getOrDefault(next, Long.MAX_VALUE)) {
                    distances[next] = nextCost
                    queue.add(Step(next, nextCost))
                }
            }
        }

        return distances
    }

    private fun parseRooms(input: PuzzleInput): Map<Char, Room> =
        input.lines.joinToString("\n").trim()
            .split(Regex("""\n\s*\n"""))
            .chunked(3)
            .associate { (header, recursive, mundane) ->
                header.substringAfter('"').first() to
                    Room(recursive.lines(), mundane.lines())
            }
}