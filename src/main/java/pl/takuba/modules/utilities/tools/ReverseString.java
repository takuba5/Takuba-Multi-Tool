package pl.takuba.modules.utilities.tools;

import pl.takuba.modules.utilities.UtilitiesTool;

public class ReverseString implements UtilitiesTool {

    @Override
    public String getName() {
        return "Reverse String";
    }

    @Override
    public String getDescription() {
        return "Reverses the characters of the provided text.";
    }

    @Override
    public String getInputLabel() {
        return "Text to reverse";
    }

    @Override
    public String execute(String input) {
        if (input == null || input.isEmpty()) {
            return "Input cannot be empty.";
        }
        return new StringBuilder(input).reverse().toString();
    }
}