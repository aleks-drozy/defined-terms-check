package terms.structure;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import terms.read.SourceFile;

/** Cover page fields, option groups and the signature table, as USER_GUIDE.md "Structure" defines them. */
public final class CoverPage {

    /** One to four capitalised words at the start of a line, followed directly by a colon. */
    private static final Pattern LABEL = Pattern.compile(
            "^(\\p{Lu}[\\p{L}\\p{N}'-]{0,40}(?: \\p{Lu}[\\p{L}\\p{N}'-]{0,40}){0,3}):");

    private CoverPage() {
    }

    /**
     * The heading and Label: fields of a cover page in position order. A body document has none. A heading name of
     * more than 60 characters, the longest a quoted term may be, makes no field.
     */
    public static List<CoverField> fields(SourceFile file) {
        if (!file.coverPage()) {
            return List.of();
        }
        List<OpenField> fields = new ArrayList<>();
        String text = file.text();
        int table = tableStart(file);
        OpenField heading = null;
        OpenField label = null;
        // One line per pass, so number is the line number of start.
        for (int start = 0, number = 1; start <= text.length(); start = Lines.end(text, start) + 1, number++) {
            String line = text.substring(start, Lines.end(text, start));
            int level = Lines.headingLevel(line);
            if (level > 0) {
                String name = line.substring(level + 1).trim();
                boolean field = level == 3 && !name.isEmpty() && name.length() <= 60;
                heading = field ? new OpenField(name, start + line.indexOf(name, level + 1), number) : null;
                label = null;
                if (heading != null) {
                    fields.add(heading);
                }
                continue;
            }
            if (heading == null) {
                continue;
            }
            // A section has Label: fields only when its first line of text is one, named other than the heading.
            Matcher labelName = LABEL.matcher(line);
            boolean labelLine = labelName.find() && !labelName.group(1).equals(heading.name)
                    && (heading.labelled || !heading.seenText);
            if (inSignatureTable(text, table, start)) {
                heading.valueEnded = true;
                label = null;
            } else if (labelLine) {
                label = new OpenField(labelName.group(1), start, number);
                label.addValue(line.substring(labelName.end()));
                fields.add(label);
            } else if (label != null) {
                label.addValue(line);
            }
            heading.labelled = heading.labelled || labelLine;
            heading.seenText = heading.seenText || !line.isBlank();
            heading.addValue(line);
            // A heading's option groups are the checkbox lines before its first label; later ones go to the label.
            OpenField target = heading;
            if (label != null) {
                heading.inGroup = false;
                target = label;
            }
            target.addOption(line, start);
        }
        return fields.stream().map(open -> new CoverField(open.name, open.value.toString(), open.offset, open.line,
                open.groups)).toList();
    }

    /** True on a line of the signature table: a cover page line that starts with | after the last level-3 heading. */
    public static boolean inSignatureTable(SourceFile file, int offset) {
        return inSignatureTable(file.text(), tableStart(file), offset);
    }

    /**
     * The same, for a caller that asks about many positions of one file and so finds tableStart once: the file is
     * then searched once, not once for every position.
     */
    public static boolean inSignatureTable(String text, int tableStart, int offset) {
        return offset >= tableStart && text.startsWith("|", Lines.start(text, offset));
    }

    /**
     * Where the signature table may start: the start of the last line of a cover page that starts "### " (0 when
     * there is none), as only a line feed ends a line. A body document has no signature table.
     */
    public static int tableStart(SourceFile file) {
        return file.coverPage() ? file.text().lastIndexOf("\n### ") + 1 : Integer.MAX_VALUE;
    }

    /** A field while its section is read: its value so far and its option groups. */
    private static final class OpenField {
        private final String name;
        private final int offset;
        private final int line;
        private final StringBuilder value = new StringBuilder();
        private final List<OptionGroup> groups = new ArrayList<>();
        private boolean valueEnded;
        private boolean inGroup;
        private boolean seenText;
        private boolean labelled;

        OpenField(String name, int offset, int line) {
            this.name = name;
            this.offset = offset;
            this.line = line;
        }

        void addValue(String text) {
            String trimmed = text.trim();
            if (!valueEnded && !trimmed.isEmpty()) {
                value.append(value.length() > 0 ? " " : "").append(trimmed);
            }
        }

        /** A checkbox line joins the open option group or starts one; a blank line is passed over; others end it. */
        void addOption(String line, int start) {
            if (line.isBlank()) {
                return;
            }
            boolean box = line.startsWith("- [ ]") || line.startsWith("- [x]") || line.startsWith("- [X]");
            int tick = box && line.charAt(3) != ' ' ? 1 : 0;
            if (box && inGroup) {
                OptionGroup open = groups.remove(groups.size() - 1);
                groups.add(new OptionGroup(open.boxes() + 1, open.ticked() + tick, open.offset()));
            } else if (box) {
                groups.add(new OptionGroup(1, tick, start));
            }
            inGroup = box;
        }
    }
}
