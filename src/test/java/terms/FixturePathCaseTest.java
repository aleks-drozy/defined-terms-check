package terms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import terms.report.LineCounter;
import terms.report.SampleOutput;

/**
 * Criterion 12: every data path written in the code has the spelling toRealPath() gives. Windows finds a file whatever
 * its capitals, Linux does not, so a wrong capital would pass here and fail on Linux.
 */
class FixturePathCaseTest {

    /** A string literal that is a data path: a draft folder or file, an expected result or a top-level guide. */
    private static final Pattern DATA_PATH = Pattern.compile("\"((?:src/test/)?drafts/[\\w./-]+|expected/[\\w./-]+"
            + "|[A-Z_]+\\.md)\"");

    @Test
    void everyDataPathInTheCodeHasTheSpellingOfItsRealPath() throws IOException {
        Set<String> paths = new TreeSet<>();
        for (LineCounter.FileCount file : LineCounter.count(Path.of("")).perFile()) {
            Matcher literal = DATA_PATH.matcher(Files.readString(Path.of(file.path()), StandardCharsets.UTF_8));
            while (literal.find()) {
                paths.add(literal.group(1));
            }
        }
        List<String> needed = List.of(SampleOutput.EDITED, SampleOutput.CLEAN, "expected/clean-control.report.txt");
        assertTrue(paths.containsAll(needed), paths.toString());
        Path root = Path.of("").toRealPath();
        for (String path : paths) {
            assertEquals(path, root.relativize(Path.of(path).toRealPath()).toString().replace('\\', '/'));
        }
    }
}
