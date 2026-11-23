package terms.check;

import java.util.List;

/**
 * The stop list of the UNDEFINED check, the same as the stop list section of USER_GUIDE.md. It was fixed before
 * the checker was first run. Any addition needs a line in DECISIONS.md.
 */
public final class StopList {

    /** A phrase with any of these words is never reported. */
    public static final List<String> MONTHS_AND_DAYS = List.of("January", "February", "March", "April", "May",
            "June", "July", "August", "September", "October", "November", "December", "Monday", "Tuesday",
            "Wednesday", "Thursday", "Friday", "Saturday", "Sunday");

    /** A phrase whose first word is one of these is never reported. */
    public static final List<String> FIRST_WORDS = List.of("Section", "Clause", "Paragraph", "Schedule", "Annex");

    private StopList() {
    }

    /** True when the phrase, given as its words, is on the stop list. Words are compared ignoring case. */
    public static boolean contains(List<String> words) {
        if (!words.isEmpty() && listed(FIRST_WORDS, words.get(0))) {
            return true;
        }
        for (String word : words) {
            if (listed(MONTHS_AND_DAYS, word)) {
                return true;
            }
        }
        return false;
    }

    private static boolean listed(List<String> list, String word) {
        for (String entry : list) {
            if (entry.equalsIgnoreCase(word)) {
                return true;
            }
        }
        return false;
    }
}
