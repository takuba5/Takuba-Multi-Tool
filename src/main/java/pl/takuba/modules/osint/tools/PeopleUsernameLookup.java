
package pl.takuba.modules.osint.tools;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.Scanner;

public class PeopleUsernameLookup {

    private final Scanner scanner = new Scanner(System.in);

    private final HttpClient httpClient = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(6))
            .build();

    private Map<String, String> platforms;
    public void run() {

        System.out.print("Enter Username: ");
        String username = scanner.nextLine().trim();
        username = username.replaceFirst("^@", "");

        if (username.isEmpty() ||
                !username.matches("[A-Za-z0-9_.-]{1,64}")) {

            System.out.println("# Enter a valid username (letters, digits, dot, underscore, hyphen)");
            return;
        }

        System.out.println("\n[+] Public username footprint: " + username);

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
        int found = 0;
        System.out.println("\n=== USERNAME LOOKUP ===");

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
                    found++;
                    System.out.println("[+] " + name +
                           ": reachable (" + status + ") — " + url);
                } else if (status == 404) {
                    System.out.println("    " + name + ": not found");
                } else if (status == 401 || status == 403 || status == 429) {
                    System.out.println("    " + name +
                            ": restricted/rate-limited (HTTP " + status + ")");
                } else {
                    System.out.println("    " + name + ": HTTP " + status);
                }
            } catch (IOException e) {
                System.out.println("    " + name +
                        ": unavailable (" + e.getClass().getSimpleName() + ")");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("    Request interrupted.");
                return;
            } catch (IllegalArgumentException e) {
                System.out.println("    " + name + ": invalid URL");}

        }
        System.out.println("\n=== SUMMARY ===");
        System.out.println(
                "# reachable profile URLs: " +
                        found + "/" + platforms.size()
        );

        System.out.println(
                "# A reachable URL is not proof that the account belongs to a specific person."
        );
    }
}
