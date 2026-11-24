package terms.check;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import terms.check.Phrases.Phrase;
import terms.define.Definition;
import terms.read.SourceFile;
import terms.structure.CoverPage;
import terms.structure.Sentences;

/**
 * UNDEFINED, as USER_GUIDE.md says (steps 5 and 6 of the phrase rule): a candidate phrase with two or more counted
 * uses across the agreement that is neither a defined term (same capitals) nor on the stop list. One finding per
 * phrase, at its first counted use in reading order. Phrases cuts the candidates out of the text.
 */
public final class UndefinedCheck implements Check {

    /** The linking words between the parts of a phrase such as "Disclosing Party and Receiving Party". */
    private static final Pattern LINKED = Pattern.compile("(?: (?i:of|and|the|to|for|in))+ ");

    /** A counted use: the file it is in and the candidate as cut there. */
    private record CountedUse(String file, Phrase phrase) {
    }

    @Override
    public List<Finding> run(ReviewInput input) {
        // Each phrase with its counted uses in reading order: files in name order, then position.
        Map<String, List<CountedUse>> countedByPhrase = new LinkedHashMap<>();
        for (SourceFile file : input.agreement().files()) {
            int table = CoverPage.tableStart(file);
            for (Phrase phrase : Phrases.cut(file.text())) {
                if (counts(input, file, table, phrase)) {
                    countedByPhrase.computeIfAbsent(phrase.text(), text -> new ArrayList<>())
                            .add(new CountedUse(file.name(), phrase));
                }
            }
        }
        // Defined terms read by the word rule of step 1, so "Seller's Knowledge" is compared as "Seller Knowledge".
        List<String> defined = new ArrayList<>();
        for (Definition definition : input.definitions()) {
            defined.add(definition.term().replaceAll("'s?(?= |$)", ""));
        }
        List<Finding> findings = new ArrayList<>();
        for (List<CountedUse> counted : countedByPhrase.values()) {
            Phrase first = counted.get(0).phrase();
            if (counted.size() >= 2 && !isDefined(first.text(), defined) && !StopList.contains(first.words())) {
                findings.add(input.finding(IssueCode.UNDEFINED, Severity.WARN, counted.get(0).file(), first.start(),
                        first.end(), first.text(), counted.size() + " counted uses and no definition"));
            }
        }
        return findings;
    }

    /** True when the phrase is a defined term, or each of its parts between linking words is one. */
    private static boolean isDefined(String phrase, List<String> defined) {
        if (defined.contains(phrase)) {
            return true;
        }
        for (String part : LINKED.split(phrase)) {
            if (!defined.contains(part)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Step 5: a use counts unless it lies inside a definition, it is in the signature table, its first word starts
     * a sentence, or it is on a heading line.
     */
    private static boolean counts(ReviewInput input, SourceFile file, int table, Phrase phrase) {
        String text = file.text();
        return !insideDefinition(input, file, phrase)
                && !CoverPage.inSignatureTable(text, table, phrase.start())
                && !Sentences.startsSentence(text, phrase.start(), phrase.firstWord())
                && !Sentences.headingAt(text, phrase.lineStart());
    }

    /** True when the phrase lies within a definition's term in its file: a quoted term, or a field's own name. */
    private static boolean insideDefinition(ReviewInput input, SourceFile file, Phrase phrase) {
        for (Definition definition : input.definitions()) {
            int end = definition.offset() + definition.term().length();
            if (definition.file().equals(file.name()) && phrase.start() >= definition.offset() && phrase.end() <= end) {
                return true;
            }
        }
        return false;
    }
}
