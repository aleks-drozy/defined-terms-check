package terms;

import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import terms.check.Checker;
import terms.check.IssueCode;
import terms.check.Review;
import terms.check.Severity;
import terms.read.DraftReadException;
import terms.read.DraftReader;
import terms.report.Counts;
import terms.report.HtmlReport;
import terms.report.SampleOutput;
import terms.report.TextReport;

/** Command line entry point. The demo scripts start this file with the JDK source launcher. */
public final class Main {

    static final String HEADER = "DEFINED TERMS CHECK | offline | Not legal advice | Not an Irish precedent"
            + " | recognised definition patterns: see USER_GUIDE.md";
    static final String WORD_GAP = "Reads Markdown and plain text only; Word files are the first next step.";
    static final String USAGE = "usage: [demo] | review <folder> [--html <folder>] | sample edited|clean | codes"
            + " | counts";
    static final String EDITED_PAGE = "report/edited/review.html";
    static final String CLEAN_PAGE = "report/clean-control/review.html";

    private Main() {
    }

    public static void main(String[] args) {
        int code = run(args, System.out);
        System.out.flush();
        if (code != 0) {
            System.exit(code);
        }
    }

    /**
     * Runs one command and returns the exit code: 0 success, 1 a review with an ERROR, 2 bad usage, a path that is not
     * valid, or a folder that cannot be read or written. No command runs the demo. Every line ends with a line feed,
     * also on Windows, and an error line is ASCII like the reviews.
     */
    static int run(String[] args, PrintStream out) {
        String command = args.length == 0 ? "demo" : args[0];
        try {
            if (command.equals("demo") && args.length <= 1) {
                return demo(out);
            }
            if (command.equals("review") && args.length == 2) {
                return review(Path.of(args[1]), null, out);
            }
            if (command.equals("review") && args.length == 4 && args[2].equals("--html")) {
                return review(Path.of(args[1]), Path.of(args[3], "review.html"), out);
            }
            if (command.equals("sample") && args.length == 2 && args[1].equals("edited")) {
                out.print(SampleOutput.edited());
                return 0;
            }
            if (command.equals("sample") && args.length == 2 && args[1].equals("clean")) {
                out.print(SampleOutput.clean());
                return 0;
            }
        } catch (DraftReadException | UncheckedIOException | InvalidPathException e) {
            out.print(TextReport.ascii(command + ": " + e.getMessage() + "\n"));
            return 2;
        }
        if (command.equals("codes") && args.length == 1) {
            out.print(IssueCode.block());
            return 0;
        }
        if (command.equals("counts") && args.length == 1) {
            return counts(out);
        }
        out.print(USAGE + "\n");
        return 2;
    }

    /** The header, both sample reviews, then the paths of their HTML reviews. It exits 0 whatever it finds. */
    private static int demo(PrintStream out) {
        out.print(HEADER + "\n" + WORD_GAP + "\n");
        review(Path.of(SampleOutput.EDITED), Path.of(EDITED_PAGE), out);
        out.print("\n");
        review(Path.of(SampleOutput.CLEAN), Path.of(CLEAN_PAGE), out);
        out.print("\nHTML review: " + EDITED_PAGE + "\nHTML review: " + CLEAN_PAGE + "\n");
        out.print("how to read it: USER_GUIDE.md\n");
        return 0;
    }

    /** Prints the text review and, when page is not null, writes the HTML review to it. Returns the exit code. */
    private static int review(Path folder, Path page, PrintStream out) {
        Review review = Checker.review(DraftReader.read(folder));
        if (page != null) {
            HtmlReport.write(review, page);
        }
        out.print(TextReport.format(review));
        return TextReport.count(review, Severity.ERROR) > 0 ? 1 : 0;
    }

    private static int counts(PrintStream out) {
        try {
            out.print(Counts.block());
            return 0;
        } catch (UncheckedIOException e) {
            out.print("counts: " + e.getMessage().replace('\\', '/') + " (run it from the repo root)\n");
            return 1;
        }
    }
}
