package aoc.solutions.y2026

import aoc.runner.Puzzle
import aoc.runner.PuzzleInput
import aoc.helpers.geometry.Point2
import aoc.helpers.geometry.Direction4
import kotlin.math.abs

class Day11 : Puzzle {
    override fun part1(input: PuzzleInput): Long =
        input.lines.fold(2026L) { acc, line ->
            val tokens = line.split(" ")

            val shouldExecute = when (tokens.getOrNull(7)) {
                "<" -> acc < tokens[8].toLong()
                ">" -> acc > tokens[8].toLong()
                else -> true
            }

            when {
                !shouldExecute -> acc
                tokens[3] == "+" -> acc + tokens[4].toLong()
                else -> tokens[2].toLong() - acc
            }
        }
        
    override fun part2(input: PuzzleInput): Long {
        val instructions = input.lines.map { line ->
            val tokens = line.split(" ")

            Instruction(
                addition = tokens[3] == "+",
                amount = if (tokens[3] == "+") tokens[4].toLong() else tokens[2].toLong(),
                condition = tokens.getOrNull(7),
                threshold = tokens.getOrNull(8)?.toLong() ?: 0L
            )
        }

        val target = 2026L
        val bound = target + instructions.fold(0L) { total, instruction ->
            total + abs(instruction.amount)
        }

        var changes = sortedMapOf(-bound to 1L, (bound + 1) to -1L)

        for ((addition, amount, condition, threshold) in instructions) {
            when (condition) {
                "<" -> changes.putIfAbsent(threshold, 0L)
                ">" -> changes.putIfAbsent(threshold + 1, 0L)
            }

            val next = sortedMapOf<Long, Long>()
            var count = 0L

            for ((left, right) in changes.entries.zipWithNext()) {
                count += left.value
                if (count == 0L) continue

                val start = left.key
                val end = right.key

                val execute = when (condition) {
                    "<" -> start < threshold
                    ">" -> start > threshold
                    else -> true
                }

                val (from, to) = when {
                    !execute -> start to end
                    addition -> (start + amount) to (end + amount)
                    else -> (amount - end + 1) to (amount - start + 1)
                }

                next[from] = next.getOrDefault(from, 0L) + count
                next[to] = next.getOrDefault(to, 0L) - count
            }

            next.values.removeAll { it == 0L }
            changes = next
        }

        return changes.headMap(target + 1).values.sum()
    }

    data class Instruction(
        val addition: Boolean,
        val amount: Long,
        val condition: String?,
        val threshold: Long
    )
}