package terms.check;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import terms.read.Agreement;
import terms.read.DraftReader;
import terms.read.Normaliser;

class BrokenXrefCheckTest {

    /** Clauses 1 (with sub-clauses a and b), 2.1 and 3; the line under test is the end of clause 3. */
    private static final String CLAUSES = "1. Scope. It covers (a) goods and (b) services.\n2.1 Late.\n3. General. ";

    @Test
    void aReferenceToAMissingClauseFires() {
        assertEquals(List.of("Clause 4", "Section 2"), subjects("See Clause 4 and Section 2."));
    }

    @Test
    void aReferenceToAMissingSubClauseFiresAlsoUnderAnNnClause() {
        assertEquals(List.of("Paragraph 1(c)", "Section 2.1(a)"), subjects("See Paragraph 1(c) and Section 2.1(a)."));
    }

    @Test
    void aValidReferenceASectionWithNoNumberAndALowerCaseSectionGiveNoFinding() {
        assertEquals(List.of(), subjects("See Section 1(b), Clause 2.1, Paragraph 3 and Section 1."));
        assertEquals(List.of(), subjects("This Section binds. Sections 4 and 5 and Section  12 are not references."));
        assertEquals(List.of(), subjects("See section 9, clause 4, paragraph 7 and subsection 6."));
    }

    @Test
    void aByteOrderMarkBeforeClause1AReferenceToAnotherDocumentAndADeeperNumberGiveNoFinding() {
        Agreement bom = new Agreement("test", List.of(Normaliser.normalise("terms.md",
                (char) 0xFEFF + "1. Scope. It applies.\n2. Term. See Section 1.\n")));
        assertEquals(List.of(), Checker.review(bom).findingsOf(IssueCode.BROKEN_XREF));
        // Section 3.4.5 is not read short as Section 3.4, a clause that does not exist.
        assertEquals(List.of("Section 4"), subjects("Under 18 U.S.C. Section 1833(b), Section 5 of the Companies Act"
                + " 2014, Clause 9 of Schedule 2 and Section 3.4.5 hold, but not Section 4 of this agreement."));
    }

    @Test
    void referencesAreReadInEveryFileButTheSignatureTableWithAPlainDetail() {
        List<Finding> found = review("src/test/drafts/broken-xref").findingsOf(IssueCode.BROKEN_XREF);
        // Section 8 sits in the signature table; Section 1(b), Clause 2.1 and Section 3 in clause 2 are valid.
        assertEquals(List.of("BROKEN_XREF|cover-page.md|Purpose|Section 7",
                "BROKEN_XREF|terms.md|cl 2.1|Paragraph 1(c)", "BROKEN_XREF|terms.md|cl 2.1|Section 2.1(a)",
                "BROKEN_XREF|terms.md|cl 3|Clause 4"), keys(found));
        assertEquals(Severity.ERROR, found.get(0).severity());
        assertEquals("no clause 7; the agreement has clauses 1 to 3", found.get(0).detail());
        assertEquals("clause 1 has no sub-clause (c)", found.get(1).detail());
    }

    private static List<String> subjects(String line) {
        Agreement agreement = new Agreement("test", List.of(Normaliser.normalise("terms.md", CLAUSES + line)));
        return Checker.review(agreement).findingsOf(IssueCode.BROKEN_XREF).stream().map(Finding::subject).toList();
    }

    private static Review review(String folder) {
        return Checker.review(DraftReader.read(Path.of(folder)));
    }

    private static List<String> keys(List<Finding> findings) {
        return findings.stream().map(Finding::key).toList();
    }
}
