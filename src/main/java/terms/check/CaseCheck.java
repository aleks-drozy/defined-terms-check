package terms.check;

import java.util.ArrayList;
import java.util.List;
import terms.define.Use;
import terms.structure.Sentences;

/**
 * CASE, as USER_GUIDE.md says: one finding for each use of a term of two or more words whose capitals differ from
 * the definition, unless the use starts a sentence or is on a heading line. Text in capitals is not exempt.
 */
public final class CaseCheck implements Check {

    @Override
    public List<Finding> run(ReviewInput input) {
        List<Finding> findings = new ArrayList<>();
        for (Use use : input.uses()) {
            String text = input.file(use.file()).text();
            int start = use.offset();
            int end = start + use.length();
            boolean multiWord = use.term().contains(" ");
            boolean exempt = Sentences.startsSentence(text, start) || Sentences.onHeadingLine(text, start);
            if (!use.exactCase() && multiWord && !exempt) {
                String detail = "written with other capitals than the defined term " + use.term();
                findings.add(input.finding(IssueCode.CASE, Severity.WARN, use.file(), start, end,
                        text.substring(start, end), detail));
            }
        }
        return findings;
    }
}
