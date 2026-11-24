package terms.check;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import terms.structure.Sentences;

/**
 * Steps 1 to 4 of the UNDEFINED phrase rule in USER_GUIDE.md: cuts the candidate phrases out of a normalised text.
 * Which of them count (steps 5 and 6) is for UndefinedCheck to decide.
 */
public final class Phrases {

    /** Step 1: a word is a run of letters, digits, apostrophes and hyphens. */
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{Nd}'-]+");
    /** Linking words may sit inside a phrase. They are matched in any case. */
    private static final List<String> LINKING = List.of("of", "and", "the", "to", "for", "in");
    private static final int MAX_WORDS = 5;

    /**
     * One candidate: its words joined by single spaces, its span from its first to its last word, its line start,
     * and where the first word of its line starts (Sentences.firstWord).
     */
    public record Phrase(String text, List<String> words, int start, int end, int lineStart, int firstWord) {
    }

    /** One word with any trailing 's or ' dropped, where it starts, and its line start and line's first word. */
    private record Word(String text, int start, int lineStart, int firstWord) {

        boolean linking() {
            return LINKING.stream().anyMatch(text::equalsIgnoreCase);
        }

        boolean capitalised() {
            return !text.isEmpty() && Character.isUpperCase(text.charAt(0));
        }
    }

    private Phrases() {
    }

    /**
     * Step 2 and the rest: every candidate in the text, in position order. A run of capitalised and linking words
     * ends when anything other than spaces comes between two words (a line feed included) and at a word that is
     * neither capitalised nor linking.
     */
    public static List<Phrase> cut(String text) {
        List<Phrase> phrases = new ArrayList<>();
        List<Word> run = new ArrayList<>();
        Matcher match = WORD.matcher(text);
        int previousEnd = 0;
        int lineStart = 0;
        int firstWord = Sentences.firstWord(text, 0);
        while (match.find()) {
            // The line start and its first word are found once per line, so a long line is read once.
            String gap = text.substring(previousEnd, match.start());
            if (gap.indexOf('\n') >= 0) {
                lineStart = previousEnd + gap.lastIndexOf('\n') + 1;
                firstWord = Sentences.firstWord(text, lineStart);
            }
            // Step 1: a trailing 's or ' is dropped before anything else, so Party's is read as Party.
            Word word = new Word(match.group().replaceFirst("'s?$", ""), match.start(), lineStart, firstWord);
            boolean joins = word.capitalised() || word.linking();
            boolean onlySpaces = gap.replace(" ", "").isEmpty();
            if (!joins || !onlySpaces) {
                endRun(run, phrases);
            }
            if (joins) {
                run.add(word);
            }
            previousEnd = match.end();
        }
        endRun(run, phrases);
        return phrases;
    }

    /**
     * Steps 3 and 4: drops the linking words at both ends of the run, then keeps it as one candidate or, when it is
     * longer than five words, keeps each part between its linking words. Empties the run.
     */
    private static void endRun(List<Word> run, List<Phrase> phrases) {
        int first = 0;
        int last = run.size() - 1;
        while (first <= last && run.get(first).linking()) {
            first++;
        }
        while (last >= first && run.get(last).linking()) {
            last--;
        }
        List<Word> trimmed = run.subList(first, last + 1);
        if (trimmed.size() <= MAX_WORDS) {
            addCandidate(trimmed, phrases);
        } else {
            int partStart = 0;
            for (int w = 0; w <= trimmed.size(); w++) {
                if (w == trimmed.size() || trimmed.get(w).linking()) {
                    addCandidate(trimmed.subList(partStart, w), phrases);
                    partStart = w + 1;
                }
            }
        }
        run.clear();
    }

    /** Step 4: two to five words make a candidate; a single word never does. */
    private static void addCandidate(List<Word> words, List<Phrase> phrases) {
        if (words.size() >= 2 && words.size() <= MAX_WORDS) {
            List<String> texts = words.stream().map(Word::text).toList();
            Word last = words.get(words.size() - 1);
            int end = last.start() + last.text().length();
            Word first = words.get(0);
            phrases.add(new Phrase(String.join(" ", texts), texts, first.start(), end, first.lineStart(),
                    first.firstWord()));
        }
    }
}
