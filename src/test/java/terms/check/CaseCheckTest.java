package terms.check;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import terms.define.Use;
import terms.read.DraftReader;
import terms.read.SourceFile;

class CaseCheckTest {

    private static final Review REVIEW = review("src/test/drafts/case");
    private static final List<Finding> FOUND = REVIEW.findingsOf(IssueCode.CASE);

    @Test
    void firesForEachUseWithOtherCapitalsMidSentenceCapitalsIncludedOrAtASentenceStartPastTheFirstLetter() {
        assertEquals(List.of("CASE|cover-page.md|Governing Law|governing law",
                "CASE|terms.md|cl 1|confidential information", "CASE|terms.md|cl 2|Confidential information",
                "CASE|terms.md|cl 2|CONFIDENTIAL INFORMATION"), keys(FOUND));
        assertEquals(Severity.WARN, FOUND.get(1).severity());
    }

    @Test
    void aSentenceStartWithOnlyTheFirstLetterChangedAHeadingLineALinkAndAOneWordTermGiveNoFinding() {
        SourceFile file = REVIEW.agreement().files().get(1);
        List<Integer> uses = REVIEW.uses().stream().filter(use -> use.file().equals("terms.md") && !use.exactCase())
                .map(Use::offset).toList();
        List<Integer> flagged = FOUND.stream().map(Finding::offset).toList();
        for (String lookAlike : List.of("confidential Information stays", "confidential information\n",
                "governing law.", "party pays")) {
            // Uses are positions in the normalised text and findings in the raw file, so the use is mapped first.
            int offset = file.text().indexOf(lookAlike);
            assertTrue(uses.contains(offset), lookAlike);
            assertFalse(flagged.contains(file.rawOffset()[offset]), lookAlike);
        }
    }

    @Test
    void theSubjectIsTheTextAsWrittenAndTheOffsetPointsAtIt() {
        Finding finding = FOUND.get(1);
        String raw = REVIEW.agreement().files().get(1).raw();
        assertEquals(raw.indexOf("confidential information safe"), finding.offset());
        assertEquals(finding.subject(), raw.substring(finding.offset(), finding.offset() + finding.length()));
    }

    private static Review review(String folder) {
        return Checker.review(DraftReader.read(Path.of(folder)));
    }

    private static List<String> keys(List<Finding> findings) {
        return findings.stream().map(Finding::key).toList();
    }
}
