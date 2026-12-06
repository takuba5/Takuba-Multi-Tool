package pl.takuba.modules.networking.tools;

import pl.takuba.modules.networking.NetworkingTool;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Traceroute implements NetworkingTool {

    @Override
    public String getName() {
        return "Traceroute";
    }

    @Override
    public String getDescription() {
        return "Traces the network path to a destination and displays the routers (hops) along the route.";
    }

    @Override
    public String getInputLabel() {
        return "Enter hostname or IP address (e.g. google.com):";
    }

    @Override
    public String execute(String input) {
        if (input == null || input.isBlank()) {
            return "Error: URL cannot be empty.";
        }
        String target = input.trim();
        StringBuilder result = new StringBuilder();

        ProcessBuilder processBuilder = new ProcessBuilder("tracert", "-h", "15", target);
        processBuilder.redirectErrorStream(true);

        try {
            Process process = processBuilder.start();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line).append(System.lineSeparator());
                }
            }

            boolean finished = process.waitFor(60, java.util.concurrent.TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return "Error: Traceroute timed out after 60 seconds.";
            }
            int exitCode = process.exitValue();
            if (exitCode != 0 && result.isEmpty()) {
                return "Error: Command exited with code " + exitCode;
            }

        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Error executing arp command: " + e.getMessage();
        }

        if (result.isEmpty()) {
            return "No matching entries found.";
        } else {
            return result.toString();
        }
    }
}