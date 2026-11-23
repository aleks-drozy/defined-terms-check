package terms;

import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import terms.check.Checker;
import terms.check.IssueCode;
import terms.check.Review;
import terms.check.Severity;
import terms.read.DraftReadException;
import terms.read.DraftReader;
import terms.report.Counts;
import terms.report.SampleOutput;
import terms.report.TextReport;

/** Command line entry point. The demo scripts start this file with the JDK source launcher. */
public final class Main {

    static final String HEADER = "DEFINED TERMS CHECK | offline | Not legal advice | Not an Irish precedent"
            + " | recognised definition patterns: see USER_GUIDE.md";
    static final String USAGE = "usage: [demo] | review <folder> | sample edited|clean | codes | counts";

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
     * Runs one command and returns the exit code: 0 success, 1 a review with an ERROR, 2 bad usage or a folder that
     * cannot be read. No command runs the demo. Every line ends with a line feed, also on Windows.
     */
    static int run(String[] args, PrintStream out) {
        String command = args.length == 0 ? "demo" : args[0];
        try {
            if (command.equals("demo") && args.length <= 1) {
                out.print(HEADER + "\n" + SampleOutput.edited() + "\n" + SampleOutput.clean());
                return 0;
            }
            if (command.equals("review") && args.length == 2) {
                return review(Path.of(args[1]), out);
            }
            if (command.equals("sample") && args.length == 2 && args[1].equals("edited")) {
                out.print(SampleOutput.edited());
                return 0;
            }
            if (command.equals("sample") && args.length == 2 && args[1].equals("clean")) {
                out.print(SampleOutput.clean());
                return 0;
            }
        } catch (DraftReadException e) {
            out.print(command + ": " + e.getMessage() + "\n");
            return 2;
        }
        if (command.equals("codes")) {
            out.print(IssueCode.block());
            return 0;
        }
        if (command.equals("counts")) {
            return counts(out);
        }
        out.print(USAGE + "\n");
        return 2;
    }

    private static int review(Path folder, PrintStream out) {
        Review review = Checker.review(DraftReader.read(folder));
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
