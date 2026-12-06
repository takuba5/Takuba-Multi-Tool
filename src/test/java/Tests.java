import org.junit.jupiter.api.Test;
import pl.takuba.modules.utilities.tools.Base64Encoder;

import static org.junit.jupiter.api.Assertions.*;

public class Tests {

    private final Base64Encoder encoder = new Base64Encoder();

    @Test
    void shouldEncodeTextCorrectly() {
        String result = encoder.execute("Hello");

        assertEquals("SGVsbG8=", result);
    }
}