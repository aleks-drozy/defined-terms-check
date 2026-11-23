package terms.check;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import terms.check.Phrases.Phrase;
import terms.read.Agreement;
import terms.read.Normaliser;

/** The UNDEFINED phrase rule of USER_GUIDE.md, step by step, on small texts. */
class UndefinedPhraseTest {

    @Test
    void aPossessiveIsReadWithoutItsTrailingApostrophe() {
        String text = "the Receiving Party's notice and the Disclosing Parties' notice";
        assertEquals(List.of("Receiving Party", "Disclosing Parties"), texts(text));
        assertEquals(text.indexOf("'s"), Phrases.cut(text).get(0).end());
        assertEquals(List.of("UNDEFINED|terms.md|top|Escrow Agent"),
                keys("Notices go to the Escrow Agent's office and copies to the Escrow Agent.\n"));
    }

    @Test
    void aRunEndsAtPunctuationANumberALineFeedAndAWordThatIsNotCapitalisedOrLinking() {
        String text = "the Data Room, Escrow Agent; Data Room 2 Escrow Agent\n"
                + "Data Room or Escrow Agent & Data/Room";
        // Data/Room is two single words, so no candidate.
        assertEquals(List.of("Data Room", "Escrow Agent", "Data Room", "Escrow Agent", "Data Room", "Escrow Agent"),
                texts(text));
        assertEquals(List.of("Data Room and Escrow Agent"), texts("a Data Room and Escrow Agent"));
    }

    @Test
    void linkingWordsAreTrimmedFromBothEndsAndKeptInside() {
        assertEquals(List.of("Receiving Party", "Term of Confidentiality"),
                texts("of the Receiving Party to, The Term of Confidentiality and, in the to"));
    }

    @Test
    void aRunOfMoreThanFiveWordsIsSplitAtEveryLinkingWordAndASingleWordIsNeverACandidate() {
        assertEquals(List.of("Confidential Information", "Disclosing Party"),
                texts("Confidential Information of the Disclosing Party"));
        assertEquals(List.of("Confidential Information", "Disclosing Party"),
                texts("Return of Confidential Information to the Disclosing Party"));
        assertEquals(List.of("One Two Three Four Five"), texts("One Two Three Four Five, One Two Three Four Five Six"));
        assertEquals(List.of(), texts("a Party"));
        // The finding needs the split: unsplit, the six-word run would be dropped and nothing would fire.
        assertEquals(List.of("UNDEFINED|terms.md|top|Confidential Information",
                "UNDEFINED|terms.md|top|Disclosing Party"), keys("files of the Confidential Information of the "
                + "Disclosing Party go back, as does other Confidential Information of the Disclosing Party.\n"));
    }

    @Test
    void aDefinedTermWithAPossessiveAndDefinedTermsJoinedByALinkingWordCountAsDefined() {
        assertEquals(List.of(), keys("its knowledge (\"Seller's Knowledge\"). It is Seller's Knowledge, not Seller's "
                + "Knowledge.\n"));
        assertEquals(List.of(), keys("one (\"Disclosing Party\"), other (\"Receiving Party\"). Notices to the "
                + "Disclosing Party and Receiving Party, costs to the Disclosing Party and Receiving Party.\n"));
    }

    @Test
    void aSentenceStartIsNotCountedButACandidateAfterATrimmedLinkingWordIs() {
        assertEquals(List.of(), keys("Escrow Agent holds it. Escrow Agent keeps it: Escrow Agent signs.\n"
                + "- Escrow Agent."));
        assertEquals(List.of("UNDEFINED|terms.md|top|Escrow Agent"),
                keys("The Escrow Agent holds it and the Escrow Agent pays.\n"));
    }

    @Test
    void aHeadingLineIsNotCounted() {
        assertEquals(List.of(), keys("## Data Room\n\nFiles go in the Data Room.\n"));
        assertEquals(List.of("2 counted uses and no definition"), findings("## Data Room\n\n"
                + "Files go in the Data Room and stay in the Data Room.\n").stream().map(Finding::detail).toList());
    }

    @Test
    void aPhraseOnTheStopListIsNeverReported() {
        String text = "it is in the Annex A list, then the Annex A form, after the Board Meeting in May, then the "
                + "Board Meeting in May.\n";
        assertEquals(List.of("Annex A", "Annex A", "Board Meeting in May", "Board Meeting in May"), texts(text));
        assertEquals(List.of(), keys(text));
    }

    @Test
    void firesOnceAtTheFirstCountedUseAndPointsAtTheRawText() {
        String raw = "4. **Sharing**. The parties will share files in the Data Room.\n\n"
                + "7. **Removal**. Each party will remove them from the Data Room.\n";
        List<Finding> found = findings(raw);
        assertEquals(List.of("UNDEFINED|terms.md|cl 4|Data Room"), found.stream().map(Finding::key).toList());
        assertEquals(Severity.WARN, found.get(0).severity());
        assertEquals(raw.indexOf("Data Room"), found.get(0).offset());
        assertEquals(9, found.get(0).length());
    }

    @Test
    void aDefinedTermAUseInsideADefinitionAndOtherCapitalsGiveNoFinding() {
        String defined = "files sit in a room (the \"Data Room\") and stay in the Data Room or the Data Room.";
        assertEquals(List.of(), keys(defined));
        String inside = "files go to the Disclosing Party (the \"Notice of Breach to the Disclosing Party\").\n";
        assertEquals(List.of("Disclosing Party", "Disclosing Party"), texts(inside));
        assertEquals(List.of(), keys(inside));
        assertEquals(List.of(), keys("files go in the DATA ROOM and then the Data Room.\n"));
    }

    private static List<String> texts(String text) {
        return Phrases.cut(text).stream().map(Phrase::text).toList();
    }

    /** The UNDEFINED findings of a one-file agreement whose body document holds the text. */
    private static List<Finding> findings(String terms) {
        Agreement agreement = new Agreement("test", List.of(Normaliser.normalise("terms.md", terms)));
        return Checker.review(agreement).findingsOf(IssueCode.UNDEFINED);
    }

    private static List<String> keys(String terms) {
        return findings(terms).stream().map(Finding::key).toList();
    }
}
