package terms.check;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import terms.define.Definition;
import terms.define.DefinitionFinder;
import terms.define.Use;
import terms.define.UseFinder;
import terms.read.Agreement;
import terms.read.SourceFile;
import terms.structure.ClauseIndex;
import terms.structure.CoverField;
import terms.structure.CoverPage;

/** Runs every check over one agreement. */
public final class Checker {

    private static final List<Check> CHECKS = List.of(new UndefinedCheck(), new UnusedCheck(), new DefinedTwiceCheck(),
            new CaseCheck(), new BrokenXrefCheck(), new MissingCoverFieldCheck(), new BlankCheck(),
            new UsedBeforeDefinedCheck());

    /** File names sort as plain strings, the order the reader gives the files. */
    private static final Comparator<Finding> ORDER = Comparator.comparing(Finding::file)
            .thenComparingInt(Finding::offset).thenComparing(Finding::code);

    private Checker() {
    }

    /** Reads the structure, definitions and uses, runs every check, and sorts the findings by file, offset, code. */
    public static Review review(Agreement agreement) {
        ClauseIndex clauses = ClauseIndex.build(agreement);
        List<CoverField> fields = agreement.files().stream().filter(SourceFile::coverPage).findFirst()
                .map(CoverPage::fields).orElse(List.of());
        List<Definition> definitions = DefinitionFinder.find(agreement, clauses, fields);
        List<Use> uses = UseFinder.find(agreement, definitions);
        ReviewInput input = new ReviewInput(agreement, clauses, fields, definitions, uses);
        List<Finding> findings = new ArrayList<>();
        for (Check check : CHECKS) {
            findings.addAll(check.run(input));
        }
        findings.sort(ORDER);
        return new Review(agreement, definitions, uses, List.copyOf(findings));
    }
}
