package aoc.solutions.y2026

import aoc.helpers.search.bfsDistances
import aoc.runner.Puzzle
import aoc.runner.PuzzleInput

class Day05 : Puzzle {
    override fun part1(input: PuzzleInput): Long {
        val buttons = parseButtons(input)
        val reachable = mutableSetOf(0L)

        repeat(3) {
            reachable += reachable.flatMap { value ->
                buttons.mapNotNull { button-> button(value, Long.MAX_VALUE)}
            }
        }

        return reachable.fold(0L, Math::addExact)
    }

    override fun part2(input: PuzzleInput): Long {
        val buttons = parseButtons(input)

        return bfsDistances(listOf(0L)) { value ->
            buttons.mapNotNull { it(value, 9999L) }
        }.keys.sum()
    }

    private fun parseButtons(input: PuzzleInput): List<(Long, Long) -> Long?> =
        Regex("""\[([^]]+)]""")
            .findAll(input.raw)
            .map { parseButton(it.groupValues[1]) }
            .toList()

    private fun parseButton(button: String): (Long, Long) -> Long? =
        when {
            button == "oct" -> { n, limit -> boundedDecimal(n.toString(8), limit) }
            button == "bksp" -> { n, _ -> n / 10 }

            button.startsWith("*") -> {
                val multiplier = (button.drop(1)).toLongOrNull()
                val operation: (Long, Long) -> Long? = { n, limit ->
                    if (n == 0L) 0L
                    else if (multiplier == null || multiplier > limit / n) null
                    else n * multiplier
                }
                operation
            }

            button.startsWith("/") -> {
                val digits = button.drop(1)
                val divisor = digits.toLongOrNull()
                val operation: (Long, Long) -> Long? = { n, _ -> if (divisor == null) 0L else n / divisor }
                operation
            }

            "->" in button -> {
                val (from, to) = button.split("->")
                val operation: (Long, Long) -> Long? = { n, limit -> boundedDecimal(n.toString().replace(from, to), limit) }
                operation
            }

            else -> {
                val operation: (Long, Long) -> Long? = { n, limit -> boundedDecimal("$n$button", limit) }
                operation
            }
        }

    private fun boundedDecimal(text: String, limit: Long): Long? =
        text.toLongOrNull()?.takeIf { it <= limit }
}