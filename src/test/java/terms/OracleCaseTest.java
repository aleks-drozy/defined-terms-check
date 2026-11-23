package terms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import terms.check.Checker;
import terms.check.Finding;
import terms.read.DraftReader;
import terms.report.SampleOutput;

/**
 * Spec section 8, step 4, and criterion 4: the finding keys of the edited draft minus those of the clean control,
 * as multisets, equal the + and - lines of the delta file the oracle step wrote. Keys are compared exactly, so a
 * line with * for its where would show as a mismatch to settle. A KNOWN_GAP line is left out of the comparison and
 * must be listed under the README's limits.
 */
class OracleCaseTest {

    private static final Path DELTA = Path.of("expected/edited.delta.txt");
    private static final String GAP = "KNOWN_GAP ";

    @Test
    void theEditedDraftMinusTheCleanControlIsTheExpectedDelta() throws IOException {
        List<String> actual = new ArrayList<>(delta(keys(SampleOutput.CLEAN), keys(SampleOutput.EDITED)));
        String readme = Files.readString(Path.of("README.md"), StandardCharsets.UTF_8);
        int limits = readme.indexOf("\n## Limits");
        String limitsSection = readme.substring(limits, readme.indexOf("\n## ", limits + 1));
        List<String> expected = new ArrayList<>();
        for (String line : Files.readAllLines(DELTA, StandardCharsets.UTF_8)) {
            if (line.startsWith(GAP)) {
                actual.remove(line.substring(GAP.length()).strip());
                assertTrue(limitsSection.contains(line.substring(GAP.length() + 2).strip()), "README limits: " + line);
            } else if (line.startsWith("+ ") || line.startsWith("- ")) {
                expected.add(line.strip());
            }
        }
        assertEquals(expected.stream().sorted().toList(), actual, "the oracle's delta file");
    }

    /** The keys added (+) and removed (-) going from one multiset of keys to another, sorted. */
    static List<String> delta(List<String> from, List<String> to) {
        List<String> added = new ArrayList<>(to);
        List<String> removed = new ArrayList<>(from);
        from.forEach(added::remove);
        to.forEach(removed::remove);
        List<String> lines = new ArrayList<>();
        added.forEach(key -> lines.add("+ " + key));
        removed.forEach(key -> lines.add("- " + key));
        return lines.stream().sorted().toList();
    }

    private static List<String> keys(String folder) {
        return Checker.review(DraftReader.read(Path.of(folder))).findings().stream().map(Finding::key).toList();
    }
}
