package aoc.helpers.grid

import aoc.helpers.geometry.Point2

/** Rectangular, read-only container. Elements themselves are not deep-copied. */
class Grid<T> private constructor(
    val width: Int,
    val height: Int,
    private val cells: List<T>,
) {
    operator fun contains(point: Point2): Boolean = point.x in 0 until width && point.y in 0 until height
    operator fun get(point: Point2): T = get(point.x, point.y)
    operator fun get(x: Int, y: Int): T = cells[checkedIndex(x, y, width, height)]
    fun getOrNull(point: Point2): T? = if (point in this) get(point) else null

    /** Top-to-bottom rows, each left-to-right. */
    fun positions(): Sequence<Point2> = sequence {
        for (y in 0 until height) for (x in 0 until width) yield(Point2(x, y))
    }

    fun row(y: Int): List<T> {
        checkedIndex(0, y, width, height)
        return cells.subList(y * width, (y + 1) * width).toList()
    }

    fun column(x: Int): List<T> {
        checkedIndex(x, 0, width, height)
        return (0 until height).map { y -> get(x, y) }
    }

    fun neighbors4(point: Point2): List<Point2> {
        require(point in this) { "Neighborhood center must be inside the grid." }
        return point.neighbors4().filter { it in this }
    }

    fun neighbors8(point: Point2): List<Point2> {
        require(point in this) { "Neighborhood center must be inside the grid." }
        return point.neighbors8().filter { it in this }
    }
    fun toMutableGrid(): MutableGrid<T> = MutableGrid(width, height, cells.toMutableList())

    fun render(format: (T) -> Char): String =
        (0 until height).joinToString("\n") { y -> row(y).joinToString("") { format(it).toString() } }

    override fun equals(other: Any?): Boolean =
        other is Grid<*> && width == other.width && height == other.height && cells == other.cells

    override fun hashCode(): Int = 31 * (31 * width + height) + cells.hashCode()

    companion object {
        fun <T> of(width: Int, height: Int, initializer: (Point2) -> T): Grid<T> {
            require(width > 0 && height > 0) { "Grid dimensions must be positive." }
            val size = Math.multiplyExact(width, height)
            return Grid(width, height, List(size) { index -> initializer(Point2(index % width, index / width)) })
        }

        fun <T> fromRows(rows: List<List<T>>): Grid<T> {
            require(rows.isNotEmpty() && rows.first().isNotEmpty()) { "Grid must not be empty." }
            val width = rows.first().size
            require(rows.all { it.size == width }) { "Grid rows must all have the same width." }
            Math.multiplyExact(width, rows.size)
            return Grid(width, rows.size, rows.flatten())
        }

        fun chars(lines: List<String>): Grid<Char> = fromRows(lines.map { it.toList() })
        fun digits(lines: List<String>): Grid<Int> = fromRows(lines.map { row -> row.map(Char::digitToInt) })
    }
}

/** Mutable container with identity equality; take a snapshot for content comparisons. */
class MutableGrid<T> internal constructor(
    val width: Int,
    val height: Int,
    private val cells: MutableList<T>,
) {
    operator fun contains(point: Point2): Boolean =
        point.x in 0 until width && point.y in 0 until height

    operator fun get(point: Point2): T = get(point.x, point.y)

    operator fun get(x: Int, y: Int): T =
        cells[checkedIndex(x, y, width, height)]

    operator fun set(point: Point2, value: T) {
        set(point.x, point.y, value)
    }

    operator fun set(x: Int, y: Int, value: T) {
        cells[checkedIndex(x, y, width, height)] = value
    }

    fun getOrNull(point: Point2): T? =
        if (point in this) get(point) else null

    fun snapshot(): Grid<T> =
        Grid.of(width, height) { get(it) }

    fun copy(): MutableGrid<T> =
        MutableGrid(width, height, cells.toMutableList())

    fun count(predicate: (T) -> Boolean): Int =
        cells.count(predicate)

    fun sumOf(selector: (T) -> Long): Long =
        cells.sumOf(selector)

    fun updateRegion(
        from: Point2,
        to: Point2,
        transform: (T) -> T
    ) {
        require(from in this && to in this) {
            "Region must be inside the grid."
        }

        for (y in minOf(from.y, to.y)..maxOf(from.y, to.y)) {
            for (x in minOf(from.x, to.x)..maxOf(from.x, to.x)) {
                val index = y * width + x
                cells[index] = transform(cells[index])
            }
        }
    }

    companion object {
        fun <T> of(
            width: Int,
            height: Int,
            initializer: (Point2) -> T
        ): MutableGrid<T> {
            require(width > 0 && height > 0) {
                "Grid dimensions must be positive."
            }

            val size = Math.multiplyExact(width, height)

            return MutableGrid(width, height, MutableList(size) { index ->
                initializer(Point2(index % width, index / width))
            })
        }
    }
}

private fun checkedIndex(x: Int, y: Int, width: Int, height: Int): Int {
    if (x !in 0 until width || y !in 0 until height) {
        throw IndexOutOfBoundsException("Point ($x, $y) is outside ${width}x$height grid.")
    }
    return y * width + x
}
