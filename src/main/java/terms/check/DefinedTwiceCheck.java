package terms.check;

import java.util.ArrayList;
import java.util.List;
import terms.define.Definition;
import terms.define.Pattern;
import terms.structure.CoverField;
import terms.structure.Lines;

/**
 * DEFINED_TWICE, as USER_GUIDE.md says: one finding at each definition after the first of the same term, compared
 * ignoring capitals, in reading order. ERROR when an earlier one is in the same file, otherwise WARN. Label: fields
 * under different headings, such as Name under Party 1 and under Party 2, are different fields.
 */
public final class DefinedTwiceCheck implements Check {

    @Override
    public List<Finding> run(ReviewInput input) {
        List<Definition> all = input.definitions();
        List<Finding> findings = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            Definition later = all.get(i);
            Definition first = earlier(input, i, null);
            Definition sameFile = earlier(input, i, later.file());
            if (first != null) {
                Severity severity = sameFile != null ? Severity.ERROR : Severity.WARN;
                Definition shown = sameFile != null ? sameFile : first;
                String capitals = shown.term().equals(later.term()) ? "" : " with other capitals";
                String detail = sameFile != null
                        ? "defined again" + capitals + " in this file; the first definition here is at " + shown.where()
                        : "check they agree: also defined" + capitals + " in " + shown.file() + " at " + shown.where();
                findings.add(input.finding(IssueCode.DEFINED_TWICE, severity, later.file(), later.offset(),
                        later.offset() + later.term().length(), later.term(), detail));
            }
        }
        return findings;
    }

    /** The first definition before index i of the same term, in the given file, or in any file when file is null. */
    private static Definition earlier(ReviewInput input, int i, String file) {
        Definition later = input.definitions().get(i);
        for (int j = 0; j < i; j++) {
            Definition before = input.definitions().get(j);
            if (before.term().equalsIgnoreCase(later.term()) && (file == null || before.file().equals(file))
                    && sameHeading(input, before, later)) {
                return before;
            }
        }
        return null;
    }

    /** False only for two Label: fields under different headings, such as Name under Party 1 and under Party 2. */
    private static boolean sameHeading(ReviewInput input, Definition one, Definition other) {
        String first = heading(input, one);
        String second = heading(input, other);
        return first.isEmpty() || second.isEmpty() || first.equals(second);
    }

    /** The heading field a Label: field sits under, or "" for any other definition. A label starts its line. */
    private static String heading(ReviewInput input, Definition definition) {
        String text = input.file(definition.file()).text();
        String heading = "";
        boolean coverField = definition.pattern() == Pattern.COVER_FIELD;
        if (coverField && Lines.start(text, definition.offset()) == definition.offset()) {
            for (CoverField field : input.fields()) {
                if (Lines.start(text, field.offset()) != field.offset() && field.offset() < definition.offset()) {
                    heading = field.name();
                }
            }
        }
        return heading;
    }
}
