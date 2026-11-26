package pl.takuba.modules.utilities.tools;

import pl.takuba.modules.utilities.UtilitiesTool;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

public class HexDecoder implements UtilitiesTool {

    @Override
    public String getName() {
        return "Hex Decoder";
    }

    @Override
    public String getDescription() {
        return "Decodes hexadecimal data into readable text using UTF-8 encoding.";
    }

    @Override
    public String getInputLabel() {
        return "Enter hexadecimal data to decode:";
    }

    @Override
    public String execute(String input) {
        if (input == null || input.isEmpty()) {
            return "Input cannot be empty.";
        }
        HexFormat hexFormat = HexFormat.of();
        byte[] bytes = hexFormat.parseHex(input);

        return new String(bytes, StandardCharsets.UTF_8);
    }
}