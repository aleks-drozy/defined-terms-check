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

class UseFinderTest {

    private static final String LINK = "<span class=\"coverpage_link\">";

    @Test
    void aUseIsMatchedIgnoringCaseAsAWholeWordWithTheSameSpacing() {
        Agreement agreement = agreement("terms.md", "The Receiving Party (\"Receiving Party\") tells the receiving "
                + "party and the RECEIVING PARTY's team, not Receiving Parties, Receiving  Party, xReceiving Party "
                + "or Receiving Party2.");
        List<Use> uses = uses(agreement);
        assertEquals(List.of("Receiving Party", "receiving party", "RECEIVING PARTY"), written(agreement, uses));
        assertEquals(List.of(true, false, false), uses.stream().map(Use::exactCase).toList());
        assertEquals(List.of("Receiving Party"), uses.stream().map(Use::term).distinct().toList());
    }

    @Test
    void theLongestTermIsTakenAndTheReadingGoesOnAfterIt() {
        Agreement agreement = agreement("terms.md", "(\"MNDA\") and (\"MNDA Term\"). The MNDA Term ends.\n"
                + "The mnda stays.\nMNDA Terms differ.");
        List<Use> uses = uses(agreement);
        assertEquals(List.of("MNDA Term", "mnda", "MNDA"), written(agreement, uses));
        assertEquals(List.of("MNDA Term", "MNDA", "MNDA"), uses.stream().map(Use::term).toList());
        assertEquals(List.of(1, 2, 3), uses.stream().map(Use::line).toList());
    }

    @Test
    void ofTwoTermsThatDifferOnlyInCapitalsTheOneWrittenTheSameWayIsTaken() {
        List<Use> uses = uses(agreement("terms.md", "(\"Party\") and (\"PARTY\"): the PARTY, the Party, the party."));
        assertEquals(List.of("PARTY", "Party", "Party"), uses.stream().map(Use::term).toList());
        assertEquals(List.of(true, true, false), uses.stream().map(Use::exactCase).toList());
    }

    @Test
    void definitionsHeadingsLabelsAndTheSignatureTableHoldNoUses() {
        String raw = "### Effective Date\nThe Effective Date (\"Start\") is set.\n### Law\nGoverning Law: State\n"
                + "| Effective Date | Governing Law | Start |\nAfter the table, the Start.\n";
        Agreement agreement = agreement("cover-page.md", raw);
        List<Use> uses = uses(agreement);
        assertEquals(List.of("Effective Date", "Start"), written(agreement, uses));
        assertEquals(raw.indexOf("Effective Date ("), uses.get(0).offset());
        assertEquals(raw.lastIndexOf("Start"), uses.get(1).offset());
    }

    @Test
    void eachLinkIsOneUseAndItsTextIsNotReadAgain() {
        SourceFile cover = Normaliser.normalise("cover-page.md", "### Purpose\nTo evaluate.\n");
        SourceFile body = Normaliser.normalise("terms.md", "1. Intro.\n2. For the " + LINK + "Purpose</span>, the "
                + LINK + "purpose</span> and the " + LINK + "Notice Address</span>.\n3. And the purpose.\n");
        List<Use> uses = uses(new Agreement("test", List.of(cover, body)));
        String text = body.text();
        int first = text.indexOf("Purpose");
        int second = text.indexOf("purpose");
        int notice = text.indexOf("Notice");
        assertEquals(List.of(new Use("Purpose", "terms.md", first, 7, 2, true, true),
                new Use("Purpose", "terms.md", second, 7, 2, false, true),
                new Use("Notice Address", "terms.md", notice, 14, 2, true, true),
                new Use("Purpose", "terms.md", text.lastIndexOf("purpose"), 7, 3, false, false)), uses);
    }

    @Test
    void theEditedDraftHasTheUsesTheOracleNotesRelyOn() {
        Agreement edited = DraftReader.read(Path.of("drafts/edited"));
        List<Use> uses = uses(edited);
        assertEquals(List.of("representatives", "representatives"), written(edited, named(uses, "Representatives")));
        assertEquals(List.of("standard-terms.md"), named(uses, "MNDA Modifications").stream().map(Use::file).toList());
        assertEquals(List.of(true), named(uses, "MNDA Modifications").stream().map(Use::viaLink).toList());
        assertEquals(List.of(true), named(uses, "Notice Address").stream().map(Use::viaLink).toList());
        List<Use> dates = named(uses, "Effective Date").stream().filter(use -> use.file().startsWith("cover")).toList();
        assertEquals(List.of("Effective Date", "Effective Date", "effective date"), written(edited, dates));
    }

    private static List<Use> named(List<Use> uses, String term) {
        return uses.stream().filter(use -> use.term().equals(term)).toList();
    }

    private static Agreement agreement(String name, String raw) {
        return new Agreement("test", List.of(Normaliser.normalise(name, raw)));
    }

    private static List<Use> uses(Agreement agreement) {
        SourceFile cover = agreement.files().stream().filter(SourceFile::coverPage).findFirst().orElse(null);
        List<Definition> definitions = DefinitionFinder.find(agreement, ClauseIndex.build(agreement),
                cover == null ? List.of() : CoverPage.fields(cover));
        return UseFinder.find(agreement, definitions);
    }

    /** The normalised text under each use. */
    private static List<String> written(Agreement agreement, List<Use> uses) {
        return uses.stream().map(use -> agreement.files().stream().filter(file -> file.name().equals(use.file()))
                .findFirst().orElseThrow().text().substring(use.offset(), use.offset() + use.length())).toList();
    }
}
