package pl.takuba.modules.networking.tools;

import pl.takuba.modules.networking.NetworkingTool;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class HTTPReachabilityChecker implements NetworkingTool {
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    @Override
    public String getName() {
        return "HTTP Reachability Checker";
    }

    @Override
    public String getDescription() {
        return "Checks if an HTTP or HTTPS URL is reachable and measures response time.";
    }

    @Override
    public String getInputLabel() {
        return "Enter URL: ";
    }

    @Override
    public String execute(String input) {
        if (input == null || input.isBlank()) {
            return "Error: URL cannot be empty.";
        }
        StringBuilder result = new StringBuilder();
        input = input.trim();
        URI uri;
        try {
            uri = URI.create(input);

            if (uri.getScheme() == null ||(!uri.getScheme().equalsIgnoreCase("http") && !uri.getScheme().equalsIgnoreCase("https")) ||
                    uri.getHost() == null) {

                return "Error: Please enter a valid HTTP or HTTPS URL.";
            }

        }catch (IllegalArgumentException e){
            return "Error: Invalid URL";
        }


        long startTime = System.nanoTime();
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofSeconds(10))
                .header("User-Agent", "Mozilla/5.0 TAKUBA-MULTI-TOOL/1.0")
                .GET()
                .build();
        try {
            HttpResponse<Void> response = httpClient.send(
                    httpRequest,
                    HttpResponse.BodyHandlers.discarding()
            );
            long endTime = System.nanoTime();
            int statusCode = response.statusCode();
            long responseTime = (endTime-startTime)/1000000;
            result.append("=== HTTP REACHABILITY CHECK ===").append("\n");
            result.append("URL: ").append(uri).append("\n");
            result.append("Protocol: ").append(uri.getScheme().toUpperCase()).append("\n");
            result.append("Connection: SUCCESS\n");
            result.append("Status Code: ").append(statusCode).append("\n");
            result.append("Response Time: ").append(responseTime).append(" ms\n");



        } catch (IOException e) {
            return "Connection error: " + e.getMessage();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Request interrupted.";
        }
        return result.toString();
    }
}