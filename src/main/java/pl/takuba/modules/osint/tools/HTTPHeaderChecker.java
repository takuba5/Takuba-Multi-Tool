
package pl.takuba.modules.osint.tools;

import pl.takuba.modules.osint.OsintTool;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;


public class HTTPHeaderChecker implements OsintTool {

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(6))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();



    private boolean isValidURL(URI uri) {
        String scheme = uri.getScheme();

        return uri.isAbsolute()
                &&
                ("http".equalsIgnoreCase(scheme)
                ||
                "https".equalsIgnoreCase(scheme))
                && uri.getHost() != null;
    }

    private String  analyzerSecurityHeaderS(HttpResponse<Void> response){
        StringBuilder sb = new StringBuilder();
        sb.append("\n===== Security Headers Analysis =====\n");

        sb.append(CheckHeader(response, "Strict-Transport-Security")).append("\n");

        sb.append(CheckHeader(response, "Content-Security-Policy")).append("\n");


        sb.append(CheckHeader(response, "X-Content-Type-Options")).append("\n");


        sb.append(CheckHeader(response, "X-Frame-Options")).append("\n");

        sb.append(CheckHeader(response, "Referrer-Policy")).append("\n");

        sb.append(CheckHeader(response, "Permissions-Policy")).append("\n");


        return sb.toString();
    }
    private String  CheckHeader(HttpResponse<Void>response, String headerName){
        String value = response.headers()
                .firstValue(headerName)
                .orElse("MISSING");

        return headerName + ": " + value;
    }

    @Override
    public String getName() {
        return "HTTP Header Checker";
    }

    @Override
    public String getDescription() {
        return "Inspect HTTP response headers and analyze security configurations.";
    }

    @Override
    public String getInputLabel() {
        return "Enter URL:";
    }

    @Override
    public String execute(String input) {
        StringBuilder result  = new StringBuilder();
        input = input.trim();
        if (input.isEmpty()) {
            result.append("\"URL cannot be empty.\"");
            return result.toString();
        }
        try {
            URI uri = URI.create(input);

            if (!isValidURL(uri)) {
                result.append("Invalid URL!");
                return result.toString();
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


            result.append("\n===== HTTP Header Report =====\n");

            result.append("URL: ").append(response.uri()).append("\n");

            result.append("Status Code: ").append(response.statusCode()).append("\n");
            result.append("Content-Type: " + contentType+"\n");
            result.append("Server: " + server+"\n");

            result.append("Content-Length: " + contentLength+"\n");
            result.append("Location: " + location+"\n");

            result.append(analyzerSecurityHeaderS(response));
            response.headers().map().forEach((name, values) -> {
                result.append(name).append(": ").append(String.join(", ", values)).append("\n");
            });

        } catch (IllegalArgumentException e) {
            result.append("Invalid URL format.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            result.append("Request interrupted.");
        } catch (IOException e) {
            result.append("Connection error: " + e.getMessage());
        }

        return result.toString();
    }
}
