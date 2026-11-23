package terms.define;

/**
 * One use of a defined term. The term is the definition's own text. Offset and length give the text as written,
 * in the normalised text of the file, and line counts from 1. exactCase is true when that text has the same
 * capitals as the term. viaLink is true for a cover page link; a link to a name that no definition has keeps the
 * link's text as its term.
 */
public record Use(String term, String file, int offset, int length, int line, boolean exactCase, boolean viaLink) {
}
