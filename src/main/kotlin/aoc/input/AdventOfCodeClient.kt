package aoc.input

import aoc.runner.PuzzleId
import java.io.IOException
import java.net.ConnectException
import java.net.URI
import java.net.UnknownHostException
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.net.http.HttpTimeoutException
import java.nio.charset.StandardCharsets
import java.nio.channels.UnresolvedAddressException
import java.security.cert.CertificateException
import java.security.cert.CertPathValidatorException
import java.time.Clock
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneOffset
import javax.net.ssl.SSLException

/** A safe diagnostic, deliberately without HTTP response bodies or credential-bearing causes. */
class InputDownloadException(message: String) : IOException(message)

/** Not a data class: its default toString must not expose a personal input body. */
class InputHttpResponse(val statusCode: Int, val contentType: String?, val body: String)

fun interface InputHttpTransport {
    fun send(request: HttpRequest): InputHttpResponse
}

/** The only production transport; fixed HTTPS requests use timeouts and never follow redirects. */
class JdkInputHttpTransport : InputHttpTransport {
    private val client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .followRedirects(HttpClient.Redirect.NEVER)
        .build()

    override fun send(request: HttpRequest): InputHttpResponse {
        val response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
        return InputHttpResponse(response.statusCode(), response.headers().firstValue("Content-Type").orElse(null), response.body())
    }
}

/** No dotenv loading, logging, retries, browser-cookie access, or answer submission. */
class AdventOfCodeClient(
    private val environment: (String) -> String? = System::getenv,
    private val transport: InputHttpTransport = JdkInputHttpTransport(),
    private val clock: Clock = Clock.systemUTC(),
) {
    fun download(id: PuzzleId): String {
        // AoC unlocks at midnight UTC-5; do not poll a future puzzle's endpoint.
        val release = LocalDateTime.of(id.year, 12, id.day, 0, 0).toInstant(ZoneOffset.ofHours(-5))
        if (clock.instant().isBefore(release)) {
            throw InputDownloadException("$id has not reached its release date. No request was sent.")
        }

        val session = environment("AOC_SESSION_ID")?.trim().orEmpty()
        if (session.isEmpty()) {
            throw InputDownloadException("Set AOC_SESSION_ID to your session cookie value before downloading an input.")
        }
        if (session.startsWith("session=", ignoreCase = true) || session.any { it.code !in 33..126 || it in ";,\\\"" }) {
            throw InputDownloadException("AOC_SESSION_ID must contain only the cookie value, without whitespace or cookie separators.")
        }
        val userAgent = environment("AOC_USER_AGENT")?.trim().orEmpty()
        if (userAgent.isEmpty()) {
            throw InputDownloadException("Set AOC_USER_AGENT to identify your application and provide contact information.")
        }
        if (userAgent.any { it.code !in 32..126 }) {
            throw InputDownloadException("AOC_USER_AGENT must contain printable ASCII characters on one line.")
        }

        val request = HttpRequest.newBuilder(URI.create("https://adventofcode.com/${id.year}/day/${id.day}/input"))
            .timeout(Duration.ofSeconds(30))
            .header("Cookie", "session=$session")
            .header("User-Agent", userAgent)
            .header("Accept", "text/plain")
            .GET()
            .build()
        val response = try {
            transport.send(request)
        } catch (_: HttpTimeoutException) {
            throw InputDownloadException("Input download timed out. Check your connection and try again later.")
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
            throw InputDownloadException("Input download was interrupted.")
        } catch (error: IOException) {
            // Classify causes by type, without copying potentially sensitive messages.
            throw InputDownloadException(networkFailureMessage(error))
        } catch (_: IllegalArgumentException) {
            throw InputDownloadException("Could not send the input request. Check your environment configuration.")
        }

        when (response.statusCode) {
            200 -> Unit
            400, 401, 403 -> throw InputDownloadException("Advent of Code rejected authentication (HTTP ${response.statusCode}). Refresh AOC_SESSION_ID.")
            404 -> throw InputDownloadException("No input is available for $id (HTTP 404). Check the year, day, and release schedule.")
            429 -> throw InputDownloadException("Advent of Code rate limited the request (HTTP 429). Wait before trying again; no retry was sent.")
            in 300..399 -> throw InputDownloadException("Advent of Code returned a redirect (HTTP ${response.statusCode}); it was not followed. Check your session.")
            else -> throw InputDownloadException("Input download failed (HTTP ${response.statusCode}). Try again later.")
        }
        val mediaType = response.contentType?.substringBefore(';')?.trim()?.lowercase()
        val beginning = response.body.trimStart()
        if (mediaType != "text/plain" || beginning.startsWith("<!doctype", ignoreCase = true) ||
            beginning.startsWith("<html", ignoreCase = true) || response.body.isBlank()) {
            throw InputDownloadException("Advent of Code did not return a nonempty plain-text input. Nothing was cached; check your session.")
        }
        return response.body
    }
}

private fun networkFailureMessage(error: IOException): String {
    // A bound also handles unusual cyclic cause chains without hanging diagnostics.
    val causes = generateSequence<Throwable>(error) { it.cause }.take(16).toList()
    return when {
        causes.any { it is CertificateException || it is CertPathValidatorException } ->
            "TLS certificate validation failed for adventofcode.com. " +
                "This JDK cannot build a trusted certificate chain. Configure trusted CA certificates " +
                "for the JDK 25 installation running the application; do not disable TLS verification."
        causes.any { it is SSLException } ->
            "TLS negotiation with adventofcode.com failed. Check your JDK, certificate, and proxy configuration."
        causes.any { it is UnknownHostException || it is UnresolvedAddressException } ->
            "Could not resolve adventofcode.com. Check DNS and VPN/proxy connectivity."
        causes.any { it is HttpTimeoutException } ->
            "Input download timed out. Check your connection and try again later."
        causes.any { it is ConnectException } ->
            "Could not connect to adventofcode.com. Check your network, VPN/proxy, and firewall configuration."
        else -> "Could not download the input. Check your network connection and try again later."
    }
}
