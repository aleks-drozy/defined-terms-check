package terms.check;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import terms.check.Phrases.Phrase;
import terms.read.SourceFile;
import terms.structure.CoverPage;
import terms.structure.Sentences;

/**
 * UNDEFINED, as USER_GUIDE.md says (steps 5 and 6 of the phrase rule): a candidate phrase with two or more counted
 * uses across the agreement that is neither a defined term (same capitals) nor on the stop list. One finding per
 * phrase, at its first counted use in reading order. Phrases cuts the candidates out of the text.
 */
public final class UndefinedCheck implements Check {

    /** A counted use: the file it is in and the candidate as cut there. */
    private record CountedUse(String file, Phrase phrase) {
    }

    @Override
    public List<Finding> run(ReviewInput input) {
        // Each phrase with its counted uses in reading order: files in name order, then position.
        Map<String, List<CountedUse>> uses = new LinkedHashMap<>();
        for (SourceFile file : input.agreement().files()) {
            for (Phrase phrase : Phrases.cut(file.text())) {
                if (counts(input, file, phrase)) {
                    List<CountedUse> counted = uses.computeIfAbsent(phrase.text(), text -> new ArrayList<>());
                    counted.add(new CountedUse(file.name(), phrase));
                }
            }
        }
        List<Finding> findings = new ArrayList<>();
        for (List<CountedUse> counted : uses.values()) {
            Phrase first = counted.get(0).phrase();
            boolean defined = input.definitions().stream()
                    .anyMatch(definition -> definition.term().equals(first.text()));
            if (counted.size() >= 2 && !defined && !StopList.contains(first.words())) {
                findings.add(input.finding(IssueCode.UNDEFINED, Severity.WARN, counted.get(0).file(), first.start(),
                        first.end(), first.text(), counted.size() + " counted uses and no definition"));
            }
        }
        return findings;
    }

    /**
     * Step 5: a use counts unless it is in the signature table, its first word starts a sentence, it is on a heading
     * line, or it lies inside a definition (a quoted term, or a field's own heading or label name).
     */
    private static boolean counts(ReviewInput input, SourceFile file, Phrase phrase) {
        String text = file.text();
        int start = phrase.start();
        boolean inDefinition = input.definitions().stream().anyMatch(definition -> definition.file().equals(file.name())
                && start >= definition.offset() && phrase.end() <= definition.offset() + definition.term().length());
        return !inDefinition && !CoverPage.inSignatureTable(file, start) && !Sentences.startsSentence(text, start)
                && !Sentences.onHeadingLine(text, start);
    }
}
