package terms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Spec section 3 and criterion 10: a generated draft of at least 200 KB goes through the whole review, text and
 * HTML, within 30 seconds. The margin is wide on purpose: the test is there to catch runaway backtracking.
 */
class LongInputTest {

    private static final int SIZE = 200 * 1024;
    /** Long lines aimed at backtracking: capitalised runs, unclosed brackets and quotes, references with no clause. */
    private static final String HOSTILE = String.join("\n", "Alpha Beta ".repeat(3000), "Of the ".repeat(3000),
            "[" + "x".repeat(20000), "(\"" + "A".repeat(20000), "\"" + "Term ".repeat(4000) + "mean",
            "Section ".repeat(3000) + "1.2.3", "**".repeat(5000), " ".repeat(20000) + "x", "");

    @Test
    void aDraftOfAtLeast200KbIsReviewedWithin30Seconds(@TempDir Path folder) throws IOException {
        Path clean = Path.of("drafts/clean-control");
        String terms = Files.readString(clean.resolve("standard-terms.md"), StandardCharsets.UTF_8);
        StringBuilder body = new StringBuilder(HOSTILE);
        while (body.length() < SIZE) {
            body.append(terms);
        }
        Files.writeString(folder.resolve("standard-terms.md"), body, StandardCharsets.UTF_8);
        Files.copy(clean.resolve("cover-page.md"), folder.resolve("cover-page.md"));
        // One long line of repeated two-word capitalised phrases: each must not make the line be read again.
        Files.writeString(folder.resolve("rooms.md"), "1. Rooms. " + "see Data Room y ".repeat(14000),
                StandardCharsets.UTF_8);
        assertTrue(Files.size(folder.resolve("standard-terms.md")) >= SIZE);
        String shown = folder.toString();
        MainTest.Run run = assertTimeout(Duration.ofSeconds(30),
                () -> MainTest.run("review", shown, "--html", shown + "/html"));
        assertEquals(1, run.code(), "each copy defines its terms again in the same file, an ERROR");
        assertTrue(run.out().contains("\nSUMMARY ") && Files.size(folder.resolve("html/review.html")) > SIZE);
    }
}
