package aoc

import aoc.helpers.geometry.Direction4
import aoc.helpers.geometry.Point2
import aoc.helpers.geometry.Point3
import aoc.helpers.grid.Grid
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GeometryGridTest {
    @Test fun `directions use top-left y-down convention and clockwise order`() {
        assertEquals(Point2(0, -1), Point2.ORIGIN.move(Direction4.NORTH))
        assertEquals(Point2(1, 0), Point2.ORIGIN.move(Direction4.EAST))
        assertEquals(Point2(0, 1), Point2.ORIGIN.move(Direction4.SOUTH))
        assertEquals(Point2(-1, 0), Point2.ORIGIN.move(Direction4.WEST))
        for (direction in Direction4.entries) {
            assertEquals(direction, direction.turnClockwise(4))
            assertEquals(direction, direction.opposite.opposite)
            assertEquals(direction, direction.turnClockwise().turnCounterClockwise())
            assertEquals(direction.turnCounterClockwise(), direction.turnClockwise(-1))
        }
        assertEquals(Direction4.NORTH, Direction4.NORTH.turnClockwise(Int.MIN_VALUE))
    }

    @Test fun `coordinate arithmetic is immutable and checked`() {
        val origin = Point2(2, 3)
        assertEquals(Point2(5, 7), origin + Point2(3, 4))
        assertEquals(Point2(-1, -1), origin - Point2(3, 4))
        assertEquals(Point2(4, 6), origin * 2)
        assertEquals(Point2(2, 3), origin)
        assertFailsWith<ArithmeticException> { Point2(Int.MAX_VALUE, 0) + Point2(1, 0) }
        assertFailsWith<ArithmeticException> { Point2(Int.MIN_VALUE, 0) - Point2(1, 0) }
        assertFailsWith<ArithmeticException> { Point2(Int.MAX_VALUE, 0) * 2 }
    }

    @Test fun `distances promote before subtracting`() {
        assertEquals(8_589_934_590L, Point2(Int.MIN_VALUE, Int.MIN_VALUE)
            .manhattanDistanceTo(Point2(Int.MAX_VALUE, Int.MAX_VALUE)))
        assertEquals(12_884_901_885L, Point3(Int.MIN_VALUE, Int.MIN_VALUE, Int.MIN_VALUE)
            .manhattanDistanceTo(Point3(Int.MAX_VALUE, Int.MAX_VALUE, Int.MAX_VALUE)))
        assertEquals(25L, Point3.ORIGIN.squaredDistanceTo(Point3(0, 3, 4)))
        assertFailsWith<ArithmeticException> {
            Point3(Int.MIN_VALUE, 0, 0).squaredDistanceTo(Point3(Int.MAX_VALUE, 0, 0))
        }
    }

    @Test fun `neighborhoods exclude centers and contain no duplicates`() {
        val p = Point2(4, 6)
        assertEquals(listOf(Point2(4, 5), Point2(5, 6), Point2(4, 7), Point2(3, 6)), p.neighbors4())
        assertEquals(8, p.neighbors8().toSet().size)
        assertFalse(p in p.neighbors8())
        val p3 = Point3(4, 6, 8)
        assertEquals(6, p3.faceNeighbors().toSet().size)
        assertEquals(26, p3.neighbors26().toSet().size)
        assertFalse(p3 in p3.neighbors26())
        assertTrue(p3.faceNeighbors().all { it.manhattanDistanceTo(p3) == 1L })
    }

    @Test fun `non-square grid indexing rows columns and rendering agree`() {
        val grid = Grid.chars(listOf("abc", "def"))
        assertEquals(3, grid.width)
        assertEquals(2, grid.height)
        assertEquals('a', grid[0, 0])
        assertEquals('f', grid[Point2(2, 1)])
        assertEquals(listOf('d', 'e', 'f'), grid.row(1))
        assertEquals(listOf('b', 'e'), grid.column(1))
        assertEquals("abc\ndef", grid.render { it })
        assertEquals(listOf(Point2(0, 0), Point2(1, 0), Point2(2, 0),
            Point2(0, 1), Point2(1, 1), Point2(2, 1)), grid.positions().toList())
    }

    @Test fun `grid bounds checks prevent row aliasing`() {
        val grid = Grid.chars(listOf("abc", "def"))
        assertNull(grid.getOrNull(Point2(3, 0)))
        assertFalse(Point2(-1, 0) in grid)
        for (point in listOf(Point2(3, 0), Point2(-1, 1), Point2(0, 2), Point2(0, -1))) {
            assertFailsWith<IndexOutOfBoundsException> { grid[point] }
            assertFailsWith<IndexOutOfBoundsException> { grid.toMutableGrid()[point] = 'x' }
        }
        assertFailsWith<IndexOutOfBoundsException> { grid.row(2) }
        assertFailsWith<IndexOutOfBoundsException> { grid.column(3) }
    }

    @Test fun `bounded neighbors clip corners`() {
        val grid = Grid.chars(listOf("abc", "def"))
        assertEquals(listOf(Point2(1, 0), Point2(0, 1)), grid.neighbors4(Point2.ORIGIN))
        assertEquals(3, grid.neighbors8(Point2.ORIGIN).size)
        assertFailsWith<IllegalArgumentException> { grid.neighbors4(Point2(-1, 0)) }
    }

    @Test fun `grid copies and snapshots own independent containers`() {
        val sourceRow = mutableListOf('a', 'b')
        val original = Grid.fromRows(listOf(sourceRow))
        sourceRow[0] = 'z'
        assertEquals('a', original[0, 0])
        val mutable = original.toMutableGrid()
        val snapshot = mutable.snapshot()
        val copy = mutable.copy()
        mutable[0, 0] = 'x'
        assertEquals('a', original[0, 0])
        assertEquals('a', snapshot[0, 0])
        assertEquals('a', copy[0, 0])
        assertEquals('x', mutable[0, 0])
    }

    @Test fun `equality includes dimensions and nullable cells do not define bounds`() {
        assertEquals(Grid.chars(listOf("ab")), Grid.chars(listOf("ab")))
        assertNotEquals(Grid.chars(listOf("ab")), Grid.chars(listOf("a", "b")))
        val grid = Grid.of<String?>(1, 1) { null }
        assertTrue(Point2.ORIGIN in grid)
        assertNull(grid[Point2.ORIGIN])
    }

    @Test fun `grid constructors reject invalid shapes and digits`() {
        assertFailsWith<IllegalArgumentException> { Grid.chars(emptyList()) }
        assertFailsWith<IllegalArgumentException> { Grid.chars(listOf("")) }
        assertFailsWith<IllegalArgumentException> { Grid.chars(listOf("ab", "c")) }
        assertFailsWith<IllegalArgumentException> { Grid.of(0, 2) { 0 } }
        assertFailsWith<ArithmeticException> { Grid.of(Int.MAX_VALUE, 2) { 0 } }
        assertEquals(listOf(0, 7), Grid.digits(listOf("07")).row(0))
        assertFailsWith<IllegalArgumentException> { Grid.digits(listOf("7x")) }
    }
}
