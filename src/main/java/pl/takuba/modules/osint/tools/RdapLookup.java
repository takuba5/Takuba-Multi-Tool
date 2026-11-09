package pl.takuba.modules.osint.tools;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
public class RdapLookup {
    private final Scanner scanner = new Scanner(System.in);
    private final HttpClient httpClient = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void run(){

        System.out.println("Enter domain: ");
        String domain = scanner.nextLine().trim();
        if(isValidDomain(domain)){
            String url = "https://rdap.org/domain/" + domain;

            HttpRequest request = HttpRequest.newBuilder()

                    .uri(URI.create(url))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = null;
            try {
                response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            } catch (IOException | InterruptedException e) {
                throw new RuntimeException(e);
            }
            if(response.statusCode()==200){
                try {
                    JsonNode root = objectMapper.readTree(response.body());

                    JsonNode events = root.path("events");
                    String registrationDate = "Unknown";
                    String expirationDate = "Unknown";
                    String lastUpdated = "Unknown";
                    if(events.isArray()){
                        for(JsonNode event : events){
                            String action  = event.path("eventAction").asText();
                            String date = event.path("eventDate").asText();

                            switch (action){
                                case "registration":
                                    registrationDate = date;
                                    break;
                                case "expiration":
                                    expirationDate = date;
                                    break;
                                case "last changed":
                                    lastUpdated = date;
                                    break;
                            }
                        }
                    }
                    System.out.println("\n========== RDAP REPORT ==========");
                    System.out.println("Domain: " + root.path("ldhName").asText("Unknown"));
                    System.out.println("Handle: " + root.path("handle").asText("Unknown"));

                    System.out.println("\n=== DOMAIN DATES ===");
                    System.out.println("Registration: " + registrationDate);
                    System.out.println("Expiration: " + expirationDate);
                    System.out.println("Last updated: " + lastUpdated);


                   JsonNode statuses = root.path("status");
                    System.out.println("\n=== NAMESERVERS ===");
                    JsonNode nameservers = root.path("nameservers");
                    if (nameservers.isArray() && !nameservers.isEmpty()) {
                        for (JsonNode ns : nameservers) {
                            System.out.println("- " + ns.path("ldhName").asText("Unknown"));
                        }
                    } else {
                        System.out.println("No nameservers found.");
                    }
                    System.out.println("\n=== DOMAIN STATUS ===");
                    if(statuses.isArray() && !statuses.isEmpty()){
                        for(JsonNode status:statuses){
                            System.out.println("- " + status.asText());
                        }
                    }else {
                        System.out.println("No domain status information found.");
                    }
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }


            }else {
                System.out.println("Error: " + response.statusCode());
            }

        }else {
            System.err.println("Invalid domain !");
        }


    }

    private boolean isValidDomain(String domain){

        if(domain.isEmpty()){
            return false;
        }
        return domain.matches(
                "^(?=.{1,253}$)([a-zA-Z0-9]+([a-zA-Z0-9-]*[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,63}$"
        );
    }
}