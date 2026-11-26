package pl.takuba.modules.utilities.tools;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import pl.takuba.modules.utilities.UtilitiesTool;

public class JsonFormatter implements UtilitiesTool {

    @Override
    public String getName() {
        return "Json Formatter";
    }

    @Override
    public String getDescription() {
        return "Validates and formats JSON string with proper indentation.";
    }

    @Override
    public String getInputLabel() {
        return "Enter JSON";
    }

    @Override
    public String execute(String input){
        if (input == null || input.isBlank()) {
            return "Input cannot be empty.";
        }
        ObjectMapper mapper = new ObjectMapper();
        Object json;
        try {
             json = mapper.readValue(input, Object.class);
        } catch (JsonProcessingException e) {
            return "Invalid JSON: " + e.getOriginalMessage();
        }

        try {
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(json);
        } catch (JsonProcessingException e) {
            return "Invalid JSON: " + e.getOriginalMessage();
        }
    }
}