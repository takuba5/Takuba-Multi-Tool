package pl.takuba.modules.osint.tools;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import pl.takuba.modules.osint.OsintTool;

public class RdapLookup implements OsintTool {

    private final HttpClient httpClient = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();



    private boolean isValidDomain(String domain){

        if(domain.isEmpty()){
            return false;
        }
        return domain.matches(
                "^(?=.{1,253}$)([a-zA-Z0-9]+([a-zA-Z0-9-]*[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,63}$"
        );
    }



    @Override
    public String getName() {
        return "RDAP Lookup";
    }

    @Override
    public String getDescription() {
        return "Retrieve public domain registration information using RDAP.";
    }

    @Override
    public String getInputLabel() {
        return "Enter domain:";
    }

    @Override
    public String execute(String input) {
        StringBuilder result = new StringBuilder();


        String domain = input.trim();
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

                    result.append("\n========== RDAP REPORT ==========\n");

                    result.append("Domain: " + root.path("ldhName").asText("Unknown")+"\n");


                    result.append("Handle: " + root.path("handle").asText("Unknown")+"\n");


                    result.append("\n=== DOMAIN DATES ===\n");
                    result.append("Registration: " + registrationDate).append("\n");
                    result.append("Expiration: " + expirationDate).append("\n");
                    result.append("Last updated: " + lastUpdated).append("\n");


                    JsonNode statuses = root.path("status");
                    result.append("\n=== NAMESERVERS ===\n");

                    JsonNode nameservers = root.path("nameservers");
                    if (nameservers.isArray() && !nameservers.isEmpty()) {
                        for (JsonNode ns : nameservers) {
                            result.append("- " + ns.path("ldhName").asText("Unknown")).append("\n");
                        }
                    } else {
                        result.append("No nameservers found.\n");
                    }
                    result.append("\n=== DOMAIN STATUS ===\n");
                    if(statuses.isArray() && !statuses.isEmpty()){
                        for(JsonNode status:statuses){
                            result.append("- " + status.asText()).append("\n");
                        }
                    }else {
                        result.append("No domain status information found.\n");
                    }
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }


            }else {
                result.append("Error: " + response.statusCode()).append("\n");
            }

        }else {
            result.append("Invalid domain !\n");
        }


        return result.toString();
    }
}