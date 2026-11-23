package terms;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import terms.report.LineCounter;

/** Criterion 13: the size limits of spec section 16, measured on the repo as it stands. */
class StructureTest {

    @Test
    void theRepoKeepsTheSizeLimits() {
        LineCounter.Totals t = LineCounter.count(Path.of(""));
        assertTrue(t.files() > 0, "no Java files found under src");
        assertTrue(t.codeLines() <= LineCounter.MAX_TOTAL_LINES, t.codeLines() + " Java lines is over the cap");
        assertTrue(t.longestLine() <= LineCounter.MAX_LINE_LENGTH, "line too long at " + t.longestLineAt());
        assertTrue(t.largestClass() <= LineCounter.MAX_CLASS_LINES, "class too large: " + t.largestClassFile());
    }
}
