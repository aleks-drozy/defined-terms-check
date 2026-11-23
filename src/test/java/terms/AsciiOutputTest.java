package terms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import terms.MainTest.Run;

/** Criterion 12: the console output is ASCII with line feeds only, so it reads the same on every terminal. */
class AsciiOutputTest {

    @Test
    void demoSamplesCodesAndCountsPrintAsciiWithLineFeedsOnly() {
        List<String[]> commands = List.of(new String[] {"demo"}, new String[] {"sample", "edited"},
                new String[] {"sample", "clean"}, new String[] {"codes"}, new String[] {"counts"});
        for (String[] command : commands) {
            Run run = MainTest.run(command);
            String name = String.join(" ", command);
            assertEquals(0, run.code(), name);
            assertEquals(-1, AsciiSourceTest.firstNonAscii(run.out().getBytes(StandardCharsets.UTF_8)), name);
            assertFalse(run.out().contains("\r"), name);
        }
    }
}
