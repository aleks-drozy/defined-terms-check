package terms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import terms.check.Checker;
import terms.check.Review;
import terms.define.Definition;
import terms.define.Use;
import terms.read.Agreement;
import terms.read.DraftReader;
import terms.read.Normaliser;
import terms.read.SourceFile;
import terms.report.SampleOutput;

/**
 * Criterion 6 and spec section 11: seeded edits of the clean control, each with an exact expected change in the
 * findings, compared as CODE|file|where|subject|SEVERITY. Relations M4 and M6 were cut at the size checkpoint
 * (DECISIONS.md). An edit counts as distinct by what it targets (the term, the definition, the clause and form, the
 * field); the fresh words and placeholders drawn for it do not make it a different edit. Every draw is seeded.
 */
class MetamorphicTest {

    private static final long SEED = 20261123L;
    private static final int DRAWS = 25;
    private static final String COVER = "cover-page.md";
    private static final String TERMS = "standard-terms.md";
    /** Words in neither draft, none a month or day name or a stop-list first word. */
    private static final List<String> FRESH = List.of("Zorvex", "Quillon", "Brantor", "Velmora", "Kestrin", "Dravon");
    private static final Agreement READ = DraftReader.read(Path.of(SampleOutput.CLEAN));
    private static final Map<String, String> CLEAN_RAW = new TreeMap<>(READ.files().stream()
            .collect(Collectors.toMap(SourceFile::name, SourceFile::raw)));
    private static final Review BASE = Checker.review(READ);
    /** The filled cover page values M5 blanks: each field and its line as written in the clean control. */
    private static final Map<String, String> VALUES = new TreeMap<>(Map.of("Purpose",
            "Evaluating whether to enter into a business relationship with the other party.", "Effective Date",
            "March 1, 2027", "Governing Law", "Governing Law: Example State", "Jurisdiction",
            "Jurisdiction: courts located in Example County, Example State", "MNDA Modifications", "None."));

    @Test
    void m1RenamingAMultiWordDefinedTermEverywhereChangesNothingButItsName() {
        CLEAN_RAW.values().forEach(raw -> FRESH.forEach(word -> assertFalse(raw.contains(word), word)));
        List<String> terms = BASE.definitions().stream().map(Definition::term).filter(term -> term.contains(" "))
                .distinct().toList();
        relation("M1 rename a multi-word defined term everywhere", 1, terms.size(), random -> {
            String term = terms.get(random.nextInt(terms.size()));
            UnaryOperator<String> rename = renamer(term, shuffled(random));
            Map<String, String> edited = new TreeMap<>();
            CLEAN_RAW.forEach((name, raw) -> edited.put(name, rename.apply(raw)));
            assertEquals(ids(BASE).stream().map(rename).toList(), ids(review(edited)), "M1 rename " + term);
            return term;
        });
    }

    @Test
    void m2DeletingTheParenthesesThatDefineATermUsedTwiceAddsOneUndefinedAndRemovesOnlyFindingsAboutIt() {
        List<Definition> targets = BASE.definitions().stream().filter(MetamorphicTest::m2Target).toList();
        relation("M2 delete the parentheses that define a term used twice", 2, targets.size(), random -> {
            Definition target = targets.get(random.nextInt(targets.size()));
            SourceFile file = READ.files().stream().filter(f -> f.name().equals(target.file())).findFirst().get();
            int at = file.rawOffset()[target.offset()];
            String raw = file.raw();
            List<String> delta = delta(target.file(), raw.substring(0, raw.lastIndexOf(" (", at))
                    + raw.substring(raw.indexOf(')', at) + 1));
            String label = "M2 delete the definition of " + target.term() + ": " + delta;
            assertEquals(1, delta.stream().filter(line -> line.startsWith("+ ")).count(), label);
            for (String line : delta) {
                String subject = line.split("\\|")[3];
                assertTrue(line.startsWith("+ UNDEFINED|") && subject.equals(target.term())
                        || line.startsWith("- ") && subject.equalsIgnoreCase(target.term()), label);
            }
            return target.file() + " " + target.term();
        });
    }

    /** An M2 target: a multi-word term with exactly one definition, a parenthetical one, and two or more exact uses. */
    private static boolean m2Target(Definition definition) {
        int definitions = 0;
        for (Definition other : BASE.definitions()) {
            definitions += other.term().equals(definition.term()) ? 1 : 0;
        }
        int exactUses = 0;
        for (Use use : BASE.uses()) {
            exactUses += use.term().equals(definition.term()) && use.exactCase() ? 1 : 0;
        }
        return definition.term().contains(" ") && definition.pattern() == terms.define.Pattern.PARENTHETICAL
                && definitions == 1 && exactUses >= 2;
    }

