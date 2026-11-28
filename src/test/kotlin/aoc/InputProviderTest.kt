package aoc

import aoc.input.AdventOfCodeClient
import aoc.input.InputDownloadException
import aoc.input.InputHttpResponse
import aoc.input.InputHttpTransport
import aoc.input.InputProvider
import aoc.runner.PuzzleId
import org.junit.jupiter.api.io.TempDir
import java.nio.file.AccessDeniedException
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class InputProviderTest {
    @TempDir lateinit var directory: Path
    private val id = PuzzleId(2015, 4)

    @Test fun `cached inputs work without invoking authentication or download`() {
        val path = directory.resolve("day04.txt")
        path.writeText("  cached synthetic input\n")
        val provider = InputProvider(download = { error("Credentials/network must not be accessed.") })
        assertEquals("  cached synthetic input\n", provider.read(path, id, downloadIfMissing = true))
    }

    @Test fun `missing inferred input downloads once caches exact text and cleans temporary files`() {
        val path = directory.resolve("inputs/2015/day04.txt")
        var calls = 0
        val raw = " synthetic\r\n\r\n"
        val provider = InputProvider(download = { requested ->
            assertEquals(id, requested)
            calls++
            raw
        })
        assertEquals(raw, provider.read(path, id, true))
        assertEquals(raw, path.readText())
        assertEquals(raw, provider.read(path, id, true))
        assertEquals(1, calls)
        Files.list(path.parent).use { entries ->
            assertEquals(listOf(path), entries.toList())
        }
    }

    @Test fun `missing explicit files or demo files never download`() {
        val path = directory.resolve("missing-sample.txt")
        val provider = InputProvider(download = { error("A local-only file must not trigger a download.") })
        assertFailsWith<NoSuchFileException> { provider.read(path, id, downloadIfMissing = false) }
        assertFailsWith<NoSuchFileException> { provider.read(path, id = null, downloadIfMissing = true) }
    }

    @Test fun `unreadable existing input does not trigger a replacement download`() {
        val provider = InputProvider(
            readLocal = { path -> throw AccessDeniedException(path.toString()) },
            download = { error("Read failures other than missing files must not download.") },
        )
        assertFailsWith<AccessDeniedException> { provider.read(directory.resolve("existing.txt"), id, true) }
    }

    @Test fun `download errors leave no cache file or directory and include expected path`() {
        val path = directory.resolve("inputs/2015/day04.txt")
        val provider = InputProvider(download = { throw InputDownloadException("Synthetic authentication error") })
        val error = assertFailsWith<InputDownloadException> { provider.read(path, id, true) }
        assertTrue(path.toString() in error.message.orEmpty())
        assertTrue("Synthetic authentication error" in error.message.orEmpty())
        assertFalse(path.parent.exists())
    }

    @Test fun `validation failures never cache an HTTP error or login page`() {
        val client = AdventOfCodeClient(
            environment = { if (it == "AOC_SESSION_ID") "synthetic-cookie" else "synthetic test client" },
            transport = InputHttpTransport { InputHttpResponse(200, "text/html", "<html>synthetic login</html>") },
            clock = Clock.fixed(Instant.parse("2026-11-27T12:00:00Z"), ZoneOffset.UTC),
        )
        val path = directory.resolve("inputs/2015/day04.txt")
        val provider = InputProvider(download = client::download)
        assertFailsWith<InputDownloadException> { provider.read(path, id, true) }
        assertFalse(path.exists())
        assertFalse(path.parent.exists())
    }

    @Test fun `file created during download is preserved and used instead of downloaded data`() {
        val path = directory.resolve("day04.txt")
        val provider = InputProvider(download = {
            path.writeText("existing synthetic input wins\n")
            "different synthetic download\n"
        })
        assertEquals("existing synthetic input wins\n", provider.read(path, id, true))
        assertEquals("existing synthetic input wins\n", path.readText())
        Files.list(directory).use { entries -> assertEquals(listOf(path), entries.toList()) }
    }

    @Test fun `cache publication failure does not remove or overwrite an existing path`() {
        val path = directory.resolve("day04.txt")
        val provider = InputProvider(download = {
            Files.createDirectory(path)
            "synthetic download\n"
        })
        assertFailsWith<java.io.IOException> { provider.read(path, id, true) }
        assertTrue(Files.isDirectory(path))
        Files.list(directory).use { entries -> assertEquals(listOf(path), entries.toList()) }
    }
}
