package terms.read;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/** Normalises a draft in memory as USER_GUIDE.md "What it reads" says, keeping a map back to the raw text. */
public final class Normaliser {

    /** A byte order mark, which some Windows editors write at the start of a UTF-8 file. */
    private static final char BOM = 0xFEFF;
    /** An HTML tag: < or </, a known lower-case tag name, then a space, / or >. Other angle-bracket text is kept. */
    private static final Pattern TAG = Pattern.compile("</?(?:a|b|br|code|div|em|h[1-6]|hr|i|img|label|li|ol|p|pre"
            + "|s|script|small|span|strong|style|sub|sup|table|tbody|td|th|thead|tr|u|ul)[ />]");
    private static final String LINK_OPEN = "<span class=\"coverpage_link\">";
    private static final String LABEL_OPEN = "<label>";
    private static final String LABEL_CLOSE = "</label>";

    private Normaliser() {
    }

    /** Normalises text that has no file name. It is read as a body document. */
    public static SourceFile normalise(String raw) {
        return normalise("", raw);
    }

    /** Normalises one file. A name that starts with cover-page marks the cover page. */
    public static SourceFile normalise(String name, String raw) {
        StringBuilder text = new StringBuilder();
        int[] offsets = new int[raw.length() + 1];
        List<CoverLink> links = new ArrayList<>();
        int linkStart = -1;
        int i = 0;
        while (i < raw.length()) {
            int labelEnd = labelEnd(raw, i);
            int tagEnd = tagEnd(raw, i);
            if (labelEnd > 0) {
                i = labelEnd;
            } else if (tagEnd > 0) {
                String tag = raw.substring(i, tagEnd);
                if (tag.equals(LINK_OPEN)) {
                    linkStart = text.length();
                } else if (tag.equals("</span>") && linkStart >= 0) {
                    links.add(new CoverLink(text.substring(linkStart), linkStart));
                    linkStart = -1;
                }
                i = tagEnd;
            } else if (i == 0 && raw.charAt(0) == BOM) {
                i++;
            } else if (raw.startsWith("**", i)) {
                i += 2;
            } else {
                offsets[text.length()] = i;
                text.append(plain(raw.charAt(i)));
                i++;
            }
        }
        offsets[text.length()] = raw.length();
        int[] rawOffset = Arrays.copyOf(offsets, text.length() + 1);
        boolean cover = name.regionMatches(true, 0, "cover-page", 0, "cover-page".length());
        return new SourceFile(name, cover, raw, text.toString(), rawOffset, List.copyOf(links));
    }

    /** The position after a label and its text, when a label opens at i and closes on the same line; else -1. */
    private static int labelEnd(String raw, int i) {
        int close = raw.startsWith(LABEL_OPEN, i) ? raw.indexOf(LABEL_CLOSE, i, lineEnd(raw, i)) : -1;
        return close < 0 ? -1 : close + LABEL_CLOSE.length();
    }

    /** The position after an HTML tag at i, up to the next > on the line; else -1. */
    private static int tagEnd(String raw, int i) {
        boolean opens = raw.charAt(i) == '<' && TAG.matcher(raw).region(i, raw.length()).lookingAt();
        int close = opens ? raw.indexOf('>', i, lineEnd(raw, i)) : -1;
        return close < 0 ? -1 : close + 1;
    }

    private static int lineEnd(String raw, int i) {
        int newline = raw.indexOf('\n', i);
        return newline < 0 ? raw.length() : newline;
    }

    private static char plain(char c) {
        return switch (c) {
            case '\u201C', '\u201D' -> '"';
            case '\u2018', '\u2019' -> '\'';
            case '\u00A0' -> ' ';
            default -> c;
        };
    }
}
