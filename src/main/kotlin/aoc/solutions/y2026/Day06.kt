package aoc.solutions.y2026

import aoc.runner.Puzzle
import aoc.runner.PuzzleInput
import aoc.helpers.geometry.Point2
import aoc.helpers.geometry.Direction4
import aoc.helpers.search.bfsDistances

class Day06 : Puzzle {

     override fun part1(input: PuzzleInput): Long {
        val graph = parseGraph(input)

        val boundary = graph.keys.filter {
            graph.getValue(it).size < 4
        }

        return bfsDistances(boundary) { light ->
            graph.getValue(light)
        }.maxBy { it.value }.key
    }
    
    override fun part2(input: PuzzleInput): String {
        val graph = parseGraph(input)
        val corners = graph.keys.filter { graph.getValue(it).size == 2 }

        val fromA = bfsDistances(listOf(corners.first())) {
            graph.getValue(it)
        }

        val adjacent = corners.drop(1).minBy { fromA.getValue(it) }
        val fromB = bfsDistances(listOf(adjacent)) {
            graph.getValue(it)
        }

        val side = fromA.getValue(adjacent)

        fun position(id: Long): Point2 {
            val a = fromA.getValue(id)
            val b = fromB.getValue(id)
            val x = (a - b + side) / 2

            return Point2(x, a - x)
        }

        val p1 = position(1)
        val p2 = position(2)
        val p3 = position(3)
        val target = position(2026)

        val orientations = listOf(
            1 to 1, 1 to -1, -1 to 1, -1 to -1
        ).flatMap { (sx, sy) ->
            listOf(false, true).map { swap ->
                { p: Point2 ->
                    val x = p.x - p1.x
                    val y = p.y - p1.y

                    Point2(
                        47 + sx * (if (swap) y else x),
                        30 + sy * (if (swap) x else y)
                    )
                }
            }
        }

        val transform = orientations.first {
            it(p2) == Point2(29, 59) &&
            it(p3) == Point2(56, 35)
        }

        val result = transform(target)
        return "${result.x},${result.y}"
    }

    private fun parseGraph(input: PuzzleInput) =
        input.lines.filter { it.isNotBlank() }
            .flatMap { line ->
                val (source, targets) = line.split("-")
                val from = source.toLong()

                targets.split(",").flatMap {
                    val to = it.toLong()
                    listOf(from to to, to to from)
                }
            }
            .groupBy({ it.first }, { it.second })
            .mapValues { it.value.toSet() }
}