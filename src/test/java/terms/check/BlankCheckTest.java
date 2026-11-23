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
        // Not blanks: the Markdown links, the checkboxes (Term has one ticked), [x] inside a value, a bracket that
        // does not close on its line, the Courts heading (its labels are checked instead) and the signature table.
        assertEquals(List.of("BLANK|cover-page.md|top|[Party name]",
                "BLANK|cover-page.md|Purpose|[Describe the purpose]",
                "BLANK|cover-page.md|Effective Date|Effective Date", "BLANK|cover-page.md|Renewal|Renewal",
                "BLANK|cover-page.md|Notice|Notice", "BLANK|cover-page.md|Jurisdiction|Jurisdiction",
                "BLANK|terms.md|cl 1|[amount]", "BLANK|terms.md|cl 1|[Clause [2]"), keys(FOUND));
        assertEquals(List.of(Severity.ERROR), FOUND.stream().map(Finding::severity).distinct().toList());
    }

    @Test
    void theDetailSaysWhatIsBlank() {
        assertEquals("bracketed text left unfilled", FOUND.get(0).detail());
        assertEquals("the cover page field has no value", FOUND.get(2).detail());
        assertEquals("0 of 2 boxes ticked; tick exactly one", FOUND.get(3).detail());
        assertEquals("2 of 2 boxes ticked; tick exactly one", FOUND.get(4).detail());
    }

    @Test
    void eachFindingCoversThePlaceholderTheFieldNameOrTheGroupLinesInTheRawFile() {
        String raw = REVIEW.agreement().files().get(0).raw();
        assertEquals("[Describe the purpose]", rawText(raw, FOUND.get(1)));
        assertEquals("Effective Date", rawText(raw, FOUND.get(2)));
        assertEquals("- [x] Email.\n- [X] Post.", rawText(raw, FOUND.get(4)));
    }

    @Test
    void theDraftsGiveTheBlanksTheOracleExpects() {
        assertEquals(List.of(), keys(review("drafts/clean-control").findingsOf(IssueCode.BLANK)));
        assertEquals(List.of("BLANK|cover-page.md|Effective Date|[date of last signature]",
                "BLANK|cover-page.md|MNDA Term|MNDA Term", "BLANK|cover-page.md|Jurisdiction|Jurisdiction"),
                keys(review("drafts/edited").findingsOf(IssueCode.BLANK)));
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
