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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Criterion 7: draft text never becomes markup in the HTML review, and the page has no script or web resource. */
class HtmlSafetyTest {

    @Test
    void markupQuotesAndAmpersandsInADraftComeOutEscaped(@TempDir Path folder) throws IOException {
        Files.writeString(folder.resolve("terms.md"), "1. Pay [<script>alert(1)</script>] to A & B, \"now\", it's"
                + " [a < b & \"c\"], see [site](https://example.com/x).\n", StandardCharsets.UTF_8);
        String shown = folder.toString().replace('\\', '/');
        assertEquals(1, MainTest.run("review", shown, "--html", shown + "/out").code());
        String html = assertSafe(folder.resolve("out/review.html"));
        assertTrue(html.contains("<meta charset=\"utf-8\">"), html);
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
        assertTrue(edited.contains("<p>Not legal advice. Not an Irish precedent: the sample agreement is a US-style"
                + " mutual NDA. Reads Markdown and plain text only; Word files are the first next step.</p>"), edited);
        assertTrue(edited.contains(" title=\"MISSING_COVER_FIELD ERROR: the cover page has no field named"
                + " &quot;Notice Address&quot;\">"), edited);
    }

    /** Reads the page and checks it has no script tag and no src or href attribute that is a web address. */
    private static String assertSafe(Path page) throws IOException {
        String html = Files.readString(page, StandardCharsets.UTF_8);
        assertFalse(html.toLowerCase(Locale.ROOT).contains("<script"), "a script tag");
        assertFalse(Pattern.compile("(?i)(src|href)\\s*=\\s*[\"']?\\s*http").matcher(html).find(), "a web resource");
        return html;
    }
}
