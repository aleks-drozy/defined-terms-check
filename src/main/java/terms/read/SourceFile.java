package terms.read;

import java.util.List;

/**
 * One file of an agreement. Every check reads {@code text}, the normalised text. {@code rawOffset[i]} is the
 * position in {@code raw} of text position i. The array has text.length() + 1 entries and the last one is
 * raw.length(), so an end position maps too. Link offsets are positions in {@code text}.
 */
public record SourceFile(String name, boolean coverPage, String raw, String text, int[] rawOffset,
        List<CoverLink> links) {

    /**
     * The raw position just after the text that ends at textEnd. Unlike rawOffset[textEnd], it leaves out markup
     * removed after that text, such as the closing bold marker of a defined term.
     */
    public int rawEnd(int textEnd) {
        if (textEnd == 0) {
            return rawOffset[0];
        }
        return rawOffset[textEnd - 1] + 1;
    }
}
