package terms.check;

import java.util.ArrayList;
import java.util.List;
import terms.define.Use;
import terms.structure.Sentences;

/**
 * CASE, as USER_GUIDE.md says: one finding for each use of a term of two or more words whose capitals differ from
 * the definition, unless it is on a heading line, or it starts a sentence and only its first letter differs. Text
 * in capitals is not exempt. A link in other capitals is left to MISSING_COVER_FIELD, which reports it.
 */
public final class CaseCheck implements Check {

    @Override
    public List<Finding> run(ReviewInput input) {
        List<Finding> findings = new ArrayList<>();
        for (Use use : input.uses()) {
            String text = input.file(use.file()).text();
            int start = use.offset();
            int end = start + use.length();
            String written = text.substring(start, end);
            boolean multiWord = use.term().contains(" ");
            if (!use.exactCase() && multiWord && !use.viaLink() && !exempt(text, start, written, use.term())) {
                String detail = "written with other capitals than the defined term " + use.term();
                findings.add(input.finding(IssueCode.CASE, Severity.WARN, use.file(), start, end, written, detail));
            }
        }
        return findings;
    }

    /** On a heading line, or at a sentence start when only the first letter differs from the term. */
    private static boolean exempt(String text, int start, String written, String term) {
        boolean firstLetterOnly = written.substring(1).equals(term.substring(1));
        return Sentences.onHeadingLine(text, start) || firstLetterOnly && Sentences.startsSentence(text, start);
    }
}
