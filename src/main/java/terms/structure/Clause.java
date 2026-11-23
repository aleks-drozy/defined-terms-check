package terms.structure;

import java.util.List;

/**
 * A numbered clause of a body document. The number is written without its final full stop ("5", "2.1"). The
 * clause runs from start (the start of its line) to end (the next clause start or the end of the text), both
 * positions in the normalised text, and line counts from 1.
 */
public record Clause(String file, String number, List<String> subLetters, int start, int end, int line) {

    public Clause {
        subLetters = List.copyOf(subLetters);
    }
}
