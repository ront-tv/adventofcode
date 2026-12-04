package aoc.solutions.y2026

import aoc.helpers.geometry.Point2
import aoc.helpers.grid.Grid
import aoc.runner.Puzzle
import aoc.runner.PuzzleInput

class Day03 : Puzzle {

    override fun part1(input: PuzzleInput) = countSquares(input, rotated = false)
    override fun part2(input: PuzzleInput) = countSquares(input, rotated = true)

    private fun countSquares(input: PuzzleInput, rotated: Boolean): Long {
        val grid = Grid.chars(input.lines.filter { it.isNotBlank() })
        val trees = grid.positions().filter { grid[it] == '#' }.toSet()

        var squares = 0L

        for (corner in trees) {
            for (next in trees) {
                val a = next.x - corner.x
                val b = next.y - corner.y

                if (a <= 0 || b < 0) continue
                if (!rotated && b != 0) continue

                val side = Point2(-b, a)

                if (corner + side in trees && next + side in trees) {
                    squares++
                }
            }
        }

        return squares
    }
}
