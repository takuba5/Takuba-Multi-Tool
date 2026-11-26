package pl.takuba.modules.utilities.tools;

import pl.takuba.modules.utilities.UtilitiesTool;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class Base64Decoder implements UtilitiesTool {


    @Override
    public String getName() {
        return "Base64 Decoder";
    }

    @Override
    public String getDescription() {
        return "Decode Base64 into text.";
    }

    @Override
    public String getInputLabel() {
        return "Type Base64";
    }

    @Override
    public String execute(String input) {
        if (input == null || input.isEmpty()) {
            return "Input cannot be empty.";
        }
        byte[] decodedBytes = Base64.getDecoder().decode(input);
        return new String(decodedBytes, StandardCharsets.UTF_8);

    }
}