package terms.check;

import java.util.List;

/**
 * USED_BEFORE_DEFINED, planned and not yet active. USER_GUIDE.md says it will fire when the first use of a term
 * comes before its definition in reading order, with cover page fields exempt. Until then it finds nothing.
 */
public final class UsedBeforeDefinedCheck implements Check {

    @Override
    public List<Finding> run(ReviewInput input) {
        return List.of();
    }
}
