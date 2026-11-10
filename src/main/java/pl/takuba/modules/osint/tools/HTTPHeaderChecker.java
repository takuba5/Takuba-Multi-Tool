
package pl.takuba.modules.osint.tools;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Scanner;

public class HTTPHeaderChecker {

    private final Scanner scanner = new Scanner(System.in);

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(6))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    public void run() {

        System.out.println("Enter URL: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.err.println("URL cannot be empty.");
            return;
        }
        try {
            URI uri = URI.create(input);

            if (!isValidURL(uri)) {
                System.err.println("Invalid URL!");
                return;
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(Duration.ofSeconds(10))
                    .method("HEAD", HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<Void> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.discarding()
            );

            String contentType  = response.headers()
                    .firstValue("Content-Type")
                    .orElse("N/A");
            String server = response.headers()
                            .firstValue("Server")
                            .orElse("N/A");
            String contentLength = response.headers()
                            .firstValue("Content-Length")
                            .orElse("N/A");
            String location = response.headers()
                            .firstValue("Location")
                            .orElse("N/A");

            System.out.println("\n===== HTTP Header Report =====");
            System.out.println("URL: " + response.uri());
            System.out.println("Status Code: " + response.statusCode());
            System.out.println("Content-Type: " + contentType);
            System.out.println("Server: " + server);
            System.out.println("Content-Length: " + contentLength);
            System.out.println("Location: " + location);

            analyzerSecurityHeaderS(response);
            response.headers().map().forEach((name, values) -> {
                System.out.println(name + ": " + String.join(", ", values));
            });

        } catch (IllegalArgumentException e) {
            System.err.println("Invalid URL format.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Request interrupted.");
        } catch (IOException e) {
            System.err.println("Connection error: " + e.getMessage());
        }
    }

    private boolean isValidURL(URI uri) {
        String scheme = uri.getScheme();

        return uri.isAbsolute()
                &&
                ("http".equalsIgnoreCase(scheme)
                ||
                "https".equalsIgnoreCase(scheme))
                && uri.getHost() != null;
    }

    private void analyzerSecurityHeaderS(HttpResponse<Void> response){
        System.out.println("\n===== Security Headers Analysis =====");
        CheckHeader(response, "Strict-Transport-Security");
        CheckHeader(response, "Content-Security-Policy");
        CheckHeader(response, "X-Content-Type-Options");
        CheckHeader(response, "X-Frame-Options");
        CheckHeader(response, "Referrer-Policy");
        CheckHeader(response, "Permissions-Policy");
    }
    private void CheckHeader(HttpResponse<Void>response, String headerName){
        String value = response.headers()
                .firstValue(headerName)
                .orElse("MISSING");

        System.out.println(headerName + ": " + value);
    }
}
