package terms.read;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Every case checks the text and the whole offset map. Curly characters are written as Java unicode escapes. */
class NormaliserTest {

    @Test
    void curlyQuotesBecomeStraightAndANonBreakingSpaceBecomesASpace() {
        check("the \u201CParty\u2019s\u201D \u2018copy\u2019\u00A0here", "the \"Party's\" 'copy' here");
    }

    @Test
    void boldMarkersAreRemovedAndTheEndOfATermLeavesThemOut() {
        SourceFile f = check("(\"**Cover Page**\")", "(\"Cover Page\")");
        assertEquals(4, f.rawOffset()[2]);
        assertEquals(16, f.rawOffset()[12]);
        assertEquals(14, f.rawEnd(12));
    }

    @Test
    void htmlTagsAreRemoved() {
        SourceFile f = check("a <b>bold</b> <br/>word", "a bold word");
        assertEquals(5, f.rawOffset()[2]);
        assertEquals(19, f.rawOffset()[7]);
    }

    @Test
    void aLessThanSignThatStartsNoTagIsKept() {
        check("x < y, a<3, <b\n> c", "x < y, a<3, <b\n> c");
    }

    @Test
    void aByteOrderMarkIsDroppedAngleTextThatIsNoKnownTagIsKeptAndTheCoverPageNameIgnoresCase() {
        SourceFile f = check((char) 0xFEFF + "1. <Party A Name> and <b>B</b>", "1. <Party A Name> and B");
        assertEquals(1, f.rawOffset()[0]);
        assertTrue(Normaliser.normalise("Cover-Page.md", "x").coverPage());
    }

    @Test
    void aCoverPageLinkKeepsItsTextAndRecordsTheFieldAndAnotherSpanDoesNot() {
        String raw = "for the <span class=\"coverpage_link\">Purpose</span> <span class=\"x\">only</span>";
        SourceFile f = check(raw, "for the Purpose only");
        assertEquals(List.of(new CoverLink("Purpose", 8)), f.links());
    }

    @Test
    void labelTextOnOneLineIsRemoved() {
        SourceFile f = check("### Purpose\n<label>How it is used</label>\nText", "### Purpose\n\nText");
        assertEquals(f.raw().indexOf("Text"), f.rawOffset()[13]);
    }

    @Test
    void aLabelThatDoesNotCloseOnItsLineKeepsItsText() {
        check("<label>open\nmore</label>", "open\nmore");
    }

    @Test
    void aMixOnOneLineMapsEveryCharacterBack() {
        String raw = "<label>help</label>**\u201CMNDA\u201D**\u00A0and "
                + "<span class=\"coverpage_link\">**Effective Date**</span>";
        SourceFile f = check(raw, "\"MNDA\" and Effective Date");
        assertEquals(List.of(new CoverLink("Effective Date", 11)), f.links());
    }

    /** Checks the text, then that each text position maps to a raw character that normalises to it on its own. */
    private static SourceFile check(String raw, String expected) {
        SourceFile f = Normaliser.normalise(raw);
        assertEquals(expected, f.text());
        assertEquals(expected.length() + 1, f.rawOffset().length);
        assertEquals(raw.length(), f.rawOffset()[expected.length()]);
        for (int i = 0; i < expected.length(); i++) {
            int at = f.rawOffset()[i];
            assertTrue(i == 0 || at > f.rawOffset()[i - 1], "offsets increase at " + i);
            assertEquals(expected.substring(i, i + 1), Normaliser.normalise(raw.substring(at, at + 1)).text());
        }
        return f;
    }
}
