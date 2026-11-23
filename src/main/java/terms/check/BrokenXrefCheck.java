package terms.check;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import terms.read.SourceFile;
import terms.structure.Clause;
import terms.structure.CoverPage;

/**
 * BROKEN_XREF, as USER_GUIDE.md says: Section, Clause or Paragraph with that capital letter, one space and N, N.N,
 * N(x) or N.N(x), when no body document has that clause or the clause has no sub-clause (x). Read in every file.
 */
public final class BrokenXrefCheck implements Check {

    /** Group 1 is the clause number, N or N.N; group 2 is the sub-clause letter, or null. */
    private static final Pattern REFERENCE = Pattern.compile(
            "\\b(?:Section|Clause|Paragraph) (\\d{1,9}(?:\\.\\d{1,9})?)(?:\\(([a-z])\\))?");

    @Override
    public List<Finding> run(ReviewInput input) {
        List<Finding> findings = new ArrayList<>();
        for (SourceFile file : input.agreement().files()) {
            Matcher reference = REFERENCE.matcher(file.text());
            while (reference.find()) {
                String number = reference.group(1);
                String letter = reference.group(2);
                boolean skipped = CoverPage.inSignatureTable(file, reference.start());
                if (!skipped && !input.clauses().exists(number, letter)) {
                    findings.add(input.finding(IssueCode.BROKEN_XREF, Severity.ERROR, file.name(), reference.start(),
                            reference.end(), reference.group(), detail(input, number, letter)));
                }
            }
        }
        return findings;
    }

    private static String detail(ReviewInput input, String number, String letter) {
        List<Clause> clauses = input.clauses().clauses();
        if (input.clauses().exists(number, null)) {
            return "clause " + number + " has no sub-clause (" + letter + ")";
        } else if (clauses.isEmpty()) {
            return "no clause " + number + "; the agreement has no numbered clauses";
        }
        return "no clause " + number + "; the agreement has clauses " + clauses.get(0).number() + " to "
                + clauses.get(clauses.size() - 1).number();
    }
}
