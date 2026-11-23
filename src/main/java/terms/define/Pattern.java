package terms.define;

/** The three definition patterns of USER_GUIDE.md "The three definition patterns". Nothing else is a definition. */
public enum Pattern {
    /** A quoted term in round brackets, optionally after "the": ("Term") or (the "Term"). */
    PARENTHETICAL,
    /** A quoted term followed by "means" or "shall mean". */
    MEANS,
    /** A cover page field name: a level-3 heading or a Label: line of the cover page. */
    COVER_FIELD
}
