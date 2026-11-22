
package pl.takuba.modules.osint.tools;

import pl.takuba.modules.osint.OsintTool;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.IOException;
import java.time.Duration;
import java.util.Map;


public class PeopleUsernameLookup implements OsintTool {

    private final HttpClient httpClient = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(6))
            .build();

    private Map<String, String> platforms;


    @Override
    public String getName() {
        return "People Username Lookup";
    }

    @Override
    public String getDescription() {
        return "Search for publicly accessible profile URLs across multiple platforms.";
    }

    @Override
    public String getInputLabel() {
        return "Enter username:";
    }

    @Override
    public String execute(String input) {
        StringBuilder result = new StringBuilder();

        String username = input.trim();
        username = username.replaceFirst("^@", "");

        if (username.isEmpty() ||
                !username.matches("[A-Za-z0-9_.-]{1,64}")) {

            result.append("# Enter a valid username (letters, digits, dot, underscore, hyphen)");
            return  result.toString();
        }
        result.append("\n[+] Public username footprint: " + username+"\n");

        platforms = Map.ofEntries(
                Map.entry("GitHub", "https://github.com/"),
                Map.entry("Reddit", "https://www.reddit.com/user/"),
                Map.entry("Twitter/X", "https://x.com/"),
                Map.entry("Instagram", "https://www.instagram.com/"),
                Map.entry("TikTok", "https://www.tiktok.com/@"),
                Map.entry("YouTube", "https://www.youtube.com/@"),
                Map.entry("Twitch", "https://www.twitch.tv/"),
                Map.entry("Medium", "https://medium.com/@"),
                Map.entry("npm", "https://www.npmjs.com/~"),
                Map.entry("PyPI", "https://pypi.org/user/"),
                Map.entry("Steam", "https://steamcommunity.com/id/"),
                Map.entry("Telegram", "https://t.me/"),
                Map.entry("Keybase", "https://keybase.io/"),
                Map.entry("HackerNews", "https://news.ycombinator.com/user?id="),
                Map.entry("GitLab", "https://gitlab.com/"),
                Map.entry("Codeberg", "https://codeberg.org/")
        );
        int reachable = 0;
        result.append("\n=== USERNAME LOOKUP ===\n");

        for (Map.Entry<String, String> platform : platforms.entrySet()) {
            String name = platform.getKey();
            String url = platform.getValue() + username;
            try {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .timeout(Duration.ofSeconds(6))
                        .header("User-Agent", "Mozilla/5.0 TAKUBA-MULTI-TOOL/1.0")
                        .GET()
                        .build();

                HttpResponse<Void> response = httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.discarding()
                );
                int status = response.statusCode();
                if (status < 400) {
                    reachable++;

                    result.append("[+] ").append(name).append(": reachable (").append(status).append(") — ").append(url).append("\n");
                } else if (status == 404) {

                    result.append("    " + name + ": not reachable\n");
                } else if (status == 401 || status == 403 || status == 429) {


                    result.append("    " + name +
                            ": restricted/rate-limited (HTTP " + status + ")\n");
                } else {

                    result.append("    " + name + ": HTTP " + status).append("\n");
                }
            } catch (IOException e) {
                result.append("    " + name +
                        ": unavailable (" + e.getClass().getSimpleName() + ")\n");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();

                result.append("    Request interrupted.\n");
                return result.toString();
            } catch (IllegalArgumentException e) {
                result.append("    " + name + ": invalid URL");
            }

        }

        result.append("\n=== SUMMARY ===\n");
        result.append("# reachable profile URLs: ").append(reachable).append("/").append(platforms.size()+"\n");

        result.append("\n# A reachable URL is not proof that the account belongs to a specific person." );


        return  result.toString();
    }
}
