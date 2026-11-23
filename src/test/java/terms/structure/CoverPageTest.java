package terms.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import terms.read.DraftReader;
import terms.read.Normaliser;
import terms.read.SourceFile;

class CoverPageTest {

    private static final SourceFile COVER = Normaliser.normalise("cover-page.md", "# Agreement\n"
            + "Intro: before the first field\n- [ ] not under a field\n"
            + "### Purpose\n<label>Helper text</label>\n\nTo evaluate a deal.\n| a normal | table |\n"
            + "### Term\n- [x] One year.\n- [ ] Two years.\n\n- [ ] Forever.\n"
            + "### Law & Courts\nGoverning Law: Example State\n- [X] yes\n- [x] no\nJurisdiction:\n\n"
            + "### Changes\nNone.\n| | PARTY 1 |\n| Name | |\nAfter the table.\n");
    private static final String TEXT = COVER.text();
    private static final List<CoverField> FIELDS = CoverPage.fields(COVER);

    @Test
    void headingsAndLabelLinesInsideAFieldSectionAreFieldsInPositionOrder() {
        List<String> names = FIELDS.stream().map(CoverField::name).toList();
        assertEquals(List.of("Purpose", "Term", "Law & Courts", "Governing Law", "Jurisdiction", "Changes"), names);
        assertEquals(TEXT.indexOf("Purpose"), field("Purpose").offset());
        assertEquals(4, field("Purpose").line());
        assertEquals(TEXT.indexOf("Governing Law:"), field("Governing Law").offset());
        assertEquals(15, field("Governing Law").line());
        assertTrue(CoverPage.fields(Normaliser.normalise("terms.md", "### Purpose\nText\n")).isEmpty());
    }

    @Test
    void aValueLeavesOutHelperTextAndBlankLinesAndStopsAtTheNextLabelOrTheSignatureTable() {
        assertEquals("To evaluate a deal. | a normal | table |", field("Purpose").value());
        assertEquals("Example State - [X] yes - [x] no", field("Governing Law").value());
        assertEquals("", field("Jurisdiction").value());
        assertEquals("Governing Law: Example State - [X] yes - [x] no Jurisdiction:", field("Law & Courts").value());
        assertEquals("None.", field("Changes").value());
    }

    @Test
    void consecutiveCheckboxLinesFormOneOptionGroupUnderTheNearestField() {
        OptionGroup first = new OptionGroup(2, 1, TEXT.indexOf("- [x] One"));
        OptionGroup second = new OptionGroup(1, 0, TEXT.indexOf("- [ ] Forever"));
        assertEquals(List.of(first, second), field("Term").groups());
        assertEquals(List.of(new OptionGroup(2, 2, TEXT.indexOf("- [X] yes"))), field("Governing Law").groups());
        assertEquals(List.of(), field("Law & Courts").groups());
        assertEquals(List.of(), field("Purpose").groups());
    }

    @Test
    void theSignatureTableIsTheTableLinesAfterTheLastLevel3Heading() {
        assertTrue(CoverPage.inSignatureTable(COVER, TEXT.indexOf("| Name")));
        assertTrue(CoverPage.inSignatureTable(COVER, TEXT.indexOf("PARTY 1")));
        assertFalse(CoverPage.inSignatureTable(COVER, TEXT.indexOf("a normal")));
        assertFalse(CoverPage.inSignatureTable(COVER, TEXT.indexOf("After the table")));
        assertFalse(CoverPage.inSignatureTable(Normaliser.normalise("terms.md", "### A\n| x |\n"), 8));
    }

    @Test
    void whereNamesTheFieldWhoseSectionHoldsThePositionOrTop() {
        assertEquals("top", where(TEXT.indexOf("Intro")));
        assertEquals("Term", where(TEXT.indexOf("### Term")));
        assertEquals("Law & Courts", where(TEXT.indexOf("Courts")));
        assertEquals("Governing Law", where(TEXT.indexOf("Example State")));
        assertEquals("Jurisdiction", where(TEXT.indexOf("Jurisdiction")));
        assertEquals("Changes", where(TEXT.indexOf("After the table")));
    }

    @Test
    void theDraftCoverPagesHaveTheFieldsGroupsAndWheresTheOracleUsed() {
        SourceFile edited = DraftReader.read(Path.of("drafts/edited")).files().get(0);
        List<CoverField> fields = CoverPage.fields(edited);
        List<String> names = fields.stream().map(CoverField::name).toList();
        assertEquals(List.of("Purpose", "Effective Date", "MNDA Term", "Term of Confidentiality",
                "Governing Law & Jurisdiction", "Governing Law", "Jurisdiction", "MNDA Modifications"), names);
        assertEquals("[date of last signature]", fields.get(1).value());
        assertEquals(2, fields.get(2).groups().get(0).ticked());
        assertEquals(1, fields.get(3).groups().get(0).ticked());
        assertEquals("", fields.get(6).value());
        String text = edited.text();
        assertEquals("MNDA Modifications", Where.of(edited, null, fields, text.indexOf("effective date")));
        assertEquals("MNDA Modifications", Where.of(edited, null, fields, text.indexOf("CC BY")));
        assertTrue(CoverPage.inSignatureTable(edited, text.indexOf("Notice Address")));
    }

    private static CoverField field(String name) {
        return FIELDS.stream().filter(field -> field.name().equals(name)).findFirst().orElseThrow();
    }

    private static String where(int offset) {
        return Where.of(COVER, null, FIELDS, offset);
    }
}
