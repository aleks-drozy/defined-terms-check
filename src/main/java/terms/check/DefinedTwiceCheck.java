package terms.check;

import java.util.ArrayList;
import java.util.List;
import terms.define.Definition;

/**
 * DEFINED_TWICE, as USER_GUIDE.md says: one finding at each definition after the first of the same term, in
 * reading order. ERROR when an earlier one is in the same file, otherwise WARN.
 */
public final class DefinedTwiceCheck implements Check {

    @Override
    public List<Finding> run(ReviewInput input) {
        List<Definition> all = input.definitions();
        List<Finding> findings = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            Definition later = all.get(i);
            Definition first = earlier(all, i, null);
            Definition sameFile = earlier(all, i, later.file());
            if (first != null) {
                Severity severity = sameFile != null ? Severity.ERROR : Severity.WARN;
                String detail = sameFile != null
                        ? "defined again in this file; the first definition here is at " + sameFile.where()
                        : "check they agree: also defined in " + first.file() + " at " + first.where();
                findings.add(input.finding(IssueCode.DEFINED_TWICE, severity, later.file(), later.offset(),
                        later.offset() + later.term().length(), later.term(), detail));
            }
        }
        return findings;
    }

    /** The first definition before index i of the same term, in the given file, or in any file when file is null. */
    private static Definition earlier(List<Definition> all, int i, String file) {
        Definition later = all.get(i);
        for (int j = 0; j < i; j++) {
            Definition before = all.get(j);
            if (before.term().equals(later.term()) && (file == null || before.file().equals(file))) {
                return before;
            }
        }
        return null;
    }
}
