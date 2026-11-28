package aoc

import aoc.input.AdventOfCodeClient
import aoc.input.InputDownloadException
import aoc.input.InputHttpResponse
import aoc.input.InputHttpTransport
import aoc.runner.PuzzleId
import java.io.IOException
import java.net.ConnectException
import java.net.UnknownHostException
import java.net.http.HttpTimeoutException
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.security.cert.CertificateException
import javax.net.ssl.SSLHandshakeException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AdventOfCodeClientTest {
    private val clock = Clock.fixed(Instant.parse("2026-11-27T12:00:00Z"), ZoneOffset.UTC)
    private val credentials = mapOf(
        "AOC_SESSION_ID" to "synthetic-cookie-not-a-real-session",
        "AOC_USER_AGENT" to "synthetic-test-client (contact: nobody@example.invalid)",
    )
    private val id = PuzzleId(2015, 4)

    @Test fun `builds fixed HTTPS request with cookie user agent and timeout and preserves input exactly`() {
        var calls = 0
        val raw = "  synthetic values\n\n"
        val environmentReads = mutableListOf<String>()
        val client = AdventOfCodeClient(
            environment = { name -> environmentReads.add(name); credentials[name] },
            transport = InputHttpTransport { request ->
                calls++
                assertEquals("https://adventofcode.com/2015/day/4/input", request.uri().toString())
                assertEquals("GET", request.method())
                assertEquals("session=${credentials.getValue("AOC_SESSION_ID")}", request.headers().firstValue("Cookie").orElseThrow())
                assertEquals(credentials.getValue("AOC_USER_AGENT"), request.headers().firstValue("User-Agent").orElseThrow())
                assertEquals("text/plain", request.headers().firstValue("Accept").orElseThrow())
                assertEquals(Duration.ofSeconds(30), request.timeout().orElseThrow())
                InputHttpResponse(200, "text/plain; charset=utf-8", raw)
            },
            clock = clock,
        )
        assertEquals(raw, client.download(id))
        assertEquals(1, calls)
        assertEquals(listOf("AOC_SESSION_ID", "AOC_USER_AGENT"), environmentReads)
    }

    @Test fun `missing credentials fail before any request`() {
        for (missing in listOf("AOC_SESSION_ID", "AOC_USER_AGENT")) {
            val client = AdventOfCodeClient(
                environment = (credentials - missing)::get,
                transport = InputHttpTransport { error("No request should be sent.") },
                clock = clock,
            )
            val error = assertFailsWith<InputDownloadException> { client.download(id) }
            assertTrue(missing in error.message.orEmpty())
            assertFalse(credentials.getValue("AOC_SESSION_ID") in error.message.orEmpty())
        }
    }

    @Test fun `header injection and cookie separators fail without exposing values`() {
        for ((key, value) in listOf(
            "AOC_SESSION_ID" to "synthetic;another=cookie",
            "AOC_SESSION_ID" to "session=synthetic-cookie",
            "AOC_SESSION_ID" to "synthetic\r\ninjected",
            "AOC_USER_AGENT" to "synthetic\r\ninjected",
        )) {
            val client = AdventOfCodeClient(
                environment = (credentials + (key to value))::get,
                transport = InputHttpTransport { error("No request should be sent.") },
                clock = clock,
            )
            val error = assertFailsWith<InputDownloadException> { client.download(id) }
            assertTrue(key in error.message.orEmpty())
            assertFalse(value in error.message.orEmpty())
        }
    }

    @Test fun `unreleased dates do not read credentials or poll the website`() {
        val client = AdventOfCodeClient(
            environment = { error("Credentials should not be accessed.") },
            transport = InputHttpTransport { error("No request should be sent.") },
            clock = clock,
        )
        val error = assertFailsWith<InputDownloadException> { client.download(PuzzleId(2026, 1)) }
        assertTrue("has not reached its release date" in error.message.orEmpty())
    }

    @Test fun `release boundary uses midnight UTC minus five`() {
        val releaseId = PuzzleId(2026, 1)
        val before = AdventOfCodeClient(credentials::get,
            InputHttpTransport { error("No request should be sent.") },
            Clock.fixed(Instant.parse("2026-12-01T04:59:59Z"), ZoneOffset.UTC))
        assertFailsWith<InputDownloadException> { before.download(releaseId) }
        val atRelease = AdventOfCodeClient(credentials::get,
            InputHttpTransport { InputHttpResponse(200, "text/plain", "synthetic\n") },
            Clock.fixed(Instant.parse("2026-12-01T05:00:00Z"), ZoneOffset.UTC))
        assertEquals("synthetic\n", atRelease.download(releaseId))
    }

    @Test fun `HTTP errors and redirects are single requests with no response body in diagnostics`() {
        for ((status, expected) in listOf(
            400 to "authentication", 401 to "authentication", 403 to "authentication",
            404 to "No input", 429 to "rate limited", 302 to "not followed", 500 to "HTTP 500",
        )) {
            var calls = 0
            val client = AdventOfCodeClient(credentials::get, InputHttpTransport {
                calls++
                InputHttpResponse(status, "text/html", "SYNTHETIC_PRIVATE_RESPONSE_BODY")
            }, clock)
            val error = assertFailsWith<InputDownloadException> { client.download(id) }
            assertEquals(1, calls)
            assertTrue(expected in error.message.orEmpty())
            assertFalse("SYNTHETIC_PRIVATE_RESPONSE_BODY" in error.stackTraceToString())
            assertFalse(credentials.getValue("AOC_SESSION_ID") in error.stackTraceToString())
        }
    }

    @Test fun `successful status still rejects HTML missing content type and empty input`() {
        for (response in listOf(
            InputHttpResponse(200, "text/html", "<html>synthetic login</html>"),
            InputHttpResponse(200, "text/plain", "  <!DOCTYPE html>synthetic login"),
            InputHttpResponse(200, "text/plain", "<HTML>synthetic login</HTML>"),
            InputHttpResponse(200, null, "synthetic input"),
            InputHttpResponse(200, "text/plain", " \n\t"),
        )) {
            val client = AdventOfCodeClient(credentials::get, InputHttpTransport { response }, clock)
            assertFailsWith<InputDownloadException> { client.download(id) }
        }
    }

    @Test fun `network failures discard possibly credential-bearing exception causes`() {
        val secret = credentials.getValue("AOC_SESSION_ID")
        val client = AdventOfCodeClient(credentials::get, InputHttpTransport {
            throw IOException("Synthetic transport failure: Cookie=$secret")
        }, clock)
        val error = assertFailsWith<InputDownloadException> { client.download(id) }
        assertTrue("network connection" in error.message.orEmpty())
        assertNull(error.cause)
        assertFalse(secret in error.stackTraceToString())
    }

    @Test fun `timeouts have safe diagnostics`() {
        val client = AdventOfCodeClient(credentials::get, InputHttpTransport {
            throw HttpTimeoutException("Synthetic timeout")
        }, clock)
        val error = assertFailsWith<InputDownloadException> { client.download(id) }
        assertTrue("timed out" in error.message.orEmpty())
    }

    @Test fun `interruption restores the interrupt flag`() {
        val client = AdventOfCodeClient(credentials::get, InputHttpTransport {
            throw InterruptedException("Synthetic interrupt")
        }, clock)
        try {
            assertFailsWith<InputDownloadException> { client.download(id) }
            assertTrue(Thread.currentThread().isInterrupted)
        } finally {
            Thread.interrupted()
        }
    }

    @Test fun `wrapped certificate failures identify the JDK trust problem without exposing causes`() {
        val secret = credentials.getValue("AOC_SESSION_ID")
        val handshake = SSLHandshakeException("Synthetic header: $secret")
        handshake.initCause(CertificateException("Synthetic private diagnostic: $secret"))
        val client = AdventOfCodeClient(credentials::get, InputHttpTransport {
            throw IOException("Synthetic wrapper: $secret", handshake)
        }, clock)
        val error = assertFailsWith<InputDownloadException> { client.download(id) }
        assertTrue("TLS certificate validation failed" in error.message.orEmpty())
        assertTrue("JDK 25" in error.message.orEmpty())
        assertTrue("do not disable TLS verification" in error.message.orEmpty())
        assertNull(error.cause)
        assertFalse(secret in error.stackTraceToString())
    }

    @Test fun `DNS and connection failures have actionable sanitized diagnostics`() {
        for ((cause, expected) in listOf(
            UnknownHostException("Synthetic secret diagnostic") to "Could not resolve",
            ConnectException("Synthetic secret diagnostic") to "Could not connect",
            SSLHandshakeException("Synthetic secret diagnostic") to "TLS negotiation",
        )) {
            val client = AdventOfCodeClient(credentials::get, InputHttpTransport {
                throw IOException("Synthetic wrapper", cause)
            }, clock)
            val error = assertFailsWith<InputDownloadException> { client.download(id) }
            assertTrue(expected in error.message.orEmpty())
            assertFalse("Synthetic secret diagnostic" in error.stackTraceToString())
        }
    }
}
