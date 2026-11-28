package aoc.helpers.combinatorics

/** Index-distinct unordered pairs, i < j; equal values are not deduplicated. O(n²) results. */
fun <T> List<T>.unorderedPairs(): Sequence<Pair<T, T>> {
    val input = toList()
    return sequence {
        for (i in input.indices) for (j in i + 1 until input.size) yield(input[i] to input[j])
    }
}

/** Lazy index-distinct selections, in input order. Each emitted list is a snapshot. */
fun <T> List<T>.combinations(size: Int): Sequence<List<T>> {
    require(size >= 0) { "Combination size must be nonnegative." }
    val input = toList()
    return sequence {
        val selected = mutableListOf<T>()
        suspend fun SequenceScope<List<T>>.visit(start: Int) {
            if (selected.size == size) {
                yield(selected.toList())
                return
            }
            val last = input.size - (size - selected.size)
            for (index in start..last) {
                selected.add(input[index])
                visit(index + 1)
                selected.removeAt(selected.lastIndex)
            }
        }
        visit(0)
    }
}

/** Lazy permutations by index. Equal input values can yield equal lists; growth is factorial. */
fun <T> List<T>.permutations(): Sequence<List<T>> {
    val input = toList()
    return sequence {
        val used = BooleanArray(input.size)
        val selected = mutableListOf<T>()
        suspend fun SequenceScope<List<T>>.visit() {
            if (selected.size == input.size) {
                yield(selected.toList())
                return
            }
            for (index in input.indices) if (!used[index]) {
                used[index] = true
                selected.add(input[index])
                visit()
                selected.removeAt(selected.lastIndex)
                used[index] = false
            }
        }
        visit()
    }
}
