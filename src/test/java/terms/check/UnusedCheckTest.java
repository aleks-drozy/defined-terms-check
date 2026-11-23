package terms.check;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import terms.read.DraftReader;

class UnusedCheckTest {

    private static final Review REVIEW = review("src/test/drafts/unused");

    @Test
    void firesOncePerTermWithNoExactUseOrLinkAtItsFirstDefinition() {
        // Permitted Recipients is written only in its definition, Fees (defined twice) only in lower case, and the
        // Notice Period field only on the cover page.
        assertEquals(List.of("UNUSED|cover-page.md|Notice Period|Notice Period",
                "UNUSED|terms.md|cl 1|Permitted Recipients", "UNUSED|terms.md|cl 1|Fees"), keys(REVIEW));
        assertEquals(List.of(Severity.WARN), REVIEW.findingsOf(IssueCode.UNUSED).stream()
                .map(Finding::severity).distinct().toList());
    }

    @Test
    void anExactUseALinkInOtherCapitalsAndAFieldNamedInABodyDocumentCountAsUsed() {
        List<String> subjects = REVIEW.findingsOf(IssueCode.UNUSED).stream().map(Finding::subject).toList();
        assertFalse(subjects.contains("Services"));
        assertFalse(subjects.contains("Purpose"));
        assertFalse(subjects.contains("Effective Date"));
    }

    @Test
    void theOffsetAndLengthPointAtTheTermAsWrittenInTheRawFile() {
        Finding finding = REVIEW.findingsOf(IssueCode.UNUSED).get(1);
        String raw = REVIEW.agreement().files().get(1).raw();
        assertEquals(raw.indexOf("Permitted Recipients"), finding.offset());
        assertEquals(20, finding.length());
    }

    @Test
    void theDraftsGiveTheUnusedFindingsTheOracleNotesList() {
        String governing = "UNUSED|cover-page.md|Governing Law & Jurisdiction|Governing Law & Jurisdiction";
        assertEquals(List.of(governing, "UNUSED|cover-page.md|MNDA Modifications|MNDA Modifications"),
                keys(review("drafts/clean-control")));
        List<String> edited = List.of(governing, "UNUSED|standard-terms.md|cl 2|Representatives");
        assertEquals(edited, keys(review("drafts/edited")));
    }

    private static Review review(String folder) {
        return Checker.review(DraftReader.read(Path.of(folder)));
    }

    private static List<String> keys(Review review) {
        return review.findingsOf(IssueCode.UNUSED).stream().map(Finding::key).toList();
    }
}
