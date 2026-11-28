import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.cert.CertPathValidatorException;
import java.time.Duration;
import java.util.Collections;
import java.util.IdentityHashMap;

/** Public-page connectivity check: no cookies, environment credentials, or response bodies. */
class CheckAocConnection {
    public static void main(String[] args) {
        System.out.println("Java " + System.getProperty("java.version"));
        try (var client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build()) {
            var request = HttpRequest.newBuilder(URI.create("https://adventofcode.com/2015/about"))
                    .timeout(Duration.ofSeconds(20))
                    .GET()
                    .build();
            var response = client.send(request, HttpResponse.BodyHandlers.discarding());
            System.out.println("Public page: HTTP " + response.statusCode());
        } catch (Exception error) {
            // Class names and enum reasons identify failures without printing exception
            // messages, headers, cookies, JVM options, or response bodies.
            var seen = Collections.newSetFromMap(new IdentityHashMap<Throwable, Boolean>());
            for (Throwable cause = error; cause != null && seen.add(cause); cause = cause.getCause()) {
                System.out.println("Cause type: " + cause.getClass().getName());
                if (cause instanceof CertPathValidatorException validation) {
                    System.out.println("Certificate validation reason: " + validation.getReason());
                }
            }
            System.exit(1);
        }
    }
}
