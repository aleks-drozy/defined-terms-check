package terms.check;

import java.util.List;

/** One check of the review. Each issue code has its own class. */
public interface Check {

    /** The findings of this check, in any order. The checker sorts them. */
    List<Finding> run(ReviewInput input);
}
