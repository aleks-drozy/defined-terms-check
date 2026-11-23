package terms.structure;

/** Consecutive checkbox lines under one field: how many boxes, how many ticked, and where the first line starts. */
public record OptionGroup(int boxes, int ticked, int offset) {
}
