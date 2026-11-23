package terms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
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

    @Test
    void aCarriageReturnOrAnEscapeInADraftIsPrintedAsAJavaEscape(@TempDir Path folder) throws IOException {
        Files.writeString(folder.resolve("terms.md"), "1. Fill in [Party\rSUMMARY 0 errors] and [\033[8m].\n",
                StandardCharsets.UTF_8);
        String out = MainTest.run("review", folder.toString()).out();
        assertTrue(out.contains("[Party\\u000DSUMMARY 0 errors]") && out.contains("[\\u001B[8m]"), out);
        assertFalse(out.contains("\r") || out.contains("\033"), out);
    }
}
