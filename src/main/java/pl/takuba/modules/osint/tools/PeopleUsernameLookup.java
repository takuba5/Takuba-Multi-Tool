package pl.takuba.modules.osint.tools;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PeopleUsernameLookup {

    private static final int TIMEOUT_SECONDS = 8;
    private static final int THREADS = 10;
    private static final String USER_AGENT = "Mozilla/5.0 TAKUBA-MULTI-TOOL/2.0";

    private final Scanner scanner = new Scanner(System.in);
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(TIMEOUT_SECONDS))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    private final String githubToken = System.getenv("GITHUB_TOKEN");

    private List<Site> sites;
    private Map<String, String> manualSites;


    private enum Check {
        STATUS,
        FOUND_IF_CONTAINS,
        NOT_FOUND_IF_CONTAINS,
        NOT_FOUND_IF_EQUALS,
        FOUND_IF_204
    }

    private enum State { FOUND, NOT_FOUND, UNKNOWN, SKIPPED }

    private static class Site {
        final String name;
        final String checkUrl;
        final String profileUrl;
        final Check check;
        final String marker;
        String formatRegex = null;
        boolean heuristic = false;
        boolean fallback = false;

        Site(String name, String checkUrl, String profileUrl, Check check, String marker) {
            this.name = name;
            this.checkUrl = checkUrl;
            this.profileUrl = profileUrl;
            this.check = check;
            this.marker = marker;
        }

        Site format(String regex) { this.formatRegex = regex; return this; }
        Site guess() { this.heuristic = true; return this; }
        Site withFallback() { this.fallback = true; return this; }
    }

    private static class Result {
        final Site site;
        State state;
        int status;
        String info;
        String profileUrl;

        Result(Site site, State state, int status, String info) {
            this.site = site;
            this.state = state;
            this.status = status;
            this.info = info;
        }
    }

    private static Site web(String name, String url) {
        return new Site(name, url, url, Check.STATUS, null);
    }

    private static Site api(String name, String checkUrl, String profileUrl, Check check, String marker) {
        return new Site(name, checkUrl, profileUrl, check, marker);
    }

    private List<Site> buildSites() {
        List<Site> list = new ArrayList<>();


        list.add(api("GitHub", "https://api.github.com/users/{u}", "https://github.com/{u}", Check.STATUS, null)
                .format("[A-Za-z0-9][A-Za-z0-9-]{0,38}").withFallback());
        list.add(api("GitLab", "https://gitlab.com/api/v4/users?username={u}", "https://gitlab.com/{u}",
                Check.NOT_FOUND_IF_EQUALS, "[]").withFallback());
        list.add(api("Codeberg", "https://codeberg.org/api/v1/users/{u}", "https://codeberg.org/{u}", Check.STATUS, null));
        list.add(api("Bitbucket", "https://api.bitbucket.org/2.0/workspaces/{u}", "https://bitbucket.org/{u}/", Check.STATUS, null));
        list.add(web("SourceForge", "https://sourceforge.net/u/{u}/"));
        list.add(api("npm", "https://registry.npmjs.org/-/user/org.couchdb.user:{u}", "https://www.npmjs.com/~{u}", Check.STATUS, null));
        list.add(web("PyPI", "https://pypi.org/user/{u}/"));
        list.add(web("RubyGems", "https://rubygems.org/profiles/{u}"));
        list.add(api("DockerHub", "https://hub.docker.com/v2/users/{u}/", "https://hub.docker.com/u/{u}", Check.STATUS, null));
        list.add(api("HuggingFace", "https://huggingface.co/api/users/{u}/overview", "https://huggingface.co/{u}", Check.STATUS, null).withFallback());
        list.add(web("Replit", "https://replit.com/@{u}"));
        list.add(api("Dev.to", "https://dev.to/api/users/by_username?url={u}", "https://dev.to/{u}", Check.STATUS, null));
        list.add(web("Kaggle", "https://www.kaggle.com/{u}"));
        list.add(web("Codewars", "https://www.codewars.com/users/{u}"));
        list.add(api("Codeforces", "https://codeforces.com/api/user.info?handles={u}", "https://codeforces.com/profile/{u}",
                Check.FOUND_IF_CONTAINS, "\"status\":\"OK\""));
        list.add(api("TryHackMe", "https://tryhackme.com/api/user/exist/{u}", "https://tryhackme.com/p/{u}",
                Check.FOUND_IF_CONTAINS, "\"success\":true").guess());
        list.add(api("HackerNews", "https://hacker-news.firebaseio.com/v0/user/{u}.json", "https://news.ycombinator.com/user?id={u}",
                Check.NOT_FOUND_IF_EQUALS, "null"));
        list.add(api("Keybase", "https://keybase.io/_/api/1.0/user/lookup.json?usernames={u}", "https://keybase.io/{u}",
                Check.NOT_FOUND_IF_CONTAINS, "\"them\":[null]").withFallback());
        list.add(api("Wikipedia", "https://en.wikipedia.org/w/api.php?action=query&list=users&ususers={u}&format=json",
                "https://en.wikipedia.org/wiki/User:{u}", Check.NOT_FOUND_IF_CONTAINS, "\"missing\""));

        // --- social / tresci ---
        list.add(api("Reddit", "https://www.reddit.com/user/{u}/about.json", "https://www.reddit.com/user/{u}", Check.STATUS, null)
                .format("[A-Za-z0-9_-]{3,20}").withFallback());
        list.add(web("YouTube", "https://www.youtube.com/@{u}").guess());
        list.add(api("Twitch", "https://passport.twitch.tv/usernames/{u}", "https://www.twitch.tv/{u}", Check.FOUND_IF_204, null)
                .format("[A-Za-z0-9_]{4,25}").guess());
        list.add(api("Telegram", "https://t.me/{u}", "https://t.me/{u}", Check.FOUND_IF_CONTAINS, "tgme_page_extra")
                .format("[A-Za-z0-9_]{5,32}").guess());
        list.add(api("Steam", "https://steamcommunity.com/id/{u}/?xml=1", "https://steamcommunity.com/id/{u}",
                Check.NOT_FOUND_IF_CONTAINS, "could not be found").guess());
        list.add(web("Medium", "https://medium.com/@{u}"));
        list.add(web("SoundCloud", "https://soundcloud.com/{u}"));
        list.add(web("Vimeo", "https://vimeo.com/{u}"));
        list.add(web("Pastebin", "https://pastebin.com/u/{u}"));
        list.add(api("Gravatar", "https://en.gravatar.com/{u}.json", "https://gravatar.com/{u}", Check.STATUS, null));
        list.add(web("Linktree", "https://linktr.ee/{u}"));
        list.add(web("About.me", "https://about.me/{u}"));
        list.add(web("Behance", "https://www.behance.net/{u}"));
        list.add(web("Dribbble", "https://dribbble.com/{u}"));
        list.add(web("Patreon", "https://www.patreon.com/{u}"));
        list.add(web("Mastodon.social", "https://mastodon.social/@{u}"));
        list.add(web("Last.fm", "https://www.last.fm/user/{u}"));
        list.add(web("Itch.io", "https://{u}.itch.io/").format("[A-Za-z0-9_-]+"));
        list.add(api("Duolingo", "https://www.duolingo.com/2017-06-30/users?username={u}", "https://www.duolingo.com/profile/{u}",
                Check.NOT_FOUND_IF_CONTAINS, "\"users\":[]"));

        // --- gry ---
        list.add(api("Chess.com", "https://api.chess.com/pub/player/{u}", "https://www.chess.com/member/{u}", Check.STATUS, null));
        list.add(api("Lichess", "https://lichess.org/api/user/{u}", "https://lichess.org/@/{u}", Check.STATUS, null));

        return list;
    }


    private Map<String, String> buildManualSites() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("Instagram", "https://www.instagram.com/{u}/");
        map.put("Twitter/X", "https://x.com/{u}");
        map.put("TikTok", "https://www.tiktok.com/@{u}");
        map.put("Facebook", "https://www.facebook.com/{u}");
        map.put("LinkedIn", "https://www.linkedin.com/in/{u}");
        map.put("Snapchat", "https://www.snapchat.com/add/{u}");
        map.put("Threads", "https://www.threads.net/@{u}");
        map.put("Pinterest", "https://www.pinterest.com/{u}/");
        return map;
    }

    public void run() {

        System.out.print("Enter Username: ");
        String username = scanner.nextLine().trim();
        username = username.replaceFirst("^@", "");

        if (username.isEmpty() ||
                !username.matches("[A-Za-z0-9_.-]{1,64}")) {

            System.out.println("# Enter a valid username (letters, digits, dot, underscore, hyphen)");
            return;
        }

        sites = buildSites();
        manualSites = buildManualSites();

        System.out.println("\n[+] Public username footprint: " + username);
        System.out.println("[+] Checking " + sites.size() + " sites (" + THREADS + " at a time)...");
        if (githubToken == null || githubToken.isEmpty()) {
            System.out.println("    (tip: set GITHUB_TOKEN to avoid GitHub API rate limit)");
        }

        List<Result> results = checkAll(username);
        if (results == null) {
            return;
        }
        printResults(results, username);
    }


    private List<Result> checkAll(String username) {
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        List<Callable<Result>> tasks = new ArrayList<>();
        final String name = username;
        for (Site site : sites) {
            tasks.add(() -> checkSite(site, name));
        }

        List<Result> results = new ArrayList<>();
        try {
            List<Future<Result>> futures = pool.invokeAll(tasks);
            for (Future<Result> future : futures) {
                try {
                    results.add(future.get());
                } catch (ExecutionException e) {
                    System.out.println("    Unexpected error: " + e.getCause());
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("    Request interrupted.");
            return null;
        } finally {
            pool.shutdownNow();
        }
        return results;
    }


    private Result checkSite(Site site, String username) {
        String profile = site.profileUrl.replace("{u}", username);

        if (site.formatRegex != null && !username.matches(site.formatRegex)) {
            Result skipped = new Result(site, State.SKIPPED, 0, "username format not allowed here");
            skipped.profileUrl = profile;
            return skipped;
        }

        String url = site.checkUrl.replace("{u}", username);
        Result result = request(site, url, site.check, site.marker, true);

        // plan B: API nie dziala (limit, blokada) -> sprawdz zwykla strone profilu
        if (result.state == State.UNKNOWN && site.fallback) {
            Result second = request(site, profile, Check.STATUS, null, false);
            if (second.state != State.UNKNOWN) {
                second.info = "checked via profile page (" + result.info + ")";
                result = second;
            }
        }

        result.profileUrl = profile;
        return result;
    }


    private Result request(Site site, String url, Check check, String marker, boolean enrich) {
        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                HttpRequest.Builder builder = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .timeout(Duration.ofSeconds(TIMEOUT_SECONDS))
                        .header("User-Agent", USER_AGENT)
                        .header("Accept", "application/json, text/html;q=0.9, */*;q=0.8")
                        .GET();

                if (url.startsWith("https://api.github.com") && githubToken != null && !githubToken.isEmpty()) {
                    builder.header("Authorization", "Bearer " + githubToken);
                }

                HttpResponse<String> response = httpClient.send(
                        builder.build(),
                        HttpResponse.BodyHandlers.ofString()
                );
                int status = response.statusCode();

                if ((status == 429 || status >= 500) && attempt < 2) {
                    pause(1500);
                    continue;
                }

                String body = response.body() == null ? "" : response.body();
                String remaining = response.headers().firstValue("X-RateLimit-Remaining").orElse("");
                return interpret(site, status, body, check, marker, enrich, remaining);

            } catch (IOException e) {
                if (attempt < 2) {
                    pause(1000);
                    continue;
                }
                return new Result(site, State.UNKNOWN, 0,
                        "unavailable (" + e.getClass().getSimpleName() + ")");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return new Result(site, State.UNKNOWN, 0, "interrupted");
            } catch (IllegalArgumentException e) {
                return new Result(site, State.UNKNOWN, 0, "invalid URL");
            }
        }
        return new Result(site, State.UNKNOWN, 0, "no response");
    }


    private Result interpret(Site site, int status, String body, Check check,
                             String marker, boolean enrich, String rateRemaining) {

        if (status == 429) {
            return new Result(site, State.UNKNOWN, status, "rate-limited (HTTP 429)");
        }
        if (status == 403 || status == 401) {
            if ("0".equals(rateRemaining)) {
                return new Result(site, State.UNKNOWN, status, "API limit reached (set GITHUB_TOKEN)");
            }
            return new Result(site, State.UNKNOWN, status, "restricted/blocked (HTTP " + status + ")");
        }
        if (status >= 500) {
            return new Result(site, State.UNKNOWN, status, "server error (HTTP " + status + ")");
        }
        if (status == 200 && (body.contains("<title>Just a moment") || body.contains("Attention Required! | Cloudflare"))) {
            return new Result(site, State.UNKNOWN, status, "bot protection (Cloudflare)");
        }

        boolean notFoundCode = status == 404 || status == 410;
        State state;

        switch (check) {
            case STATUS:
                if (status >= 200 && status < 300) {
                    state = State.FOUND;
                } else if (notFoundCode) {
                    state = State.NOT_FOUND;
                } else {
                    return new Result(site, State.UNKNOWN, status, "HTTP " + status);
                }
                break;

            case FOUND_IF_CONTAINS:
                if (status == 200 || status == 400 || notFoundCode) {
                    state = body.contains(marker) ? State.FOUND : State.NOT_FOUND;
                } else {
                    return new Result(site, State.UNKNOWN, status, "HTTP " + status);
                }
                break;

            case NOT_FOUND_IF_CONTAINS:
                if (notFoundCode) {
                    state = State.NOT_FOUND;
                } else if (status == 200) {
                    state = body.contains(marker) ? State.NOT_FOUND : State.FOUND;
                } else {
                    return new Result(site, State.UNKNOWN, status, "HTTP " + status);
                }
                break;

            case NOT_FOUND_IF_EQUALS:
                if (notFoundCode) {
                    state = State.NOT_FOUND;
                } else if (status == 200) {
                    state = body.trim().equals(marker) ? State.NOT_FOUND : State.FOUND;
                } else {
                    return new Result(site, State.UNKNOWN, status, "HTTP " + status);
                }
                break;

            case FOUND_IF_204:
                if (status == 204) {
                    state = State.FOUND;
                } else if (status == 200) {
                    state = State.NOT_FOUND;
                } else {
                    return new Result(site, State.UNKNOWN, status, "HTTP " + status);
                }
                break;

            default:
                return new Result(site, State.UNKNOWN, status, "HTTP " + status);
        }

        String info = "";
        if (state == State.FOUND && enrich) {
            info = extraInfo(site.name, body);
        }
        return new Result(site, state, status, info);
    }


    private String extraInfo(String siteName, String body) {
        StringBuilder sb = new StringBuilder();

        switch (siteName) {
            case "GitHub":
                add(sb, "type", json(body, "type"));
                add(sb, "created", cut(json(body, "created_at"), 10));
                add(sb, "repos", json(body, "public_repos"));
                add(sb, "gists", json(body, "public_gists"));
                add(sb, "followers", json(body, "followers"));
                add(sb, "following", json(body, "following"));
                break;
            case "GitLab":
                add(sb, "state", json(body, "state"));
                break;
            case "Codeberg":
                add(sb, "created", cut(json(body, "created"), 10));
                add(sb, "followers", json(body, "followers_count"));
                break;
            case "HackerNews":
                add(sb, "created", date(json(body, "created"), false));
                add(sb, "karma", json(body, "karma"));
                break;
            case "Chess.com":
                add(sb, "joined", date(json(body, "joined"), false));
                add(sb, "followers", json(body, "followers"));
                add(sb, "status", json(body, "status"));
                break;
            case "Lichess":
                add(sb, "created", date(json(body, "createdAt"), true));
                if ("true".equals(json(body, "closed"))) {
                    add(sb, "account", "closed");
                }
                break;
            case "Dev.to":
                add(sb, "joined", json(body, "joined_at"));
                break;
            case "DockerHub":
                add(sb, "joined", cut(json(body, "date_joined"), 10));
                break;
            default:
                break;
        }
        return sb.toString();
    }


    private String json(String body, String key) {
        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(key) + "\"\\s*:\\s*(?:\"([^\"]*)\"|(-?[0-9.]+|true|false))");
        Matcher matcher = pattern.matcher(body);
        if (matcher.find()) {
            return matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
        }
        return null;
    }

    private String cut(String text, int length) {
        if (text == null) {
            return null;
        }
        return text.length() > length ? text.substring(0, length) : text;
    }

    private String date(String epoch, boolean millis) {
        if (epoch == null) {
            return null;
        }
        try {
            long value = Long.parseLong(epoch);
            Instant instant = millis ? Instant.ofEpochMilli(value) : Instant.ofEpochSecond(value);
            return instant.atZone(ZoneOffset.UTC).toLocalDate().toString();
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void add(StringBuilder sb, String label, String value) {
        if (value == null || value.isEmpty()) {
            return;
        }
        if (sb.length() > 0) {
            sb.append(", ");
        }
        sb.append(label).append("=").append(value);
    }

    private void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void printResults(List<Result> results, String username) {
        int found = 0;
        int unknown = 0;
        int checked = 0;
        List<String> notFound = new ArrayList<>();
        List<String> skipped = new ArrayList<>();

        System.out.println("\n=== FOUND ===");
        for (Result r : results) {
            if (r.state == State.FOUND) {
                found++;
                checked++;
                String guess = r.site.heuristic ? " (heuristic)" : "";
                String info = r.info == null || r.info.isEmpty() ? "" : "  | " + r.info;
                System.out.println("[+] " + String.format("%-16s", r.site.name) + r.profileUrl + guess + info);
            }
        }
        if (found == 0) {
            System.out.println("    nothing found");
        }

        System.out.println("\n=== COULD NOT VERIFY ===");
        for (Result r : results) {
            if (r.state == State.UNKNOWN) {
                unknown++;
                System.out.println("[?] " + String.format("%-16s", r.site.name) + r.info + " -> check manually: " + r.profileUrl);
            } else if (r.state == State.NOT_FOUND) {
                checked++;
                notFound.add(r.site.name);
            } else if (r.state == State.SKIPPED) {
                skipped.add(r.site.name);
            }
        }
        if (unknown == 0) {
            System.out.println("    none");
        }

        System.out.println("\n=== NOT FOUND ===");
        System.out.println(notFound.isEmpty() ? "    none" : "    " + String.join(", ", notFound));

        if (!skipped.isEmpty()) {
            System.out.println("\n=== SKIPPED (username format not allowed there) ===");
            System.out.println("    " + String.join(", ", skipped));
        }

        System.out.println("\n=== MANUAL CHECK (login / JavaScript required) ===");
        for (Map.Entry<String, String> entry : manualSites.entrySet()) {
            System.out.println("    " + String.format("%-16s", entry.getKey()) + entry.getValue().replace("{u}", username));
        }

        System.out.println("\n=== SUMMARY ===");
        System.out.println("# found: " + found + " | not found: " + notFound.size()
                + " | unverified: " + unknown + " | skipped: " + skipped.size()
                + " | sites: " + sites.size());
        System.out.println("# '(heuristic)' = result based on page content, less certain.");
        System.out.println("# A reachable URL is not proof that the account belongs to a specific person.");
    }
}