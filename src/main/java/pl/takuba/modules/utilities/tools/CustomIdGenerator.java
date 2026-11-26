package pl.takuba.modules.utilities.tools;

import pl.takuba.modules.utilities.UtilitiesTool;

import java.security.SecureRandom;


public class CustomIdGenerator implements UtilitiesTool {
    private static final String CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();
    @Override
    public String getName() {
        return "Random ID Generator";
    }

    @Override
    public String getDescription() {
        return "Generates a cryptographically secure random ID of a specified length.";
    }

    @Override
    public String getInputLabel() {
        return "Length (e.g. 16)";
    }

    @Override
    public String execute(String input) {

        if (input == null || input.isBlank()) {
            return "Length cannot be empty.";
        }
        int lenght = 0;

        try {
            lenght = Integer.parseInt(input.trim());
        }catch (NumberFormatException e){
            return "Invalid number format. Please enter an integer.";
        }
        if (lenght <= 0 || lenght > 1024) {
            return "Length must be between 1 and 1024.";
        }
        StringBuilder sb = new StringBuilder(lenght);
        for (int i = 0; i < lenght; i++) {
            int randomIndex = RANDOM.nextInt(CHARACTERS.length());
            sb.append(CHARACTERS.charAt(randomIndex));
        }

        return sb.toString();
    }
}