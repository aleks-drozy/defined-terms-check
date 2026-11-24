package terms.structure;

import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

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

    /** The start of every line of the text, in order: 0, then the position after each line feed. Read once. */
    public static int[] starts(String text) {
        IntStream feeds = IntStream.range(0, text.length()).filter(i -> text.charAt(i) == '\n').map(i -> i + 1);
        return IntStream.concat(IntStream.of(0), feeds).toArray();
    }

    /** The line number of the position, counting from 1, by binary search in the line starts of its text. */
    public static int number(int[] starts, int offset) {
        int index = Arrays.binarySearch(starts, offset);
        return index >= 0 ? index + 1 : -index - 1;
    }

    /** The heading level of a line: one to six # followed by a space. 0 when the line is not a heading. */
    public static int headingLevel(String line) {
        Matcher heading = HEADING.matcher(line);
        return heading.lookingAt() ? heading.group(1).length() : 0;
    }
}
