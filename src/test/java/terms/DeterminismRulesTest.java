package terms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import terms.report.LineCounter;

/**
 * Main code reads no wall clock, default time zone or default locale, and uses no unseeded randomness or thread
 * (spec section 3, the round 2 list). Hash collections are allowed in this repo, so they are not on the list.
 */
class DeterminismRulesTest {

    private static final List<String> BANNED = List.of("System.currentTimeMillis", "System.nanoTime", "Instant.now",
            "LocalDate.now", "LocalDateTime.now", "ZoneId.systemDefault", "Thread.sleep", "new Thread", "Math.random",
            "new Random()", ".formatted(", "Locale.getDefault", ".toLowerCase()", ".toUpperCase()");
    private static final String FORMAT = "String.format(";

    @Test
    void mainCodeKeepsTheRules() throws IOException {
        List<String> found = new ArrayList<>();
        int scanned = 0;
        for (LineCounter.FileCount file : LineCounter.count(Path.of("")).perFile()) {
            if (file.path().startsWith("src/main/java/")) {
                found.addAll(violations(file.path(), Files.readString(Path.of(file.path()), StandardCharsets.UTF_8)));
                scanned++;
            }
        }
        assertTrue(scanned > 0, "no main Java files found");
        assertEquals(List.of(), found);
    }

    @Test
    void theScanFindsEachKindOfBreak() {
        String source = "long t = System.nanoTime();\nRandom r = new Random();\nRandom s = new Random(42);\n"
                + "String a = String.format(\"%d\", 1);\nString b = String.format(\n    Locale.ROOT, \"%d\", 1);\n"
                + "String c = \"%d\".formatted(1);\nString d = s.toLowerCase(Locale.ROOT) + s.toLowerCase();\n";
        List<String> expected = List.of("A.java:1 System.nanoTime", "A.java:2 new Random()", "A.java:7 .formatted(",
                "A.java:8 .toLowerCase()", "A.java:4 String.format without Locale.ROOT");
        assertEquals(expected, violations("A.java", source));
    }

    /** Each break as file:line and what was found: the banned names in list order, then String.format calls. */
    static List<String> violations(String file, String source) {
        List<String> found = new ArrayList<>();
        for (String banned : BANNED) {
            for (int at = source.indexOf(banned); at >= 0; at = source.indexOf(banned, at + 1)) {
                found.add(file + ":" + line(source, at) + " " + banned);
            }
        }
        for (int at = source.indexOf(FORMAT); at >= 0; at = source.indexOf(FORMAT, at + 1)) {
            String rest = source.substring(at + FORMAT.length()).stripLeading();
            if (!rest.startsWith("Locale.ROOT")) {
                found.add(file + ":" + line(source, at) + " String.format without Locale.ROOT");
            }
        }
        return found;
    }

    /** The line number of a position: the text before it, split at line feeds, has one piece per line so far. */
    private static int line(String source, int at) {
        return source.substring(0, at).split("\n", -1).length;
    }
}
