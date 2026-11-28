package aoc.helpers.geometry

import kotlin.math.abs

/** Immutable 3D lattice coordinate; algorithms decide what each axis represents. */
data class Point3(val x: Int, val y: Int, val z: Int) {
    operator fun plus(other: Point3): Point3 = Point3(
        Math.addExact(x, other.x), Math.addExact(y, other.y), Math.addExact(z, other.z),
    )

    operator fun minus(other: Point3): Point3 = Point3(
        Math.subtractExact(x, other.x), Math.subtractExact(y, other.y), Math.subtractExact(z, other.z),
    )

    fun manhattanDistanceTo(other: Point3): Long =
        abs(x.toLong() - other.x) + abs(y.toLong() - other.y) + abs(z.toLong() - other.z)

    /** Compare straight-line distances without square roots; throws on Long overflow. */
    fun squaredDistanceTo(other: Point3): Long {
        val dx = x.toLong() - other.x
        val dy = y.toLong() - other.y
        val dz = z.toLong() - other.z
        return Math.addExact(
            Math.addExact(Math.multiplyExact(dx, dx), Math.multiplyExact(dy, dy)),
            Math.multiplyExact(dz, dz),
        )
    }

    /** +x, -x, +y, -y, +z, -z. */
    fun faceNeighbors(): List<Point3> = FACE_OFFSETS.map { this + it }

    /** z/y/x offset order, each from -1 to 1; excludes the center. */
    fun neighbors26(): List<Point3> = buildList {
        for (dz in -1..1) for (dy in -1..1) for (dx in -1..1) {
            if (dx != 0 || dy != 0 || dz != 0) add(this@Point3 + Point3(dx, dy, dz))
        }
    }

    companion object {
        val ORIGIN = Point3(0, 0, 0)
        private val FACE_OFFSETS = listOf(
            Point3(1, 0, 0), Point3(-1, 0, 0), Point3(0, 1, 0),
            Point3(0, -1, 0), Point3(0, 0, 1), Point3(0, 0, -1),
        )
    }
}
