package terms.check;

import java.util.ArrayList;
import java.util.List;
import terms.read.SourceFile;
import terms.structure.CoverField;
import terms.structure.CoverPage;
import terms.structure.Lines;
import terms.structure.OptionGroup;

/**
 * BLANK, as USER_GUIDE.md says, outside the signature table: square-bracket text that is not a Markdown link or a
 * checkbox (rule 1), a cover page field with no value (rule 2), and an option group with no box or more than one box
 * ticked (rule 3).
 */
public final class BlankCheck implements Check {

    @Override
    public List<Finding> run(ReviewInput input) {
        List<Finding> findings = new ArrayList<>();
        for (SourceFile file : input.agreement().files()) {
            findings.addAll(brackets(input, file));
            if (file.coverPage()) {
                findings.addAll(fields(input, file));
            }
        }
        return findings;
    }

    /** Rule 1. A [ opens a bracket and the next ] on the same line closes it; a [ inside an open bracket is text. */
    private static List<Finding> brackets(ReviewInput input, SourceFile file) {
        String text = file.text();
        List<Finding> findings = new ArrayList<>();
        int open = -1;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\n') {
                open = -1;
            } else if (c == '[' && open < 0) {
                open = i;
            } else if (c == ']' && open >= 0) {
                String bracket = text.substring(open, i + 1);
                boolean link = text.startsWith("(", i + 1);
                boolean checkbox = bracket.equals("[x]") || bracket.equals("[X]") || bracket.equals("[ ]");
                if (!link && !checkbox && !CoverPage.inSignatureTable(file, open)) {
                    findings.add(input.finding(IssueCode.BLANK, Severity.ERROR, file.name(), open, i + 1, bracket,
                            "bracketed text left unfilled"));
                }
                open = -1;
            }
        }
        return findings;
    }

    /** Rules 2 and 3. A field's finding covers its name; an option group's covers its checkbox lines. */
    private static List<Finding> fields(ReviewInput input, SourceFile cover) {
        List<Finding> findings = new ArrayList<>();
        for (CoverField field : input.fields()) {
            String name = field.name();
            if (field.value().isEmpty()) {
                findings.add(input.finding(IssueCode.BLANK, Severity.ERROR, cover.name(), field.offset(),
                        field.offset() + name.length(), name, "the cover page field has no value"));
            }
            for (OptionGroup group : field.groups()) {
                if (group.ticked() != 1) {
                    findings.add(input.finding(IssueCode.BLANK, Severity.ERROR, cover.name(), group.offset(),
                            groupEnd(cover.text(), group), name,
                            group.ticked() + " of " + group.boxes() + " boxes ticked; tick exactly one"));
                }
            }
        }
        return findings;
    }

    /** The end of the last checkbox line of the group. */
    private static int groupEnd(String text, OptionGroup group) {
        int end = Lines.end(text, group.offset());
        for (int box = 1; box < group.boxes(); box++) {
            end = Lines.end(text, end + 1);
        }
        return end;
    }
}
