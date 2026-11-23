package terms.structure;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Sentence starts and heading lines, as USER_GUIDE.md "Headings and sentence starts" defines them. */
public final class Sentences {

    /** List markers and checkbox marks that hold a letter or digit: "5.", "2.1", "(a)", "[x]". */
    private static final Pattern MARKER = Pattern.compile("\\d{1,4}\\.(?:\\d{1,4}\\.?)?|\\([a-z]\\)|\\[[xX ]\\]");

    private Sentences() {
    }

    /** True when the word starting at wordStart starts a sentence. */
    public static boolean startsSentence(String text, int wordStart) {
        return afterFullStop(text, wordStart) || firstOnLine(text, wordStart);
    }

    /** True when the position is on a heading line: one to six # and a space at the start of the line. */
    public static boolean onHeadingLine(String text, int offset) {
        int start = Lines.start(text, offset);
        return Lines.headingLevel(text.substring(start, Lines.end(text, start))) > 0;
    }

    /** The nearest character before the word that is not a space is . ? ! or :, with at least one space between. */
    private static boolean afterFullStop(String text, int wordStart) {
        int i = wordStart - 1;
        while (i >= 0 && text.charAt(i) == ' ') {
            i--;
        }
        return i >= 0 && i < wordStart - 1 && ".?!:".indexOf(text.charAt(i)) >= 0;
    }

    /** No letter or digit comes before the word on its line, apart from those inside markers. */
    private static boolean firstOnLine(String text, int wordStart) {
        int i = Lines.start(text, wordStart);
        while (i < wordStart) {
            Matcher marker = MARKER.matcher(text).region(i, wordStart);
            if (marker.lookingAt()) {
                i = marker.end();
            } else if (Character.isLetterOrDigit(text.charAt(i))) {
                return false;
            } else {
                i++;
            }
        }
        return true;
    }
}
