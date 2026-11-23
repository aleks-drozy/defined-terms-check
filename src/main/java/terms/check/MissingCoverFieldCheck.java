package terms.check;

import java.util.ArrayList;
import java.util.List;
import terms.read.CoverLink;
import terms.read.SourceFile;

/** MISSING_COVER_FIELD, as USER_GUIDE.md says: a body document links to a field no cover page field is named. */
public final class MissingCoverFieldCheck implements Check {

    @Override
    public List<Finding> run(ReviewInput input) {
        List<Finding> findings = new ArrayList<>();
        boolean hasCover = input.agreement().files().stream().anyMatch(SourceFile::coverPage);
        for (SourceFile file : input.agreement().files()) {
            for (CoverLink link : file.links()) {
                String name = link.field();
                boolean found = input.fields().stream().anyMatch(field -> field.name().equals(name));
                String detail = hasCover ? "the cover page has no field named \"" + name + "\""
                        : "the agreement has no cover page file (a file name starting cover-page)";
                if (!file.coverPage() && !found) {
                    findings.add(input.finding(IssueCode.MISSING_COVER_FIELD, Severity.ERROR, file.name(),
                            link.offset(), link.offset() + name.length(), name, detail));
                }
            }
        }
        return findings;
    }
}
