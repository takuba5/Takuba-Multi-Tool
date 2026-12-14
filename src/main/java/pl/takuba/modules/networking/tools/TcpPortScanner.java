package pl.takuba.modules.networking.tools;


import pl.takuba.modules.networking.NetworkingTool;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class TcpPortScanner implements NetworkingTool {


    private  StringBuilder result = new StringBuilder();

    @Override
    public String getName() {
        return "TCP Port Scanner";
    }

    @Override
    public String getDescription() {
        return "Checks the TCP connectivity of specified ports on a target host.";
    }

    @Override
    public String getInputLabel() {
        return "Enter a hostname and ports (etc. example.com:80,443,8080)";
    }

    @Override
    public String execute(String input) {
        ArrayList<Integer> listsOfPorts = new ArrayList<>();
        result.setLength(0);


        if (input == null || input.isBlank()) {
            return "Input cannot be empty";
        }
        String[] split = input.trim().split(":");

        if (split.length != 2 || split[0].isBlank() || split[1].isBlank()) {
            return "Invalid format. Expected format: hostname:port1,port2 (e.g. example.com:80,443)";
        }
        String host = split[0].trim();
        String[] ports_split = split[1].split(",");



        for (int i = 0; i < ports_split.length; i++) {
            int port;
            try {
                port = Integer.parseInt(ports_split[i].trim());

                if (ports_split[i].isBlank()) {
                    return "Error: Empty port detected.";
                }
            } catch (NumberFormatException e) {
                return "Port must be a number";
            }
            if (port < 1 || port > 65535) {
                return "Port must be between 1 and 65535.";
            }
            listsOfPorts.add(port);


        }
        ExecutorService executorService = Executors.newFixedThreadPool(100);
        ArrayList<Future<String>> futures = new ArrayList<>();


        for (int port : listsOfPorts) {
            Future<String> future = executorService.submit(() -> portScanner(host, port));
            futures.add(future);
        }
        result.append("Host: ").append(host).append("\n");

        for (Future<String> future : futures) {
            try {
                result.append(future.get()).append("\n");
            }catch (Exception e) {
                result.append("Error while scanning a port\n");
            }

        }
        executorService.shutdown();
        return result.toString();
    }
    private String portScanner(String address, int port) {
        int timeoutMS = 1000;
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(address, port), timeoutMS);
            return "Port " + port + " is OPEN";
        } catch (IOException e) {
            return "Port " + port + " is CLOSED or FILTERED";
        }
    }
}
