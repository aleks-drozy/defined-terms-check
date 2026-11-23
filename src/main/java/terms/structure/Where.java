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
     * first field. The fields are the cover page's, in position order.
     */
    public static String of(SourceFile file, ClauseIndex clauses, List<CoverField> fields, int offset) {
        if (!file.coverPage()) {
            Clause clause = clauses.at(file.name(), offset);
            return clause == null ? "top" : "cl " + clause.number();
        }
        String where = "top";
        for (CoverField field : fields) {
            if (Lines.start(file.text(), field.offset()) <= offset) {
                where = field.name();
            }
        }
        return where;
    }
}
