package terms.structure;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Line positions in a normalised text. Lines end at a line feed; positions are text positions. */
public final class Lines {

    private static final Pattern HEADING = Pattern.compile("(#{1,6}) ");

    private Lines() {
    }

    /** The start of the line that holds the position. */
    public static int start(String text, int offset) {
        return text.lastIndexOf('\n', offset - 1) + 1;
    }

    /** The end of the line that holds the position, before its line feed. */
    public static int end(String text, int offset) {
        int lineFeed = text.indexOf('\n', offset);
        return lineFeed < 0 ? text.length() : lineFeed;
    }

    /** The line number of the position, counting from 1: one more than the line feeds before it. */
    public static int number(String text, int offset) {
        return (int) text.substring(0, offset).chars().filter(c -> c == '\n').count() + 1;
    }

    /** The heading level of a line: one to six # followed by a space. 0 when the line is not a heading. */
    public static int headingLevel(String line) {
        Matcher heading = HEADING.matcher(line);
        return heading.lookingAt() ? heading.group(1).length() : 0;
    }
}
