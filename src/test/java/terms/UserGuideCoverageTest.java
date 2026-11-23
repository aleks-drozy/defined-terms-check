package terms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import terms.check.IssueCode;
import terms.check.StopList;

/** USER_GUIDE.md is the contract for every issue code. These tests fail when the guide and the code drift apart. */
class UserGuideCoverageTest {

    private static final Path GUIDE = Path.of("USER_GUIDE.md");

    @Test
    void everyIssueCodeHasItsOwnSection() throws IOException {
        List<String> lines = Files.readAllLines(GUIDE, StandardCharsets.UTF_8);
        for (IssueCode code : IssueCode.values()) {
            assertTrue(lines.contains("### " + code.name()), "USER_GUIDE.md has no section for " + code);
        }
    }

    @Test
    void theCodesCommandPrintsTheBlockInTheGuide() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        assertEquals(0, Main.run(new String[] {"codes"}, out));
        assertEquals(guideBlock(), bytes.toString(StandardCharsets.UTF_8));
    }

    @Test
    void theStopListSectionNamesEveryStopWord() throws IOException {
        String text = Files.readString(GUIDE, StandardCharsets.UTF_8);
        int start = text.indexOf("## The stop list");
        int end = text.indexOf("\n## ", start + 1);
        assertTrue(start >= 0 && end > start, "USER_GUIDE.md has no stop list section");
        String section = text.substring(start, end);
        List<String> words = new ArrayList<>(StopList.MONTHS_AND_DAYS);
        words.addAll(StopList.FIRST_WORDS);
        for (String word : words) {
            assertTrue(section.contains(word), "the stop list section does not name " + word);
        }
    }

    /** The lines between the codes markers, without the code fence lines, each ending with a line feed. */
    private static String guideBlock() throws IOException {
        List<String> lines = Files.readAllLines(GUIDE, StandardCharsets.UTF_8);
        int start = lines.indexOf("<!-- codes:start -->");
        int end = lines.indexOf("<!-- codes:end -->");
        assertTrue(start >= 0 && end > start, "USER_GUIDE.md has no codes:start and codes:end markers");
        StringBuilder sb = new StringBuilder();
        for (String line : lines.subList(start + 1, end)) {
            if (!line.startsWith("```")) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }
}
