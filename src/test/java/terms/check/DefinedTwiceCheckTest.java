package terms.check;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import terms.read.DraftReader;

class DefinedTwiceCheckTest {

    private static final List<Finding> FOUND = findings("src/test/drafts/defined-twice");

    @Test
    void eachDefinitionAfterTheFirstGivesOneFindingAtThatDefinition() {
        // CUSTOMER has other capitals, so it is another term and gives no finding.
        assertEquals(List.of("DEFINED_TWICE|terms.md|cl 1|Effective Date", "DEFINED_TWICE|terms.md|cl 1|Supplier",
                "DEFINED_TWICE|terms.md|cl 2|Supplier", "DEFINED_TWICE|terms.md|cl 3|Customer"), keys(FOUND));
    }

    @Test
    void aRepeatAcrossFilesIsAWarningAndOneWithAnEarlierDefinitionInTheSameFileIsAnError() {
        // Supplier in cl 2 is an error although its first definition is on the cover page.
        assertEquals(List.of(Severity.WARN, Severity.WARN, Severity.ERROR, Severity.ERROR),
                FOUND.stream().map(Finding::severity).toList());
        assertEquals("check they agree: also defined in cover-page.md at Effective Date", FOUND.get(0).detail());
        assertEquals("check they agree: also defined in cover-page.md at top", FOUND.get(1).detail());
        assertEquals("defined again in this file; the first definition here is at cl 1", FOUND.get(2).detail());
    }

    @Test
    void theDraftsGiveTheRepeatsTheOracleNotesList() {
        List<String> clean = List.of("DEFINED_TWICE|standard-terms.md|cl 1|MNDA",
                "DEFINED_TWICE|standard-terms.md|cl 1|Cover Page");
        assertEquals(clean, keys(findings("drafts/clean-control")));
        List<Finding> edited = findings("drafts/edited");
        assertEquals("DEFINED_TWICE|standard-terms.md|cl 2|Receiving Party", edited.get(2).key());
        assertEquals(List.of(Severity.WARN, Severity.WARN, Severity.ERROR),
                edited.stream().map(Finding::severity).toList());
    }

    private static List<Finding> findings(String folder) {
        return Checker.review(DraftReader.read(Path.of(folder))).findingsOf(IssueCode.DEFINED_TWICE);
    }

    private static List<String> keys(List<Finding> findings) {
        return findings.stream().map(Finding::key).toList();
    }
}
