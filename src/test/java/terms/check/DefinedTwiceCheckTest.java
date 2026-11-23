package terms.check;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import terms.read.Agreement;
import terms.read.DraftReader;
import terms.read.Normaliser;

class DefinedTwiceCheckTest {

    private static final List<Finding> FOUND = findings("src/test/drafts/defined-twice");

    @Test
    void eachDefinitionAfterTheFirstGivesOneFindingAtThatDefinition() {
        // Terms are compared ignoring capitals, so CUSTOMER is Customer defined a third time.
        assertEquals(List.of("DEFINED_TWICE|terms.md|cl 1|Effective Date", "DEFINED_TWICE|terms.md|cl 1|Supplier",
                "DEFINED_TWICE|terms.md|cl 2|Supplier", "DEFINED_TWICE|terms.md|cl 3|Customer",
                "DEFINED_TWICE|terms.md|cl 3|CUSTOMER"), keys(FOUND));
    }

    @Test
    void aRepeatAcrossFilesIsAWarningAndOneWithAnEarlierDefinitionInTheSameFileIsAnError() {
        // Supplier in cl 2 is an error although its first definition is on the cover page.
        assertEquals(List.of(Severity.WARN, Severity.WARN, Severity.ERROR, Severity.ERROR, Severity.ERROR),
                FOUND.stream().map(Finding::severity).toList());
        assertEquals("check they agree: also defined in cover-page.md at Effective Date", FOUND.get(0).detail());
        assertEquals("check they agree: also defined in cover-page.md at top", FOUND.get(1).detail());
        assertEquals("defined again in this file; the first definition here is at cl 1", FOUND.get(2).detail());
        assertEquals("defined again with other capitals in this file; the first definition here is at cl 2",
                FOUND.get(4).detail());
    }

    @Test
    void aLabelFieldUnderAnotherHeadingIsAnotherField() {
        Agreement agreement = new Agreement("test", List.of(Normaliser.normalise("cover-page.md",
                "### Party 1\nName: One\n### Party 2\nName: Two\n### Notes\nName: Three\nName: Four\n")));
        assertEquals(List.of("DEFINED_TWICE|cover-page.md|Name|Name"),
                keys(Checker.review(agreement).findingsOf(IssueCode.DEFINED_TWICE)));
    }

    private static List<Finding> findings(String folder) {
        return Checker.review(DraftReader.read(Path.of(folder))).findingsOf(IssueCode.DEFINED_TWICE);
    }

    private static List<String> keys(List<Finding> findings) {
        return findings.stream().map(Finding::key).toList();
    }
}
