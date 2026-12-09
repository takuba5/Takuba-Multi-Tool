package pl.takuba.modules.networking.tools;

import pl.takuba.modules.networking.NetworkingTool;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

public class TcpPortScanner implements NetworkingTool {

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
        StringBuilder result = new StringBuilder();


        if(input==null || input.isBlank()){
            return "Input cannot be empty";
        }
        String[] split = input.trim().split(":");

        if(split.length!=2 || split[0].isBlank() || split[1].isBlank()){
            return "Invalid format. Expected format: hostname:port1,port2 (e.g. example.com:80,443)";
        }
        String host = split[0].trim();
        String[] ports_split = split[1].split(",");
        int timeoutMS = 3000;


        result.append("Host: ").append(host).append("\n");
        for(int i=0;i< ports_split.length;i++){
            int port ;
            try{
                 port = Integer.parseInt(ports_split[i].trim());
                if (ports_split[i].isBlank()) {
                    return "Error: Empty port detected.";
                }
            }catch (NumberFormatException e){
                return "Port must be a number";
            }
            if(port < 1 || port> 65535){
                return "Port must be between 1 and 65535.";
            }
            try (Socket socket = new Socket()){
                socket.connect(new InetSocketAddress(host, port), timeoutMS);

                result.append("Port ").append(port).append(" is OPEN").append("\n");;


            } catch (IOException e) {
                result.append("Port ").append(port).append(" is CLOSED or FILTERED").append("\n");;
            }

        }

        return result.toString();
    }
}