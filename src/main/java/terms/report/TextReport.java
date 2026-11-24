package terms.report;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import terms.check.Finding;
import terms.check.IssueCode;
import terms.check.Review;
import terms.check.Severity;
import terms.define.Definition;

/** The text review: the source line, the terms index, the findings grouped by code, and the summary line. */
public final class TextReport {

    /** Only the two sample drafts are derived from Common Paper; any other folder gets no source note. */
    private static final List<String> SAMPLES = List.of(SampleOutput.EDITED, SampleOutput.CLEAN);
    private static final String SOURCE = " (derived from Common Paper Mutual NDA v1.0, CC BY 4.0;"
            + " changes in drafts/CHANGES.md)";

    private TextReport() {
    }

    /** The review as text: ASCII only, a non-ASCII character written as a Java escape, and line feeds only. */
    public static String format(Review review) {
        String name = review.agreement().name();
        // Compared as a path, so ./drafts/edited or a full path to it also gets the note.
        boolean sample = SAMPLES.stream().anyMatch(folder -> Path.of(name).normalize().endsWith(Path.of(folder)));
        StringBuilder sb = new StringBuilder();
        sb.append("DRAFT ").append(name).append(sample ? SOURCE : "").append('\n');
        termsIndex(review, sb);
        sb.append("FINDINGS\n");
        for (IssueCode code : IssueCode.values()) {
            for (Finding finding : review.findingsOf(code)) {
                sb.append(findingLine(finding));
            }
        }
        if (!review.findingsOf(IssueCode.UNDEFINED).isEmpty()) {
            sb.append("NOTE UNDEFINED is a heuristic: each such phrase is a possible defined term to check\n");
        }
        sb.append("SUMMARY ").append(count(review, Severity.ERROR)).append(" errors, ")
                .append(count(review, Severity.WARN)).append(" warnings\n");
        return ascii(sb.toString());
    }

    /** How many findings have this severity. One ERROR makes the review exit with code 1. */
    public static int count(Review review, Severity severity) {
        int count = 0;
        for (Finding finding : review.findings()) {
            if (finding.severity() == severity) {
                count++;
            }
        }
        return count;
    }

    /** One row per term, at its first definition in reading order: where, exact uses, and the issues about it. */
    private static void termsIndex(Review review, StringBuilder sb) {
        List<Definition> firsts = new ArrayList<>();
        for (Definition definition : review.definitions()) {
            if (firsts.stream().noneMatch(first -> first.term().equals(definition.term()))) {
                firsts.add(definition);
            }
        }
        int termWidth = "TERM".length();
        int whereWidth = "DEFINED IN".length();
        for (Definition first : firsts) {
            termWidth = Math.max(termWidth, fit(first.term()).length());
            whereWidth = Math.max(whereWidth, definedIn(first).length());
        }
        String row = "%-" + termWidth + "s  %-" + whereWidth + "s  %4s  %s\n";
        sb.append(String.format(Locale.ROOT, row, "TERM", "DEFINED IN", "USES", "ISSUES"));
        for (Definition first : firsts) {
            long uses = review.uses().stream()
                    .filter(use -> use.exactCase() && use.term().equals(first.term())).count();
            sb.append(String.format(Locale.ROOT, row, fit(first.term()), definedIn(first), uses,
                    issues(review, first)));
        }
    }

    private static String definedIn(Definition definition) {
        return fit(definition.file() + " " + definition.where());
    }

    /**
     * The text cut to 60 characters, ending in "..." when it was longer. Every row is padded to the widest cell, so
     * without this one long name would pad every row and the review would grow with the square of the input.
     */
    private static String fit(String text) {
        return text.length() <= 60 ? text : text.substring(0, 57) + "...";
    }

    /** Each code and severity of the findings whose subject is the term ignoring case, so CASE findings count too. */
    private static String issues(Review review, Definition definition) {
        Set<String> issues = new LinkedHashSet<>();
        for (IssueCode code : IssueCode.values()) {
            for (Finding finding : review.findings()) {
                if (finding.code() == code && finding.subject().equalsIgnoreCase(definition.term())) {
                    issues.add(code + " (" + finding.severity() + ")");
                }
            }
        }
        return issues.isEmpty() ? "-" : String.join(", ", issues);
    }

    private static String findingLine(Finding finding) {
        String label = switch (finding.code()) {
            case UNDEFINED -> " (possible)";
            case CASE -> " (review)";
            default -> "";
        };
        return String.format(Locale.ROOT, "%-7s%-22s%s %s  \"%s\": %s\n", finding.severity(), finding.code() + label,
                finding.file(), finding.where(), finding.subject(), finding.detail());
    }

    /**
     * Any character but a line feed and printable ASCII becomes a Java escape, so no draft can steer a terminal.
     * Main sends its error lines, which can name a file of the draft folder, through it too.
     */
    public static String ascii(String text) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            boolean plain = c == '\n' || c >= 0x20 && c < 0x7F;
            sb.append(plain ? String.valueOf(c) : String.format(Locale.ROOT, "\\u%04X", (int) c));
        }
        return sb.toString();
    }
}
