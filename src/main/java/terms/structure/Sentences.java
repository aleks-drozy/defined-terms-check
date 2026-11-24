package terms.structure;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Sentence starts and heading lines, as USER_GUIDE.md "Headings and sentence starts" defines them. */
public final class Sentences {

    /** List markers and checkbox marks that hold a letter or digit: "5.", "2.1", "(a)", "[x]". */
    private static final Pattern MARKER = Pattern.compile("\\d{1,4}\\.(?:\\d{1,4}\\.?)?|\\([a-z]\\)|\\[[xX ]\\]");
    /** "###### " is the longest heading start, so a heading test reads no more of a line than this. */
    private static final int HEADING_START = 7;

    private Sentences() {
    }

    /** True when the word starting at wordStart starts a sentence. */
    public static boolean startsSentence(String text, int wordStart) {
        return startsSentence(text, wordStart, firstWord(text, Lines.start(text, wordStart)));
    }

    /**
     * The same, for a caller that already knows where the first word of the line starts (firstWord below), so a
     * line with many words is read once rather than once for every word.
     */
    public static boolean startsSentence(String text, int wordStart, int firstWord) {
        return afterSentenceMark(text, wordStart) || wordStart <= firstWord;
    }

    /** True when the position is on a heading line: one to six # and a space at the start of the line. */
    public static boolean onHeadingLine(String text, int offset) {
        return headingAt(text, Lines.start(text, offset));
    }

    /** True when the line that starts at lineStart is a heading line. Only the start of the line is read. */
    public static boolean headingAt(String text, int lineStart) {
        return Lines.headingLevel(text.substring(lineStart, Math.min(text.length(), lineStart + HEADING_START))) > 0;
    }

    /** The nearest character before the word that is not a space is one of . ? ! :, with at least one space between. */
    private static boolean afterSentenceMark(String text, int wordStart) {
        int i = wordStart - 1;
        while (i >= 0 && text.charAt(i) == ' ') {
            i--;
        }
        return i >= 0 && i < wordStart - 1 && ".?!:".indexOf(text.charAt(i)) >= 0;
    }

    /**
     * The first letter or digit on the line that starts at lineStart, apart from those inside markers, or the line
     * end when there is none. A word that starts there or before it is the first on its line. One matcher is reused.
     */
    public static int firstWord(String text, int lineStart) {
        Matcher marker = MARKER.matcher(text);
        int end = Lines.end(text, lineStart);
        int i = lineStart;
        while (i < end) {
            if (marker.region(i, end).lookingAt()) {
                i = marker.end();
            } else if (Character.isLetterOrDigit(text.charAt(i))) {
                return i;
            } else {
                i++;
            }
        }
        return end;
    }
}
