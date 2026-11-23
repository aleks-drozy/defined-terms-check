package terms.check;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import terms.read.DraftReader;

class MissingCoverFieldCheckTest {

    private static final Review REVIEW = review("src/test/drafts/missing-cover-field");
    private static final List<Finding> FOUND = REVIEW.findingsOf(IssueCode.MISSING_COVER_FIELD);

    @Test
    void firesForABodyLinkToANameNoFieldHasExactlyTheSignatureTableAndAnEmptyLinkIncluded() {
        // Purpose is a field. The cover page's own link to Background does not count, and Notice Address is only a
        // signature table row. A link written in other capitals names no field exactly.
        assertEquals(List.of("MISSING_COVER_FIELD|terms.md|cl 1|effective date",
                "MISSING_COVER_FIELD|terms.md|cl 2|Notice Address", "MISSING_COVER_FIELD|terms.md|cl 2|"), keys(FOUND));
        assertEquals(Severity.ERROR, FOUND.get(0).severity());
        assertEquals("the cover page has no field named \"Notice Address\"", FOUND.get(1).detail());
    }

    @Test
    void theOffsetAndLengthCoverTheLinkTextAndAnEmptyLinkHasLengthZero() {
        String raw = REVIEW.agreement().files().get(1).raw();
        Finding notice = FOUND.get(1);
        assertEquals("Notice Address", raw.substring(notice.offset(), notice.offset() + notice.length()));
        Finding empty = FOUND.get(2);
        assertEquals(raw.indexOf(" the parties"), empty.offset());
        assertEquals(0, empty.length());
    }

    @Test
    void theDraftsGiveTheMissingFieldTheOracleExpects() {
        assertEquals(List.of(), keys(review("drafts/clean-control").findingsOf(IssueCode.MISSING_COVER_FIELD)));
        assertEquals(List.of("MISSING_COVER_FIELD|standard-terms.md|cl 11|Notice Address"),
                keys(review("drafts/edited").findingsOf(IssueCode.MISSING_COVER_FIELD)));
    }

    private static Review review(String folder) {
        return Checker.review(DraftReader.read(Path.of(folder)));
    }

    private static List<String> keys(List<Finding> findings) {
        return findings.stream().map(Finding::key).toList();
    }
}
