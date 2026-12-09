package pl.takuba.modules.networking.tools;

import pl.takuba.modules.networking.NetworkingTool;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.function.Consumer;

public class TcpListener implements NetworkingTool {


    private Consumer<String> outputCallback;

    public void setOutputCallback(Consumer<String> callback) {
        this.outputCallback = callback;
    }
    private void sendOutput(String message) {
        if (outputCallback != null) {
            outputCallback.accept(message);
        }

    }
    @Override
    public String getName() {
        return "TCP Listener";
    }

    @Override
    public String getDescription() {
        return "Starts a TCP server on a specified port and listens for incoming client connections.";
    }

    @Override
    public String getInputLabel() {
        return "Enter listening port (e.g. 8080):";
    }

    @Override
    public String execute(String input) {

        if(input==null || input.isBlank()){
            return "Input Cannot be empty.";
        }
        int port = 0;
        try {
            port = Integer.parseInt(input.trim());
            if(port<1 || port > 65535){
                return "Error: Port must be between 1 and 65535.";
            }
        }catch (NumberFormatException e){
            return "Port must  be a valid number";
        }

        int finalPort = port;
        Thread listenerThread = new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(finalPort, 50,java.net.InetAddress.getByName("127.0.0.1"))) {

                sendOutput("Listening on 127.0.0.1:" + finalPort + "\n");

                while (!Thread.currentThread().isInterrupted()) {
                    Socket client = serverSocket.accept();
                    handleClient(client);
                }

            } catch (IOException e) {
                sendOutput("Listener error: " + e.getMessage());
            }
        });

        listenerThread.setDaemon(true);
        listenerThread.start();

        return "Starting TCP listener on port " + port + "...\n";


    }

    private void handleClient(Socket socket) {
        String clientIp = socket.getInetAddress().getHostAddress();
        try (
                socket;
                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            out.println("Connected to TCP Listener.");
            String message;

            while ((message = reader.readLine()) != null) {
                sendOutput("[TCP " + clientIp + "]: " + message);
                out.println("Server received: " + message);
            }
        }  catch (IOException e) {
        sendOutput("[TCP Listener] Client " + clientIp +
                " disconnected: " + e.getMessage());
    }
    }
}