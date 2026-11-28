package aoc.solutions.y2080

import aoc.runner.Puzzle
import aoc.runner.PuzzleInput

object ConstructionCounts {
    var first = 0
    var third = 0
}

class Day01 : Puzzle {
    init { ConstructionCounts.first++ }
    override fun part1(input: PuzzleInput): Any = "first"
}

class Day03 : Puzzle {
    init { ConstructionCounts.third++ }
    override fun part1(input: PuzzleInput): Any = "third"
}

// A helper without the DayNN name must not be discovered.
class OtherHelper
