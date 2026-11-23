package terms.check;

/**
 * One finding. Unlike every position in the model, offset and length are positions in the raw file, so a highlight
 * covers the text as it was written. Code, file, where and subject identify the finding.
 */
public record Finding(IssueCode code, Severity severity, String file, String where, int offset, int length,
        String subject, String detail) {

    /** CODE|file|where|subject, the form of the lines in expected/edited.delta.txt. */
    public String key() {
        return code + "|" + file + "|" + where + "|" + subject;
    }
}
