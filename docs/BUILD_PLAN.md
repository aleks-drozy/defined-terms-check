# Build plan: defined-terms-check

Written by the build manager on 2026-11-23 (plan step 2). The build spec and the round 2 plan are the
contract; this file splits the build into modules in dependency order and says what each must deliver.
`USER_GUIDE.md` is the contract for every rule the checker applies: when the code and the guide disagree,
the guide wins, or the guide is clarified and the change is recorded in `DECISIONS.md` (the oracle step
worked from the guide as committed in `f9c40fa`).

## Rules for every module

- Read `DECISIONS.md` and this file first. Build only your module, with its tests, then run
  `.\mvnw.cmd -B verify` (one Maven build at a time) and commit when it is green. Conventional commit
  messages, local commits only, ending with the co-author line the orchestrator gives.
- Shared code rules (spec section 3): JDK only; `Locale.ROOT` in every `String.format`; no `formatted`; UTF-8
  stated on every read and write; no wall clock, default zone, sleep, thread, network or reflection; records
  and plain loops; classes under 150 lines where possible and never over 200; no line over 120 characters; one
  statement per line; ASCII source and console output; paths printed with forward slashes; every test class
  name ends in `Test`. Hash collections are allowed, but every output is sorted (by file, offset, code) before
  it is printed or written.
- Regular expressions are bounded: no nested unbounded quantifiers. A character loop is often simpler.
- Offsets: positions inside the model (`Clause`, `CoverField`, `Definition`, `Use`, `CoverLink`) are positions
  in the normalised `SourceFile.text`. Only `Finding.offset` and `Finding.length` are raw-file positions,
  mapped through `rawOffset`, so highlights point at the text as written.
- A finding is identified by code, file, where and subject, as the guide's "Where each finding points" and
  each code's section define them. `Finding.key()` returns `CODE|file|where|subject`, the form of the oracle's
  delta lines.
- Never edit `drafts/clean-control/*`, the oracle's files (`drafts/edited/*`, `expected/edited.delta.txt`,
  `oracle/NOTES.md`, the oracle's rows of `drafts/CHANGES.md`), or the stop list. A wrong test is fixed and the
  reason recorded in `DECISIONS.md`; a test is never deleted or weakened to get a green build.
- Size: hard cap 3,450 counted Java lines (main plus test), target 2,650. Each module has a budget below; run
  `java src\main\java\terms\Main.java counts` before committing. Over budget means simplify before moving on.

## Modules

Budgets are counted lines added (main plus test). The figure before module 1 was 428, from `counts` after
commit `f9c40fa`.

| Id | Module | Package | Budget | Needs | Acceptance criteria served |
|---|---|---|---|---|---|
| M1 | Reader, normaliser and hygiene scans | `terms.read` | 260 | nothing | 7, 12, 13, robustness |
| M2 | Structure | `terms.structure` | 230 | M1 | 3, 4, 5 |
| M3 | Definitions and uses | `terms.define` | 260 | M2 | 3, 9 |
| M4 | Checker and the definition checks | `terms.check` | 250 | M3 | 3 |
| M5 | Reference and blank checks, hand-written slot | `terms.check` | 230 | M4 | 1, 3 |
| M6 | UNDEFINED phrase rule | `terms.check` | 200 | M5 | 3, 4; size checkpoint after it |
| M7 | Text review and command line | `terms.report`, `terms.Main` | 260 | M6, oracle files | 2, 3, 5, 11, 12 |
| M8 | HTML review, README and drift tests | `terms.report`, docs | 210 | M7 | 2, 7, 11, 21, 24 |

Readers and structure (M1, M2) may be built while the oracle step runs. From M4 on, tests may use
`drafts/edited` once the oracle's files are committed; M7 and M8 need them.

Size checkpoint after M6 (`DECISIONS.md`, "Size checkpoint"): `counts` printed 2517, over the spec's 2,250, so
the spec's cut order was applied: no screenshot, metamorphic relations M4 and M6 cut, no terms index in the
HTML review, and no unit test beyond the minimums of spec section 11 in any later step. M8's budget was 240
before the cut. After the cut `counts` printed 2380. From here each step has a ceiling, the `counts` figure it
must end at or under: M7 2,640; M8 2,850; the test engineer's step 3,080. A step that is over its ceiling after
one simplification applies the next cuts listed in `DECISIONS.md` ("Size checkpoint"), in that order, until it
is at or under, and records them. Over the 3,450 cap at any point means stop and cut.

