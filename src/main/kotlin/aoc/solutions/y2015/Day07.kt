package aoc.solutions.y2015

import aoc.runner.Puzzle
import aoc.runner.PuzzleInput
import aoc.helpers.geometry.Point2
import aoc.helpers.geometry.Direction4

class Day07 : Puzzle {
    private enum class Operation {
        ASSIGN,
        AND,
        OR,
        LSHIFT,
        RSHIFT,
        NOT
    }
    
    private data class Instruction(
        val operation: Operation,
        val left: String,
        val right: String? = null
    )
    
    override fun part1(input: PuzzleInput): Long {
        val instructions = parseInstructions(input)
        val cache = mutableMapOf<String, Int>()

        return resolve("a", instructions, cache).toLong()
    }

    override fun part2(input: PuzzleInput): Long {
        val signal = part1(input).toInt()
        val instructions = parseInstructions(input)

        return resolve(
            "a",
            instructions,
            mutableMapOf("b" to signal)
        ).toLong()
    }
    
    
    private fun resolve(
        wire: String,
        instructions: Map<String, Instruction>,
        cache: MutableMap<String, Int>
    ): Int {
        wire.toIntOrNull()?.let { return it }

        return cache.getOrPut(wire) {
            val instruction = instructions.getValue(wire)

            val left = resolve(instruction.left, instructions, cache)

            val result = when (instruction.operation) {
                Operation.ASSIGN -> left
                Operation.NOT -> left.inv()
                Operation.AND -> left and resolve(instruction.right!!, instructions, cache)
                Operation.OR -> left or resolve(instruction.right!!, instructions, cache)
                Operation.LSHIFT -> left shl resolve(instruction.right!!, instructions, cache)
                Operation.RSHIFT -> left ushr resolve(instruction.right!!, instructions, cache)
            }

            result and 0xFFFF
        }
    }

    private fun parseInstructions(input: PuzzleInput): Map<String, Instruction> =
        input.raw.lineSequence()
            .filter { it.isNotBlank() }
            .associate { line ->
                val (expression, wire) = line.split(" -> ")
                val tokens = expression.split(" ")

                val instruction = when (tokens.size) {
                    1 -> Instruction(
                        Operation.ASSIGN,
                        tokens[0]
                    )

                    2 -> Instruction(
                        Operation.NOT,
                        tokens[1]
                    )

                    3 -> Instruction(
                        Operation.valueOf(tokens[1]),
                        tokens[0],
                        tokens[2]
                    )

                    else -> error("Invalid instruction: $line")
                }

                wire to instruction
            }
}