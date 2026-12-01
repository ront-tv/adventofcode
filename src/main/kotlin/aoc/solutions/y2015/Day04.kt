package aoc.solutions.y2015

import aoc.runner.Puzzle
import aoc.runner.PuzzleInput
import aoc.helpers.geometry.Point2
import aoc.helpers.geometry.Direction4
import java.security.MessageDigest

class Day04 : Puzzle {
    override fun part1(input: PuzzleInput): Long {
        return findCoin(input.raw.lines().first(), 5)
    }

    override fun part2(input: PuzzleInput): Long {
        return findCoin(input.raw.lines().first(), 6)
    }
    
    private fun findCoin(input: String, leadingZeroes: Int): Long {
        val md5 = MessageDigest.getInstance("MD5")
        var number = 1L
        
        while (true) {
            val hash = md5.digest("$input$number".toByteArray())
                .joinToString("") { "%02x".format(it) }
            
            if (hash.startsWith("0".repeat(leadingZeroes))) {
                return number
            }
            
            number++
        }
    }
}