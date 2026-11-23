package terms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import terms.report.Counts;

class MainTest {

    @Test
    void demoPrintsOneLineAndExitsZero() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        int code = Main.run(new String[] {"demo"}, out);
        assertEquals(0, code);
        assertEquals(Main.DEMO_LINE, bytes.toString(StandardCharsets.UTF_8).strip());
    }

    @Test
    void noArgumentsRunsTheDemo() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        int code = Main.run(new String[] {}, out);
        assertEquals(0, code);
        assertEquals(Main.DEMO_LINE, bytes.toString(StandardCharsets.UTF_8).strip());
    }

    @Test
    void countsPrintsTheNumbersBlockWithTheCapAndExitsZero() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        int code = Main.run(new String[] {"counts"}, out);
        String printed = bytes.toString(StandardCharsets.UTF_8);
        assertEquals(0, code);
        assertEquals(Counts.block(), printed);
        assertTrue(printed.contains("(cap 3450)"), printed);
    }

    @Test
    void anUnknownCommandIsBadUsage() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        assertEquals(2, Main.run(new String[] {"nonsense"}, out));
        assertEquals(Main.USAGE, bytes.toString(StandardCharsets.UTF_8).strip());
    }
}
