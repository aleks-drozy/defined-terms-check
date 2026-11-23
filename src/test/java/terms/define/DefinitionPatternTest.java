package terms.define;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import terms.read.Agreement;
import terms.read.DraftReader;
import terms.read.Normaliser;
import terms.read.SourceFile;
import terms.structure.ClauseIndex;
import terms.structure.CoverPage;

/** Criterion 9: at least two matching and two non-matching cases for each of the three definition patterns. */
class DefinitionPatternTest {

    private static final String COVER = "# Cover\n### Effective Date\nThe first of the month.\n"
            + "### Law\nGoverning Law: Example State\n";

    @Test
    void parentheticalMatchesAQuotedTermInRoundBrackets() {
        String raw = "1. Intro. Each party (\"Disclosing Party\") may share.\n";
        assertEquals(new Definition("Disclosing Party", "terms.md", "cl 1", raw.indexOf("Disclosing"), 1,
                Pattern.PARENTHETICAL, "(\"Disclosing Party\")"), only(body(raw)));
    }

    @Test
    void parentheticalMatchesAfterTheWithBoldMarkersAndCurlyQuotes() {
        Definition found = only(body("The other party (the **\u201CReceiving Party\u201D**) shall:"));
        assertEquals("Receiving Party", found.term());
        assertEquals(Pattern.PARENTHETICAL, found.pattern());
        assertEquals("(the \"Receiving Party\")", found.wording());
        assertEquals("top", found.where());
    }

    @Test
    void definedBelowIsNotADefinition() {
        assertEquals(List.of(), body("these Standard Terms and the Cover Page (defined below) apply"));
        assertEquals(List.of(), body("the Cover Page (\"defined below\") applies"));
    }

    @Test
    void aParentheticalTermStartsWithACapitalStaysOnOneLineAndHasAtMost60Characters() {
        String sixty = "A".repeat(60);
        for (String text : List.of("(\"lower case\")", "(\"Two\nLines\")", "(\"" + sixty + "B\")", "(\"\")")) {
            assertEquals(List.of(), body(text), text);
        }
        assertEquals(sixty, only(body("(\"" + sixty + "\")")).term());
    }

    @Test
    void otherBracketFormsAreNotRecognised() {
        for (String text : List.of("(each, a \"Party\")", "(together, the \"Parties\")", "(the  \"Party\")",
                "( \"Party\")", "(The \"Party\")", "(\"Party\" )")) {
            assertEquals(List.of(), body(text), text);
        }
    }

    @Test
    void meansMatchesAQuotedTermFollowedByMeans() {
        assertEquals(new Definition("Business Day", "terms.md", "top", 1, 1, Pattern.MEANS, "\"Business Day\" means"),
                only(body("\"Business Day\" means a day other than a weekend.")));
    }

    @Test
    void shallMeanMatchesWithCurlyQuotes() {
        Definition found = only(body("2. Terms\n\u201CAffiliate\u201D shall mean any related entity."));
        assertEquals("Affiliate", found.term());
        assertEquals(Pattern.MEANS, found.pattern());
        assertEquals("cl 2", found.where());
        assertEquals(2, found.line());
        assertEquals("\"Affiliate\" shall mean", found.wording());
    }

    @Test
    void aQuotedWordInRunningTextIsNotADefinition() {
        for (String text : List.of("identified as \"confidential\", or", "provided \"AS IS\", with all faults",
                "\"lower\" means nothing here")) {
            assertEquals(List.of(), body(text), text);
        }
    }

    @Test
    void meansNeedsSingleSpacesAndTheWholeWord() {
        for (String text : List.of("\"Term\"  means x", "\"Term\" meaning x", "\"Term\" shall  mean x",
                "\"Term\" shall means x", "\"Term\"\nmeans x", "\"Term\" is defined as x")) {
            assertEquals(List.of(), body(text), text);
        }
    }

    @Test
    void aCoverPageHeadingIsAFieldDefinitionWithItsValueAsWording() {
        assertEquals(new Definition("Effective Date", "cover-page.md", "Effective Date", COVER.indexOf("Effective"),
                2, Pattern.COVER_FIELD, "The first of the month."), cover(COVER).get(0));
        assertEquals("Law", cover(COVER).get(1).term());
    }

    @Test
    void aLabelLineInsideAFieldSectionIsAFieldDefinition() {
        assertEquals(new Definition("Governing Law", "cover-page.md", "Governing Law", COVER.indexOf("Governing"),
                5, Pattern.COVER_FIELD, "Example State"), cover(COVER).get(2));
        assertEquals(3, cover(COVER).size());
    }

    @Test
    void headingsAndLabelsInABodyDocumentAreNotFieldDefinitions() {
        assertEquals(List.of(), body("### Effective Date\nGoverning Law: Example State\n"));
    }

    @Test
    void otherHeadingLevelsAndLabelsOutsideAFieldAreNotFieldDefinitions() {
        assertEquals(List.of(), cover("# Cover\nGoverning Law: Example State\n## Purpose\nTerm: One\n#### Term\n"
                + "###NoSpace\n"));
    }

    @Test
    void theSignatureTableHoldsNoDefinition() {
        List<Definition> found = cover(COVER + "| (\"Company\") | \"Signer\" means |\n");
        assertEquals(List.of("Effective Date", "Law", "Governing Law"), found.stream().map(Definition::term).toList());
        assertEquals("Company", only(body("| (\"Company\") |\n")).term());
    }

    @Test
        void theEditedDraftHasTheDefinitionsTheOracleNotesList() {
        Agreement edited = DraftReader.read(Path.of("drafts/edited"));
        List<Definition> found = DefinitionFinder.find(edited, ClauseIndex.build(edited),
                CoverPage.fields(edited.files().get(0)));
        List<String> expected = List.of("MNDA|top", "Cover Page|top", "Standard Terms|top", "Purpose|Purpose",
                "Effective Date|Effective Date", "MNDA Term|MNDA Term",
                "Term of Confidentiality|Term of Confidentiality",
                "Governing Law & Jurisdiction|Governing Law & Jurisdiction", "Governing Law|Governing Law",
                "Jurisdiction|Jurisdiction", "MNDA Modifications|MNDA Modifications", "MNDA|cl 1",
                "Disclosing Party|cl 1", "Receiving Party|cl 1", "Confidential Information|cl 1", "Cover Page|cl 1",
                "Receiving Party|cl 2", "Representatives|cl 2");
        assertEquals(expected, found.stream().map(definition -> definition.term() + "|" + definition.where()).toList());
        assertEquals(11, found.stream().filter(definition -> definition.file().equals("cover-page.md")).count());
    }

    private static List<Definition> body(String raw) {
        return find(Normaliser.normalise("terms.md", raw));
    }

    private static List<Definition> cover(String raw) {
        return find(Normaliser.normalise("cover-page.md", raw));
    }

    private static List<Definition> find(SourceFile file) {
        Agreement agreement = new Agreement("test", List.of(file));
        return DefinitionFinder.find(agreement, ClauseIndex.build(agreement), CoverPage.fields(file));
    }

    private static Definition only(List<Definition> found) {
        assertEquals(1, found.size(), found.toString());
        return found.get(0);
    }
}
