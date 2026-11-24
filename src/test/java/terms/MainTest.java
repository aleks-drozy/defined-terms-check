package terms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import terms.report.Counts;
import terms.report.SampleOutput;

class MainTest {

    /** One run of the command line: its exit code and everything it printed. */
    record Run(int code, String out) {
    }

    /** Runs Main with these arguments, as the other command line tests do. */
    static Run run(String... args) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        int code = Main.run(args, out);
        return new Run(code, bytes.toString(StandardCharsets.UTF_8));
    }

    @Test
    void theDemoPrintsTheHeaderWordForWordBothSampleReviewsAndThePathsOfTheHtmlReviewsItWrote() {
        String header = "DEFINED TERMS CHECK | offline | Not legal advice | Not an Irish precedent"
                + " | recognised definition patterns: see USER_GUIDE.md\n"
                + "Reads Markdown and plain text only; Word files are the first next step.\n";
        String paths = "HTML review: report/edited/review.html\nHTML review: report/clean-control/review.html\n"
                + "how to read it: USER_GUIDE.md\n";
        String expected = header + SampleOutput.edited() + "\n" + SampleOutput.clean() + "\n" + paths;
        assertEquals(new Run(0, expected), run("demo"));
    }

    @Test
    void noArgumentsRunsTheDemo() {
        assertEquals(run("demo"), run());
    }

    @Test
    void sampleEditedAndSampleCleanPrintTheSampleReviews() {
        assertTrue(SampleOutput.edited().startsWith("DRAFT drafts/edited (derived from Common Paper"));
        assertEquals(new Run(0, SampleOutput.edited()), run("sample", "edited"));
        assertEquals(new Run(0, SampleOutput.clean()), run("sample", "clean"));
        assertTrue(run("review", "./drafts/clean-control").out().startsWith("DRAFT ./drafts/clean-control (derived"));
    }

    @Test
    void countsPrintsTheNumbersBlockWithTheCapAndExitsZero() {
        Run counts = run("counts");
        assertEquals(new Run(0, Counts.block()), counts);
        assertTrue(counts.out().contains("(cap 3450)"), counts.out());
    }

    /** Security review m8 and m10 added the path that is not valid: one error line, escaped to ASCII, exit 2. */
    @Test
    void anUnknownCommandAMissingArgumentOrAPathThatIsNotValidIsBadUsage() {
        for (String[] args : List.of(new String[] {"nonsense"}, new String[] {"review"}, new String[] {"sample"},
                new String[] {"codes", "x"}, new String[] {"counts", "x"})) {
            assertEquals(new Run(2, Main.USAGE + "\n"), run(args));
        }
        Run invalid = run("review", "a\0b");
        assertTrue(invalid.code() == 2 && invalid.out().startsWith("review: ") && invalid.out().endsWith("a\\u0000b\n")
                && invalid.out().lines().count() == 1, invalid.out());
    }
}
