package aoc.solutions.y2015

import aoc.runner.Puzzle
import aoc.runner.PuzzleInput
import aoc.helpers.geometry.Point2
import aoc.helpers.geometry.Direction4

class Day03 : Puzzle {

    private fun Char.direction(): Direction4 = when (this) {
        '^' -> Direction4.NORTH
        'v' -> Direction4.SOUTH
        '>' -> Direction4.EAST
        '<' -> Direction4.WEST
        else -> throw IllegalArgumentException("Unexpected character: $this")
    }

    private fun visitedHouseCount(directions: CharSequence, walkerCount: Int = 1): Long {
        require(walkerCount > 0)

        val positions = MutableList(walkerCount) { Point2.ORIGIN }
        val visited = mutableSetOf(Point2.ORIGIN)

        directions.forEachIndexed { index, direction ->
            val walker = index % walkerCount
            positions[walker] = positions[walker].move(direction.direction())
            visited += positions[walker]
        }

        return visited.size.toLong()
    }


    override fun part1(input: PuzzleInput): Long =
        visitedHouseCount(input.raw.trim())

    override fun part2(input: PuzzleInput): Long =
        visitedHouseCount(input.raw.trim(), walkerCount = 2)
}