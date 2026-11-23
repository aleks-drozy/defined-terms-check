package terms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import terms.report.SampleOutput;

/**
 * Criteria 11 and 24: no prose sentence above the README's first level-2 heading has more than 25 words, the README
 * never states a JUnit test count, and with no screenshot the first screen shows the edited draft's text review.
 */
class ReadmeFirstScreenTest {

    /** A number of tests, or a "Tests run:" figure as Maven prints it. */
    private static final Pattern TEST_COUNT = Pattern.compile("(?i)\\b\\d+\\s+(junit\\s+)?tests?\\b|tests run:\\s*\\d");

    @Test
    void theFirstScreenHasShortSentencesAndTheEditedReviewAndSaysThereIsNoScreenshot() throws IOException {
        String readme = ReadmeBlocksTest.readme();
        assertEquals(List.of(), problems(readme));
        String firstScreen = readme.split("\n## ", 2)[0];
        assertTrue(firstScreen.contains("```\n" + SampleOutput.edited() + "```\n"), firstScreen);
        assertTrue(firstScreen.contains("There is no screenshot"), firstScreen);
    }

    @Test
    void aLongSentenceAboveTheFirstHeadingAndATestCountAnywhereAreProblems() {
        String words = "word ".repeat(25);
        String readme = "# Title\n\nA short line.\n" + words + "is too\nlong.\n\n```\n" + words + words + "\n```\n"
                + "- A list item.\n\n## Below\n\n" + words + words + "is fine here, but 92 tests is not.\n";
        assertEquals(List.of("28 words: " + words + "is too long.", "test count: 92 tests"), problems(readme));
    }

    /**
     * Each prose sentence above the first level-2 heading with more than 25 words, then each test count. Code blocks
     * and headings are left out; a sentence ends after . ? or ! and a space, at a blank line or at a list item.
     */
    static List<String> problems(String readme) {
        String prose = readme.split("\n## ", 2)[0].replaceAll("(?s)```.*?```", "\n\n").replaceAll("(?m)^#.*$", "\n");
        List<String> problems = new ArrayList<>();
        for (String sentence : prose.split("(?<=[.?!])\\s+|\\n\\s*\\n|\\n- ")) {
            String[] words = sentence.trim().split("\\s+");
            if (words.length > 25) {
                problems.add(words.length + " words: " + String.join(" ", words));
            }
        }
        Matcher count = TEST_COUNT.matcher(readme);
        while (count.find()) {
            problems.add("test count: " + count.group());
        }
        return problems;
    }
}
