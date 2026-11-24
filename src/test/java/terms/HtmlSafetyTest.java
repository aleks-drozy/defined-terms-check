package terms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import terms.report.HtmlReport;

/** Criterion 7: draft text never becomes markup in the HTML review, and the page has no script or web resource. */
class HtmlSafetyTest {

    @Test
    void markupQuotesAndAmpersandsInADraftComeOutEscaped(@TempDir Path folder) throws IOException {
        Files.writeString(folder.resolve("terms.md"), "1. Pay [<script>alert(1)</script>] to A & B, \"now\", it's"
                + " [a < b & \"c\"], see [site](https://example.com/x).\n", StandardCharsets.UTF_8);
        String shown = folder.toString().replace('\\', '/');
        assertEquals(1, MainTest.run("review", shown, "--html", shown + "/out").code());
        String html = assertSafe(folder.resolve("out/review.html"));
        // The page names the folder by its own name only, never by its full path on this machine.
        assertTrue(html.contains("<meta charset=\"utf-8\">") && !html.contains(shown), html);
        // The first placeholder is highlighted as written, tags and all; the second is a subject in the issue list.
        assertTrue(html.contains(">[&lt;script&gt;alert(1)&lt;/script&gt;]</mark> to A &amp; B, &quot;now&quot;,"
                + " it&#39;s "), html);
        assertTrue(html.contains("&quot;[a &lt; b &amp; &quot;c&quot;]&quot;: bracketed text left unfilled<"), html);
        assertTrue(html.contains("[site](https://example.com/x)"), html);
    }

    @Test
    void theDemoPagesShowTheDraftsOwnWebAddressesOnlyAsTextAndEscapeQuotesInTitles() throws IOException {
        assertEquals(0, MainTest.run("demo").code());
        assertTrue(assertSafe(Path.of(Main.CLEAN_PAGE)).contains("(https://creativecommons.org/licenses/by/4.0/)"));
        String edited = assertSafe(Path.of(Main.EDITED_PAGE));
        assertTrue(edited.contains("(https://creativecommons.org/licenses/by/4.0/)"), edited);
        assertTrue(edited.contains("<h1>Defined terms review: edited</h1>\n<p>Not legal advice. Not an Irish"
                + " precedent: the sample agreement is a US-style mutual NDA. Reads Markdown and plain text only; Word"
                + " files are the first next step.</p>"), edited);
        assertTrue(edited.contains(" title=\"MISSING_COVER_FIELD ERROR: the cover page has no field named"
                + " &quot;Notice Address&quot;\">"), edited);
    }

    /**
     * Security review M1 and M2: a draft file that is a symbolic link is a read error, not read through, and a link
     * where review.html goes is refused, so the file it points at keeps its text.
     */
    @Test
    void aSymbolicLinkIsNeitherReadNorWrittenThrough(@TempDir Path dir) throws IOException {
        Path secret = Files.writeString(dir.resolve("secret.txt"), "token");
        Path drafts = Files.createDirectories(dir.resolve("drafts"));
        Files.writeString(drafts.resolve("terms.md"), "1. Body text.\n");
        try {
            Files.createSymbolicLink(drafts.resolve("link.md"), secret);
        } catch (IOException | UnsupportedOperationException e) {
            Assumptions.abort("this platform refuses to create a symbolic link: " + e);
        }
        String shown = drafts.toString().replace('\\', '/');
        String error = "review: " + shown + "/link.md is a symbolic link; only plain files are read\n";
        assertEquals(new MainTest.Run(2, error), MainTest.run("review", shown));
        Files.move(drafts.resolve("link.md"), drafts.resolve("review.html"));
        MainTest.Run page = MainTest.run("review", shown, "--html", shown);
        assertTrue(page.code() == 2 && page.out().contains(", a symbolic link,"), page.out());
        assertEquals("token", Files.readString(secret));
    }

    /**
     * Reads the page and checks it has no script tag and no src or href attribute that is a web address, and that
     * its Content-Security-Policy lets it fetch and run nothing.
     */
    private static String assertSafe(Path page) throws IOException {
        String html = Files.readString(page, StandardCharsets.UTF_8);
        assertTrue(html.contains(HtmlReport.CSP), "no Content-Security-Policy");
        assertFalse(html.toLowerCase(Locale.ROOT).contains("<script"), "a script tag");
        assertFalse(Pattern.compile("(?i)(src|href)\\s*=\\s*[\"']?\\s*http").matcher(html).find(), "a web resource");
        return html;
    }
}
