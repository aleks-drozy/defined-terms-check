package terms.structure;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import terms.read.Agreement;
import terms.read.SourceFile;

/** The numbered clauses of an agreement's body documents, as USER_GUIDE.md "Clauses" defines them. */
public final class ClauseIndex {

    /**
     * "5." or "2.1" or "2.1." at the start of a line, after any heading marks, then a space, a tab or the line end.
     * UNIX_LINES: only a line feed ends a line, as in Lines and Sentences; the line end may follow a carriage return.
     */
    private static final Pattern CLAUSE_START = Pattern.compile(
            "^(?:#{1,6} )?(\\d{1,4})\\.(\\d{1,4})?\\.?(?:[ \\t]|\\r?$)", Pattern.MULTILINE | Pattern.UNIX_LINES);
    /**
     * One lower-case letter in round brackets at a line start or after a space or tab, unless the word before it
     * ends in paragraph, clause or section (any capitals), which names a sub-clause rather than starting one.
     */
    private static final Pattern SUB_LETTER = Pattern.compile(
            "(?:^|(?<!(?i:paragraph|clause|section))[ \\t])\\(([a-z])\\)", Pattern.MULTILINE | Pattern.UNIX_LINES);

    private final List<Clause> clauses;

    private ClauseIndex(List<Clause> clauses) {
        this.clauses = List.copyOf(clauses);
    }

    /** Indexes the clauses of every body document. A cover page has fields, not clauses. */
    public static ClauseIndex build(Agreement agreement) {
        List<Clause> clauses = new ArrayList<>();
        for (SourceFile file : agreement.files()) {
            if (!file.coverPage()) {
                clauses.addAll(clausesOf(file));
            }
        }
        return new ClauseIndex(clauses);
    }

    /** Every clause, files in name order, then by position. */
    public List<Clause> clauses() {
        return clauses;
    }

    /** True when some body document has a clause with this number and, unless letter is null, that sub-clause. */
    public boolean exists(String number, String letter) {
        return clauses.stream().anyMatch(clause -> clause.number().equals(number)
                && (letter == null || clause.subLetters().contains(letter)));
    }

    /** The clause of the file that holds the position, or null before the first clause. */
    public Clause at(String file, int offset) {
        for (Clause clause : clauses) {
            if (clause.file().equals(file) && clause.start() <= offset && offset < clause.end()) {
                return clause;
            }
        }
        return null;
    }

    private static List<Clause> clausesOf(SourceFile file) {
        String text = file.text();
        List<MatchResult> starts = CLAUSE_START.matcher(text).results().toList();
        int[] lineStarts = Lines.starts(text);
        List<Clause> clauses = new ArrayList<>();
        for (int i = 0; i < starts.size(); i++) {
            MatchResult start = starts.get(i);
            int end = i + 1 < starts.size() ? starts.get(i + 1).start() : text.length();
            String number = start.group(2) == null ? start.group(1) : start.group(1) + "." + start.group(2);
            List<String> letters = SUB_LETTER.matcher(text).region(start.start(), end).results()
                    .map(letter -> letter.group(1)).distinct().toList();
            int line = Lines.number(lineStarts, start.start());
            clauses.add(new Clause(file.name(), number, letters, start.start(), end, line));
        }
        return clauses;
    }
}
