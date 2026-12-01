package aoc.solutions.y2015

import aoc.runner.Puzzle
import aoc.runner.PuzzleInput
import aoc.helpers.geometry.Point2
import aoc.helpers.geometry.Direction4

class Day05 : Puzzle {
    override fun part1(input: PuzzleInput) = input.lines.count { it.isNiceString() }
    override fun part2(input: PuzzleInput) = input.lines.count { it.isNiceStringPart2() }
    

    private fun String.isNiceString() = 
        count { it in vowels } >= 3 
        && hasDoubleLetters() 
        && !hasIllegalPair()
        
    private fun String.isNiceStringPart2() = 
        hasPairWithSingleGap() 
        && hasTwoPairNoOverlap()
        
            
    val vowels = setOf('a', 'e', 'i', 'o', 'u')
    val illegalPairs = listOf("ab", "cd", "pq", "xy")
    
    fun String.hasDoubleLetters() = zipWithNext().any { (first, second) -> first == second }
    fun String.hasIllegalPair() = illegalPairs.any { contains(it) }
    fun String.hasPairWithSingleGap() = windowed(3).any { it[0] == it[2] }
    fun String.hasTwoPairNoOverlap() = 
        (0 until length - 1).any { i ->
            indexOf(substring(i, i + 2), startIndex = i + 2) != -1
        }
}