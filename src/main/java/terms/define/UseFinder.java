package terms.define;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import terms.read.Agreement;
import terms.read.CoverLink;
import terms.read.SourceFile;
import terms.structure.CoverPage;
import terms.structure.Lines;

/** Finds the uses of defined terms, as USER_GUIDE.md "Uses" defines them. */
public final class UseFinder {

    private UseFinder() {
    }

    /**
     * Every use in the agreement: files in name order, then position. Reading left to right, the longest term
     * written at a position is taken, ignoring case, and the reading goes on after it. Each cover page link is one
     * use, and its text is not read again. The definitions themselves and the signature table hold no uses.
     */
    public static List<Use> find(Agreement agreement, List<Definition> definitions) {
        List<String> terms = new ArrayList<>(definitions.stream().map(Definition::term).distinct().toList());
        terms.sort(Comparator.comparingInt(String::length).reversed());
        List<Use> uses = new ArrayList<>();
        for (SourceFile file : agreement.files()) {
            boolean[] skipped = skipped(file, definitions);
            List<Use> inFile = linkUses(file, terms, skipped);
            inFile.addAll(scan(file, terms, skipped));
            inFile.sort(Comparator.comparingInt(Use::offset));
            uses.addAll(inFile);
        }
        return uses;
    }

    /** Positions that hold no use: the terms of this file's definitions and, on a cover page, the signature table. */
    private static boolean[] skipped(SourceFile file, List<Definition> definitions) {
        String text = file.text();
        boolean[] skipped = new boolean[text.length()];
        for (Definition definition : definitions) {
            if (definition.file().equals(file.name())) {
                Arrays.fill(skipped, definition.offset(), definition.offset() + definition.term().length(), true);
            }
        }
        int table = CoverPage.tableStart(file);
        for (int start = 0; start < text.length(); start = Lines.end(text, start) + 1) {
            if (CoverPage.inSignatureTable(text, table, start)) {
                Arrays.fill(skipped, start, Lines.end(text, start), true);
            }
        }
        return skipped;
    }

    /** One use for each link outside the skipped text. Every link's text is then skipped, so it is read once. */
    private static List<Use> linkUses(SourceFile file, List<String> terms, boolean[] skipped) {
        List<Use> uses = new ArrayList<>();
        int[] lineStarts = Lines.starts(file.text());
        for (CoverLink link : file.links()) {
            int end = link.offset() + link.field().length();
            if (clear(skipped, link.offset(), end)) {
                String term = termFor(link.field(), terms);
                int line = Lines.number(lineStarts, link.offset());
                uses.add(new Use(term, file.name(), link.offset(), link.field().length(), line,
                        term.equals(link.field()), true));
            }
            Arrays.fill(skipped, link.offset(), end, true);
        }
        return uses;
    }

    /** The uses found by reading the text left to right. The line counts the line feeds passed so far. */
    private static List<Use> scan(SourceFile file, List<String> terms, boolean[] skipped) {
        String text = file.text();
        List<Use> uses = new ArrayList<>();
        int line = 1;
        int i = 0;
        while (i < text.length()) {
            // A hyphen before the match makes it part of a longer word, as in non-confidential information.
            boolean inWord = letterOrDigit(text, i - 1) || i > 0 && text.charAt(i - 1) == '-';
            String term = skipped[i] || inWord ? null : longestAt(text, i, terms, skipped);
            if (term != null) {
                uses.add(new Use(term, file.name(), i, term.length(), line, text.startsWith(term, i), false));
                i += term.length();
            } else {
                if (text.charAt(i) == '\n') {
                    line++;
                }
                i++;
            }
        }
        return uses;
    }

    /**
     * The longest term written at i, or null. The terms are longest first. Of two terms that differ only in
     * capitals, the one written with the same capitals is taken.
     */
    private static String longestAt(String text, int i, List<String> terms, boolean[] skipped) {
        String best = null;
        for (String term : terms) {
            if (best != null && term.length() < best.length()) {
                break;
            }
            // The first match is the longest; another of the same length wins only when written with its capitals.
            if (writtenAt(text, i, term, skipped) && (best == null || text.startsWith(term, i))) {
                best = term;
            }
        }
        return best;
    }

    /** True when the term is written at i ignoring case, with no letter or digit after it and nothing skipped. */
    private static boolean writtenAt(String text, int i, String term, boolean[] skipped) {
        int end = i + term.length();
        return text.regionMatches(true, i, term, 0, term.length()) && !letterOrDigit(text, end)
                && clear(skipped, i, end);
    }

    /** The defined term a link names, ignoring case and preferring the same capitals, or else the link's text. */
    private static String termFor(String field, List<String> terms) {
        if (terms.contains(field)) {
            return field;
        }
        return terms.stream().filter(field::equalsIgnoreCase).findFirst().orElse(field);
    }

    private static boolean clear(boolean[] skipped, int start, int end) {
        for (int i = start; i < end; i++) {
            if (skipped[i]) {
                return false;
            }
        }
        return true;
    }

    private static boolean letterOrDigit(String text, int i) {
        return i >= 0 && i < text.length() && Character.isLetterOrDigit(text.charAt(i));
    }
}
