package terms.check;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import terms.read.DraftReader;

class UsedBeforeDefinedTest {

    @Disabled("Left for Alex to write by hand: USED_BEFORE_DEFINED. See the cheat sheet, drill 1.")
    @Test
    void firesAtTheFirstUseOfATermUsedBeforeItsDefinitionWithCoverPageFieldsExempt() {
        // used-first: Fees is used in clause 1 and defined in clause 2; the cover page names the Effective Date
        // above its own heading, which is exempt. defined-first: Fees is defined in clause 1 and used in clause 2.
        Review usedFirst = review("src/test/drafts/used-before-defined/used-first");
        List<Finding> found = usedFirst.findingsOf(IssueCode.USED_BEFORE_DEFINED);
        assertEquals(List.of("USED_BEFORE_DEFINED|terms.md|cl 1|Fees"), found.stream().map(Finding::key).toList());
        assertEquals(Severity.WARN, found.get(0).severity());
        Review definedFirst = review("src/test/drafts/used-before-defined/defined-first");
        assertEquals(List.of(), definedFirst.findingsOf(IssueCode.USED_BEFORE_DEFINED));
    }

    private static Review review(String folder) {
        return Checker.review(DraftReader.read(Path.of(folder)));
    }
}
