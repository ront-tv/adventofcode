package aoc.solutions.y2026

import aoc.runner.Puzzle
import aoc.runner.PuzzleInput
import aoc.helpers.geometry.Point2
import aoc.helpers.geometry.Direction4

class Day04 : Puzzle {
    override fun part1(input: PuzzleInput): Long {
        return input.lines.sumOf { minInstructions(it).toLong() }
    }
    
    override fun part2(input: PuzzleInput): Long {
        return minInstructions(input.lines.joinToString("")).toLong()
    }
    
    private fun minInstructions(barcode: String): Int {
        val known = barcode.withIndex().filter { it.value != '?' }

        return (1..barcode.length).first { length ->
            known
                .groupBy({ it.index % length }, { it.value })
                .values
                .all { colors -> colors.all { it == colors.first() } }
        }
    }


}