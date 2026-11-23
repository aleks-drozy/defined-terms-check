package terms.check;

import java.util.Locale;

/** The issue codes, each with the severity label and the one-line meaning that the codes command prints. */
public enum IssueCode {
    UNDEFINED("WARN (possible)", "a capitalised phrase is used twice or more and never defined"),
    UNUSED("WARN", "a defined term is never used outside its own definition"),
    DEFINED_TWICE("ERROR in one file, WARN across", "a term is defined in two places"),
    CASE("WARN (review)", "a multi-word defined term has other capitals mid-sentence"),
    BROKEN_XREF("ERROR", "a Section, Clause or Paragraph reference matches no clause"),
    MISSING_COVER_FIELD("ERROR", "a body document links to a cover page field that does not exist"),
    BLANK("ERROR", "an unfilled bracket, empty cover page field or bad option group"),
    USED_BEFORE_DEFINED("WARN (planned, not yet active)", "a term is used before its definition");

    private final String severityLabel;
    private final String firesWhen;

    IssueCode(String severityLabel, String firesWhen) {
        this.severityLabel = severityLabel;
        this.firesWhen = firesWhen;
    }

    /** The severity as the user guide states it, for example "WARN (possible)". */
    public String severityLabel() {
        return severityLabel;
    }

    /** One line saying when the code fires. */
    public String firesWhen() {
        return firesWhen;
    }

    /** The codes table. It equals the block between codes:start and codes:end in USER_GUIDE.md. */
    public static String block() {
        StringBuilder sb = new StringBuilder();
        sb.append(row("CODE", "SEVERITY", "FIRES WHEN"));
        for (IssueCode code : values()) {
            sb.append(row(code.name(), code.severityLabel, code.firesWhen));
        }
        return sb.toString();
    }

    private static String row(String code, String severity, String firesWhen) {
        return String.format(Locale.ROOT, "%-21s%-32s%s", code, severity, firesWhen) + "\n";
    }
}
