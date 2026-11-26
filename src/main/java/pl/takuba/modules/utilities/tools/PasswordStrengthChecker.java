package pl.takuba.modules.utilities.tools;

import pl.takuba.modules.utilities.UtilitiesTool;

public class PasswordStrengthChecker implements UtilitiesTool {


    @Override
    public String getName() {
        return "Password Strength Checker";
    }

    @Override
    public String getDescription() {
        return "Checks password length and character types to estimate its strength.";
    }

    @Override
    public String getInputLabel() {
        return "Enter password:";
    }

    @Override
    public String execute(String input) {
        if(input.isBlank()){
            return "Password cannot be empty";
        }

        StringBuilder result = new StringBuilder();
        StringBuilder infoAboutPassword = new StringBuilder();

        int points = 0;
        if(input.length()>=12){
            points++;
            infoAboutPassword.append("Length:                     " + input.length() + "     ✔\n" );
        }else {
            infoAboutPassword.append("Length:                     " + input.length() + "     ❌\n" );
        }
        boolean bLetters = false;
        boolean sLetters = false;
        boolean isNumbers = false;
        boolean isSpecialCharacters = false;
        int intbLetters = 0;
        int intsLetters = 0;
        int intisNumbers = 0;
        int intisSpecialCharacters = 0;
        for(int j = 0; j< input.length(); j++){
            char character = input.charAt(j);
            if(Character.isUpperCase(character)){
                bLetters = true;
                intbLetters++;
            }
            if (Character.isLowerCase(character)) {
                sLetters = true;
                intsLetters++;
            }
            if (Character.isDigit(character)) {
                isNumbers = true;
                intisNumbers++;
            }
            if (!Character.isLetterOrDigit(character)) {
                isSpecialCharacters = true;
                intisSpecialCharacters++;
            }
        }
        if(sLetters){
            points++;
            infoAboutPassword.append("Lowercase letters:         ").append(intsLetters).append("     ✔\n");
        }else {
            infoAboutPassword.append("Lowercase letters:         ").append(intsLetters).append("     ❌\n");
        }
        if(bLetters){
            points++;
            infoAboutPassword.append("Uppercase letters:         " + intbLetters + "     ✔\n");
        }else {
            infoAboutPassword.append("Uppercase letters:         " + intbLetters + "     ❌\n");
        }
        if(isNumbers){
            points++;
            infoAboutPassword.append("Numbers:                   " + intisNumbers + "     ✔\n");
        }else {
            infoAboutPassword.append("Numbers:                   " + intisNumbers + "     ❌\n");
        }
        if(isSpecialCharacters){
            points++;
            infoAboutPassword.append("Special characters:        " + intisSpecialCharacters + "     ✔\n");
        }else {
            infoAboutPassword.append("Special characters:        " + intisSpecialCharacters + "     ❌\n");
        }

        result.append(infoAboutPassword.toString()).append("Score: ").append(points).append("/5");

        return result.toString();

    }
}