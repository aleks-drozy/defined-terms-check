package terms.check;

import java.util.List;
import terms.define.Definition;
import terms.define.Use;
import terms.read.Agreement;

/** The result of a review: the agreement, its definitions and uses, and the findings sorted by file, offset, code. */
public record Review(Agreement agreement, List<Definition> definitions, List<Use> uses, List<Finding> findings) {

    /** The findings with this code, in report order. */
    public List<Finding> findingsOf(IssueCode code) {
        return findings.stream().filter(finding -> finding.code() == code).toList();
    }
}