    @Test
    void m3AddingADefinitionOfAFreshTermThatIsNeverUsedAddsExactlyOneUnused() {
        List<String> forms = List.of(" A party may name a delegate (\"**%s**\").", " \"%s\" means a party's delegate.");
        String raw = CLEAN_RAW.get(TERMS);
        List<Integer> ends = new ArrayList<>();
        for (int number = 1; raw.contains("\n" + number + ". "); number++) {
            ends.add(raw.indexOf('\n', raw.indexOf("\n" + number + ". ") + 1));
        }
        relation("M3 add a definition of a fresh term that is never used", 3, ends.size() * forms.size(), random -> {
            int clause = random.nextInt(ends.size());
            int form = random.nextInt(forms.size());
            List<String> fresh = shuffled(random);
            String term = fresh.get(0) + " " + fresh.get(1);
            String added = String.format(Locale.ROOT, forms.get(form), term);
            int end = ends.get(clause);
            assertEquals(List.of("+ UNUSED|" + TERMS + "|cl " + (clause + 1) + "|" + term + "|WARN"),
                    delta(TERMS, raw.substring(0, end) + added + raw.substring(end)), "M3 add" + added);
            return (clause + 1) + " " + form;
        });
    }

    @Test
    void m5BlankingAFilledCoverPageValueWithAPlaceholderAddsExactlyOneBlank() {
        List<String> placeholders = List.of("[date]", "[fill in]", "[to be agreed]", "[insert value]");
        List<String> fields = new ArrayList<>(VALUES.keySet());
        String raw = CLEAN_RAW.get(COVER);
        relation("M5 blank a filled cover page value", 5, fields.size(), random -> {
            String field = fields.get(random.nextInt(fields.size()));
            String placeholder = placeholders.get(random.nextInt(placeholders.size()));
            String line = "\n" + VALUES.get(field) + "\n";
            assertTrue(raw.indexOf(line) >= 0 && raw.indexOf(line) == raw.lastIndexOf(line), line);
            String blank = VALUES.get(field).startsWith(field + ": ") ? field + ": " + placeholder : placeholder;
            assertEquals(List.of("+ BLANK|" + COVER + "|" + field + "|" + placeholder + "|ERROR"),
                    delta(COVER, raw.replace(line, "\n" + blank + "\n")), "M5 blank " + field);
            return field;
        });
    }

    /**
     * Runs the seeded draws of one relation; each draw checks its edit and returns what the edit targets. D, the
     * number of distinct edits, must be at least 5 or every distinct edit the draft allows. Prints the evidence line.
     */
    private static void relation(String name, int stream, int allowed, Function<Random, String> draw) {
        Random random = new Random(SEED + stream);
        Set<String> edits = new TreeSet<>();
        for (int i = 0; i < DRAWS; i++) {
            edits.add(draw.apply(random));
        }
        int distinct = edits.size();
        assertTrue(distinct >= 5 || distinct == allowed, name + ": " + distinct + " of " + allowed);
        String which = distinct == allowed ? "every distinct edit the draft allows (" + allowed + ")"
                : "at least 5, of " + allowed + " the draft allows";
        System.out.println(name + ": no violation found in " + distinct + " distinct edits (" + DRAWS
                + " seeded draws); D is " + which);
    }

    /** The findings added (+) and removed (-) when one file of the clean control is replaced. */
    private static List<String> delta(String name, String raw) {
        Map<String, String> edited = new TreeMap<>(CLEAN_RAW);
        edited.put(name, raw);
        return OracleCaseTest.delta(ids(BASE), ids(review(edited)));
    }

    private static Review review(Map<String, String> files) {
        return Checker.review(new Agreement(SampleOutput.CLEAN, files.entrySet().stream()
                .map(file -> Normaliser.normalise(file.getKey(), file.getValue())).toList()));
    }

    private static List<String> ids(Review review) {
        return review.findings().stream().map(finding -> finding.key() + "|" + finding.severity()).toList();
    }

    private static List<String> shuffled(Random random) {
        List<String> words = new ArrayList<>(FRESH);
        Collections.shuffle(words, random);
        return words;
    }

    /**
     * Renames the term to fresh words, keeping its linking words so every run keeps its length. The clean control
     * writes each multi-word term only as defined, in lower case or in capitals, so those three forms are renamed.
     */
    private static UnaryOperator<String> renamer(String term, List<String> fresh) {
        String[] words = term.split(" ");
        for (int i = 0; i < words.length; i++) {
            words[i] = List.of("of", "and", "the", "to", "for", "in", "&").contains(words[i]) ? words[i] : fresh.get(i);
        }
        String name = String.join(" ", words);
        return text -> text.replace(term, name).replace(term.toLowerCase(Locale.ROOT), name.toLowerCase(Locale.ROOT))
                .replace(term.toUpperCase(Locale.ROOT), name.toUpperCase(Locale.ROOT));
    }
}
