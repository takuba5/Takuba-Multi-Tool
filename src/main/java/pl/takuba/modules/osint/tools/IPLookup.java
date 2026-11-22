package pl.takuba.modules.osint.tools;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import pl.takuba.modules.osint.OsintTool;

import java.io.IOException;
import java.net.*;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;


public class IPLookup implements OsintTool {

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(6))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();




    private boolean isIPAddress(String input) {

        if (input.contains(":")) {
            return isIPv6(input);
        }
        String[] parts = input.split("\\.", -1);

        if (parts.length != 4) {
            return false;
        }

        for (String part : parts) {
            if (!part.matches("\\d{1,3}")) {
                return false;
            }
            if (part.length() > 1 && part.startsWith("0")) {
                return false;
            }
            int number = Integer.parseInt(part);

            if (number > 255) {
                return false;
            }
        }

        return true;
    }
    private boolean isIPv6(String input) {
        if (!input.contains(":") || !input.matches("[0-9a-fA-F:.]+")) {
            return false;
        }

        try {
            return InetAddress.getByName(input) instanceof Inet6Address;
        } catch (UnknownHostException e) {
            return false;
        }
    }

    @Override
    public String getName() {
        return "IP Lookup";
    }

    @Override
    public String getDescription() {
        return "Retrieve geolocation and network information about an IP address.";
    }

    @Override
    public String getInputLabel() {
        return "Enter IP address:";
    }

    @Override
    public String execute(String input) {
        StringBuilder result = new StringBuilder();
        String ip = input.trim();


        if (ip.isEmpty()) {
            return "IP address cannot be empty.";
        }

        if(isIPAddress(ip)){
            String url = "https://ipwho.is/" + ip;
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response;

            try{
                response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            }catch (InterruptedException  | IOException e){
                throw new RuntimeException(e);
            }
            if(response.statusCode()==200){

                try {
                    JsonNode root = objectMapper.readTree(response.body());
                    JsonNode connection = root.path("connection");

                    if(!root.path("success").asBoolean(false)){
                       // System.err.println("API Error: " + root.path("message").asText("Unknown error"));
                        result.append("API Error: ").append(root.path("message").asText("Unknown error"));
                        return result.toString();

                    }

                    String ipAdress  = root.path("ip").asText("N/A");
                    String type = root.path("type").asText("N/A");
                    String country = root.path("country").asText("N/A");
                    String regoion = root.path("region").asText("N/A");
                    String city = root.path("city").asText("N/A");
                    String isp = root.path("connection").path("isp").asText("N/A");
                    String timezone = root.path("timezone").path("id").asText("N/A");
                    String asn = connection.path("asn").asText("N/A");
                    String organization = connection.path("org").asText("N/A");

                    //System.out.println("\n===== IP Lookup Report =====");
                    result.append("\n===== IP Lookup Report =====\n");
                   // System.out.println("Ip: " + ipAdress);
                    result.append("Ip: " + ipAdress + "\n");

                    result.append("Country: " + country + "\n");
                    //System.out.println("Region: " + region);
                    result.append("Region: " + regoion + "\n");
                    //System.out.println("City: " + city);
                    result.append("City: " + city + "\n");
                    //System.out.println("ISP: " + isp);
                    result.append("ISP: " + isp + "\n");
                   // System.out.println("Timezone: " + timezone);
                    result.append("Timezone: " + timezone + "\n");
                    //System.out.println("ASN: " + asn);
                    result.append("ASN: " + asn + "\n");
                   // System.out.println("Organization: " + organization);
                    result.append("Organization: " + organization + "\n");

                }  catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
            }else {
                result.append("HTTP Error: " + response.statusCode());

            }


        }else {
            result.append("Invalid IP adress!");

        }

        return result.toString();

    }
}