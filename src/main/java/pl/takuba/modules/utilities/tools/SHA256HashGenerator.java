package pl.takuba.modules.utilities.tools;
import com.google.common.hash.Hashing;
import pl.takuba.modules.utilities.UtilitiesTool;

import java.nio.charset.StandardCharsets;

public class SHA256HashGenerator implements UtilitiesTool {

    @Override
    public String getName() {
        return "SHA-256 Hash Generator";
    }

    @Override
    public String getDescription() {
        return "Generates a SHA-256 cryptographic hash from the provided text.";
    }

    @Override
    public String getInputLabel() {
        return "Enter text to hash:";
    }

    @Override
    public String execute(String input) {
        if (input == null || input.isEmpty()) {
            return "Input cannot be empty.";
        }
        return  Hashing.sha256().hashString(input, StandardCharsets.UTF_8).toString();

    }
}