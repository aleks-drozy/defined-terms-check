package terms;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import terms.report.Counts;
import terms.report.SampleOutput;

/** Criterion 11: the README shows the two sample reviews and the numbers block exactly as the commands print them. */
class ReadmeBlocksTest {

    @Test
    void theReadmeHoldsTheOutputOfSampleEditedSampleCleanAndCountsAsWholeCodeBlocks() throws IOException {
        for (String block : List.of(SampleOutput.edited(), SampleOutput.clean(), Counts.block())) {
            // Fenced on both sides, so a changed figure or a missing or extra line is drift.
            assertTrue(readme().contains("```\n" + block + "```\n"), block);
        }
    }

    /** README.md with any carriage returns dropped. */
    static String readme() throws IOException {
        return Files.readString(Path.of("README.md"), StandardCharsets.UTF_8).replace("\r", "");
    }
}
