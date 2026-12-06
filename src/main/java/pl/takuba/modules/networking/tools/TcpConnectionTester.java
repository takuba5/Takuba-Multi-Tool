package pl.takuba.modules.networking.tools;

import pl.takuba.modules.networking.NetworkingTool;

import java.io.IOException;
import java.net.InetSocketAddress;

import java.net.Socket;
public class TcpConnectionTester implements NetworkingTool {

    @Override
    public String getName() {
        return "TCP Connection Tester";
    }

    @Override
    public String getDescription() {
        return "Tests TCP connectivity to a specified hostname or IP address and port.";
    }

    @Override
    public String getInputLabel() {
        return "Type \"domain:port\" (eg. example.com:443)";
    }

    @Override
    public String execute(String input) {
        long startTime;
        long endTime = 0;

        if(input==null || input.isBlank()){
            return "Input Cannot be empty.";
        }
        input = input.trim();
        StringBuilder result = new StringBuilder();
        String[] addressParts = input.split(":", -1);

        if (addressParts.length != 2) {
            return "Error: Invalid format. Use domain:port (e.g. google.com:443).";
        }

        String domain = addressParts[0].trim();
        String portInput = addressParts[1].trim();

        if (domain.isEmpty()) {
            return "Error: Hostname cannot be empty.";
        }

        if (portInput.isEmpty()) {
            return "Error: Port cannot be empty.";
        }

        int port;

        try {
            port = Integer.parseInt(portInput);
        } catch (NumberFormatException e) {
            return "Error: Port must be a valid number.";
        }

        if (port < 1 || port > 65535) {
            return "Error: Port must be between 1 and 65535.";
        }

        result.append("=== TCP CONNECTION TESTER ===\n");
        result.append("Hostname: ").append(domain).append("\n");
        result.append("Port: ").append(port).append("\n");
         startTime = System.nanoTime();
        try (Socket socket = new Socket()){
            socket.connect(new InetSocketAddress(domain, port), 5000);
            result.append("Connection Status: SUCCESS \n");
            endTime = System.nanoTime();
        } catch (IOException e) {
            result.append("Connection Status: FAILED\n");
            result.append("Reason: ").append(e.getMessage());

        }
        result.append("Connection time:").append((endTime-startTime)/1000000).append(" ms\n");
        result.append("Protocol: TCP");
        return result.toString();
    }
}