package pl.takuba.modules.utilities.tools;

import pl.takuba.modules.utilities.UtilitiesTool;

import java.nio.charset.StandardCharsets;

public class BinaryEncoder implements UtilitiesTool {

    @Override
    public String getName() {
        return "Binary Encoder";
    }

    @Override
    public String getDescription() {
        return "Converts plain text into 8-bit binary representation (UTF-8).";
    }

    @Override
    public String getInputLabel() {
        return "Text to encode";
    }

    @Override
    public String execute(String input) {
        if (input == null || input.isEmpty()) {
            return "Input cannot be empty.";
        }
        String result = "";

        byte[] bytes = input.getBytes(StandardCharsets.UTF_8);
        for(byte b: bytes){
            int number = b;
            if (number < 0) {
                number = number + 256;
            }
            String binary = Integer.toBinaryString(number);
            while (binary.length() < 8) {
                binary = "0" + binary;
            }
            result = result + binary + " ";


        }

        return result.trim();
    }
}