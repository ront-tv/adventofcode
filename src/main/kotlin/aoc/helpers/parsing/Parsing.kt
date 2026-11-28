package aoc.helpers.parsing

private val signedDecimal = Regex("[+-]?[0-9]+")
private val whitespace = Regex("\\s+")

/**
 * Extract signed decimals from surrounding text; overflow throws.
 * This is NOT a grammar parser: "3-5" extracts 3 and -5, not range endpoints.
 */
fun String.extractLongs(): List<Long> = signedDecimal.findAll(this).map { it.value.toLong() }.toList()

fun String.extractInts(): List<Int> = signedDecimal.findAll(this).map { it.value.toInt() }.toList()

/** Strict whitespace-delimited tokens. Empty/blank input has no tokens. */
fun String.whitespaceLongs(): List<Long> =
    if (isBlank()) emptyList() else trim().split(whitespace).map(String::toLong)

fun String.whitespaceInts(): List<Int> =
    if (isBlank()) emptyList() else trim().split(whitespace).map(String::toInt)

/** Strict delimiter parsing: empty tokens, including a trailing delimiter, are errors. */
fun String.delimitedLongs(delimiter: String = ","): List<Long> {
    require(delimiter.isNotEmpty()) { "Delimiter must not be empty." }
    return split(delimiter).map { it.trim().toLong() }
}
