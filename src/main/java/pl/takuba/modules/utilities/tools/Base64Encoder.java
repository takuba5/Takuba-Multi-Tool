package pl.takuba.modules.utilities.tools;

import pl.takuba.modules.utilities.UtilitiesTool;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class Base64Encoder implements UtilitiesTool {

    @Override
    public String getName() {
        return "Base64 Encoder";
    }

    @Override
    public String getDescription() {
        return "Encode text into Base64.";
    }

    @Override
    public String getInputLabel() {
        return "Enter the text";
    }

    @Override
    public String execute(String input) {
        if (input == null || input.isEmpty()) {
            return "Input cannot be empty.";
        }
        return Base64.getEncoder().encodeToString(input.getBytes(StandardCharsets.UTF_8));
    }
}