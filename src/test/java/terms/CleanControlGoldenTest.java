package terms;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/** Criterion 5: the clean control's text review equals the golden file, the first green run as printed. */
class CleanControlGoldenTest {

    private static final Path GOLDEN = Path.of("expected/clean-control.report.txt");

    @Test
    void theCleanControlReviewIsTheGoldenFile() throws IOException {
        MainTest.Run clean = MainTest.run("review", "drafts/clean-control");
        assertEquals(normalise(Files.readString(GOLDEN, StandardCharsets.UTF_8)), normalise(clean.out()));
    }

    /** Carriage returns dropped and backslashes made forward slashes, so a checkout on any system compares alike. */
    private static String normalise(String text) {
        return text.replace("\r", "").replace('\\', '/');
    }
}
