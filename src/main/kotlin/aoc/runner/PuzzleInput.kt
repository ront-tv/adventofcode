package aoc.runner

/** Exact file contents plus explicit, whitespace-preserving views. */
data class PuzzleInput(val raw: String) {
    /**
     * CRLF and CR become LF. One terminal line ending is removed, not all blank lines.
     * Empty input has no lines; spaces within a line are never trimmed.
     */
    val lines: List<String> by lazy {
        val normalized = raw.replace("\r\n", "\n").replace('\r', '\n')
        if (normalized.isEmpty()) emptyList()
        else normalized.removeSuffix("\n").split('\n')
    }

    /** Empty separators are collapsed; whitespace-only separators are opt-in. */
    fun sections(whitespaceSeparators: Boolean = false): List<List<String>> {
        val result = mutableListOf<List<String>>()
        var current = mutableListOf<String>()
        for (line in lines) {
            val separator = if (whitespaceSeparators) line.isBlank() else line.isEmpty()
            if (separator) {
                if (current.isNotEmpty()) result.add(current.toList())
                current = mutableListOf()
            } else {
                current.add(line)
            }
        }
        if (current.isNotEmpty()) result.add(current.toList())
        return result.toList()
    }
}
