package terms.check;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import terms.read.DraftReader;

class BlankCheckTest {

    private static final Review REVIEW = review("src/test/drafts/blank");
    private static final List<Finding> FOUND = REVIEW.findingsOf(IssueCode.BLANK);

    @Test
    void placeholdersEmptyFieldsAndGroupsWithNoneOrTwoTickedFireAndNothingElse() {
        // Not blanks: the Markdown links, the option lines' checkboxes (Term has one ticked), a bracket that does
        // not close on its line, an HTML tag, a web address in angle brackets, the Courts heading (its labels are
        // checked instead) and the signature table. A checkbox mark in running text is a blank.
        assertEquals(List.of("BLANK|cover-page.md|top|[Party name]",
                "BLANK|cover-page.md|Purpose|[Describe the purpose]",
                "BLANK|cover-page.md|Effective Date|Effective Date", "BLANK|cover-page.md|Renewal|Renewal",
                "BLANK|cover-page.md|Notice|Notice", "BLANK|cover-page.md|Jurisdiction|Jurisdiction",
                "BLANK|cover-page.md|Changes|[x]", "BLANK|terms.md|cl 1|[amount]", "BLANK|terms.md|cl 1|[Clause [2]",
                "BLANK|terms.md|cl 2|[x]", "BLANK|terms.md|cl 2|<Fee Amount>"), keys(FOUND));
        assertEquals(List.of(Severity.ERROR), FOUND.stream().map(Finding::severity).distinct().toList());
    }

    @Test
    void eachFindingCoversThePlaceholderTheFieldNameOrTheGroupLinesInTheRawFile() {
        String raw = REVIEW.agreement().files().get(0).raw();
        assertEquals("[Describe the purpose]", rawText(raw, FOUND.get(1)));
        assertEquals("Effective Date", rawText(raw, FOUND.get(2)));
        // A blank line inside an option group does not end it, so Notice is one group with two boxes ticked.
        assertEquals("- [x] Email.\n\n- [X] Post.", rawText(raw, FOUND.get(4)));
    }

    private static String rawText(String raw, Finding finding) {
        return raw.substring(finding.offset(), finding.offset() + finding.length());
    }

    private static Review review(String folder) {
        return Checker.review(DraftReader.read(Path.of(folder)));
    }

    private static List<String> keys(List<Finding> findings) {
        return findings.stream().map(Finding::key).toList();
    }
}