### M1. Reader, normaliser and hygiene scans

- `record SourceFile(String name, boolean coverPage, String raw, String text, int[] rawOffset,
  List<CoverLink> links)`. `rawOffset` has `text.length() + 1` entries; the last maps the end of the text, so
  an end offset maps too.
- `record CoverLink(String field, int offset)`: the field name and its position in `text`.
- `record Agreement(String name, List<SourceFile> files)`, files in name order.
- `Normaliser.normalise(String raw)` as the spec gives it, plus `normalise(String name, String raw)`, which
  sets `name` and `coverPage` (name starts with `cover-page`). Rules: the guide's "What it reads".
- `DraftReader.read(Path folder)`: `.md` and `.txt` files only, name order, strict UTF-8 decoding. A missing
  folder, a folder with no such file, a file that is not UTF-8, or a second cover page file (one cover page per
  agreement is supported; add that sentence to the guide's "What it reads") throws an unchecked
  `DraftReadException` with a plain message. `Main` maps it to exit 2 in M7.
- Tests: `NormaliserTest`, at least 8 cases, each checking the offset map (curly quotes built from Java
  unicode escapes, non-breaking space, bold markers, tags, the `coverpage_link` span and its link offset,
  `<label>` text, a mix); `DraftReaderTest` (name order, cover page flag, the read errors).
- Hygiene scans, so every later module is guarded: `StructureTest` (the `LineCounter` limits on the repo),
  `AsciiSourceTest` (every `.java`, `.md`, `.yml`, `.cmd`, `.sh`, `.properties`, `.csv` and `.txt` file outside
  `target` and `.git`, the drafts and `expected/` included, has no byte at or above 128),
  `DeterminismRulesTest` (scans `src/main/java` for the round 2 list in the failover-bench spec section 3,
  without the `new HashMap` and `new HashSet` entries, which this spec allows).
- Done when: `.\mvnw.cmd -B verify` is green with these test classes in the Surefire summary.

### M2. Structure

- `record Clause(String file, String number, List<String> subLetters, int start, int end, int line)`;
  `ClauseIndex.build(Agreement)` over body documents only, with `boolean exists(String number, String letter)`
  (letter null for a whole clause), `List<Clause> clauses()` and the clause at a file position.
- `record CoverField(String name, String value, int offset, int line, List<OptionGroup> groups)`,
  `record OptionGroup(int boxes, int ticked, int offset)`, `CoverPage.fields(SourceFile)`: heading and
  `Label:` fields in position order. A heading field with `Label:` lines takes the whole text of its section
  after the heading as its value, so it is never blank; each label field has its own value (guide, "Cover page
  fields"). `CoverPage.inSignatureTable(SourceFile, int offset)`.
- `Where.of(SourceFile, ClauseIndex, List<CoverField>, int offset)`: `cl N`, a field name, or `top`.
- `Sentences.startsSentence(String text, int wordStart)` and `Sentences.onHeadingLine(String text, int
  offset)`, from the guide's "Headings and sentence starts". M4 (`CASE`) and M6 (`UNDEFINED`) use them.
- Tests (not named `StructureTest`, which is the size test): `ClauseIndexTest`, `CoverPageTest`,
  `SentencesTest`, at least 8 cases in all: clause numbering styles, lettered sub-clauses, headings and
  `Label:` lines, values, option groups, the signature table, where strings, sentence starts.
- Done when: `.\mvnw.cmd -B verify` is green with these test classes in the Surefire summary.

### M3. Definitions and uses

- `enum Pattern { PARENTHETICAL, MEANS, COVER_FIELD }`; `record Definition(String term, String file, String
  where, int offset, int line, Pattern pattern, String wording)`, where `offset` is the first character of the
  term and `wording` the matched text (for a field, its value).
- `DefinitionFinder.find(Agreement, ClauseIndex, List<CoverField>)`, from the guide's "The three definition
  patterns". The cover fields are those of the agreement's one cover page.
- `record Use(String term, String file, int offset, int length, int line, boolean exactCase, boolean
  viaLink)`; `UseFinder.find(Agreement, List<Definition>)`, from the guide's "Uses": ignoring case, whole
  words, longest first, definition spans and the signature table skipped, each link one use with
  `viaLink` true and its text not scanned again.
- Tests: `DefinitionPatternTest` (criterion 9: at least 2 matching and 2 non-matching cases per pattern,
  `(defined below)` among them, and a curly-quoted term built from Java unicode escapes), `UseFinderTest`.
- Done when: `.\mvnw.cmd -B "-Dtest=DefinitionPatternTest" test` passes and `.\mvnw.cmd -B verify` is green.

### M4. Checker and the definition checks

- `record Finding(IssueCode code, Severity severity, String file, String where, int offset, int length, String
  subject, String detail)` with `key()`; `record ReviewInput(Agreement agreement, ClauseIndex clauses,
  List<CoverField> fields, List<Definition> definitions, List<Use> uses)`; `interface Check`; `record
  Review(Agreement agreement, List<Definition> definitions, List<Use> uses, List<Finding> findings)`;
  `Checker.review(Agreement)`, running every check and sorting findings by file, offset, code.
- `UnusedCheck`, `DefinedTwiceCheck` (detail of the cross-file WARN starts "check they agree"), `CaseCheck`,
  each exactly as its section of the guide says.
- Tests: `UnusedCheckTest`, `DefinedTwiceCheckTest`, `CaseCheckTest`, each with a case that fires and a
  look-alike that must not (a term inside its own definition, a field used only on the cover page, a repeat
  across files against one in the same file, a lower-case use that starts a sentence or sits on a heading).
  Small drafts go in `src/test/drafts/<check>/` or a `@TempDir`.
- Done when: `.\mvnw.cmd -B verify` is green with these test classes in the Surefire summary.

### M5. Reference and blank checks, hand-written slot

- `BrokenXrefCheck`, `MissingCoverFieldCheck`, `BlankCheck`, exactly as the guide's sections say.
- `UsedBeforeDefinedCheck`: an empty class returning no findings, registered in `Checker`, for Alex to fill.
- `UsedBeforeDefinedTest`: one test method, disabled with
  `@Disabled("Left for Alex to write by hand: USED_BEFORE_DEFINED. See the cheat sheet, drill 1.")`, and two
  drafts in `src/test/drafts/used-before-defined/` (a term used before its definition, and one defined first).
- Tests: `BrokenXrefCheckTest` (missing clause, missing sub-clause, a valid reference, `Section` with no
  number, lower-case `section`), `MissingCoverFieldCheckTest`, `BlankCheckTest` (a placeholder, a Markdown
  link, a checkbox, an empty field, groups with none and two ticked, the signature table).
- Done when: `.\mvnw.cmd -B verify` is green and its summary shows exactly 1 skipped.

### M6. UNDEFINED phrase rule

- `UndefinedCheck` with a small `Phrases` class: words, runs, trim, size and split, counted occurrences,
  exactly steps 1 to 6 of the guide's `UNDEFINED` section, using `Sentences` and `StopList.contains`.
- Tests: `UndefinedPhraseTest` (at least 6: a possessive, a run ended by punctuation or a number, the trim, the
  six-word split example, a sentence-initial run, a heading line, a stop-list phrase) and a case that fires
  with a look-alike that does not.
- Done when: `.\mvnw.cmd -B "-Dtest=UndefinedPhraseTest" test` passes and `.\mvnw.cmd -B verify` is green.
- Then the size checkpoint (plan step 5): the manager runs `counts` and writes the figure in `DECISIONS.md`.
  Over 2,250 means the spec's cut order is applied now.

### M7. Text review and command line

- `TextReport.format(Review)`: the shape in spec section 10, part 2: the source line, the terms index (term,
  defined in, uses, issues), then the findings grouped by code in `IssueCode` order, each with severity, the
  code and its label (`(possible)`, `(review)`), file, where and a plain detail, then
  `SUMMARY <e> errors, <w> warnings`. ASCII only (a non-ASCII character as `\uXXXX`), line feeds only.
- `SampleOutput.edited()` and `SampleOutput.clean()`: the text reviews of `drafts/edited` and
  `drafts/clean-control`.
- `Main`: `review <folder>` (exit 0, 1 or 2 as the guide says, plain message on a read error), `sample
  edited|clean`, and `demo` (no arguments): the header line of spec section 10 word for word, the edited
  draft's review with its source line, the clean control's review with its summary. `codes` and `counts` stay.
  Update `MainTest` and the usage line.
- `expected/clean-control.report.txt`: the first green run of `review drafts/clean-control`, saved by an editor
  as UTF-8 with line feeds (never by shell redirection), committed as printed, with a `DECISIONS.md` line
  giving the command and the commit. Never tuned.
- Tests: `CleanControlGoldenTest` (criterion 5, after normalising carriage returns and path separators),
  `ExitCodeTest` (criterion 3: edited exits 1; the clean control's exit code matches its summary; an empty
  folder and a non-UTF-8 file exit 2), `AsciiOutputTest` (output of `demo`, `sample edited`, `sample clean`,
  `codes` and `counts`), `FixturePathCaseTest` (every data path the code opens has the spelling
  `toRealPath()` returns). No other new test class, and no case beyond what
  these and the `MainTest` update need (cut order, last item).
- Change nothing under `terms.read`, `terms.structure`, `terms.define` or `terms.check`: the tests that repeated
  each check on the sample drafts were cut at the size checkpoint, so until `OracleCaseTest` exists the golden
  file is the guard. Before committing it, check that its findings are the eight clean-control keys listed in
  `DECISIONS.md` ("Size checkpoint").
- Done when: `java src\main\java\terms\Main.java review drafts\edited` prints a finding for each of the seven
  active codes and exits 1, `.\mvnw.cmd -B verify` is green, and `counts` is at or under 2,640.

### M8. HTML review, README and drift tests

- `HtmlReport.write(Review, Path file)`: `<meta charset="utf-8">`; each file of the draft as written,
  HTML-escaped (`&`, `<`, `>`, `"`, `'`); each finding a `<mark>` with an anchor id and a title (code,
  severity, detail) around exactly `raw.substring(offset, offset + length)`, nested when one lies inside
  another and split into adjacent pieces when two overlap partly, so the page stays well-formed; the issue
  list linked to the anchors. No terms index table (cut at the size checkpoint). No script, no style or
  resource fetched from anywhere.
- `review <folder> --html <folder>` writes `review.html` there. The demo writes
  `report/edited/review.html` and `report/clean-control/review.html` and ends with both paths and
  `how to read it: USER_GUIDE.md`.
- README per spec section 12 (first line word for word, the three lines, the Law Society sentence exactly as
  drafted in the spec, the role line as a draft, the blocks, the limits). Blocks come from `sample edited`,
  `sample clean` and `counts`. The screenshot was cut at the size checkpoint, so the first screen shows the
  `sample edited` block and says there is no screenshot (criterion 24, its text fallback). Timing figures are
  added from `evidence/timings.txt` after the DevOps step, never typed in.
- Check the guide's "How to read the HTML review" against what was built (since the size checkpoint it says the
  terms index is in the text review only).
- Tests: `HtmlSafetyTest` (criterion 7: `<script>alert(1)</script>`, `&` and `"` come out escaped; no `<script`
  tag; no `src=` or `href=` to an `http` address; the drafts' own URLs appear only as escaped text),
  `HighlightOffsetTest` (every finding on both drafts), `ReadmeBlocksTest`, `ReadmeFirstScreenTest`. No other test.
- Done when: `.\mvnw.cmd -B verify` is green, `.\demo.cmd` exits 0 with the header and both HTML paths, and
  `counts` is at or under 2,850.

## Not in these modules

These are separate steps run by the orchestrator: the oracle step (`drafts/edited/*`, its `CHANGES.md` rows,
`expected/edited.delta.txt`, `oracle/NOTES.md`); the test engineer (`OracleCaseTest` and the disagreement
log, `MetamorphicTest` with relations M1, M2, M3 and M5, `LongInputTest`, no look-alike beyond the section 11
minimums, ending at or under 3,080 counted lines); the code, security, honesty and adversarial reviews and the
fixer; the DevOps clean-clone rehearsal (criteria 14 to 16 and the demo timing protocol; the screenshot is cut);
the cheat sheet; acceptance.
