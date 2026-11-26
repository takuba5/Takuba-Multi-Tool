package pl.takuba.modules.utilities.tools;

import org.xbill.DNS.dnssec.R;
import pl.takuba.modules.utilities.UtilitiesTool;

import java.security.SecureRandom;

public class PasswordGenerator implements UtilitiesTool {

    private final SecureRandom random = new SecureRandom();
    private static final String ALLOWED_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()";

    @Override
    public String getName() {
        return "Password Generator";
    }

    @Override
    public String getDescription() {
        return "Generate random password";
    }

    @Override
    public String getInputLabel() {
        return "Generate";
    }

    @Override
    public String execute(String input) {
        int length = random.nextInt(15)+10;

        StringBuilder sb = new StringBuilder(length);
        for(int i =0;i<length;i++){
            int randomIndex = random.nextInt( ALLOWED_CHARS.length());
            sb.append(ALLOWED_CHARS.charAt(randomIndex));
        }

        return sb.toString();

    }
}