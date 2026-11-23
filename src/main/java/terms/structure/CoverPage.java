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
    private static final Pattern FIELD_HEADING = Pattern.compile("^### ", Pattern.MULTILINE);

    private CoverPage() {
    }

    /** The heading and Label: fields of a cover page in position order. A body document has none. */
    public static List<CoverField> fields(SourceFile file) {
        if (!file.coverPage()) {
            return List.of();
        }
        List<OpenField> fields = new ArrayList<>();
        String text = file.text();
        OpenField heading = null;
        OpenField label = null;
        for (int start = 0; start <= text.length(); start = Lines.end(text, start) + 1) {
            String line = text.substring(start, Lines.end(text, start));
            int level = Lines.headingLevel(line);
            if (level > 0) {
                String name = line.substring(level + 1).trim();
                boolean field = level == 3 && !name.isEmpty();
                heading = field ? new OpenField(name, start + line.indexOf(name, level + 1), text) : null;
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
            if (inSignatureTable(file, start)) {
                heading.valueEnded = true;
                label = null;
            } else if (labelLine) {
                label = new OpenField(labelName.group(1), start, text);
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
        if (!file.coverPage()) {
            return false;
        }
        String text = file.text();
        int lineStart = Lines.start(text, offset);
        return text.startsWith("|", lineStart) && !FIELD_HEADING.matcher(text).region(lineStart, text.length()).find();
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

        OpenField(String name, int offset, String text) {
            this.name = name;
            this.offset = offset;
            this.line = Lines.number(text, offset);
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
