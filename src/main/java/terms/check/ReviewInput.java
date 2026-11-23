package terms.check;

import java.util.List;
import terms.define.Definition;
import terms.define.Use;
import terms.read.Agreement;
import terms.read.SourceFile;
import terms.structure.ClauseIndex;
import terms.structure.CoverField;
import terms.structure.Where;

/** What every check reads: the agreement, its clauses, the cover page fields, the definitions and the uses. */
public record ReviewInput(Agreement agreement, ClauseIndex clauses, List<CoverField> fields,
        List<Definition> definitions, List<Use> uses) {

    /** The file of the agreement with this name. */
    public SourceFile file(String name) {
        return agreement.files().stream().filter(file -> file.name().equals(name)).findFirst().orElseThrow();
    }

    /**
     * A finding on the normalised text of the named file from start to end. Its where is taken at start, and its
     * offset and length are mapped through rawOffset to the raw file.
     */
    public Finding finding(IssueCode code, Severity severity, String fileName, int start, int end, String subject,
            String detail) {
        SourceFile file = file(fileName);
        String where = Where.of(file, clauses, fields, start);
        int offset = file.rawOffset()[start];
        // An empty span, such as an empty link, maps to an empty raw span; rawEnd would end before the markup.
        int length = end > start ? file.rawEnd(end) - offset : 0;
        return new Finding(code, severity, fileName, where, offset, length, subject, detail);
    }
}
