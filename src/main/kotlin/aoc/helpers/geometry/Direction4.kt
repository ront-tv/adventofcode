package aoc.helpers.geometry

/** Clockwise order; x increases right, y increases down. */
enum class Direction4(val delta: Point2) {
    NORTH(Point2(0, -1)),
    EAST(Point2(1, 0)),
    SOUTH(Point2(0, 1)),
    WEST(Point2(-1, 0));

    val opposite: Direction4 get() = turnClockwise(2)
    fun turnClockwise(quarterTurns: Int = 1): Direction4 =
        entries[(ordinal + Math.floorMod(quarterTurns, 4)) % 4]

    fun turnCounterClockwise(): Direction4 = turnClockwise(3)
}
