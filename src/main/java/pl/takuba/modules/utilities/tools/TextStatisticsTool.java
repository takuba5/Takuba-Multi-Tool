package pl.takuba.modules.utilities.tools;

import pl.takuba.modules.utilities.UtilitiesTool;

public class TextStatisticsTool implements UtilitiesTool {

    @Override
    public String getName() {
        return "Char / Word Counter";
    }

    @Override
    public String getDescription() {
        return "Counts characters (with and without spaces), words, and lines in the provided text.";
    }

    @Override
    public String getInputLabel() {
        return "Text to analyze";
    }

    @Override
    public String execute(String input) {
        if (input == null || input.isBlank()) {
            return "Input cannot be empty.";
        }

        int charsInText = input.length();
        int wordCount = input.trim().split("\\s+").length;

        return "Chars: " + charsInText + " Words: " + wordCount;

    }
}