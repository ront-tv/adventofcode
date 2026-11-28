package aoc.input

import aoc.runner.PuzzleId
import java.nio.file.FileAlreadyExistsException
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import kotlin.io.path.readText
import kotlin.io.path.writeText

/** Read locally first; only a genuinely missing inferred input permits a download. */
class InputProvider(
    private val readLocal: (Path) -> String = { it.readText() },
    private val download: (PuzzleId) -> String = { AdventOfCodeClient().download(it) },
) {
    fun read(path: Path, id: PuzzleId? = null, downloadIfMissing: Boolean = false): String {
        try {
            return readLocal(path)
        } catch (error: NoSuchFileException) {
            if (!downloadIfMissing || id == null) throw error
        }

        val body = try {
            download(checkNotNull(id))
        } catch (error: InputDownloadException) {
            throw InputDownloadException("Missing input $path. ${error.message}")
        }
        val directory = path.toAbsolutePath().parent
        Files.createDirectories(directory)
        val temporary = Files.createTempFile(directory, ".aoc-input-", ".tmp")
        try {
            temporary.writeText(body)
            try {
                // A hard link publishes the complete file atomically and cannot replace
                // an existing path. ATOMIC_MOVE alone does not guarantee no replacement.
                Files.createLink(path.toAbsolutePath(), temporary)
            } catch (_: FileAlreadyExistsException) {
                // Another run/user created the file during download: their file wins.
                return readLocal(path)
            }
        } finally {
            Files.deleteIfExists(temporary)
        }
        return body
    }
}
