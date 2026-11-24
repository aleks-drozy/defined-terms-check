package terms.define;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import terms.read.Agreement;
import terms.read.SourceFile;
import terms.structure.ClauseIndex;
import terms.structure.CoverField;
import terms.structure.CoverPage;
import terms.structure.Lines;
import terms.structure.Where;

/**
 * Finds definitions by the three patterns of USER_GUIDE.md "The three definition patterns". The regular
 * expression class is written in full, because Pattern in this package is the enum of definition patterns.
 */
public final class DefinitionFinder {

    /** A quoted term: a capital letter, then at most 59 more characters on the same line, none of them a quote. */
    private static final String TERM = "\"(\\p{Lu}[^\"\\n]{0,59})\"";
    /** ("Term") or (the "Term"). */
    private static final java.util.regex.Pattern PARENTHETICAL =
            java.util.regex.Pattern.compile("\\((?:the )?" + TERM + "\\)");
    /** "Term" means or "Term" shall mean, with no letter or digit straight after. */
    private static final java.util.regex.Pattern MEANS =
            java.util.regex.Pattern.compile(TERM + " (?:means|shall mean)(?![\\p{L}\\p{N}])");

    private DefinitionFinder() {
    }

    /**
     * Every definition in reading order: files in name order, then position. The fields are those of the
     * agreement's one cover page, and each field name is a definition in the cover page file.
     */
    public static List<Definition> find(Agreement agreement, ClauseIndex clauses, List<CoverField> fields) {
        List<Definition> definitions = new ArrayList<>();
        for (SourceFile file : agreement.files()) {
            List<Definition> inFile = new ArrayList<>();
            addMatches(inFile, file, PARENTHETICAL, Pattern.PARENTHETICAL, clauses, fields);
            addMatches(inFile, file, MEANS, Pattern.MEANS, clauses, fields);
            if (file.coverPage()) {
                for (CoverField field : fields) {
                    inFile.add(new Definition(field.name(), file.name(), field.name(), field.offset(), field.line(),
                            Pattern.COVER_FIELD, field.value()));
                }
            }
            inFile.sort(Comparator.comparingInt(Definition::offset));
            definitions.addAll(inFile);
        }
        return definitions;
    }

    /** Adds one definition for each match outside the signature table. Group 1 of the expression is the term. */
    private static void addMatches(List<Definition> found, SourceFile file, java.util.regex.Pattern regex,
            Pattern pattern, ClauseIndex clauses, List<CoverField> fields) {
        Matcher match = regex.matcher(file.text());
        int table = CoverPage.tableStart(file);
        int[] lineStarts = Lines.starts(file.text());
        while (match.find()) {
            int offset = match.start(1);
            if (!CoverPage.inSignatureTable(file.text(), table, offset)) {
                String where = Where.of(file, clauses, fields, offset);
                int line = Lines.number(lineStarts, offset);
                found.add(new Definition(match.group(1), file.name(), where, offset, line, pattern, match.group()));
            }
        }
    }
}
