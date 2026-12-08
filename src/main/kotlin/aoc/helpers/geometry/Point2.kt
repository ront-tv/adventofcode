package aoc.helpers.geometry

import kotlin.math.abs

/** Immutable lattice coordinate: x is column, y is row, positive y points down. */
data class Point2(val x: Int, val y: Int) {
    operator fun plus(other: Point2): Point2 =
        Point2(Math.addExact(x, other.x), Math.addExact(y, other.y))

    operator fun minus(other: Point2): Point2 =
        Point2(Math.subtractExact(x, other.x), Math.subtractExact(y, other.y))

    operator fun times(scale: Int): Point2 =
        Point2(Math.multiplyExact(x, scale), Math.multiplyExact(y, scale))

    fun move(direction: Direction4, distance: Int = 1): Point2 = this + direction.delta * distance

    fun manhattanDistanceTo(other: Point2): Long =
        abs(x.toLong() - other.x) + abs(y.toLong() - other.y)

    /** North, east, south, west. Coordinate arithmetic throws rather than wrapping. */
    fun neighbors4(): List<Point2> = Direction4.entries.map { this + it.delta }

    /** Row-major offsets from northwest to southeast, excluding the center. */
    fun neighbors8(): List<Point2> = buildList {
        for (dy in -1..1) for (dx in -1..1) {
            if (dx != 0 || dy != 0) add(this@Point2 + Point2(dx, dy))
        }
    }
    
    fun midpoint(other: Point2): Point2 =
        Point2(
            ((x.toLong() + other.x) / 2).toInt(),
            ((y.toLong() + other.y) / 2).toInt()
        )

    companion object {
        val ORIGIN = Point2(0, 0)

        fun parse(value: String): Point2 {
            val (x, y) = value.split(",")
            return Point2(x.toInt(), y.toInt())
        }
    }
}
