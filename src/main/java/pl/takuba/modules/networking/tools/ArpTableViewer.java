package pl.takuba.modules.networking.tools;

import pl.takuba.modules.networking.NetworkingTool;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;

public class ArpTableViewer implements NetworkingTool {

    @Override
    public String getName() {
        return "ARP Table Viewer";
    }

    @Override
    public String getDescription() {
        return "Displays the local system ARP cache (IP to MAC address mappings).";
    }

    @Override
    public String getInputLabel() {
        return "Press button RUN ";
    }

    @Override
    public String execute(String input) {
        StringBuilder result = new StringBuilder();

        ProcessBuilder processBuilder = new ProcessBuilder("arp", "-a");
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

            int exitCode = process.waitFor();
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
