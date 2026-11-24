package terms.read;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DraftReaderTest {

    @TempDir
    Path dir;

    @Test
    void readsDraftFilesInNameOrderNormalisedWithTheCoverPageMarked() throws IOException {
        write("my-cover-page.md", "M");
        write("b.txt", "B");
        write("c.MD", "D");
        write("cover-page.md", "C");
        write("a.md", "(the \u201CTerm\u201D)");
        write("notes.docx", "not a draft");
        Files.createDirectories(dir.resolve("sub.md"));
        Agreement agreement = DraftReader.read(dir);
        assertEquals(List.of("a.md", "b.txt", "c.MD", "cover-page.md", "my-cover-page.md"), names(agreement));
        List<Boolean> coverFlags = agreement.files().stream().map(SourceFile::coverPage).toList();
        assertEquals(List.of(false, false, false, true, false), coverFlags);
        assertEquals(dir.toString().replace('\\', '/'), agreement.name());
        assertEquals("(the \u201CTerm\u201D)", agreement.files().get(0).raw());
        assertEquals("(the \"Term\")", agreement.files().get(0).text());
    }

    @Test
    void aMissingFolderIsAReadError() {
        assertReadError(dir.resolve("nothing"), "no such folder: ");
    }

    @Test
    void aFolderWithNoDraftFileIsAReadError() throws IOException {
        write("notes.docx", "not a draft");
        assertReadError(dir, "no .md or .txt file in ");
    }

    /** Security review M1 added the file over 2 MB, refused before it is read. Symbolic links: HtmlSafetyTest. */
    @Test
    void aFileThatIsNotUtf8OrOver2MbIsAReadError() throws IOException {
        Path bad = Files.write(dir.resolve("bad.md"), new byte[] {'a', (byte) 0x93, 'b'});
        assertReadError(dir, "/bad.md is not UTF-8 text");
        Files.write(bad, new byte[2 * 1024 * 1024 + 1]);
        assertReadError(dir, "/bad.md is over 2 MB, the largest draft file read");
    }

    @Test
    void aSecondCoverPageIsAReadError() throws IOException {
        write("cover-page.md", "A");
        write("cover-page-2.md", "B");
        assertReadError(dir, "/cover-page.md is a second cover page file; one cover page per agreement is supported");
    }

    private static List<String> names(Agreement agreement) {
        return agreement.files().stream().map(SourceFile::name).toList();
    }

    private static void assertReadError(Path folder, String expected) {
        DraftReadException e = assertThrows(DraftReadException.class, () -> DraftReader.read(folder));
        assertTrue(e.getMessage().contains(expected), e.getMessage());
        assertTrue(e.getMessage().contains(folder.toString().replace('\\', '/')), e.getMessage());
    }

    private void write(String name, String text) throws IOException {
        Files.writeString(dir.resolve(name), text, StandardCharsets.UTF_8);
    }
}
