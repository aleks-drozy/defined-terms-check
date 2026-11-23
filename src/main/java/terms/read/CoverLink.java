package terms.read;

/** A link from a body document to a cover page field: the field name and its position in the normalised text. */
public record CoverLink(String field, int offset) {
}
