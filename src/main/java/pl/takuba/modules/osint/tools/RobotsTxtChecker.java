package pl.takuba.modules.osint.tools;

import pl.takuba.modules.osint.OsintTool;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class RobotsTxtChecker implements OsintTool {
private final HttpClient httpClient = HttpClient.newBuilder()
        .followRedirects(HttpClient.Redirect.NORMAL)
        .connectTimeout(Duration.ofSeconds(6))
        .build();



    private boolean isValidDomain(String domain){

        if(domain.isEmpty()){
            return false;
        }
        return domain.matches(
                "^(?=.{1,253}$)([a-zA-Z0-9]+([a-zA-Z0-9-]*[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,63}$"
        );
    }
    @Override
    public String getName() {
        return "Robots txt Checker";
    }

    @Override
    public String getDescription() {
        return "Retrieve and analyse the public robots.txt file of a website.";
    }

    @Override
    public String getInputLabel() {
        return "Enter domain: ";
    }

    @Override
    public String execute(String input) {
        StringBuilder result = new StringBuilder();

        if(input.isBlank()){
            return "Domain cannot be empty";
        }
        if(!isValidDomain(input.trim())){
            return "Invalid domain!";
        }


        String url = "https://"+input.trim()+"/robots.txt";


        URI uri = URI.create(url);

        HttpResponse<String> response;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofSeconds(10))
                .header("User-Agent", "Mozilla/5.0 (compatible; Osint/1.0)")
                .GET()
                .build();

        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Request interrupted: " + e.getMessage();
        } catch (IOException e) {
            return "Network error: " + e.getMessage();
        }
        int status = response.statusCode();
        String body = response.body() != null ? response.body() : "";

        result.append("HTTP status code: ").append(status).append("\n");
        if(status==200){
            List<String> sitemaps = new ArrayList<>();
            List<String> disallowedPaths = new ArrayList<>();
            List<String> allowedPaths = new ArrayList<>();
            List<String> userAgents = new ArrayList<>();
            String[] lines = body.split("\n");
            for(String line:lines){
                line = line.trim();
                if (line.startsWith("Sitemap:")) {sitemaps.add(line.substring(8).trim());}
                else if (line.startsWith("Disallow:")) {disallowedPaths.add(line.substring(9).trim());}
                else if (line.startsWith("Allow:")) {allowedPaths.add(line.substring(6).trim());}
                else if (line.startsWith("User-agent:")) {userAgents.add(line.substring(11).trim());}

            }
            result.append("=== ROBOTS.TXT REPORT ===\n");
            result.append("\nHTTP Status: ").append(status).append("\n");



            result.append("\n=== SITEMAPS ===\n");
            for (String sitemap : sitemaps) {
                result.append("- ").append(sitemap).append("\n");
            }
            result.append("\n=== DISALLOWED PATHS ===\n");
            for (String path : disallowedPaths) {
                result.append("- ").append(path).append("\n");
            }
            result.append("\n=== ALLOWED PATHS ===\n");
            for (String path : allowedPaths) {
                result.append("- ").append(path).append("\n");
            }
            result.append("\n=== USER AGENTS ===\n");
            for (String agent : userAgents) {
                result.append("- ").append(agent).append("\n");
            }
        }

        return result.toString();
    }
}