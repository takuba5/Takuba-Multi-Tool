package pl.takuba.modules.utilities.tools;

import pl.takuba.modules.utilities.UtilitiesTool;

import java.nio.charset.StandardCharsets;

public class BinaryDecoder implements UtilitiesTool {

    @Override
    public String getName() {
        return "Binary Decoder";
    }

    @Override
    public String getDescription() {
        return "Converts 8-bit binary representation back into plain text (UTF-8).";
    }

    @Override
    public String getInputLabel() {
        return "Binary to decode";
    }

    @Override
    public String execute(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "Input cannot be empty.";
        }

        String[] binaryParts = input.trim().split(" ");

        byte[] bytes = new byte[binaryParts.length];

        for (int i = 0; i < binaryParts.length; i++) {
            String binary = binaryParts[i];
            int number = Integer.parseInt(binary, 2);
            bytes[i] = (byte) number;
        }

        return new String(bytes, StandardCharsets.UTF_8);
    }
}