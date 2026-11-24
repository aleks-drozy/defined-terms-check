package terms.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import terms.read.Agreement;
import terms.read.Normaliser;
import terms.read.SourceFile;

class ClauseIndexTest {

    private static final String BODY = "# Terms\nIntro (a) before any clause.\n"
            + "1. First: (a) one; (b) two and a(c) that is not one.\n(d) on its own line\n"
            + "2.1 Second (a)x\n2.2. Third\n10. Tenth\n5 days is not a clause start, nor is 3.Text\n  4. Indented\n";
    private static final ClauseIndex INDEX = index(Normaliser.normalise("terms.md", BODY));

    @Test
    void aClauseStartsAtNOrNDotNAndRunsToTheNextClause() {
        List<Clause> clauses = INDEX.clauses();
        assertEquals(List.of("1", "2.1", "2.2", "10"), clauses.stream().map(Clause::number).toList());
        assertEquals(List.of(3, 5, 6, 7), clauses.stream().map(Clause::line).toList());
        assertEquals(BODY.indexOf("1. First"), clauses.get(0).start());
        assertEquals(BODY.indexOf("2.1 Second"), clauses.get(0).end());
        assertEquals(BODY.length(), clauses.get(3).end());
        assertFalse(INDEX.exists("3", null));
        assertFalse(INDEX.exists("4", null));
        assertFalse(INDEX.exists("5", null));
    }

    @Test
    void aLetterInBracketsAtALineStartOrAfterASpaceIsASubClause() {
        assertEquals(List.of("a", "b", "d"), INDEX.clauses().get(0).subLetters());
        assertEquals(List.of("a"), INDEX.clauses().get(1).subLetters());
        assertTrue(INDEX.exists("1", "d"));
        assertTrue(INDEX.exists("2.1", "a"));
        assertTrue(INDEX.exists("10", null));
        assertFalse(INDEX.exists("1", "c"));
        assertFalse(INDEX.exists("2.2", "a"));
    }

    /**
     * Security review m5 added the line ends: only a line feed ends a line, as in Lines and Sentences, so 7. and (c)
     * after U+0085 start nothing, while 3. before a CRLF line end starts clause 3.
     */
    @Test
    void aClauseNumberInAHeadingBeforeATabOrACrLfCountsAndALetterAfterParagraphOrClauseOrU0085IsNoSubClause() {
        ClauseIndex index = index(Normaliser.normalise("terms.md", "## 1. Definitions\nText.\n2.\tReturn: (a) stop;"
                + "\n\t(b) destroy, not under paragraph (d) or Clause (e).\u00857. Text\u0085(c) x\n3.\r\n"));
        assertEquals(List.of("1", "2", "3"), index.clauses().stream().map(Clause::number).toList());
        assertEquals(List.of("a", "b"), index.clauses().get(1).subLetters());
    }

    @Test
    void aCoverPageHasNoClausesAndWhereNamesTheClauseOrTop() {
        SourceFile a = Normaliser.normalise("a.md", "Preamble.\n1. One\n");
        SourceFile b = Normaliser.normalise("b.md", "7. Seven\n");
        SourceFile cover = Normaliser.normalise("cover-page.md", "1. Not a clause\n");
        ClauseIndex index = index(a, b, cover);
        assertEquals(List.of("a.md", "b.md"), index.clauses().stream().map(Clause::file).toList());
        assertNull(index.at("a.md", 0));
        assertEquals("7", index.at("b.md", 3).number());
        assertEquals("top", Where.of(a, index, List.of(), 0));
        assertEquals("cl 1", Where.of(a, index, List.of(), a.text().indexOf("One")));
        assertEquals("cl 7", Where.of(b, index, List.of(), 0));
    }

    private static ClauseIndex index(SourceFile... files) {
        return ClauseIndex.build(new Agreement("test", List.of(files)));
    }
}
