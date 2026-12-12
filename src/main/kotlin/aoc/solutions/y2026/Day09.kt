package aoc.solutions.y2026

import aoc.helpers.geometry.Direction4
import aoc.helpers.geometry.Point2
import aoc.helpers.grid.Grid
import aoc.helpers.grid.MutableGrid
import aoc.helpers.search.bfsDistances
import aoc.runner.Puzzle
import aoc.runner.PuzzleInput

class Day09 : Puzzle {
    private val connections = mapOf(
        '|' to setOf(Direction4.NORTH, Direction4.SOUTH),
        '-' to setOf(Direction4.WEST, Direction4.EAST),
        'F' to setOf(Direction4.SOUTH, Direction4.EAST),
        '7' to setOf(Direction4.SOUTH, Direction4.WEST),
        'L' to setOf(Direction4.NORTH, Direction4.EAST),
        'J' to setOf(Direction4.NORTH, Direction4.WEST)
    )

    private val printTimes = mapOf(
        '|' to 2,
        '-' to 3,
        'F' to 5,
        '7' to 7,
        'L' to 11,
        'J' to 13
    )

    override fun part1(input: PuzzleInput): Long {
        val source = Grid.chars(input.lines)
        val board = source.toMutableGrid()

        var changed: Boolean
        do {
            changed = false

            for (position in source.positions()) {
                if (board[position] != '.') continue

                val trace = deduceTrace(board, position)
                if (trace != null) {
                    board[position] = trace
                    changed = true
                }
            }
        } while (changed)

        return calculatePrintTime(board.snapshot())
    }

    override fun part2(input: PuzzleInput): Long {
        val source = Grid.chars(input.lines)
        val positions = source.positions()
            .filter { source[it] != '#' }
            .toList()
        val board = source.toMutableGrid()
        val solved = solve(board, positions)
            ?: error("No valid pipe arrangement found.")

        return calculatePrintTime(solved.snapshot())
    }

    private fun solve(
        board: MutableGrid<Char>,
        positions: List<Point2>
    ): MutableGrid<Char>? {
        while (true) {
            var changed = false
            var best: Pair<Point2, List<Char>>? = null

            for (position in positions) {
                if (board[position] != '.') continue

                val options = validTraces(board, position)
                when {
                    options.isEmpty() -> return null
                    options.size == 1 -> {
                        board[position] = options.single()
                        changed = true
                    }
                    best == null || options.size < best.second.size ->
                        best = position to options
                }
            }

            if (changed) continue
            if (hasPrematureLoop(board, positions)) return null

            val (position, options) = best ?: return board
            return options.firstNotNullOfOrNull { trace ->
                val next = board.copy()
                next[position] = trace
                solve(next, positions)
            }
        }
    }

    private fun deduceTrace(
        board: MutableGrid<Char>,
        position: Point2
    ): Char? =
        validTraces(board, position).singleOrNull()

    private fun validTraces(
        board: MutableGrid<Char>,
        position: Point2
    ): List<Char> =
        connections.keys.filter { trace ->
            Direction4.entries.all { direction ->
                val neighbor = tileAt(board, position.move(direction))
                val connectsToNeighbor = direction in connections.getValue(trace)
                val neighborConnectsBack =
                    direction.opposite in connections[neighbor].orEmpty()

                neighbor == '.' || connectsToNeighbor == neighborConnectsBack
            }
        }

    private fun tileAt(
        board: MutableGrid<Char>,
        position: Point2
    ): Char =
        board.getOrNull(position) ?: '#'

    private fun calculatePrintTime(board: Grid<Char>): Long =
        board.positions().sumOf { position ->
            (printTimes[board[position]] ?: 0) *
                (1L + position.y + 1000L * position.x)
        }

    private fun hasPrematureLoop(
        board: MutableGrid<Char>,
        positions: List<Point2>
    ): Boolean {
        val visited = mutableSetOf<Point2>()

        for (start in positions) {
            if (start in visited || board[start] == '.') continue

            val component = bfsDistances(listOf(start)) { position ->
                connections.getValue(tileAt(board, position))
                    .map { position.move(it) }
                    .filter { tileAt(board, it) in connections }
            }.keys

            visited += component

            val closed = component.all { position ->
                connections.getValue(tileAt(board, position))
                    .all { position.move(it) in component }
            }

            if (closed && component.size < positions.size) return true
        }

        return false
    }
}
