package terms.report;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;
import terms.check.Finding;
import terms.check.Review;
import terms.read.SourceFile;

/**
 * The HTML review: each file of the draft as written, HTML-escaped, with every finding highlighted, then the list of
 * issues linked to the highlights. One file with no script and nothing fetched from anywhere, so it opens offline;
 * its Content-Security-Policy says so to the browser too.
 */
public final class HtmlReport {

    /** The page may fetch nothing and run nothing: only its own inline style is allowed, should escaping ever fail. */
    public static final String CSP = "<meta http-equiv=\"Content-Security-Policy\" content=\"default-src 'none';"
            + " style-src 'unsafe-inline'\">\n";

    private HtmlReport() {
    }

    /**
     * Writes the page to this file as UTF-8, making its folder first. A symbolic link in the file's place is refused,
     * never written through, so the page cannot replace a file somewhere else.
     */
    public static void write(Review review, Path file) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(file, page(review), StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING, LinkOption.NOFOLLOW_LINKS);
        } catch (IOException e) {
            String link = Files.isSymbolicLink(file) ? ", a symbolic link, which is never written through" : "";
            throw new UncheckedIOException("cannot write " + file.toString().replace('\\', '/') + link, e);
        }
    }

    /** The page. Finding i of the review, counting from 1, has the anchor id fi and its pieces the class fi. */
    static String page(Review review) {
        // Only the folder's own name, so a page that is passed on does not show where the draft sits on this machine.
        Path folder = Path.of(review.agreement().name()).getFileName();
        String name = escape(folder == null ? review.agreement().name() : folder.toString());
        StringBuilder sb = new StringBuilder("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n<meta charset=\"utf-8\">\n");
        sb.append(CSP).append("<title>Defined terms review: ").append(name).append("</title>\n")
                .append("<style>pre{white-space:pre-wrap}</style>\n</head>\n<body>\n<h1>Defined terms review: ")
                .append(name).append("</h1>\n<p>Not legal advice. Not an Irish precedent: the sample agreement is a")
                .append(" US-style mutual NDA. Reads Markdown and plain text only; Word files are the first next")
                .append(" step.</p>\n<p>Hover over a highlight for its code, severity and detail. The list of issues")
                .append(" is below the drafts.</p>\n");
        for (SourceFile file : review.agreement().files()) {
            // A browser drops one line feed straight after <pre>, so one is written there to keep the file's own.
            sb.append("<h2>").append(escape(file.name())).append("</h2>\n<pre>\n");
            highlight(file, review.findings(), sb);
            sb.append("</pre>\n");
        }
        sb.append("<h2>Issues</h2>\n<ol>\n");
        for (int i = 0; i < review.findings().size(); i++) {
            Finding f = review.findings().get(i);
            sb.append("<li><a href=\"#f").append(i + 1).append("\">").append(f.severity()).append(' ').append(f.code())
                    .append(' ').append(escape(f.file() + " " + f.where())).append("</a> &quot;")
                    .append(escape(f.subject())).append("&quot;: ").append(escape(f.detail())).append("</li>\n");
        }
        return sb.append("</ol>\n</body>\n</html>\n").toString();
    }

    /**
     * Writes the raw file with a mark around each of its findings. The file is cut at every start and end of a
     * finding, and each piece sits inside the marks of the findings that cover it, outer ones first. Open marks are
     * kept while they still cover the piece; from the first that does not, they are closed and the rest opened
     * again. So a finding inside another is nested in its mark, one that overlaps another partly comes out as
     * adjacent pieces, and the page stays well-formed. A finding with no length gets an empty mark at its offset.
     */
    private static void highlight(SourceFile file, List<Finding> findings, StringBuilder sb) {
        // Each Integer here is a 0-based index into findings; finding i has the anchor f(i + 1).
        List<Integer> mine = new ArrayList<>();
        TreeSet<Integer> cuts = new TreeSet<>(List.of(0, file.raw().length()));
        for (int i = 0; i < findings.size(); i++) {
            if (findings.get(i).file().equals(file.name())) {
                mine.add(i);
                cuts.add(findings.get(i).offset());
                cuts.add(findings.get(i).offset() + findings.get(i).length());
            }
        }
        mine.sort(Comparator.comparingInt((Integer i) -> findings.get(i).offset())
                .thenComparingInt(i -> -findings.get(i).length()));
        List<Integer> open = List.of();
        for (int at : cuts) {
            List<Integer> covering = new ArrayList<>();
            StringBuilder empty = new StringBuilder();
            for (int i : mine) {
                Finding f = findings.get(i);
                if (f.offset() <= at && at < f.offset() + f.length()) {
                    covering.add(i);
                } else if (f.offset() == at && f.length() == 0) {
                    empty.append(openTag(i, f, at)).append("</mark>");
                }
            }
            int keep = sharedPrefix(open, covering);
            sb.append("</mark>".repeat(open.size() - keep)).append(empty);
            for (int i : covering.subList(keep, covering.size())) {
                sb.append(openTag(i, findings.get(i), at));
            }
            open = covering;
            Integer next = cuts.higher(at);
            sb.append(escape(file.raw().substring(at, next == null ? at : next)));
        }
    }

    /** How many of the open marks, from the outermost, also cover the next piece, so they can stay open. */
    private static int sharedPrefix(List<Integer> open, List<Integer> covering) {
        int keep = 0;
        while (keep < Math.min(open.size(), covering.size()) && open.get(keep).equals(covering.get(keep))) {
            keep++;
        }
        return keep;
    }

    /** The opening tag of a piece of finding i. The first piece starts at the finding's offset and carries its id. */
    private static String openTag(int i, Finding finding, int at) {
        String id = at == finding.offset() ? " id=\"f" + (i + 1) + "\"" : "";
        String title = finding.code() + " " + finding.severity() + ": " + finding.detail();
        return "<mark class=\"f" + (i + 1) + "\"" + id + " title=\"" + escape(title) + "\">";
    }

    /** Escapes the five characters HTML reads as markup, so no draft text can become a tag or an attribute. */
    static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
