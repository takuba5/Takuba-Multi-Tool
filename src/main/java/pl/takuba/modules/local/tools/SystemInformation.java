package pl.takuba.modules.local.tools;

import pl.takuba.modules.local.LocalTool;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class SystemInformation implements LocalTool {

    @Override
    public String getName() {
        return "System Information";
    }

    @Override
    public String getDescription() {
        return "Displays OS name, version, architecture, Java version, username and hostname.";
    }

    @Override
    public String getInputLabel() {
        return "No input required (Press button RUN)";
    }

    @Override
    public String execute(String input) {
        StringBuilder result  = new StringBuilder();

        result.append("===== SYSTEM INFORMATION =====\n");
        result.append("OS name: ").append(System.getProperty("os.name")).append("\n");
        result.append("OS version: ").append(System.getProperty("os.version")).append("\n");
        result.append("Architecture: ").append(System.getProperty("os.arch")).append("\n");
        result.append("Java version: ").append(System.getProperty("java.version")).append("\n");
        result.append("Username: ").append(System.getProperty("user.name")).append("\n");
        result.append("Java vendor: ").append(System.getProperty("java.vendor")).append("\n");
        result.append("User home: ").append(System.getProperty("user.home")).append("\n");
        result.append("File separator: ").append(System.getProperty("file.separator")).append("\n");
        try {
            result.append("Hostname: ").append(InetAddress.getLocalHost().getHostName()).append("\n");
        } catch (UnknownHostException e) {
            result.append("Hostname: Unable to determine\n");
        }
        return result.toString();
    }
}