package terms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import terms.MainTest.Run;
import terms.check.IssueCode;

/** Criterion 3 and the robustness cases of spec section 11: the exit codes of review. */
class ExitCodeTest {

    @Test
    void theEditedDraftExitsOneWithAFindingForEachOfTheSevenActiveCodes() {
        Run edited = MainTest.run("review", "drafts/edited");
        assertEquals(1, edited.code());
        String out = edited.out();
        for (IssueCode code : IssueCode.values()) {
            // A finding line starts with its severity, padded to seven characters, then the code.
            boolean found = out.contains("\nERROR  " + code + " ") || out.contains("\nWARN   " + code + " ");
            assertEquals(code != IssueCode.USED_BEFORE_DEFINED, found, code.name());
        }
    }

    @Test
    void theCleanControlExitCodeMatchesItsSummary() {
        Run clean = MainTest.run("review", "drafts/clean-control");
        assertTrue(clean.out().contains("\nSUMMARY "), clean.out());
        assertEquals(clean.out().contains("\nSUMMARY 0 errors, ") ? 0 : 1, clean.code());
    }

    @Test
    void anEmptyFolderAndAFileThatIsNotUtf8ExitTwoWithAPlainMessage(@TempDir Path folder) throws IOException {
        String shown = folder.toString().replace('\\', '/');
        assertEquals(new Run(2, "review: no .md or .txt file in " + shown + "\n"), MainTest.run("review", shown));
        Files.write(folder.resolve("terms.md"), new byte[] {'1', '.', ' ', (byte) 0xFF});
        assertEquals(new Run(2, "review: " + shown + "/terms.md is not UTF-8 text\n"), MainTest.run("review", shown));
    }
}
