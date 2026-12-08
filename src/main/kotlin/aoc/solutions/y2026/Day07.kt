package aoc.solutions.y2026

import aoc.runner.Puzzle
import aoc.runner.PuzzleInput
import aoc.helpers.geometry.Point2
import aoc.helpers.geometry.Direction4
import kotlin.math.abs

class Day07 : Puzzle {
    override fun part1(input: PuzzleInput): String =
        resolveLocation(input, "SHOVEL")

    override fun part2(input: PuzzleInput): String =
        resolveLocation(input, "X")

    private fun resolveLocation(input: PuzzleInput, target: String): String {
        val pivots = mutableMapOf<String, Equation>()

        for (line in input.lines.filter { it.isNotBlank() }) {
            var equation = parseEquation(line)

            while (equation.coefficients.isNotEmpty()) {
                val variable = equation.coefficients.keys
                    .filter { it != target }
                    .minOrNull() ?: target

                val pivot = pivots[variable]

                if (pivot == null) {
                    pivots[variable] = equation
                    break
                }

                equation = eliminate(equation, pivot, variable)
            }
        }

        val (coefficients, result) = pivots.getValue(target)
        val factor = coefficients.getValue(target)

        return "${result.x / factor},${result.y / factor}"
    }

    private data class Equation(
        val coefficients: Map<String, Int>,
        val result: Point2
    )

    private fun parseEquation(line: String): Equation {
        val (name, instruction) = line.split(" is ")

        return when {
            instruction.startsWith("at ") ->
                Equation(
                    mapOf(name to 1),
                    Point2.parse(instruction.removePrefix("at "))
                )

            instruction.startsWith("between ") -> {
                val (a, b) = instruction
                    .removePrefix("between ").split(" and ")

                Equation(
                    mapOf(name to 2, a to -1, b to -1),
                    Point2.ORIGIN
                )
            }

            else -> {
                val (offset, source) = instruction.split(" from ")

                Equation(
                    mapOf(name to 1, source to -1),
                    Point2.parse(offset)
                )
            }
        }
    }

    private fun eliminate(
        a: Equation,
        b: Equation,
        variable: String
    ): Equation {
        val aFactor = a.coefficients.getValue(variable)
        val bFactor = b.coefficients.getValue(variable)
        val divisor = gcd(abs(aFactor), abs(bFactor))

        val m = bFactor / divisor
        val n = aFactor / divisor

        val coefficients = (a.coefficients.keys + b.coefficients.keys)
            .associateWith {
                a.coefficients.getOrDefault(it, 0) * m -
                    b.coefficients.getOrDefault(it, 0) * n
            }
            .filterValues { it != 0 }

        return Equation(coefficients, a.result * m - b.result * n)
    }

    private tailrec fun gcd(a: Int, b: Int): Int =
        if (b == 0) a else gcd(b, a % b)
}