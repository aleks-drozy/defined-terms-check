package terms.structure;

import java.util.List;
import terms.read.SourceFile;

/** The "where" of a finding, as USER_GUIDE.md "Where each finding points" defines it. */
public final class Where {

    private Where() {
    }

    /**
     * In a body document, "cl N" for the clause that holds the position, or "top" before the first clause. On a
     * cover page, the name of the last field whose line starts at or before the position, or "top" before the
     * first field or after a heading line that ended that field's section. The fields are in position order.
     */
    public static String of(SourceFile file, ClauseIndex clauses, List<CoverField> fields, int offset) {
        if (!file.coverPage()) {
            Clause clause = clauses.at(file.name(), offset);
            return clause == null ? "top" : "cl " + clause.number();
        }
        String text = file.text();
        String where = "top";
        int fieldLine = -1;
        for (CoverField field : fields) {
            if (Lines.start(text, field.offset()) <= offset) {
                where = field.name();
                fieldLine = Lines.start(text, field.offset());
            }
        }
        for (int start = Lines.end(text, fieldLine) + 1; fieldLine >= 0 && start <= offset;
                start = Lines.end(text, start) + 1) {
            if (Lines.headingLevel(text.substring(start, Lines.end(text, start))) > 0) {
                return "top";
            }
        }
        return where;
    }
}
