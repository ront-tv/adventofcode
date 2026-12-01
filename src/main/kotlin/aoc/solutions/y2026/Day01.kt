package aoc.solutions.y2026

import aoc.runner.Puzzle
import aoc.runner.PuzzleInput

/**
 * Your first practice exercise: https://adventofcode.com/2015/day/1
 * Override part1/part2 when ready. No puzzle solution is supplied here.
 */
class Day01 : Puzzle {

    override fun part1(input: PuzzleInput) = solve(input, descending = true)
    override fun part2(input: PuzzleInput) = solve(input, descending = false)
    
    private fun solve(input: PuzzleInput, descending: Boolean): Long {
        val sorted = input.lines
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedBy { it.value }
            
        val selected = if (descending) sorted.takeLast(3) else sorted.take(3)
        
        return selected.fold(1L) { acc, entry -> acc * entry.key.toLong() }
    }
}

