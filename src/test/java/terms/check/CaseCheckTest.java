package terms.check;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import terms.define.Use;
import terms.read.DraftReader;

class CaseCheckTest {

    private static final Review REVIEW = review("src/test/drafts/case");
    private static final List<Finding> FOUND = REVIEW.findingsOf(IssueCode.CASE);

    @Test
    void firesForEachUseWithOtherCapitalsMidSentenceCapitalsIncluded() {
        assertEquals(List.of("CASE|cover-page.md|Governing Law|governing law",
                "CASE|terms.md|cl 1|confidential information", "CASE|terms.md|cl 2|CONFIDENTIAL INFORMATION"),
                keys(FOUND));
        assertEquals(Severity.WARN, FOUND.get(1).severity());
    }

    @Test
    void aSentenceStartAHeadingLineAndAOneWordTermGiveNoFinding() {
        String text = REVIEW.agreement().files().get(1).text();
        List<Integer> uses = REVIEW.uses().stream().filter(use -> use.file().equals("terms.md") && !use.exactCase())
                .map(Use::offset).toList();
        List<Integer> flagged = FOUND.stream().map(Finding::offset).toList();
        for (String lookAlike : List.of("confidential information stays", "confidential information\n",
                "Confidential information is", "party pays")) {
            int offset = text.indexOf(lookAlike);
            assertTrue(uses.contains(offset), lookAlike);
            assertFalse(flagged.contains(offset), lookAlike);
        }
    }

    @Test
    void theSubjectIsTheTextAsWrittenAndTheOffsetPointsAtIt() {
        Finding finding = FOUND.get(1);
        String raw = REVIEW.agreement().files().get(1).raw();
        assertEquals(raw.indexOf("confidential information safe"), finding.offset());
        assertEquals(finding.subject(), raw.substring(finding.offset(), finding.offset() + finding.length()));
    }

    @Test
    void theDraftsGiveTheCaseFindingsTheOracleNotesList() {
        List<String> clean = List.of("CASE|standard-terms.md|cl 1|receiving party",
                "CASE|standard-terms.md|cl 1|cover page", "CASE|standard-terms.md|cl 8|CONFIDENTIAL INFORMATION");
        assertEquals(clean, keys(review("drafts/clean-control").findingsOf(IssueCode.CASE)));
        List<String> edited = List.of("CASE|cover-page.md|MNDA Modifications|effective date", clean.get(0),
                clean.get(1), "CASE|standard-terms.md|cl 7|confidential information", clean.get(2));
        assertEquals(edited, keys(review("drafts/edited").findingsOf(IssueCode.CASE)));
    }

    private static Review review(String folder) {
        return Checker.review(DraftReader.read(Path.of(folder)));
    }

    private static List<String> keys(List<Finding> findings) {
        return findings.stream().map(Finding::key).toList();
    }
}
