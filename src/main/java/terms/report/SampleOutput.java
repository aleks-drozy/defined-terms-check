package terms.report;

import java.nio.file.Path;
import terms.check.Checker;
import terms.read.DraftReader;

/** The text reviews of the two sample drafts, which the demo prints and the README shows. Run from the repo root. */
public final class SampleOutput {

    public static final String EDITED = "drafts/edited";
    public static final String CLEAN = "drafts/clean-control";

    private SampleOutput() {
    }

    /** The text review of the edited draft. */
    public static String edited() {
        return review(EDITED);
    }

    /** The text review of the clean control. */
    public static String clean() {
        return review(CLEAN);
    }

    private static String review(String folder) {
        return TextReport.format(Checker.review(DraftReader.read(Path.of(folder))));
    }
}
