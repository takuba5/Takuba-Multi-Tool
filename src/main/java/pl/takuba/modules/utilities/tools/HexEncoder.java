package pl.takuba.modules.utilities.tools;

import pl.takuba.modules.utilities.UtilitiesTool;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

public class HexEncoder implements UtilitiesTool {

    @Override
    public String getName() {
        return "Hex Encoder";
    }

    @Override
    public String getDescription() {
        return "Converts text into its hexadecimal representation using UTF-8 encoding.";
    }

    @Override
    public String getInputLabel() {
        return "Enter text to encode:";
    }

    @Override
    public String execute(String input) {
        if (input == null || input.isEmpty()) {
            return "Input cannot be empty.";
        }
        HexFormat hex = HexFormat.of();
        return hex.formatHex(input.getBytes(StandardCharsets.UTF_8));
    }
}