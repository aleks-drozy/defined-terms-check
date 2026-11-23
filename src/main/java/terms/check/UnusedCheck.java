package terms.check;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import terms.define.Definition;
import terms.define.Use;

/** UNUSED, as USER_GUIDE.md says: a defined term with no exact use and no link outside its own definitions. */
public final class UnusedCheck implements Check {

    @Override
    public List<Finding> run(ReviewInput input) {
        List<Finding> findings = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Definition first : input.definitions()) {
            String term = first.term();
            boolean field = input.fields().stream().anyMatch(coverField -> coverField.name().equals(term));
            if (seen.add(term) && !used(input, term, field)) {
                String detail = field ? "no body document uses or links to this cover page field"
                        : "never used outside its own definition";
                findings.add(input.finding(IssueCode.UNUSED, Severity.WARN, first.file(), first.offset(),
                        first.offset() + term.length(), term, detail));
            }
        }
        return findings;
    }

    /** True when the term has an exact use or a link. For a cover page field, only those in body documents count. */
    private static boolean used(ReviewInput input, String term, boolean field) {
        for (Use use : input.uses()) {
            boolean counts = use.exactCase() || use.viaLink();
            boolean inBody = !input.file(use.file()).coverPage();
            if (use.term().equals(term) && counts && (inBody || !field)) {
                return true;
            }
        }
        return false;
    }
}
