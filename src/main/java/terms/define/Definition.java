package terms.define;

/**
 * One definition of a term. The offset is the first character of the term in the normalised text of the file, and
 * line counts from 1. The wording is the matched text, for example (the "Receiving Party"), or for a cover page
 * field its value. The term itself, from offset to offset + term.length(), is the span that holds no use.
 */
public record Definition(String term, String file, String where, int offset, int line, Pattern pattern,
        String wording) {
}
