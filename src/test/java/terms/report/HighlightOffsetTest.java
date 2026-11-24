package terms.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import terms.check.Checker;
import terms.check.Finding;
import terms.check.IssueCode;
import terms.check.Review;
import terms.check.Severity;
import terms.read.Agreement;
import terms.read.DraftReader;
import terms.read.Normaliser;

/** Criterion 7: the raw text under each highlight is exactly raw.substring(offset, offset + length). */
class HighlightOffsetTest {

    /** A finding's mark opening, a mark closing, any other tag, an entity, or a run of plain text. */
    private static final Pattern TOKEN = Pattern.compile("<mark class=\"f(\\d+)[^>]*>|</mark>|<[^>]*>|&#?\\w+;|[^<&]+");
    private static final Map<String, String> ENTITIES = Map.of("&amp;", "&", "&lt;", "<", "&gt;", ">", "&quot;", "\"",
            "&#39;", "'");

    @Test
    void underEveryFindingOnBothSampleDraftsIsTheRawTextAtItsOffset() {
        for (String folder : List.of(SampleOutput.EDITED, SampleOutput.CLEAN)) {
            Review review = Checker.review(DraftReader.read(Path.of(folder)));
            assertTrue(review.findings().size() > 5, folder);
            assertHighlightsMatch(review);
            // The highlighted text, normalised, is the subject the report names (an option group names its field).
            for (Finding f : review.findings()) {
                String raw = review.agreement().files().stream().filter(file -> file.name().equals(f.file()))
                        .findFirst().orElseThrow().raw();
                String shown = Normaliser.normalise(raw.substring(f.offset(), f.offset() + f.length())).text();
                assertTrue(f.detail().contains("boxes ticked") || shown.equals(f.subject()), f.key() + ": " + shown);
            }
        }
    }

    @Test
    void aFindingInsideAnotherIsNestedAndAPartlyOverlappingOneIsSplitIntoAdjacentPieces() {
        // "Alpha <b> Beta", "<b>" inside it, "Beta & Gamma" overlapping the first partly, an empty one at the end.
        List<Finding> findings = List.of(finding(0, 14), finding(6, 3), finding(10, 12), finding(22, 0));
        Agreement agreement = new Agreement("x", List.of(Normaliser.normalise("terms.md", "Alpha <b> Beta & Gamma\n")));
        String html = assertHighlightsMatch(new Review(agreement, List.of(), List.of(), findings));
        assertTrue(html.contains("Alpha <mark class=\"f2\" id=\"f2\""), html);
        assertTrue(html.contains(">Beta</mark></mark><mark class=\"f3\" title="), html);
        assertTrue(html.contains("> &amp; Gamma</mark><mark class=\"f4\" id=\"f4\""), html);
    }

    /**
     * Security review m6 and m11: in a CRLF draft with a byte order mark and a character outside the BMP, every
     * highlight is the raw text at its offset, and an option group's ends before its last line's carriage return.
     */
    @Test
    void highlightsInACrLfDraftWithAByteOrderMarkAndAnEmojiCoverTheirTextAndNoCarriageReturn() {
        String group = "- [x] one \uD83D\uDE00\r\n\r\n- [X] two";
        String raw = "\uFEFF### A\r\nB: \r\n" + group + "\r\n\r\n### C\r\n[x \uD83D\uDE00] Section 9\r\n";
        Review review = Checker.review(new Agreement("x", List.of(Normaliser.normalise("cover-page.md", raw))));
        assertHighlightsMatch(review);
        Finding f = review.findings().stream().filter(x -> x.detail().startsWith("2 of 2")).findFirst().orElseThrow();
        assertEquals(group, raw.substring(f.offset(), f.offset() + f.length()));
    }

    private static Finding finding(int offset, int length) {
        return new Finding(IssueCode.BLANK, Severity.ERROR, "terms.md", "top", offset, length, "s", "d");
    }

    /**
     * Reads the page as a browser would, collecting the unescaped text inside each finding's marks, and checks it
     * against the raw file for every finding, with its anchor and its link in the issue list. Returns the page.
     */
    private static String assertHighlightsMatch(Review review) {
        String html = HtmlReport.page(review);
        Map<Integer, StringBuilder> marked = new HashMap<>();
        Deque<Integer> open = new ArrayDeque<>();
        Matcher token = TOKEN.matcher(html);
        while (token.find()) {
            if (token.group(1) != null) {
                open.push(Integer.valueOf(token.group(1)));
                marked.putIfAbsent(open.peek(), new StringBuilder());
            } else if (token.group().equals("</mark>")) {
                open.pop();
            } else if (!token.group().startsWith("<")) {
                String text = ENTITIES.getOrDefault(token.group(), token.group());
                open.forEach(number -> marked.get(number).append(text));
            }
        }
        assertTrue(open.isEmpty(), "a mark left open");
        for (int i = 0; i < review.findings().size(); i++) {
            Finding f = review.findings().get(i);
            String raw = review.agreement().files().stream().filter(file -> file.name().equals(f.file())).findFirst()
                    .orElseThrow().raw();
            assertEquals(raw.substring(f.offset(), f.offset() + f.length()), String.valueOf(marked.get(i + 1)));
            assertTrue(html.contains(" id=\"f" + (i + 1) + "\"") && html.contains("href=\"#f" + (i + 1) + "\""));
        }
        return html;
    }
}
