package terms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Source, docs, drafts and expected results hold no byte at or above 128 (spec section 3, criterion 12). */
class AsciiSourceTest {

    private static final List<String> TYPES = List.of(".java", ".md", ".yml", ".cmd", ".sh", ".properties", ".csv",
            ".txt");

    @Test
    void everyCheckedFileIsAscii() throws IOException {
        Path root = Path.of("").toAbsolutePath();
        List<String> checked = new ArrayList<>();
        collect(root, "", checked);
        List<String> failures = new ArrayList<>();
        for (String name : checked) {
            int at = firstNonAscii(Files.readAllBytes(root.resolve(name)));
            if (at >= 0) {
                failures.add(name + " at byte " + at);
            }
        }
        assertTrue(checked.contains("drafts/clean-control/standard-terms.md"), "the drafts are not scanned");
        assertTrue(checked.contains("expected/edited.delta.txt"), "expected/ is not scanned");
        assertEquals(List.of(), failures);
    }

    @Test
    void theScanFindsAByteAtOrAbove128() {
        assertEquals(-1, firstNonAscii(new byte[] {'a', 0x7F}));
        assertEquals(2, firstNonAscii(new byte[] {'a', 'b', (byte) 0xE2, 'c'}));
    }

    /** The index of the first byte at or above 128, or -1. Java bytes are signed, so those bytes are negative. */
    static int firstNonAscii(byte[] bytes) {
        for (int i = 0; i < bytes.length; i++) {
            if (bytes[i] < 0) {
                return i;
            }
        }
        return -1;
    }

    /** Adds the checked files under folder as paths relative to the repo root, skipping target and .git. */
    private static void collect(Path folder, String prefix, List<String> out) throws IOException {
        List<Path> children;
        try (Stream<Path> listing = Files.list(folder)) {
            children = listing.toList();
        }
        for (Path child : children) {
            String name = child.getFileName().toString();
            if (Files.isDirectory(child) && !name.equals("target") && !name.equals(".git")) {
                collect(child, prefix + name + "/", out);
            } else if (Files.isRegularFile(child) && TYPES.stream().anyMatch(name::endsWith)) {
                out.add(prefix + name);
            }
        }
    }
}
