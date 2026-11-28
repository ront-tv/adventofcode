package aoc.runner

import java.lang.reflect.Modifier
import java.time.Year

data class PuzzleId(val year: Int, val day: Int) {
    init {
        require(year >= 2015) { "Year must be 2015 or later." }
        require(day in 1..25) { "Day must be between 1 and 25; availability depends on the year." }
    }

    override fun toString(): String = "$year/day${day.toString().padStart(2, '0')}"
}

class PartNotImplementedException(part: Int) :
    UnsupportedOperationException("Part $part is not implemented.")

/** Parts receive immutable input text and parse their own working state. */
interface Puzzle {
    fun part1(input: PuzzleInput): Any = throw PartNotImplementedException(1)
    fun part2(input: PuzzleInput): Any = throw PartNotImplementedException(2)
}

class PuzzleRegistry {
    private val puzzles = linkedMapOf<PuzzleId, Lazy<Puzzle>>()

    fun register(id: PuzzleId, puzzle: Puzzle): PuzzleRegistry = apply {
        require(id !in puzzles) { "A solution is already registered for $id." }
        puzzles[id] = lazyOf(puzzle)
    }

    fun find(id: PuzzleId): Puzzle? = puzzles[id]?.value
    fun ids(): List<PuzzleId> = puzzles.keys.sortedWith(compareBy({ it.year }, { it.day }))

    companion object {
        /**
         * Discover aoc.solutions.yYEAR.DayNN classes for 2015 through the current year.
         * Class lookup does not initialize classes; instances are created only on find().
         * Solutions must be public, concrete Puzzle classes with public no-arg constructors.
         * Missing classes are skipped; invalid classes fail with a named diagnostic.
         */
        fun discover(
            years: IntRange = 2015..maxOf(2015, Year.now().value),
            classLoader: ClassLoader = Puzzle::class.java.classLoader,
        ): PuzzleRegistry {
            require(years.isEmpty() || years.first >= 2015) { "Discovery years must be 2015 or later." }
            val registry = PuzzleRegistry()
            for (year in years) for (day in 1..25) {
                val id = PuzzleId(year, day)
                val className = "aoc.solutions.y$year.Day${day.toString().padStart(2, '0')}"
                val type = try {
                    Class.forName(className, false, classLoader)
                } catch (_: ClassNotFoundException) {
                    continue
                } catch (error: LinkageError) {
                    throw IllegalArgumentException("Cannot load solution $className: ${error.message}", error)
                }
                require(Puzzle::class.java.isAssignableFrom(type)) { "Solution $className must implement Puzzle." }
                require(Modifier.isPublic(type.modifiers) && !Modifier.isAbstract(type.modifiers)) {
                    "Solution $className must be a public, concrete class."
                }
                val constructor = try {
                    type.asSubclass(Puzzle::class.java).getConstructor()
                } catch (error: NoSuchMethodException) {
                    throw IllegalArgumentException("Solution $className must have a public no-argument constructor.", error)
                }
                registry.puzzles[id] = lazy {
                    try {
                        constructor.newInstance()
                    } catch (error: ReflectiveOperationException) {
                        val cause = error.cause ?: error
                        throw IllegalArgumentException("Cannot create solution $className: ${cause.message}", cause)
                    } catch (error: LinkageError) {
                        throw IllegalArgumentException("Cannot initialize solution $className: ${error.message}", error)
                    }
                }
            }
            return registry
        }
    }
}
