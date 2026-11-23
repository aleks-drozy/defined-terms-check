package terms.structure;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class SentencesTest {

    @Test
    void theFirstWordOnALineStartsASentenceAfterAnyMarks() {
        List<String> texts = List.of("Word here", "### Word", "- Word", "* Word", "1. Word", "2.1 Word", "10.2. Word",
                "(a) Word", "- [x] Word", "- [ ]   Word", "\"Word\" means", "x y\n  Word");
        for (String text : texts) {
            assertTrue(starts(text), text);
        }
    }

    @Test
    void otherWordsDoNotStartASentence() {
        List<String> texts = List.of("the Word", "End.Word", "a, Word", "5 Word", "(b) x Word", "\"End.\" Word",
                "under Section 2(a) Word", "x\n- [x] y Word");
        for (String text : texts) {
            assertFalse(starts(text), text);
        }
    }

    private static boolean starts(String text) {
        return Sentences.startsSentence(text, text.lastIndexOf("Word"));
    }
}
