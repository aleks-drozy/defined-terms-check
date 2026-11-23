package terms.structure;

import java.util.List;

/**
 * A cover page field: a level-3 heading or a Label: line. The offset is the first character of the name in the
 * normalised text, and line counts from 1. The value is the field's text with helper text and blank lines left
 * out, its lines trimmed and joined by one space; it is empty when the field has none.
 */
public record CoverField(String name, String value, int offset, int line, List<OptionGroup> groups) {

    public CoverField {
        groups = List.copyOf(groups);
    }
}
