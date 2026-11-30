# Decisions: defined-terms-check

Non-obvious calls made while building this repo, with the date. Written by the AI agents that built it.
Sections are added as the build goes on. Every figure here comes from a command, and each entry says where it
ran (this repo unless the entry names a scratch folder).

## Build and toolchain log

### S1. Skeleton copied from eu261-rules-engine at tag skeleton-green (2026-11-23)

- Copied in Git Bash with
  `git -C /c/Users/Alex/Projects/eu261-rules-engine archive skeleton-green | tar -x -C /c/Users/Alex/Projects/defined-terms-check`.
  The tag points at commit `93a26340f9b754766b6d1d96f3e3365a6aef944b`. This file was then started afresh.
- Edits made, the shared list for the round 2 repos and nothing more:
  - `pom.xml`: the artifactId is `defined-terms-check`.
  - Package root `rights` renamed to `terms` (folders and `package` and `import` lines).
  - `LineCounter.MAX_TOTAL_LINES` is 3450, this repo's hard cap. The other two limits stay.
    `LineCounterTest` and `CountsTest` named no cap, so they changed only in their package line.
  - `demo.cmd` and `demo.sh` end with `java src\main\java\terms\Main.java %*` and
    `java src/main/java/terms/Main.java "$@"`. The hard-coded word `demo` is gone, so arguments reach `Main`.
  - `Main` and `MainTest` replaced: no arguments, or `demo`, prints one line and exits 0; `counts` prints the
    numbers block; anything else prints the usage line and exits 2. `MainTest` also checks the block shows the cap.
  - `tools/JavaCheck.java`: the fallback line names `terms.Main demo`.
  - `.gitattributes`: `*.md text eol=lf`, `expected/** text eol=lf` and `*.png binary` appended after the
    skeleton's own lines.
  - Executable bit set with `git update-index --chmod=+x mvnw demo.sh` after the first `git add`.
- Unchanged from the tag: `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties` (Maven Wrapper 3.3.4 running
  Maven 3.9.16), every plugin and dependency version in the pom, `.gitignore`, `.github/workflows/ci.yml`, `LICENSE`.
- Left as copied, because the edit list allows no other change to the pom: its `<name>` element still holds the
  display name of the repo the skeleton came from. It does not reach any output. Whether to change it is for the
  manager to decide and record here.
- Checks run on 2026-11-23 from the repo root in Windows PowerShell:
  - `.\mvnw.cmd -B verify`: BUILD SUCCESS.
  - `.\demo.cmd`: printed one line, exit code 0.
  - `.\demo.cmd counts`: printed the three-line numbers block with `(cap 3450)`, exit code 0. Its first line:
    `Java lines (non-blank, non-comment, src/main plus src/test): 297 in 6 files (cap 3450)`.
    This figure goes out of date with the next commit. Run the command for a current one.

### S2. Contract documents for the oracle step (2026-11-23)

- Written by the build manager before any checker code, from spec sections 5 and 7: `USER_GUIDE.md` (the
  issue-code section with the `codes:start` and `codes:end` block, the `UNDEFINED` phrase rule of spec section
  5.5 copied into the `UNDEFINED` section, the stop list, and the rest of the guide's outline),
  `drafts/clean-control/*`, the clean-control rows of `drafts/CHANGES.md`, and `NOTICE.md`.
- Code that goes with them: `IssueCode` (with the severity label and one-line meaning of each code),
  `Severity`, `StopList` and the `codes` command. `UserGuideCoverageTest`, the test the spec names, checks that
  every code has a `### CODE` section, that `codes` prints exactly the block between the markers (fence lines
  left out), and that the stop list section names every word in `StopList`.
- The clean control was made in Git Bash from the saved files in `C:\scratch\round2-sources\legal-fintech-ai\`:
  `tail -n +6` to drop the saved-file header, `sed` to change curly quotes and apostrophes to ASCII, then `sed`
  for each cover page fill. Every change is a row in `drafts/CHANGES.md`. The cover page line
  `List any modifications to the MNDA` was treated as a placeholder and filled with `None.`.
- Points the spec leaves open, settled in the guide so the oracle step and the builders work from one reading.
  Each is the plainest reading of the spec; none was chosen to remove a clean-control finding.
  1. Every finding is identified by code, file, where and subject. Where is `cl N` in a body document, the
     field name on a cover page, or `top` before the first clause or field. The subject of each code is stated
     in its section. These are the keys of the oracle's delta lines.
  2. Uses are matched ignoring case, longest term first, outside every definition. Only exact-case uses and
     links count as used for `UNUSED`; the others are what `CASE` looks at.
  3. Numbered clauses are looked for in body documents only.
  4. A field's value ends at the next heading, the next `Label:` line or the signature table. A `Label:` line
     starts with one to four capitalised words and a colon. A heading field with `Label:` lines is not checked
     for a value itself; its label fields are.
  5. The signature table is the lines starting with `|` after the last level-3 heading, as the spec words it.
     Text after the table is checked as part of the last field's section.
  6. Sentence starts also skip checkbox marks, and "after a full stop and a space" is read as: the nearest
     character before the word that is not a space is `.`, `?`, `!` or `:`.
  7. An `UNDEFINED` occurrence is a place where the phrase rule's cutting produces the candidate; a candidate
     is never searched for inside a longer run. Candidates keep their capitals, and uses are counted across all
     files of the agreement.
  8. `DEFINED_TWICE` gives one finding per definition after the first, in reading order: ERROR when an earlier
     definition of the term is in the same file, WARN otherwise.
  9. `CASE` gives one finding per use, so relation M6 adds exactly one. Text written entirely in capitals is
     not exempt.
  10. `BROKEN_XREF` reads `Section`, `Clause` and `Paragraph` with a capital letter, followed by `N`, `N.N`,
      `N(x)` or `N.N(x)`.
  11. Bracket text for `BLANK` runs from a `[` to the next `]` on the same line. A placeholder inside a value is
      one finding; the field still has a value.
  12. In the parenthetical and means patterns the quoted term starts with a capital letter, stays on one line
      and is at most 60 characters long.
- The stop list was fixed here, before any run: the twelve month names, the seven day names, and the first
  words Section, Clause, Paragraph, Schedule and Annex, compared ignoring case.
- The pom's `<name>` element is left as copied. The shared edit list for the skeleton allows only the
  artifactId to change in the pom. It reaches no output. Changing it is a point for Alex before any push.
- `OracleCaseTest` is written in the test engineer's step (plan step 6, which runs the comparison against the
  oracle files), not in a build module, so no builder's commit waits on a disagreement being settled.

## Oracle step

### Folder prepared for the oracle step (2026-11-23)

- `C:\scratch\round2-oracle\defined-terms-check\` did not exist (`test -e` printed nothing), so nothing was
  renamed. It was made in Git Bash from the files as committed in `f9c40fa`, with
  `R=/c/Users/Alex/Projects/defined-terms-check` and `O=/c/scratch/round2-oracle/defined-terms-check`:

  ```
  mkdir -p "$O/drafts/clean-control"
  cp "$R/USER_GUIDE.md" "$O/USER_GUIDE.md"
  cp "$R/drafts/CHANGES.md" "$O/drafts/CHANGES.md"
  cp "$R/drafts/clean-control/cover-page.md" "$R/drafts/clean-control/standard-terms.md" "$O/drafts/clean-control/"
  cp <manager scratchpad>/BRIEF.md "$O/BRIEF.md"
  ```

- `cmp` showed each copied file identical to the repo's. No source code, no tests, and no saved source file:
  spec section 8 lists only the user guide, the clean-control drafts, `CHANGES.md` and a brief.
- Files given: `USER_GUIDE.md`, `drafts/clean-control/cover-page.md`, `drafts/clean-control/standard-terms.md`,
  `drafts/CHANGES.md`, and `BRIEF.md` (written by the manager: where to work, what to write, the rules for the
  edited draft, the delta format of spec section 8, and when it is done). The brief is not copied back.
- Listing before the oracle step (`find . -type f | sort`, with sizes in bytes from `wc -c`):

  ```
  6741 ./BRIEF.md
  17508 ./USER_GUIDE.md
  3181 ./drafts/CHANGES.md
  1759 ./drafts/clean-control/cover-page.md
  7472 ./drafts/clean-control/standard-terms.md
  ```

- Expected back: `drafts/edited/cover-page.md`, `drafts/edited/standard-terms.md`, `drafts/CHANGES.md` with
  the oracle's rows, `expected/edited.delta.txt`, `oracle/NOTES.md`.
- Still to record at copy-back: the listing after, the copy-back command and the commit hash.

### Oracle outputs copied back (2026-11-23)

- The oracle agent reported it was done: 17 edits (11 in the standard terms, 6 on the cover page), and a delta
  of 11 `+` lines and 1 `-` line. It ran no checker, because its folder holds no checker code.
- Listing of the folder after the oracle step, before copy-back (same command as the listing before):

  ```
  6741 ./BRIEF.md
  17508 ./USER_GUIDE.md
  7112 ./drafts/CHANGES.md
  1759 ./drafts/clean-control/cover-page.md
  7472 ./drafts/clean-control/standard-terms.md
  1774 ./drafts/edited/cover-page.md
  7765 ./drafts/edited/standard-terms.md
  1898 ./expected/edited.delta.txt
  25267 ./oracle/NOTES.md
  6957 ./work/Scan.java
  2627 ./work/apply_edits.pl
  17069 ./work/guide-flat.txt
  4173 ./work/scan-clean.txt
  4475 ./work/scan-edited.txt
  ```

- Inputs checked unchanged with `cmp`: `USER_GUIDE.md` and both clean-control drafts in the folder are identical
  to the repo's, and the first 3181 bytes of the folder's `drafts/CHANGES.md` (`head -c 3181 | cmp`) are
  identical to the repo's committed copy, so the clean-control rows are untouched and 17 rows were appended.
- Checked before copying, without changing anything: the five outputs have no byte at or above 128 and no
  carriage return, so `.gitattributes` changes nothing on commit. The dash, company-name and wording greps of
  spec criteria 17 to 19 found nothing in them, nor in the lines the oracle added to the drafts.
- Copy-back command, in Git Bash with the same `R` and `O` as above. `test -e` on the three target folders
  printed nothing first.

  ```
  mkdir -p "$R/drafts/edited" "$R/expected" "$R/oracle"
  cp "$O/drafts/edited/cover-page.md" "$O/drafts/edited/standard-terms.md" "$R/drafts/edited/"
  cp "$O/drafts/CHANGES.md" "$R/drafts/CHANGES.md"
  cp "$O/expected/edited.delta.txt" "$R/expected/edited.delta.txt"
  cp "$O/oracle/NOTES.md" "$R/oracle/NOTES.md"
  ```

- `cmp` showed each copied file identical to the oracle's. Nothing in them was edited. `sha256sum` in the repo:

  ```
  9c841c792b4ce017798e2b1eaeb12b05e333ab0fead10a134a04ae692729e7ac *drafts/edited/cover-page.md
  ee96c7aba9bdbcd0b8b0290a0355f694920cc8fe69696df95cea023ebf4e8d54 *drafts/edited/standard-terms.md
  7c7b3e87299c08030d8594a972ab22b6a5661faae4d8c1cbcb0b0b6e703413e7 *drafts/CHANGES.md
  ecabc64ba2b8504c1b4693a100502a0f24d2527657f73a6380a04037a3b555c2 *expected/edited.delta.txt
  69d47b0f78f510937700e9bedc8b1ac761f127ffe4394770a535069135fbbd7a *oracle/NOTES.md
  ```

- Listing of the folder after copy-back: the same 14 files with the same sizes as the listing above.
- Not copied back: `BRIEF.md` (the manager's), `USER_GUIDE.md` and the clean-control drafts (copies of the
  repo's), and `work/`, because spec section 8 names only the five outputs. `oracle/NOTES.md` names
  `work/Scan.java`, the agent's own counting helper (not the checker), and its two output files; they stay in
  the scratch folder. `work/` also holds the script the agent used to apply its edits and a flattened copy of
  the guide.
- Spec section 8 step 4 (`OracleCaseTest`) is not run here: there is no checker code yet. It is written and run
  in the test engineer's step (plan step 6), as S2 says. The points the oracle settled where the guide is open
  are under "Gaps and ambiguities" in `oracle/NOTES.md`; any that disagree with the checker go to the
  disagreement log below.
- Commit: `test: edited draft and expected changes from the oracle step`, hash
  `59b71a58fa0170ae39bb1c13a0628b80de750a64` (`git rev-parse HEAD` after it). This line was added by the next
  commit, because a commit cannot hold its own hash. `git show HEAD:<path> | cmp - "$O/<path>"` showed each
  committed file identical to the oracle's.

## Modules

### M1. Reader, normaliser and hygiene scans (2026-11-23)

- `terms.read`: `SourceFile`, `CoverLink`, `Agreement`, `Normaliser`, `DraftReader` and `DraftReadException`, as
  M1 of the build plan (kept outside this repo) gives them. Points the plan leaves open:
  1. `rawOffset[text.length()]` is `raw.length()`. `SourceFile.rawEnd(textEnd)` is the raw position just after
     the last kept character before `textEnd`, so a highlight of a term written `("**MNDA**")` stops before the
     closing bold marker, which `rawOffset[textEnd]` would take in. Later modules may use either.
  2. `Agreement.name` is the folder path as given, with forward slashes (for example `drafts/edited`).
  3. `Normaliser.normalise(raw)` gives an empty file name, so the text is read as a body document.
  4. A link's field is the normalised text between `<span class="coverpage_link">` and the next `</span>`. A
     link that never closes records nothing.
  5. File names are sorted as strings, not as `Path` objects, because Windows compares paths ignoring case and
     the order could then differ between operating systems.
  6. Read errors, each a `DraftReadException` with a plain message and forward slashes: `no such folder: X`,
     `no .md or .txt file in X`, `X/name is not UTF-8 text`, `X/name is a second cover page file; one cover page
     per agreement is supported`, and `cannot list X` or `cannot read X/name` for any other I/O failure. The
     one-cover-page sentence was added to the guide's "What it reads".
- Hygiene scans, in package `terms`: `StructureTest` (the three `LineCounter` limits on the repo),
  `AsciiSourceTest` (the eight file types outside `target` and `.git`; it also fails if the drafts or
  `expected/` stop being scanned) and `DeterminismRulesTest` (the round 2 list of the failover-bench spec
  section 3, without `new HashMap` and `new HashSet`). The ASCII and determinism tests each have a case showing
  the scan finds a planted break.
- `DeterminismRulesTest` also bans `Locale.getDefault`, and `.toLowerCase()` and `.toUpperCase()` with no
  argument, because they read the default locale: ground rule 29 of the build's plan says main code reads no
  default locale and a test checks it, and the failover-bench list covers only `String.format` and
  `formatted`. Use `toLowerCase(Locale.ROOT)` or `equalsIgnoreCase`. A banned name inside a comment is found
  too; the scan stays a plain text search.
- For later builders: a Java unicode escape written through the agent's file tools came out as the character
  itself. `AsciiSourceTest` caught it, and the escapes were put back with `perl`, writing the backslash as
  `\x5C`. Check new escapes with `od -c`.
- Size: `java src/main/java/terms/Main.java counts` printed 852 counted Java lines after this module. The same
  command on `git archive` of commit `3acc69f` in a scratch folder printed 428, so the module added 424 lines
  against its budget of 260. The brief's five test classes, with their imports, are most of the difference;
  the code was simplified once before this figure (from 493 added).

### M2. Structure (2026-11-23)

- `terms.structure`: `Clause`, `ClauseIndex` (`build`, `clauses`, `exists`, and `at(file, offset)` for the clause
  at a position), `CoverField`, `OptionGroup`, `CoverPage` (`fields`, `inSignatureTable`), `Where`, `Sentences`
  (`startsSentence`, `onHeadingLine`), and a small public `Lines` helper (line start, end and number, heading
  level) for later modules. Points the guide leaves open, each the plainest reading of its "Structure" section:
  1. A clause starts at the first column with `N.`, `N.N` or `N.N.` (one to four digits each), then a space or the
     end of the line. `5 days`, `3.Text` and an indented `4.` start no clause. Clause positions are half-open:
     `at` gives the clause with `start <= offset < end`, and null before the first clause.
  2. Sub-clause letters are kept once each, in the order they first appear. A bracket straight after a digit,
     as in `Section 6(d)`, is neither at a line start nor after a space, so it makes no sub-clause. This is the
     reading in `oracle/NOTES.md` (gaps, item 3).
  3. A field's offset is the first character of its name; an empty `### ` heading is no field. A value is its
     non-blank lines, trimmed and joined by one space. A heading field's value is its whole section up to the
     signature table, label lines included: with no labels that is the same text the guide's value rule gives.
  4. A heading of any other level ends a field's section, so a `Label:` line after it is no field. `Where.of`
     on a cover page names the last field whose line starts at or before the position (`top` before the first),
     because the guide offers no other name after the first field. No draft has such a heading.
  5. A checkbox line joins the option group of the open `Label:` field, or of the heading field when no label is
     open. Checkbox lines before the first level-3 heading belong to no field.
  6. The signature table is a cover page line starting `|` with no `### ` line after it. It ends the value of
     the heading and label fields above it; a line after the table still points at the last field.
  7. "The first word on its line" is read as: no letter or digit comes before the word on its line except inside
     the markers `N.`, `N.N`, `(a)`, `[x]`, `[X]` and `[ ]`. Quotes, brackets, `#`, `-` and `*` are not words, so
     the term in a line that starts `"Term" means` starts a sentence. Heading lines start in the first column.
- Checked against the oracle's reading without running any check: both drafts have eleven clauses with
  sub-clauses only in 2 (a to c), 3 (a to d) and 6 (a to c), as `oracle/NOTES.md` lists them, and on the edited
  cover page the fields, the `Effective Date` and `Jurisdiction` values, the two option groups, the where of the
  `By signing` line and of `CC BY` (`MNDA Modifications`) and the signature table agree with the notes.
  `ClauseIndexTest` and `CoverPageTest` keep these checks. No disagreement.
- For later builders: a double backslash written in a Bash heredoc came out as a single one, so the regular
  expressions did not compile; they were fixed with `perl`, writing the backslash as `\x5C`.
- Size: `java src/main/java/terms/Main.java counts` printed 1289 counted Java lines after this module, against
  852 for commit `bbf878f` (`git archive` in a scratch folder), so the module added 437 lines (242 main, 195
  test) against its budget of 230. The code was simplified once before this figure (from 452 added); the three
  test classes, including the checks on the real drafts, are most of the difference.

### M3. Definitions and uses (2026-11-23)

- `terms.define`: `Pattern`, `Definition`, `DefinitionFinder`, `Use` and `UseFinder`, as M3 of the build plan
  (kept outside this repo) gives them. Points the guide leaves open, each the plainest reading of "The three
  definition patterns" and "Uses":
  1. Patterns 1 and 2 are two bounded regular expressions. The quoted term is a capital letter and at most 59
     more characters, none a quote or a line feed. `the` is matched in lower case only, with single spaces and no
     space inside the brackets, so `(The "Party")` and `( "Party")` are not recognised. `DefinitionFinder` writes
     the regular expression class in full, because the spec names the enum `Pattern`.
  2. A definition's offset is the term's first character. Its wording is the whole match for patterns 1 and 2
     and the field value for pattern 3; a field's where is its own name. Definitions are in reading order: files
     in name order, then position, the three patterns merged.
  3. The guide says every check skips the signature table, so a quoted term there is no definition.
  4. The span that holds no use is the term itself. Quotes and heading marks hold no letter, so for matching this
     is the same as the guide's "quoted term with its quotes" and "heading line".
  5. Uses: distinct terms, longest first; at each position with no letter or digit before it, the longest term
     written there ignoring case, with no letter or digit after it and no skipped character inside (a
     definition, a link's text, a signature table line). Of two terms that differ only in capitals, the one
     written the same way is taken, so each is exact where it is written.
  6. A link is one use. Its term is the defined term equal to the link's text ignoring case, preferring the same
     capitals, so a link written with other capitals is a non-exact use, as reading its text would give. A link
     to a name with no definition keeps that name as its term (exact, via link); `MISSING_COVER_FIELD` is the
     check for it. A link inside a definition or the signature table gives no use, and its text is skipped
     either way.
  7. The line of a scanned use is counted as the scan passes line feeds, so the scan stays linear on long input.
- Checked against the oracle's reading without running any check: the edited draft gives the definitions
  `oracle/NOTES.md` section 1 lists plus the two cl 2 edits (`DefinitionPatternTest` keeps this). A scratch
  program, not committed, listed for both drafts the terms with no exact use (fields counting body documents
  only) and the non-exact uses of multi-word terms that do not start a sentence. They are the `UNUSED` and `CASE`
  points the notes rely on: clean `Governing Law & Jurisdiction` and `MNDA Modifications`, `receiving party` and
  `cover page` (cl 1) and `CONFIDENTIAL INFORMATION` (cl 8); edited the same with `MNDA Modifications` gone and
  `Representatives`, `effective date` (cover page) and `confidential information` (cl 7) added. No disagreement.
- For later builders: the agent's Write and Edit tools again turned `\u201C` escapes into the characters; they
  were put back with `perl -CSD`, writing the backslash as `\x5C`, and checked with `grep`.
- Size: `java src/main/java/terms/Main.java counts` printed 1683 counted Java lines after this module, against
  1289 after M2, so the module added 394 lines (170 main, 224 test) against its budget of 260. The link lookup
  was simplified once. `DefinitionPatternTest` has 15 cases where criterion 9 needs 12, and both test classes
  check the real drafts; that is most of the difference.

### M4. Checker and the definition checks (2026-11-23)

- `terms.check`: `Finding` (with `key()`), `ReviewInput`, `Check`, `Review`, `Checker`, `UnusedCheck`,
  `DefinedTwiceCheck` and `CaseCheck`, as M4 of the build plan (kept outside this repo) gives them. Points the
  guide leaves open, each the plainest reading of its section:
  1. Checks build findings through `ReviewInput.finding`, which takes a start and end in the normalised text, takes
     the where with `Where.of` at the start, and maps the span to the raw file: `offset` is `rawOffset[start]` and
     `length` is `rawEnd(end) - offset`, so a term written `("**Term**")` is highlighted without its bold markers.
  2. `Checker` sorts by file name as a plain string (the reader's order), then raw offset, then `IssueCode` order.
     The sort is stable, so findings that tie keep the order the checks ran in. `Review.findingsOf(code)` returns
     the findings of one code in that order, for the tests and the text report.
  3. `UNUSED`: a term counts as a cover page field when a field has that name, even if it also has a quoted
     definition, so only its uses and links in body documents count. A link counts whatever its capitals (the
     guide says "no link"). The finding is at the term of its first definition in reading order.
  4. `DEFINED_TWICE`: terms are compared with the same capitals. A definition is an ERROR when any earlier
     definition of the term is in its own file, even when the very first one is in another file. The ERROR detail
     names the where of the first definition in the same file; the WARN detail starts `check they agree` and names
     the file and where of the first definition.
  5. `CASE`: a term of two or more words is one with a space in it. The sentence-start and heading tests are made at
     the use's first character. A link written with other capitals is a use like any other, so it can fire. The
     subject is the normalised text of the use, the text as written less any removed markup.
- Small drafts for the tests are in `src/test/drafts/unused/`, `src/test/drafts/defined-twice/` and
  `src/test/drafts/case/`, each with the cases that fire and the look-alikes that must not.
- Checked against the oracle: a scratch program (not committed) reviewed both drafts and printed the multiset
  difference of the keys. For these three codes it gave exactly lines 4, 5, 6, 7 and 10 of
  `expected/edited.delta.txt`, and the clean control's findings for these codes are the ones `oracle/NOTES.md`
  section 1 lists. Each test class keeps that check for its code on both drafts. No disagreement.
- Size: `java src/main/java/terms/Main.java counts` printed 1993 counted Java lines after this module, against
  1683 before it, so the module added 310 lines (172 main, 138 test) against its budget of 250. It was simplified
  once before this figure (from 343 added). The checks on the real drafts in each test class are most of the
  difference.

### M5. Reference and blank checks, hand-written slot (2026-11-23)

- `terms.check`: `BrokenXrefCheck`, `MissingCoverFieldCheck`, `BlankCheck` and an empty `UsedBeforeDefinedCheck`,
  all registered in `Checker`. Points the guide leaves open, each the plainest reading of its section:
  1. `BROKEN_XREF`: one bounded regular expression, a word boundary, `Section`, `Clause` or `Paragraph` with that
     spelling, exactly one space, one to nine digits, an optional `.` and one to nine digits, and an optional
     `(x)`. References are read in every file, the cover page included, and skipped in the signature table
     (`oracle/NOTES.md`, gaps, item 4). Numbers are compared exactly, so clause `2.1` does not make `Section 2`
     valid. The detail says either that the clause has no such sub-clause, or that there is no such clause and
     which clauses the agreement has (first and last in reading order).
  2. `MISSING_COVER_FIELD`: only links in body documents count, and a field must have exactly the link's text. An
     empty link names no field, so it fires with an empty subject. `ReviewInput.finding` now gives an empty span
     length 0: before, `rawEnd` of an empty span ended before the removed tags and the length came out negative.
     `MissingCoverFieldCheckTest` checks it.
  3. `BLANK` rule 1: brackets do not nest. A `[` opens a bracket, a `[` inside an open bracket is plain text, the
     next `]` on the line closes it, and a line feed drops an open bracket; a `]` with nothing open is ignored. So
     `[Clause [2]]` gives one finding, `[Clause [2]`. The checkbox exception compares the whole bracket with `[x]`,
     `[X]` and `[ ]` wherever it is on a line, as the guide words it. The scan is one pass over the text.
  4. `BLANK` rules 2 and 3 read `CoverField.value()` and `CoverField.groups()` from M2: a heading field with
     `Label:` lines always has a value, so only its label fields can be empty. A rule 2 finding covers the field
     name. A rule 3 finding, one per group with no box or more than one ticked, covers the group's checkbox lines;
     its where is the field that owns the group and its subject that field's name.
  5. `UsedBeforeDefinedTest` is one test method, disabled with the message the plan gives. Its two drafts are the
     subfolders `used-first` and `defined-first` of `src/test/drafts/used-before-defined/`, because the reader
     reads one folder as one agreement and ignores subfolders. `used-first` also names a cover page field above
     its heading, which the guide exempts. The guide does not yet say where the finding points; the test expects
     it at the first use, with the term as subject, and whoever writes the check may change that and the guide
     together.
- Checked against the oracle: a scratch program like M4's (not committed) printed the multiset
  difference of the keys of both drafts against `expected/edited.delta.txt`. Every line was produced except the
  `UNDEFINED` line, whose check is M6, and nothing else was produced. The test classes keep the check for each
  new code on both drafts: the clean control has none of these three codes. No disagreement.
- Size: `java src/main/java/terms/Main.java counts` printed 2299 counted Java lines after this module, against
  1993 before it, so the module added 306 lines (141 main, 165 test) against its budget of 230. Three look-alike
  tests were merged into one before this figure (from 312 added). Each test class tests the named cases on a
  small draft and again on both real drafts; that is most of the difference. The figure is above the 2,250 of
  the size checkpoint that follows M6.

### M6. UNDEFINED phrase rule (2026-11-23)

- `terms.check`: `Phrases` (steps 1 to 4 of the guide's `UNDEFINED` section: `cut(text)` gives every candidate with
  its words and span) and `UndefinedCheck` (steps 5 and 6), registered first in `Checker`, in `IssueCode` order.
  Points the guide leaves open, each the plainest reading of its steps:
  1. A word is one match of the bounded expression `[\p{L}\p{Nd}'-]+`. A run goes on while the text between two
     words is spaces only, so a line feed, a tab or any other character ends it. A trailing `'s` or `'` is dropped
     with `'s?$`; only a lower-case `'s`, as the guide writes it.
  2. A candidate's text is its words joined by one space. Its span runs from its first word to the end of its last
     word after the possessive is dropped, so a finding on `Receiving Party's` covers `Receiving Party`.
  3. A word is capitalised when its first character is an upper-case letter, so a word that starts with an
     apostrophe or a hyphen (a list marker `-` is such a word) is not, and ends a run. `A` in `Annex A` is a
     capitalised word (`oracle/NOTES.md`, gaps, item 7).
  4. The sentence start and heading tests are made at the candidate's own first word, after trimming, so
     `The Receiving Party` at a sentence start is a counted use of `Receiving Party` (`oracle/NOTES.md`, gaps,
     item 1). Link text is cut like any other text (gaps, item 5).
  5. A use lies inside a definition when its span is within the term of a definition in the same file (offset to
     offset plus the term's length): the quoted term, or a field's heading or label name. Signature table lines
     are skipped; a run never crosses a line, so the test is made at the candidate's start.
  6. A candidate is a defined term when any definition has exactly its text. The finding covers the first counted
     use; its detail is `N counted uses and no definition`.
- Checked against the oracle: a scratch program (not committed) listed every candidate on both drafts with each
  occurrence marked counted or not, in the layout of the oracle's helper output (`work/scan-clean.txt` and
  `work/scan-edited.txt` in the oracle's scratch folder, read only). `diff` against both printed nothing. With this
  module the multiset difference of the keys of both drafts is exactly the 11 `+` lines and the 1 `-` line of
  `expected/edited.delta.txt`. `UndefinedPhraseTest` keeps the `UNDEFINED` keys of both drafts. No disagreement.
- Size: `java src/main/java/terms/Main.java counts` printed 2517 counted Java lines after this module, against
  2299 after M5, so the module added 218 lines (118 main, 100 test) against its budget of 200. It was simplified
  once before this figure (from 224 added). `UndefinedPhraseTest` has ten cases where the plan asks for at least eight.

## Size checkpoint (plan step 5, 2026-11-23)

- Run by the build manager after M6, with the reader, the structure, the definitions and every check green
  (the seven active checks and the empty `USED_BEFORE_DEFINED` slot). At commit `38d5888`, `.\mvnw.cmd -B verify`
  gave BUILD SUCCESS with 104 tests, 0 failures, 0 errors and 1 skipped, and
  `java src/main/java/terms/Main.java counts` printed:

  ```
  Java lines (non-blank, non-comment, src/main plus src/test): 2517 in 61 files (cap 3450)
  ```

  That is 73 percent of the cap: over the checkpoint of 2,250 in spec section 16 and over 65 percent of the cap
  (2,242 lines). So the spec's cut order was applied now, in its order:
  1. The screenshot. No `docs/review.png` is made, and the DevOps step does not run the screenshot command of spec
     section 10. The README first screen shows the `sample edited` text block and says there is no screenshot,
     the text fallback of criterion 24.
  2. Metamorphic relations M4 and M6. `MetamorphicTest`, written in the test engineer's step, has M1, M2, M3 and
     M5, the four the stop line names, each with at least 25 seeded draws (criterion 6).
  3. The terms index in the HTML review. The highlights and the issue list stay, and the text review keeps its
     terms index (spec section 10, part 2). The guide's "How to read the HTML review" was changed in this commit
     to say so. That section has no bearing on any finding, so the oracle step's reading of the guide is not
     affected.
  4. Unit tests beyond the minimums of spec section 11, in part. Cut now: the test in each of twelve classes that
     repeated its check on the two sample drafts (`UnusedCheckTest`, `DefinedTwiceCheckTest`, `CaseCheckTest`,
     `BrokenXrefCheckTest`, `MissingCoverFieldCheckTest`, `BlankCheckTest`, `UndefinedPhraseTest`,
     `DefinitionPatternTest`, `UseFinderTest`, `CoverPageTest`, `ClauseIndexTest`, `DraftReaderTest`), with the
     two helpers and the imports only they used. None of them is a section 11 minimum. `CleanControlGoldenTest`
     (M7, the clean control's report as printed) and `OracleCaseTest` (test engineer, edited minus clean control
     against `expected/edited.delta.txt`) together pin every finding key on both drafts, so these tests would
     repeat them. They can still be read at commit `38d5888`. Kept for now: the small-draft cases beyond the
     minimums, because each is the only test of a rule the guide states. They are the next cuts, listed below.
     The build was green before and after, so no test was cut to get a green build.
- After the cut, `.\mvnw.cmd -B verify` gave BUILD SUCCESS with 92 tests, 0 failures, 0 errors and 1 skipped, and
  `counts` printed `2380 in 61 files (cap 3450)`, 69 percent of the cap. The figure stays over 2,250. The work left
  (M7, M8 and the test engineer's step) has budgets of 700 lines in all, so the target of 2,650 is out of reach and
  the hard cap is the limit that matters.
- Until `OracleCaseTest` exists, these are the findings the checker gives at this commit, printed by a scratch
  program (not committed) that runs `Checker.review` on each draft. The M7 builder checks the golden file against
  the clean-control list before committing it.
  - `drafts/clean-control`: 8 findings, all WARN: `UNUSED|cover-page.md|Governing Law & Jurisdiction|Governing Law
    & Jurisdiction`, `UNUSED|cover-page.md|MNDA Modifications|MNDA Modifications`,
    `UNDEFINED|cover-page.md|MNDA Modifications|CC BY`, `DEFINED_TWICE|standard-terms.md|cl 1|MNDA`,
    `CASE|standard-terms.md|cl 1|receiving party`, `CASE|standard-terms.md|cl 1|cover page`,
    `DEFINED_TWICE|standard-terms.md|cl 1|Cover Page`, `CASE|standard-terms.md|cl 8|CONFIDENTIAL INFORMATION`.
  - `drafts/edited`: 18 findings: `BLANK` 3, `BROKEN_XREF` 2, `CASE` 5, `DEFINED_TWICE` 3, `MISSING_COVER_FIELD` 1,
    `UNDEFINED` 2, `UNUSED` 2. No key repeats on either draft. The keys of the edited draft not in the clean
    control, marked `+`, and the clean control's not in the edited draft, marked `-`, sorted, equal the sorted
    lines of `expected/edited.delta.txt` (`diff` printed nothing; 12 lines).
- Ceilings from here, the `counts` figure each step must end at or under, also written into the build plan (in the
  repo then, kept outside it since the publish-readiness pass): M7 2,640 (budget 260); M8 2,850 (budget 210, 240
  before the terms index cut); the test engineer's step 3,080 (budget 230: `OracleCaseTest`, `MetamorphicTest`
  with four relations, `LongInputTest`, no look-alike beyond the minimums). That leaves 370 lines under the cap
  for the review fixes.
- Next cuts, in this order. A step that is over its ceiling after one simplification applies them until it is at or
  under, and records each here. If it is still over after all of them, it stops and the manager decides.
  1. `NormaliserTest.plainTextIsUnchanged` (normaliser minimum 8; 9 cases now).
  2. `DefinitionPatternTest.otherBracketFormsAreNotRecognised` and `theSignatureTableHoldsNoDefinition`
     (criterion 9 minimum 12; 14 cases now; two matches and two non-matches per pattern remain).
  3. `BlankCheckTest.theDetailSaysWhatIsBlank`.
  4. `SentencesTest.aWordAfterAFullStopQuestionOrExclamationMarkOrColonAndASpaceStartsASentence` and
     `aHeadingLineStartsWithOneToSixHashesAndASpace` (the `CASE` and `UNDEFINED` look-alikes also meet both
     rules; the structure layer keeps 10 cases against a minimum of 8).
  5. `UseFinderTest.ofTwoTermsThatDifferOnlyInCapitalsTheOneWrittenTheSameWayIsTaken`.
- Never cut (spec section 16): the seven active checks, the oracle case, the clean control as printed, the HTML
  escaping and offset tests, the "not legal advice" and Word-gap lines, `NOTICE.md` and `CHANGES.md`, the README
  drift tests, the ASCII tests.

## Modules after the size checkpoint

### M7. Text review and command line (2026-11-23)

- `terms.report`: `TextReport` (`format`, and `count(review, severity)` for the exit code) and `SampleOutput`
  (`edited()`, `clean()`, and the two folder names as constants). `terms.Main`: `demo`, `review <folder>`,
  `sample edited|clean`, `codes` and `counts`. Nothing under `terms.read`, `terms.structure`, `terms.define` or
  `terms.check` changed. Points the spec and the guide leave open, each the plainest reading:
  1. The source line is `DRAFT <folder>`. Only the two sample folders, named exactly `drafts/edited` and
     `drafts/clean-control` (forward slashes, as the reader gives the name), add `(derived from Common Paper Mutual
     NDA v1.0, CC BY 4.0; changes in drafts/CHANGES.md)`, so a user's own draft is never said to come from it.
  2. Terms index: one row per term at its first definition in reading order. `DEFINED IN` is that definition's file
     and where. `USES` counts exact uses in every file, links included when written with the same capitals (the
     guide's "How to read the HTML review" calls them exact uses). `ISSUES` lists each code and severity of the
     findings whose subject is the term ignoring case, in `IssueCode` order, so `CASE` findings show against their
     term; `-` when there are none. The columns are as wide as the longest term and place.
  3. A finding line is the severity, the code with `(possible)` for `UNDEFINED` and `(review)` for `CASE`, the file
     name as the guide gives it (with its extension, where the spec's example shape drops it), the where, the
     subject in double quotes and the check's own detail. Findings are grouped in `IssueCode` order and keep the
     report order inside a group. When there is an `UNDEFINED` finding, a `NOTE` line says the code is a heuristic,
     because spec section 5.4 says the report says so. Then `SUMMARY <e> errors, <w> warnings`.
  4. ASCII: the finished text is passed through one loop that writes any character at or above 128 as a Java
     style escape with four upper-case hex digits. The sample drafts are ASCII, so this loop has no test of its own;
     the brief allowed no case beyond the four test classes and the `MainTest` update.
  5. `Main` prints every line with an explicit line feed, never `println`, so the output is the same on Windows
     (the `counts` error line was changed the same way). A `DraftReadException` prints `<command>: <message>` and
     exits 2. A wrong number of arguments prints the usage line and exits 2. The demo is the header, the edited
     draft's review, an empty line and the clean control's review; the HTML paths are M8's.
- Tests: `CleanControlGoldenTest`, `ExitCodeTest` (three cases), `AsciiOutputTest` and `FixturePathCaseTest`, and
  `MainTest` rewritten around a small `run(args)` helper the other command line tests share. `FixturePathCaseTest`
  reads every Java file under `src` for string literals that are data paths (`drafts/...`, `src/test/drafts/...`,
  `expected/...`, or an upper-case `.md` name), checks it found the two sample folders and the golden file, and
  checks each against `toRealPath()` relative to the repo root.
- Golden file `expected/clean-control.report.txt`: first `.\mvnw.cmd -B verify` with everything else in place gave
  99 tests with 2 errors, both `NoSuchFileException` for the golden file (`CleanControlGoldenTest` and
  `FixturePathCaseTest`), and every other test passing. Then, in Windows PowerShell from the repo root,
  `java src\main\java\terms\Main.java review drafts\clean-control` printed the review and exited 0. Its text was
  saved by the agent's file editor as UTF-8 with line feeds, not by shell redirection, and committed as printed. In
  Git Bash, `java src/main/java/terms/Main.java review drafts/clean-control | cmp - expected/clean-control.report.txt`
  printed nothing, and `grep -c` found no carriage return in the file. Before committing, a scratch program (not
  committed, in `C:\scratch\defined-terms-m7\`) printed the finding keys of `Checker.review` on the clean control;
  sorted, `diff` against the eight keys listed under "Size checkpoint" printed nothing. It holds 8 findings, all
  WARN: `SUMMARY 0 errors, 8 warnings`. Commit: `feat: text review, command line and clean-control golden file`,
  hash `8ce04dd8e66851cbc559e43ee695de82767d276c` (`git log -1 --format=%H` after it). This hash was added by the
  next commit, because a commit cannot hold its own hash.
- Checked: `java src\main\java\terms\Main.java review drafts\edited` exits 1 and prints a finding line for each of
  the seven active codes (18 findings, the counts per code listed under "Size checkpoint"). No disagreement with
  the oracle's files.
- Size: `java src/main/java/terms/Main.java counts` printed `2640 in 67 files (cap 3450)` after this module, against
  2380 before it, so the module added 260 lines (146 main, 114 test), its budget, and ends at its ceiling of 2,640.
  No cut from the list under "Size checkpoint" was needed.

### M8. HTML review, README and drift tests (2026-11-23)

- `terms.report.HtmlReport`: `write(Review, Path)` and a package-private `page(Review)`. Points the spec and the
  guide leave open, each the plainest reading:
  1. The page is the heading, a `Not legal advice` line, each file in a `<pre>` under its name, then the issue list
     (`<ol>`) in report order (file, offset, code). Finding i of the review, counting from 1, has the anchor id `fi`
     on its first piece, every piece has the class `fi`, and the title is `CODE SEVERITY: detail`, as the guide's
     "How to read the HTML review" says. Each list item links to `#fi` and gives severity, code, file, where, the
     subject in quotes and the detail. No terms index (cut at the size checkpoint).
  2. Highlighting: the raw file is cut at every start and end of a finding. Each piece sits inside the marks of the
     findings that cover it, outer first (by offset, then the longer first). Marks are kept open while they still
     cover the next piece; from the first that does not, they are closed and the rest opened again. So a finding
     inside another is nested in its mark, and one that overlaps another partly comes out as adjacent pieces. A
     finding with length 0 (an empty link for `MISSING_COVER_FIELD`) gets an empty mark with its id at its offset,
     so its link in the list still has a target.
  3. Everything taken from the draft (file text, names, where, subject, detail) goes through one `escape` that
     writes `&`, `<`, `>`, `"` and `'` as entities. The only style is one inline rule, `pre{white-space:pre-wrap}`,
     so long lines wrap; nothing is fetched. A line feed is written after `<pre>` because a browser drops the first
     one, which keeps a file that starts with a blank line as written.
  4. `review <folder> --html <folder>` writes `<folder>/review.html` and exits as `review` does. A page that cannot
     be written prints `review: cannot write <path>` and exits 2, like a read error. The demo prints the header, the
     edited review, an empty line, the clean review, an empty line, `HTML review: report/edited/review.html`,
     `HTML review: report/clean-control/review.html` and `how to read it: USER_GUIDE.md`. `MainTest` checks it.
- Tests: `HtmlSafetyTest` (through `review --html` on a draft in a temporary folder holding a script tag inside a
  placeholder, `&`, quotes, an apostrophe and a Markdown link; and the two demo pages, whose own web addresses must
  be text only, with a quoted detail escaped inside a title), `HighlightOffsetTest` (reads the page with a small
  tokenising regular expression and collects the unescaped text inside each finding's marks; every finding on both
  drafts, then a hand-built review with a nested finding, a partial overlap and an empty finding, because a scratch
  program listing the spans of both drafts showed no two findings that overlap), `ReadmeBlocksTest` (each of
  `sample edited`, `sample clean` and `counts` as a whole fenced block) and `ReadmeFirstScreenTest` (no prose
  sentence over 25 words above the first `## ` line, with code blocks and headings left out and a sentence ending
  after `.`, `?` or `!` and a space, at a blank line or at a list item; no test count anywhere; the first screen
  holds the `sample edited` block and says there is no screenshot; and a case showing a long sentence and a test
  count are both caught).
- README: written to spec section 12. Points for the reviewers:
  1. The three lines come straight after the first line and before the `sample edited` block, not after it as the
     outline orders them: `sample edited` prints 38 lines (`wc -l`), and criterion 21 needs the three lines in the
     first 40 lines. Criterion 24 is met by the text fallback: the first screen says there is no screenshot.
  2. The line per clean-control finding (real point or false positive, and why) was written by the builder agent
     from reading the drafts. It is a judgement for the honesty reviewer to check, not a measured result.
  3. No demo time is given: the README says it is not measured yet and comes from `evidence/timings.txt` after the
     DevOps step. That step replaces the sentence with the two medians from that file.
  4. "How the tests were checked" says `OracleCaseTest` and `MetamorphicTest` are not written yet at this commit.
     The test engineer's step rewrites that bullet once they exist.
  5. The role line is the spec's draft, for Alex to confirm before any push.
  6. The numbers block must equal `counts`, so every later step that changes Java code updates it, or
     `ReadmeBlocksTest` fails.
- Guide: "How to read the HTML review" matched what was built (it already put the terms index in the text review
  only). Two sentences were added: how a nested, an overlapping and an empty highlight are drawn, and, under "How to
  run it on a folder", the two paths the demo writes. Neither has any bearing on a finding.
- `NOTICE.md`: the attribution sentence was rewrapped so that "created by a committee of attorneys per Common Paper"
  sits on one line. Criterion 21 greps for it line by line and found 0 in `NOTICE.md` before. No word changed.
- Size: `java src/main/java/terms/Main.java counts` printed 2997 after the first draft of this module and 2953 after
  one simplification (the id of a finding's first piece read from its offset instead of a tracking array, a
  tokenising pattern in the test, one regular expression for the sentence split), over the ceiling of 2,850. A
  second trim of this module's own code gave 2933: `review --html` no longer prints the page path, `MainTest` no
  longer checks that the demo pages exist (`HtmlSafetyTest` reads both), and the `ReadmeBlocksTest` case that only
  exercised `String.contains` was dropped. Then the next cuts listed under "Size checkpoint" were applied, all five,
  in order: `NormaliserTest.plainTextIsUnchanged`; `DefinitionPatternTest.otherBracketFormsAreNotRecognised` and
  `theSignatureTableHoldsNoDefinition`; `BlankCheckTest.theDetailSaysWhatIsBlank`; the two `SentencesTest` methods
  named there; `UseFinderTest.ofTwoTermsThatDifferOnlyInCapitalsTheOneWrittenTheSameWayIsTaken`. That gave 2886,
  and merging three lines in the new tests gave the final figure, `2883 in 72 files (cap 3450)`: 243 above the
  2640 after M7 with the cuts counted in, against a budget of 210, so 33 over the ceiling after every listed cut,
  and 84 percent of the cap. As "Size
  checkpoint" says, the step stops here and the manager decides. The build was green before and after the cuts.
- Checked: `.\mvnw.cmd -B verify` gave BUILD SUCCESS with 99 tests, 0 failures, 0 errors and 1 skipped, and
  `.\demo.cmd` exited 0 printing the header and both HTML paths. No disagreement with the oracle's files.

## Test engineer step (plan step 6, 2026-11-23)

- Written by a test engineer agent that wrote no module in this repo, from spec sections 8, 9 (criteria 4, 6 and
  10), 11 and 17 and the build plan ("Not in these modules"; kept outside this repo). Added: `OracleCaseTest`,
  `MetamorphicTest` with relations M1, M2, M3 and M5, and `LongInputTest`, all in package `terms`. Nothing under
  `src/main` changed, and no oracle file, draft, golden file, `USER_GUIDE.md` rule or stop-list entry was edited.
  No look-alike beyond the section 11 minimums was added, as the build plan says. The minimums were already met
  (`@Test` methods, `grep -c`): normaliser 8 of 8, structure 10 of 8, definition patterns 12 of 12, the seven
  check classes 25 of 14, phrase rule 9 of 6 (`UndefinedPhraseTest`, also counted among the check classes), and
  the empty folder and non-UTF-8 cases in `ExitCodeTest` with `LongInputTest` for robustness.
- Points the spec leaves open, each the plainest reading:
  1. `OracleCaseTest` compares finding keys as multisets: the edited draft's keys not in the clean control's give
     `+` lines, the reverse `-` lines, and the sorted result must equal the delta file's `+ ` and `- ` lines (`#`
     and blank lines skipped). The delta file has no `*` where and no `KNOWN_GAP` line. The test does not treat
     `*` as a wildcard (kept out for the size ceiling), so a `*` line added later shows as a mismatch to settle and
     never passes unseen. A `KNOWN_GAP` line is taken out of the comparison on both sides, and its key must appear
     in the README's "Limits" section (criterion 4); the same test method checks it.
  2. `MetamorphicTest` reads the clean control with `DraftReader`, edits the raw text in memory, and reviews it
     through `Normaliser.normalise(name, raw)` and `Checker.review`, the calls the reader makes. A finding is
     compared as `CODE|file|where|subject|SEVERITY`. The detail is left out: it is fixed prose, and some of it names
     the term or says "cover page", so a rename would change it for no reason the relation is about.
  3. Distinct edits are counted by what an edit targets: M1 the term (11 multi-word defined terms), M2 the
     definition (4, point 5), M3 the clause and the form of the definition (11 clauses times 2 forms), M5 the field
     (5). The fresh words and placeholders drawn for an edit do not make it a different edit, so repeated draws do
     not raise D (R2-D36). Each relation has its own `Random`, seeded with 20261123 plus the relation number, and
     every one of its 25 draws uses it.
  4. M1 keeps the term's linking words and `&` and gives every other word a fresh word, so every run of the phrase
     rule keeps its length. `grep -o -i` on the clean control showed each multi-word term written only as defined,
     in lower case or in capitals, so those three forms are renamed by plain replacement, in the drafts and in the
     expected keys alike. The test asserts that no fresh word is in either draft.
  5. M2 targets are the parenthetical definitions of multi-word terms that have one definition and at least two
     exact uses: `Standard Terms` (cover page) and `Disclosing Party`, `Receiving Party` and `Confidential
     Information` (cl 1). `Cover Page` is defined in both files, so it stays defined when one definition goes and is
     not a target. The edit removes the space, the brackets and the quoted term. "The only finding removed is about
     that definition" is read as: every removed finding has the term, ignoring case, as its subject, so the `CASE`
     finding on `receiving party` may go with its definition.
  6. M3 appends one sentence to the end of a clause's line: `A party may name a delegate ("**X Y**").` or
     `"X Y" means a party's delegate.`, with two fresh words. Expected: exactly one `UNUSED` at that clause with the
     fresh term as subject, and nothing else.
  7. M5 targets the five filled values written on a line of their own: `Purpose`, `Effective Date`, `Governing
     Law`, `Jurisdiction` and `MNDA Modifications` (its `None.` line). `MNDA Term` and `Term of Confidentiality`
     hold option groups, whose blanking would also fire `BLANK` rule 3, and the value of `Governing Law &
     Jurisdiction` is its two label lines, so they are not targets. Expected: exactly one `BLANK` (rule 1) at the
     field with the placeholder as subject, since a field holding a placeholder still has a value (S2, point 11).
  8. `LongInputTest` writes eight long lines aimed at backtracking (a capitalised run of 6,000 words, 3,000 `Of the`,
     an unclosed bracket of 20,000 characters, an unclosed `("` with 20,000 capitals, a quote with 4,000 `Term ` and
     no closing quote, 3,000 `Section ` then `1.2.3`, 5,000 bold markers, 20,000 spaces), then the clean control's
     standard terms repeated until the file is at least 200 KB, beside the clean cover page. It runs
     `review <folder> --html <folder>` inside the non-preemptive `assertTimeout` of 30 seconds. Clause numbers
     repeat in each copy; the exit code is 1 because each copy defines its terms again in the same file.
- Results. `.\mvnw.cmd -B verify` on 2026-11-23: BUILD SUCCESS, 105 tests, 0 failures, 0 errors, 1 skipped
  (`UsedBeforeDefinedTest`). `OracleCaseTest` matched `expected/edited.delta.txt` on its first run (11 `+` lines,
  1 `-` line). `MetamorphicTest` printed:

  ```
  M5 blank a filled cover page value: no violation found in 5 distinct edits (25 seeded draws); D is every distinct edit the draft allows (5)
  M2 delete the parentheses that define a term used twice: no violation found in 4 distinct edits (25 seeded draws); D is every distinct edit the draft allows (4)
  M3 add a definition of a fresh term that is never used: no violation found in 16 distinct edits (25 seeded draws); D is at least 5, of 22 the draft allows
  M1 rename a multi-word defined term everywhere: no violation found in 9 distinct edits (25 seeded draws); D is at least 5, of 11 the draft allows
  ```

- Compared with the oracle's notes as well: the clean-control findings that `oracle/NOTES.md` section 1 lists as
  left unchanged by the edits (7), plus the one its line 5 removes, are by code and subject, and by file and where
  where the notes give them, the 8 findings of `expected/clean-control.report.txt`, so the oracle's reading of the
  clean control agrees with the checker's. The
  look-alikes of its section 3 give no finding, since any would be an extra `+` line.
- A one-off check that the new tests can fail for the right reason, in `C:\scratch\dtc-te-teeth\` (never in the
  repo, nothing of it committed; not a planted-defect mechanism, ground rule 22): `git archive` of commit `e91522c`
  plus the three new test files, then four one-line changes in `terms.check`: `UNUSED` reported only for cover page
  fields, `CASE` taking a term of more than 12 characters as multi-word, `BLANK` skipping brackets on the cover page,
  and `UNDEFINED` needing 20 counted uses. `.\mvnw.cmd -B "-Dtest=OracleCaseTest,MetamorphicTest" test` there gave
  5 tests and 5 failures, each with its own message: M1 on renaming `Cover Page`, M2 with no `+` line on deleting
  the definition of `Receiving Party`, M3 and M5 with no finding where one `UNUSED` and one `BLANK` were expected,
  and `OracleCaseTest`.
- README: "How the tests were checked" now describes the two tests, with the four lines above in M1 to M5 order
  (copied from this run), and `LongInputTest`; the numbers block is the `counts` output below.
- Size: `java src/main/java/terms/Main.java counts` printed `3118 in 75 files (cap 3450)` after this step, against
  2883 after M8, so the step added 235 lines against its ceiling of 3,080 (197 left after M8). The first draft
  printed 3179. One simplification (a delta helper shared by the two tests, one runner for the four relations,
  plain replacement for the rename, no wildcard matching, no renumbering in the long draft) gave 3118. Every next cut
  listed under "Size checkpoint" was already applied in M8, so none is left. As that section says, the step stops
  here, 38 lines over its ceiling, and the manager decides. The figure is 90 percent of the hard cap, with 332 lines
  left under it.

## Review findings 2026-11-23

Fixer step (plan step 8). The code, honesty and adversarial reviews gave 45 findings (11 major, 34 minor, no
blocker). Each is listed below in the reviewers' order, R1 to R45, with what was done. Behaviour fixes carry a
regression test where a test can show the change.

Checks made for every fix, in this repo and in `C:\scratch\dtc-fix\` (scratch, nothing committed from it):

- Both sample reviews (`review drafts/edited` and `review drafts/clean-control`) were saved before the first
  change and again after the last; `diff` printed nothing. So no finding on either sample draft changed:
  `expected/clean-control.report.txt` and `expected/edited.delta.txt` are untouched, and the guide changes
  below alter no finding the oracle step relied on.
- Each reviewer's probe draft was rebuilt in `C:\scratch\dtc-fix\probes\` and run through the fixed checker;
  each gave the result the fix names below.
- `.\mvnw.cmd -B verify`: BUILD SUCCESS, 112 tests, 0 failures, 0 errors, 1 skipped (`UsedBeforeDefinedTest`).
  `OracleCaseTest` passes, and `MetamorphicTest` printed the same four lines as before.
- Size: `java src/main/java/terms/Main.java counts` printed `3349 in 75 files (cap 3450)`, against 3118 before
  this step, so the fixes added 231 lines and 101 are left under the hard cap. No cut was needed.
- Test expectations that changed because the behaviour changed by design, none weakened: `BlankCheckTest` (an
  `[x]` in running text is now a blank, and the Notice group in its draft is now a loose list),
  `DefinedTwiceCheckTest` (`CUSTOMER` is now a repeat of `Customer`), `CoverPageTest` (the Term group has a blank
  line inside it and a text line after it, which moved the `Governing Law` line from 15 to 16), `CaseCheckTest`
  (its draft's `(a) confidential information` became `(a) confidential Information`, the sentence-start
  look-alike under the new rule, and `Confidential information is returned` now fires; a link in other
  capitals was added as a look-alike), `MainTest` (the demo header has a second line).

Code review:

- R1 (major, `Normaliser`): a UTF-8 byte order mark stayed as the first character. Fixed: it is dropped at raw
  position 0, so text position 0 maps to raw position 1. Tests: `NormaliserTest` and `BrokenXrefCheckTest`, both
  building the mark from `(char) 0xFEFF` so the source stays ASCII. Guide: "What it reads".
- R2 (minor, `BrokenXrefCheck`): `Section 2.1.3` was read as `Section 2.1`. Fixed: possessive number groups and a
  lookahead, so a number deeper than `N.N` is not read at all. Test: `Section 3.4.5` gives no finding although
  clause 3.4 does not exist. Guide ("Not references") and README limits say so.
- R3 (minor, `Where`): text after a heading of another level still named the last field. Fixed: it is `top`
  until the next field heading. Test in `CoverPageTest`; one sentence added to the guide's "Where each finding
  points".
- R4 (minor, `CaseCheck`): one link in other capitals gave both `CASE` and `MISSING_COVER_FIELD`. Fixed: `CASE`
  skips link uses. Look-alike in `CaseCheckTest`; guide `CASE` section. Not settled here: whether such a link
  counts as a use for `UNUSED` (it does today, while `MISSING_COVER_FIELD` says it names no field). Left for the
  manager to settle in the guide; no sample finding depends on it.
- R5 (minor, `CaseCheckTest`): normalised and raw offsets were compared. Fixed: the use's offset goes through
  `rawOffset` first; the draft now has a link before the look-alikes, so the mapping matters.
- R6 (minor, `UnusedCheckTest`): the test could not fail alone. Fixed: it asserts each of the three terms is
  defined and has the use its name claims (exact, link in other capitals, body document).
- R7 (minor, `UndefinedPhraseTest`): the six-word split was checked only on `Phrases.cut`. Fixed: the spec's
  example used twice mid-sentence gives exactly the two `UNDEFINED` findings.
- R8 (minor, `HighlightOffsetTest`): fixed: for every finding on both drafts but option groups, the normalised
  highlighted raw text equals the subject.
- R9 (minor, `IssueCode`): the two unused accessors were deleted; `block()` reads the fields.
- R10 (minor, `Sentences`): `afterFullStop` renamed `afterSentenceMark`, its comment lists `. ? ! :`.
- R11 (minor, `UndefinedCheck`): the map is `countedByPhrase`, and the definition test is a plain loop in
  `insideDefinition`; the 120-character line is gone.
- R12 (minor, plainness): `HtmlReport.sharedPrefix` extracted with a comment on the 0-based indexes;
  `CoverPage` picks the option target with a plain `if`; `UseFinder.longestAt` stops at the first shorter term
  and states the tie-break in its own comment and condition.
- R13 (minor, `MetamorphicTest`): `m2Target` extracted with two counting loops; the raw map is `CLEAN_RAW`.
- R14 (minor, `Main`): `codes` and `counts` take no extra argument (usage and exit 2 otherwise; `MainTest`).
  Declined: moving the usage and read-error lines to standard error. It is optional in the finding and would
  change the one-stream helper every command line test shares; the exit code already separates them.
- R15 (minor, `TextReport`): the source note is chosen by comparing paths, so `./drafts/edited` and a full path
  to it get it (`MainTest`). A user folder whose path ends in `drafts/edited` still gets it, as before.

Honesty review:

- R16 (major, README): the oracle match was presented as a separate check. Fixed: the README bullet now says the
  builders read the oracle's delta and notes and followed its gap readings, so the match shows agreement. The
  disagreement log below names each reading. The commit that first claimed the match is not amended.
- R17 (major, demo header and HTML): the Word line was missing from the demo header, and the HTML page had only
  "Not legal advice". Fixed: the demo prints a second header line, `Reads Markdown and plain text only; Word
  files are the first next step.`, and the page has a paragraph with all three lines under its heading
  (`MainTest`, `HtmlSafetyTest`). The gap came from the spec: line 17 asks for the three lines in the demo
  header, while section 10 gives a one-line header shape without the Word line. The section 10 line is kept
  as it is and the Word line follows it.
- R18 (minor, README): "an unedited control draft" became "a clean control draft".
- R19 (minor, README): the edited draft is now described as slips, look-alikes that must not fire and one edit
  that removes a finding.
- R20 (minor, README): the clean-control `UNUSED` for `MNDA Modifications` is now "a point to review rather
  than a slip in the published text", with the reason.
- R21 (minor, README): the timing sentence is now in the future tense; nothing has been measured.
- R22 (minor, guide): "exactly" was dropped from the guide's first line, which now points to this file for the
  finer readings, and the oracle's gap 1, 4 and 5 readings were added to the guide (logged below as "guide
  clarified").
- R23 (minor, guide): exit code 3 is now said to come through `demo.cmd` or `demo.sh` only.
- R24 (minor, this file): its second line now says each entry names where it ran.
- R25 (minor, git history): every commit's author field holds the name and address in this machine's git
  config, with the AI agent as co-author. It comes from the config and is not a claim of authorship. History
  was not rewritten; this is an item for Alex to decide before any push.
- R26 (minor, `pom.xml`): the `<name>` element still holds the display name of the repo the skeleton came from.
  Not changed here: S1 and S2 leave it to the manager and Alex, and the fixer is neither. Listed for Alex
  before any push.

Adversarial review:

- R27 (major, `BlankCheck`): `[x]`, `[X]` and `[ ]` were exempt anywhere. Fixed: only as the mark of an option
  line (`- ` at the start of the line, then the box). Test: the blank test draft's `[x]` in a value and in body
  text now fire. Guide `BLANK` rule 1. Neither sample draft has a box off an option line.
- R28 (major, `CoverPage`): a blank line ended an option group, so a loose list was misread both ways. Fixed: a
  blank line is passed over; text, a `Label:` line or a heading ends the group. `BlankCheck.groupEnd` now skips
  blank lines when it finds the group's last checkbox line. Tests: `CoverPageTest` (a group with a blank line
  inside) and `BlankCheckTest` (a loose group with two ticked now fires, its highlight covering both lines).
  Guide "Option groups".
- R29 (major, `Normaliser`): the same as R1. Fixed there.
- R30 (major, `ClauseIndex`): fixed in part. A clause number may follow heading marks (`## 1. Definitions`) and
  be followed by a tab; a sub-clause letter may follow a tab. Test in `ClauseIndexTest`. Not done, and listed
  under the guide's "What it cannot see" and the README limits: a title written `Section 1. Definitions` starts
  no clause, because the same rule would make a wrapped line starting `Section 2.1 of` a clause. When no clause
  is recognised the detail now says so and points to the guide's "Clauses"; each reference is still one ERROR.
- R31 (major, `BrokenXrefCheck`): references to statutes were checked against the agreement. Fixed: a
  reference straight after `U.S.C.` or `C.F.R.`, or followed by `of` and a statute (capitalised words ending in
  Act, Code, Regulation, Regulations or Directive) or by `of Schedule` or `of Annex`, is not read.
  `Section 4 of this agreement` still fires. Test in `BrokenXrefCheckTest`; guide "Not references".
- R32 (major, `CoverPage`): any `Label:` line in a section was a field. Fixed: a section has label fields only
  when its first line of text is one, and a label named as its heading is not one. `DefinedTwiceCheck` treats
  two labels under different headings as different fields. Tests: `CoverPageTest` (party blocks, `Purpose:`
  under `### Purpose`, `Note:` and signature lines after text) and `DefinedTwiceCheckTest` (Party 1 and Party 2
  `Name:`). The guide now says a signature block written as `Label:` lines in a section of its own is checked.
  The party block still gives `UNUSED` warnings for fields no body document links to.
- R33 (major, `DefinedTwiceCheck`): terms were compared with the same capitals. Fixed: ignoring capitals, with
  "with other capitals" in the detail when they differ. Test in `DefinedTwiceCheckTest`; guide `DEFINED_TWICE`.
- R34 (major, hard-wrapped Markdown): documented, not changed in code. Added to the README limits and the
  guide's "What it cannot see". The suggested change to sentence starts was declined: it would change step 5's
  rule, which the oracle worked from, for every draft, and a definition wrapped inside its quotes would still
  not be read.
- R35 (major, `Normaliser`): any `<` and a letter up to `>` was removed as a tag. Fixed: only a known lower-case
  HTML tag name is removed, and other angle-bracket text is kept and is a `BLANK` (web and mail addresses and
  comments excepted), so `<Party A Name>` fires and `<<Insert purpose>>` gives `<Insert purpose>`. Tests in
  `NormaliserTest` and `BlankCheckTest`; guide "What it reads" and `BLANK`. The script tag in `HtmlSafetyTest`
  is on the list, so that test reads as before.
- R36 (minor, guide): blanks without brackets (underscores, `TBD`) are now listed under the guide's limits and
  the README's. No rule was added.
- R37 (minor, `UseFinder`): a hyphen before a term made a use. Fixed (`UseFinderTest` text gains
  `non-receiving party`, which is not a use); guide "Uses". No defined term in either sample follows a hyphen.
- R38 (minor, `CaseCheck`): a sentence start forgave every capital. Fixed: only the first letter may differ
  there. Test in `CaseCheckTest`; guide `CASE`. The golden file did not change (both sample reviews compared).
- R39 (minor, `ClauseIndex`): `paragraph (d)` made a sub-clause. Fixed: not after a word ending in
  `paragraph`, `clause` or `section`, in any capitals (`ClauseIndexTest`); guide "Clauses". The clean control's
  `subsection (b)` sits in clause 6, which keeps its own `(b)`. The alphabetical-order option was not taken.
- R40 (minor, `UndefinedCheck`): a defined term with a possessive never matched. Fixed: defined terms go
  through step 1's possessive rule before the comparison (`UndefinedPhraseTest`); guide step 6.
- R41 (minor, `UndefinedCheck`): two defined terms joined by `and` were reported. Fixed: a candidate whose parts
  between linking words are each defined counts as defined (`UndefinedPhraseTest`); guide step 6, recorded here
  as a guide clarification.
- R42 (minor, cover page name): `Cover-Page.md` was a body document. Fixed: the prefix is matched ignoring
  case (`NormaliserTest`), and with no cover page file `MISSING_COVER_FIELD` says so
  (`MissingCoverFieldCheckTest`); guide "What it reads" and `MISSING_COVER_FIELD`.
- R43 (minor, `DraftReader`): `.MD` was skipped. Fixed: extensions ignore case (`DraftReaderTest`). Declined: a
  `FILES` line in the text review. It would change the golden file and every README block, and listing skipped
  files would add a component to the `Agreement` record that spec section 6 fixes; with this fix the reported
  drop no longer happens, and the guide lists which files are read.
- R44 (minor, `TextReport`): control characters reached the console. Fixed: every character below 0x20 but the
  line feed, and 0x7F, is written as a Java escape (`AsciiOutputTest`, using the octal escape `\033` and `\r`).
- R45 (minor, `Sentences`): the cost per phrase grew with line length. Fixed for `UNDEFINED`: `Phrases` records
  each candidate's line start as it reads the text once, `Sentences` takes it, the heading test reads at most
  seven characters, and `CoverPage.inSignatureTable` returns at once for a body document. `CaseCheck` now runs
  the sentence and heading tests only for uses that could fire. A precomputed line-start array was not added,
  because it would need a new component in the `SourceFile` record of spec section 6. `LongInputTest` gains a
  file with one line of 224,010 characters of the reviewer's repeated phrase; the whole test took 0.323 s
  in the fixer's verify run.

## DevOps clean-clone pass (plan step 9, 2026-11-23)

- Run by a DevOps agent on commit `2630401703786082290fbd8658fb38cff3f05bc8`, in a fresh `git clone` at
  `C:\scratch\defined-terms-check-clone`, with the cold local repository `C:\scratch\defined-terms-check-cold-repo`
  and the baseline folder `C:\scratch\defined-terms-check-hello` (its `Hello.java` never in the repo). All three
  folders were deleted afterwards. Commands, outputs and figures are in `evidence/timings.txt`, written by an
  editor as UTF-8.
- Nothing broke on the clean clone, so no code, test, draft or build file changed. Git Bash `bash ./mvnw -B
  verify` and `bash ./demo.sh` exited 0; the cold-cache build on an empty folder and five `.\mvnw.cmd -B verify`
  runs in a row were green with 0 failures, 0 errors and 1 skipped (`UsedBeforeDefinedTest`); the demo timing
  protocol gave PASS. `git ls-files -s` shows mode 100755 for `mvnw` and `demo.sh`, and `git ls-files --eol`
  shows `i/lf` for every tracked file, `w/lf` for the drafts, `expected/`, `mvnw` and `demo.sh`, and `w/crlf` for
  the two `.cmd` files.
- Cold repository name: plan step 9 and the task for this step give `C:\scratch\<slug>-cold-repo`; spec criterion
  16 gives `C:\scratch\terms-cold-repo`. Both mean one empty local repository for a cold run. The plan's name was
  used, and `evidence/timings.txt` says so.
- README: the "Demo time" sentence under "How to run" now gives the demo median and the `java Hello.java`
  baseline median, copied from `evidence/timings.txt`, as M8 point 3 planned. No other README line changed.
- Workflow file: its blob is the same as at `skeleton-green` and matches the CI description the specs share
  (matrix of Ubuntu and Windows, Temurin 25, `shell: bash` on each run step, `./mvnw -B verify`, `./demo.sh`,
  upload of `target/surefire-reports` and `report/` with `if: always()`). It has not been run. The rehearsal ran
  on one Windows 11 machine and does not cover the Ubuntu leg. The README limits already say the workflow has
  not been run.
- Seen, not changed: the cold build prints `Building EU261 Rules Engine 1.0.0` because of the pom's `<name>`
  element, already listed for Alex under S1, S2 and R26. The screenshot command in spec section 17 item 7 was not
  run, because the screenshot was cut at the size checkpoint (criterion 24 is met by the text fallback).

## Docs step (plan step 10, 2026-11-23)

- Run by a technical writer agent from the finished code at commit `4e403716ddd494b873c6acc14a96cdf75af9a835`,
  following spec section 12. No file under `src/main`, no draft, no oracle file, no golden file and no guide rule
  changed.
- Screenshot: item 1 of the cut applied at the size checkpoint is taken back. Plan step 10 says this repo takes
  its screenshot here, the brief for this step asked for it, and R2-D20 gives the reason (a reader of the
  README will not clone and run anything). The image adds no counted Java line. The cut was made at the 65 percent checkpoint,
  not over the cap, and `counts` stays under the cap after this step (below).
- Command, run in Windows PowerShell on 2026-11-23 from the repo root, straight after `.\demo.cmd` exited 0, with
  the working tree clean at commit `4e403716ddd494b873c6acc14a96cdf75af9a835`:

  ```
  & "C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe" --headless --disable-gpu --no-first-run --user-data-dir="C:\scratch\edge-headless-profile" --window-size=1280,900 --screenshot="C:\Users\Alex\Projects\defined-terms-check\docs\review.png" "file:///C:/Users/Alex/Projects/defined-terms-check/report/edited/review.html"
  ```

  The scratch profile folder did not exist before the run. Edge wrote `docs/review.png`, 63204 bytes, 1280 by 900
  pixels (read from the PNG header with `od`), and no Edge process with that profile was left running. The agent
  that took it looked at the image: it is the HTML review of `drafts/edited`, not an error page, showing the
  page heading, the not-legal-advice line and `cover-page.md` as written, with highlights on the Effective Date
  placeholder, both ticked MNDA Term boxes, the Governing Law & Jurisdiction heading, the empty Jurisdiction label,
  "effective date" and "CC BY". The standard terms and the issue list are below the window; the README says so.
  The main code is the same in the commit that adds the image, so the picture matches it.
- `ReadmeFirstScreenTest`: its first case checked the text fallback of criterion 24 (the `sample edited` block
  above the first `## ` and the words "There is no screenshot"), which is wrong once the image exists. It now
  checks the other branch of the criterion: the image line with the alt text of spec section 12, item 2, above the
  first `## `, and `docs/review.png` starting with the PNG signature. The sentence-length and test-count checks are
  unchanged, and `ReadmeBlocksTest` still checks the `sample edited` block as a whole, now under "The edited draft".
- README, in spec section 12 order: title and first line; the image; the three lines (README lines 7 to 9, inside
  criterion 21's first 40 lines); what a legal applications team gets, the marked-up draft and `USER_GUIDE.md`;
  the Law Society sentence as before; "What this shows" as before; the role line word for word as R2-D38 gives
  it, after a lead-in that marks it as a draft for Alex to confirm. The `sample edited` block moved to "The edited
  draft", with a sentence saying the HTML page leaves out the terms index. The numbers block was replaced with the
  `counts` output after the test change, `3353 in 75 files (cap 3450)`, against 3349 in the README block that
  `ReadmeBlocksTest` checked at `4e40371`. The `sample edited` and `sample clean` blocks are as printed at this
  commit (the demo run above). The four metamorphic lines matched this step's verify output, and the two timing
  medians match `evidence/timings.txt`.
- Checked: `.\mvnw.cmd -B verify` gave BUILD SUCCESS with 0 failures, 0 errors and 1 skipped
  (`UsedBeforeDefinedTest`). The spec's greps for criteria 17 to 21 gave the results the criteria ask for.
- Left as it is: the build plan (in the repo then, kept outside it since the publish-readiness pass) still says
  the screenshot is cut, as the plan stood at the time; this entry supersedes that point. No cheat sheet was
  written in the repo (spec section 13 keeps it outside this repo, in a step of its own).

## Disagreement log

- 2026-11-23, test engineer step: `OracleCaseTest` first ran and matched `expected/edited.delta.txt` exactly. No
  disagreement, so nothing was settled and neither side changed. The four metamorphic relations found no violation.
- 2026-11-23, fixer step (R16): the first-run match above was largely by construction. While building M2 to M6
  the builders compared their work with `expected/edited.delta.txt` and `oracle/NOTES.md`, and the checker
  follows the oracle's reading on these points its notes list under "Gaps and ambiguities":
  - Gap 1, the sentence-start test made at a trimmed candidate's own first word: from the oracle's notes
    (M6 point 4). Guide clarified (`UNDEFINED` step 5).
  - Gap 3, a bracket straight after a digit is no sub-clause: from the oracle's notes (M2 point 2). Guide
    clarified ("Clauses").
  - Gap 4, references read in every file, the cover page included: from the oracle's notes (M5 point 1). Guide
    clarified (`BROKEN_XREF`).
  - Gap 5, link text cut like any other text for `UNDEFINED`: from the oracle's notes (M6 point 4). Guide
    clarified (`UNDEFINED`).
  - Gap 7, a one-letter capital such as `A` in `Annex A` is a word: from the oracle's notes (M6 point 3). The
    guide's step 1 already says it; not changed.
  - Gaps 2 and 6, where a finding on a field's heading line and on lines after a value points: both sides read
    the guide's sentence on a heading field's section the same way; M2 checked the checker against the notes.
  - The M6 builder also compared its candidate listing with the oracle's own helper output,
    `work/scan-clean.txt` and `work/scan-edited.txt` in the oracle's scratch folder (read only, never copied
    back), and `diff` printed nothing.
  Which side changed: neither the checker nor `expected/edited.delta.txt`; the guide was clarified for gaps 1,
  3, 4 and 5.

### Orchestrator decision 2026-11-24: the pom's display name

- The pom's `<name>` element now reads `Defined Terms Check` instead of the display name copied from the skeleton repo. Until
  now every Maven build printed the other project's name in its "Building ..." line.
- Why the edit list did not cover it: spec section 3 keeps the toolchain byte for byte (the wrapper, its
  properties, and every plugin and dependency version) so that the proven build is not disturbed. The display
  name is not part of the toolchain. No version, plugin or dependency changed; the diff is one line.
- Decided by the session that ran the round 2 build, after the acceptance step, closing the open item that the
  skeleton, review and acceptance steps left for this decision.

## Security review findings 2026-11-24 (plan step 7, run after acceptance)

The security review is one of the review passes of plan step 7. It ran after the acceptance step, on commit
`1c9713c`, because the in-build security review failed on a server error; the code, honesty and adversarial
reviews ran in the build ("Review findings 2026-11-23"). Its verdict was "ship with fixes", with no blocker:
four major findings (M1 to M4; these names are the review's, not the module names above) and nine minor ones
(m5 to m13). It found the HTML escaping sound and every highlight offset correct. This entry is the fixer step
(plan step 8) for its findings, each listed below with what was done or why it was declined.

Checks made for the fixes, in this repo and in `C:\scratch\dtc-sec\` (scratch, nothing committed from it):

- Both sample reviews were printed by the code at `1c9713c` and by the fixed code (`sample edited`,
  `sample clean`); `diff` printed nothing, and `review drafts/clean-control` still equals
  `expected/clean-control.report.txt` with carriage returns removed. So no finding on either sample draft
  changed. The golden file, the drafts and the oracle's files are untouched.
- The reviewer's probes for M1, M2 and m10 were rebuilt in `C:\scratch\dtc-sec\before\`, the links made with
  `Files.createSymbolicLink` (this machine allows it). At `1c9713c` M1 and M2 reproduced: exit 0 with the linked
  file's text in `review.html`, and exit 0 with the linked file outside the folder replaced by the page. With
  the fix each gives the result named below.
- `.\mvnw.cmd -B verify`: BUILD SUCCESS, 115 tests, 0 failures, 0 errors, 1 skipped (`UsedBeforeDefinedTest`),
  green on its first run after the fixes and again after the last edit. The new link test ran (it was not
  skipped). `.\demo.cmd` exited 0 with the header and both HTML paths.
- Size: `java src/main/java/terms/Main.java counts` printed `3444 in 75 files (cap 3450)`, against
  `3353 in 75 files` at `1c9713c`. No test was removed and no assertion weakened, so no cut was needed. To stay under the cap, three of
  the new cases extend an existing test method instead of adding one, and each method was renamed to say so:
  `DraftReaderTest` (not UTF-8, now also over 2 MB), `MainTest` (bad usage, now also a path that is not valid)
  and `ClauseIndexTest` (heading marks and tabs, now also U+0085 and CRLF line ends). One expectation changed by
  design: `HtmlSafetyTest` now expects the demo page's heading `Defined terms review: edited` (m9).
- `USER_GUIDE.md` now says how reading and writing treat symbolic links and files over 2 MB ("How to run it",
  "What it reads", the exit codes), that only a line feed ends a line for clauses ("Clauses"), that a heading
  over 60 characters is no field ("Cover page fields"), that drafts built to be slow can take much longer ("What
  it cannot see"), and the 60-character columns, the Content-Security-Policy and the folder name ("How to read
  the HTML review"). These describe the fixed behaviour; none changes a rule the oracle step worked from, and no
  sample finding changed (above). The README's "How it works", `LongInputTest` bullet and "Limits" say the same in
  short, and its numbers block is the `counts` output above.
- `evidence/acceptance.txt` was not edited: no criterion's result changed. Its figures (112 tests, 3353 lines)
  are those of its run at `1c9713c`.

Findings:

- M1 (major, `DraftReader`): the reader followed symbolic links, so a file outside the folder could reach the
  HTML review. Fixed: each entry is looked at with `Files.readAttributes(..., NOFOLLOW_LINKS)`; a `.md` or
  `.txt` name that is a symbolic link is a `DraftReadException` naming the file (exit 2, `... is a symbolic link;
  only plain files are read`), not a silent skip, and a file over 2 MB (2,097,152 bytes) is one too, found from
  the same attributes before anything is read. The file is then opened with `NOFOLLOW_LINKS` as well, so a link
  put in its place after the listing is refused too. A hard link cannot be told from the file itself and is read
  like it. Tests: `HtmlSafetyTest.aSymbolicLinkIsNeitherReadNorWrittenThrough` (creates the link; aborts as an
  assumption if the platform refuses to create one) and `DraftReaderTest` (a file of 2 MB plus one byte).
- M2 (major, `HtmlReport.write`): the writer followed a `review.html` that was a symbolic link and replaced the
  file it pointed at. Fixed: the page is written with `CREATE`, `TRUNCATE_EXISTING` and `NOFOLLOW_LINKS`, so a
  link there is refused by the open itself, before anything is truncated, and the error says `..., a symbolic
  link, which is never written through` (exit 2). The same test checks the linked file keeps its text.
- M3 (major, run time): fixed in part; the rest declined, with the measured times below. Fixed, the three hot
  spots the review named as cheap:
  1. `CoverPage.inSignatureTable` searched the rest of the text for a `### ` line once for every `|` line.
     `CoverPage.tableStart` now finds the start of the last `### ` line once per file (`lastIndexOf("\n### ")`,
     which also counts only a line feed as a line end), and each caller that asks about many positions passes
     it in (`CoverPage.fields`, `UseFinder`, `DefinitionFinder`, `BlankCheck`, `BrokenXrefCheck`,
     `UndefinedCheck`). The old regular expression is gone.
  2. `Lines.number` counted line feeds from the start of the text for every call. `Lines.starts` now builds the
     line-start array once per file and `Lines.number` binary-searches it (`ClauseIndex`, `DefinitionFinder`,
     `UseFinder`); `CoverPage.fields` counts lines as it reads them. `SourceFile` is unchanged, since spec
     section 6 fixes its components.
  3. `Sentences.firstOnLine` walked from the line start with a new `Matcher` at every step, once for every
     phrase. `Sentences.firstWord` now finds the first word of a line once, reusing one `Matcher`, and `Phrases`
     records it for each line as it reads the text, so a line of 20,000 sub-clause markers is read once.
  Measured in `C:\scratch\dtc-sec\`: the reviewer's shapes generated by a scratch program, the code at `1c9713c`
  and the fixed code each compiled once with `javac` into a scratch class folder, each shape run with
  `java -cp`, one run at a time, `review` and then `review --html`, wall time from `date +%s%N`. Every time
  includes JVM start-up, which was 2.4 to 2.6 s for `codes` on this machine during the runs; it had about 560 MB
  of free memory and other load. Seconds for `review`, then `review --html`:

  ```
  shape (as the review gave it)                                    at 1c9713c        fixed
  cover page "### Last", "value", then "| a | b |" x 5,000          13.0 / 13.0       6.7 / 6.2
    the same with 10,000 table lines                               37.3 / 33.9       6.6 / 7.6
    the same with 20,000 table lines                              106.1 / 111.4      8.9 / 9.0
  "1. " + "(a)" x 20,000 + " " + "x Foo Bar " x 10,000            153.9 / 149.6      9.1 / 10.7
  8,000 lines "N. see Section 99999 here"                          26.3 / 48.5      26.2 / 43.0
  6,000 cover headings "### Qxxxx" then "v"                        52.9 / 53.1      52.3 / 60.6
  one line of 2,000 distinct ("Qxxxx") definitions                 11.0 / 14.4      11.7 / 14.0
    the same with 4,000                                            not run          19.2 / 22.4
    the same with 8,000                                            not run          50.3 / 60.9
    the same with 20,000 (the review's 8 min 57 s end to end)      not run         478.3 / 550.0
  "### " + "Long" x 12,500, "v", then 300 headings                 11.3 / 12.9       6.1 / 7.7
  "### " + "Long" x 25,000, "v", then 5,000 headings               not run          35.7 / 34.0
  ```

  The three fixed hot spots took the table and marker shapes from 106 to 154 s down to about 9 s, of which
  about 2.5 s is JVM start-up. The other shapes did not change, because their time goes to the pairwise loops.
  A JFR sample of the fixed code (`-XX:StartFlightRecording`, read with `jfr print`) showed where: for the 6,000
  headings, 907 of 2,502 samples in `TextReport.issues`, 526 in `UseFinder.writtenAt` and 238 in
  `DefinedTwiceCheck.earlier`; for the 8,000 references, most samples in the stream behind
  `ClauseIndex.exists` and in `ClauseIndex.at`.

  Declined: indexing the remaining pairwise loops the review lists (`DefinedTwiceCheck.earlier`,
  `UseFinder.longestAt`, `UnusedCheck.used`, `UndefinedCheck.insideDefinition`, `TextReport.termsIndex` and
  `issues`, `HtmlReport.highlight`, `ClauseIndex.at` and `exists`, `Where.of`). It needs a map or a sweep in
  about eight classes, and the fixes above left 6 lines under the hard cap of 3,450. So drafts like the
  distinct-terms line still take much longer than ordinary drafts, and `USER_GUIDE.md` ("What it cannot see")
  and the README limits say so. Criterion 10 (`LongInputTest`, 200 KB within 30 seconds) is not claimed to cover
  these shapes: its draft is the standard terms repeated, plus long lines aimed at backtracking. The reviewer's
  three shapes were not added to `LongInputTest`, for the same lack of room. The input size cap the review
  suggests is in M1 (2 MB per file).
- M4 (major, `TextReport`, `CoverPage`): every terms-index row was padded to the longest term or "defined in"
  text, and a cover heading name had no length limit, so the text review grew with the square of the input.
  Fixed: both columns are cut to 60 characters, the cut text ending in `...`, and a level-3 heading of more than
  60 characters, the longest a quoted term may be, is no field. 60 rather than the review's example of 40,
  because the clean control's longest "defined in" text, `cover-page.md Governing Law & Jurisdiction`, has 42
  characters, and 40 would have changed the golden file for no safety reason. Test: `LongInputTest` (a heading of
  2,000 characters, a 127-character `Label:` name and 50 headings; the review must stay under 10 times the
  draft's size and show the cut label). Run in `C:\scratch\dtc-sec\` on that draft of 2,638 characters, the code
  at `1c9713c` printed a review of 228,207 characters (86 times) and the fixed code 13,682 (5 times). Measured with the reviewer's
  shapes: the 53 KB draft (a heading of 50,000 characters, then 300 headings) gave a text review of 30,346,155
  bytes at `1c9713c` and 49,022 bytes with the fix; the 160 KB draft (100,000 characters, then 5,000 headings),
  which ran out of memory in the review with `-Xmx256m`, now gives a text review of 815,124 bytes, and with
  `-Xmx256m` it finished in 34.4 s, exit 0, with no `OutOfMemoryError` (815,105 bytes there, the folder having
  been named by a shorter path in the first line).
- m5 (minor, `ClauseIndex`, `CoverPage`): `CLAUSE_START`, `SUB_LETTER` and `FIELD_HEADING` let `^` match after a
  lone carriage return, U+0085, U+2028 and U+2029, while `Lines` and `Sentences` end a line only at a line feed.
  Fixed: the two `ClauseIndex` expressions use `UNIX_LINES`, and the clause line end is `\r?$`, so a CRLF line
  such as `3.` still starts clause 3 as before; `FIELD_HEADING` was replaced by the `\n### ` search of M3. Test:
  the reviewer's U+0085 draft shape in `ClauseIndexTest`.
- m6 (minor, `BlankCheck.groupEnd`): in a CRLF draft an option group's highlight took in the carriage return of
  its last line. Fixed: `groupEnd` steps back over it. Test: `HighlightOffsetTest` (the group's raw text ends
  `- [X] two` with no carriage return).
- m7 (minor, bidirectional controls in the page): declined, for lack of room under the cap: replacing U+202A to
  U+202E and U+2066 to U+2069 in `HtmlReport.escape` with a visible `[U+202E]`, plus a test, needs about 7 lines
  and 6 were left. The text review already prints them as Java escapes; the page can still show a reordered
  line, but no draft text can become markup (the escaping is unchanged).
- m8 (minor, `Main`): error lines skipped the ASCII escaping. Fixed: they go through `TextReport.ascii`, now
  public. Test: `MainTest` (a NUL in the path prints as `\u0000`).
- m9 (minor, `HtmlReport`): the title and heading carried the folder as typed, a full local path when one was
  given. Fixed: only its last name element (`Path.getFileName`), or the name as given when there is none (a
  root). Tests: `HtmlSafetyTest` (the full path is not on the page; the demo page's heading is
  `Defined terms review: edited`). `docs/review.png` showed the old heading, so it is taken again from the commit
  of these fixes; the last item of this entry records it.
- m10 (minor, `Main`): a path the system does not accept (`review "a<b"` on Windows) printed a stack trace and
  exited 1, the code for "the review found an ERROR". Fixed: `InvalidPathException` is caught with the read
  errors, one line is printed and the exit code is 2. Test: `MainTest` (a path holding a NUL character, which no system accepts).
  The reviewer's probes now print `review: Illegal char <<> at index 1: a<b` and exit 2.
- m11 (minor, finding spans): the test is done, the guard is declined. `HighlightOffsetTest` gains a CRLF draft
  with a byte order mark and a character outside the Basic Multilingual Plane (an emoji built from Java escapes),
  and every highlight on it matches the raw text at its offset. The compact constructor in `Finding` was not
  added, for lack of room; the review found no bad span on any of its probes.
- m12 (minor, `HtmlReport`): no Content-Security-Policy. Fixed: the page has `<meta http-equiv=
  "Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'">`, and
  `HtmlSafetyTest.assertSafe` asserts it on every page it reads. The review's further assertion, that only an
  allowed list of tags and attributes appears, was not added, for lack of room.
- m13 (minor, `.github/workflows/ci.yml`): the actions are pinned by tag (`checkout@v6`, `setup-java@v5`,
  `upload-artifact@v6`), not by commit SHA. Declined: the workflow has never run, and pinning to a SHA needs the
  SHAs read from GitHub, which this offline build does not fetch. Listed for whoever first runs the workflow.

Screenshot taken again (spec section 10), because m9 changed the page heading the old image showed:

- Run in Windows PowerShell on 2026-11-24 from the repo root, with the working tree clean at commit
  `3d463c0e10a3c24d35d6b5e8cfe4e4c23c4fec5d` (the fixes above), straight after `.\demo.cmd` exited 0:

  ```
  & "C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe" --headless --disable-gpu --no-first-run --user-data-dir="C:\scratch\edge-headless-profile" --window-size=1280,900 --screenshot="C:\Users\Alex\Projects\defined-terms-check\docs\review.png" "file:///C:/Users/Alex/Projects/defined-terms-check/report/edited/review.html"
  ```

- The scratch profile folder was there from the docs step. Edge wrote `docs/review.png`, 62296 bytes, 1280 by
  900 pixels (read from the PNG header with `od`), and no Edge process with that profile was left running. The
  agent that took it looked at the image: it is the HTML review of `drafts/edited`, not an error page, with the
  heading `Defined terms review: edited`, the not-legal-advice paragraph and `cover-page.md` as written, with
  highlights on the Effective Date placeholder, both ticked MNDA Term boxes, the Governing Law & Jurisdiction
  heading, the empty Jurisdiction label, "effective date" and "CC BY". The page's inline style still applies
  under the new Content-Security-Policy (long lines wrap). The main code in the commit that adds the image is
  that of `3d463c0`, so the picture matches it.

## Publish-readiness pass (2026-11-26)

- Run by an AI agent that wrote no module of this repo. The pass builds nothing new: it takes out of the repo what
  points at the build's private notes, hardens the workflow file and settles the findings left open for it, with no
  behaviour change. Nothing was pushed, no remote was added, no tag was moved and no history was rewritten.
- Decision ids such as R2-D20, R2-D28, R2-D35, R2-D36 and R2-D38, plan step numbers such as "plan step 6" or "plan
  section (d) step 11", and ground rule numbers such as "ground rule 22", refer to the build log and the plan kept
  outside this repo. The build spec, cited by section number throughout this file, is kept outside this repo too.
- Before any edit, at `c83e302`: `.\mvnw.cmd -B "-DargLine=-Xmx512m" verify` with `MAVEN_OPTS` `-Xmx512m` gave BUILD
  SUCCESS, `Tests run: 115, Failures: 0, Errors: 0, Skipped: 1`; `.\demo.cmd counts` gave 3444 counted lines in 75
  files (cap 3450); `.\demo.cmd` exited 0, and its output was saved outside the repo for the comparison at the end.

### P1. The build plan is kept outside the repo (2026-11-26)

- `docs/BUILD_PLAN.md`, the module plan the build manager wrote in plan step 2, was copied to a private store
  outside this repo from the committed blob (`git show HEAD:docs/BUILD_PLAN.md` at `c83e302`), with a header added
  above the copied text. `cmp` of the copied part against the blob found no difference. The file was then removed
  with `git rm`; `docs/` keeps `review.png`. The plan stays in the git history; whether that history is rewritten
  before any push is for Alex to decide.
- Every reference to it was changed, 7 in this file. M1, M3 and M4 now say the classes are as M1 (M3, M4) of the
  build plan (kept outside this repo) gives them, and the test engineer step cites the build plan's "Not in these
  modules", kept outside this repo. The ceilings under "Size checkpoint" and the docs step's "Left as it is"
  record the plan as a file in the repo, so they now say "the build plan (in the repo then, kept outside it since
  the publish-readiness pass)". The README, the guide, the evidence files and the code never named the file.

### P2. Wording that pointed at the private notes (2026-11-26)

- The publish wording check (the patterns typed on the command line only, never written into the repo) was run
  over every tracked file. Apart from the build plan (P1), it found four places, each changed here:
  1. M1's note on `DeterminismRulesTest` named the private plan of the round. It now reads "ground rule 29 of the
     build's plan", like the other plan references in this file.
  2. The docs step gave R2-D20's reason for the screenshot in the words of the private notes. It now says a reader
     of the README will not clone and run anything.
  3. The same step's last bullet named the private notes store as the cheat sheet's place. It now says spec
     section 13 keeps the cheat sheet outside this repo, in a step of its own.
  4. `evidence/acceptance.txt` criterion 26 named the private notes store and the cheat sheet's path in it, and
     listed the nine section names of spec section 13, two of which are the private notes' own headings. It now
     says the cheat sheet exists outside this repo, at the path spec section 13 names, with the frontmatter of its
     store, an H1 and a Last updated line, and a section for each of the nine items of spec section 13. The
     recorded result, PASS, and the figure of 720 lines are unchanged; the block is one line shorter.
- Every other match is an ordinary word and is left as it is: "applied", "apply" and "applies" in their usual
  sense ("the spec's cut order was applied", "These apply after normalisation"), and "plan" for the build plan or
  the plan kept outside this repo. The Common Paper text under `drafts/`, `oracle/NOTES.md`, `mvnw` and `mvnw.cmd`
  hold the same ordinary words and are not edited.
- Left as recorded: the docs step's "No cheat sheet was written in the repo" and acceptance criterion 22, which
  checked that no cheat sheet file is tracked. Each is still true. The disabled test's text is P3.
- Kept, with Alex to decide: the role line of the README and the lead-in above it that marks it a draft, and the
  phrase "legal applications team" in the README and `USER_GUIDE.md`, which names who reads the output.

### P3. The drill test message names no missing file (2026-11-26)

- The `@Disabled` text of `UsedBeforeDefinedTest`, the one skipped test, pointed readers at a cheat sheet that is
  not in the repo. Only the string literal on line 13 changed, to "A practice exercise left unimplemented on
  purpose.", so no line was added or removed. No other change: the test body and its two drafts under
  `src/test/drafts/used-before-defined/` are as they were, and `UsedBeforeDefinedCheck` is still the empty slot.
- `.\demo.cmd counts` after the edit printed the same bytes as before the pass (`fc /b`): 3444 counted lines in 75
  files, longest line 120 characters, largest class 163 lines, so the README numbers block and its drift test
  still hold. Free memory was read before the run.
- M5 point 5, which says the test is disabled with the message the plan gave, and `evidence/acceptance.txt`
  criterion 1, which calls the skipped class the hand-written slot, record their own steps and are left as they
  are.

### P4. The workflow file pinned and hardened; m13 settled (2026-11-26)

- `.github/workflows/ci.yml`, as m13 under "Security review findings 2026-11-24" asked, declined then because the
  offline build did not fetch the commit ids:
  1. Each `uses:` is pinned to the full 40-character commit id of the newest full release tag in the major version
     the file named, with that tag in a comment:
     `actions/checkout@d23441a48e516b6c34aea4fa41551a30e30af803 # v6.1.0`,
     `actions/setup-java@b6effb05e454b25005698d916606bdc6ffcbf961 # v5.7.0` and
     `actions/upload-artifact@b7c566a772e6b6bfb58ed0dc250532a479d7789f # v6.0.0`.
  2. The checkout step has `persist-credentials: false`, so its token is not left in the clone's git config.
  3. The `build` job has `timeout-minutes: 30`. The default is 360 minutes, so a hung build or demo would
     otherwise hold a runner for hours.
  4. The top-level `permissions:` block with `contents: read` was already there and is unchanged; no job needs
     more, upload-artifact included. The runner labels, the Temurin 25 setup, every `run` line and the upload's
     paths are unchanged.
- How the ids were found: `git ls-remote https://github.com/actions/<name> "refs/tags/v*"` for each action, run on
  2026-11-26. None of the three chosen tags has a peeled `^{}` line in that listing, so each is a lightweight tag
  and its id is the commit id. The moving major tags peel to the same commits: `v6` of checkout, `v5` of
  setup-java and `v6` of upload-artifact each list the same id as the pinned full tag.
- Newer major versions exist and were not taken, because a new major is a change to try on a first run, not a pin:
  checkout `v7.0.1`, setup-java `v6.3.0` and upload-artifact `v7.0.2` were the newest tags listed that day.
- The file is no longer byte for byte the skeleton's file that S1 and the DevOps step describe.
  `evidence/timings.txt` section 6 records it as it was on 2026-11-23, with movable major tags, and is left as
  recorded.
- The workflow has still never run. README Limits says so, and that line changes only after a first green run.

### P5. README Limits name the declined m7 (2026-11-26)

- m7 under "Security review findings 2026-11-24" was declined for lack of room under the cap, and the README did
  not say so. Its Limits section now has one line more: bidirectional control characters in a draft can reorder a
  line as the HTML page shows it, while the escaping still holds and the text review prints them as escapes.
  Markdown only: no code, test or guide rule changed. The README tests (`ReadmeBlocksTest`,
  `ReadmeFirstScreenTest`, and `OracleCaseTest`, which reads the Limits section) ran in the checks of P7.

### P6. The open items, restated with their state on 2026-11-26

Earlier entries leave items for the manager, for Alex or for whoever first runs the workflow. Their state after
this pass:

1. m13, the workflow's movable major tags, listed for whoever first runs the workflow: done in P4.
2. m7, bidirectional control characters on the HTML page: still declined in the code, for the reason m7 gives.
   README Limits now says so (P5).
3. S1, S2 and R26, the pom's display name, left to the manager and Alex: settled by "Orchestrator decision
   2026-11-24: the pom's display name" above. The pom's `<name>` is `Defined Terms Check`, and the build prints
   it. The acceptance step's note on the old name, under "Seen while checking", records its run at `5df11d5` and
   is left as recorded.
4. The cheat sheet, which the docs step left to a step of its own: done, as acceptance criterion 26 records. It is
   kept outside this repo.
5. R4, whether a link written with other capitals counts as a use for `UNUSED`, left for the manager to settle in
   the guide: not settled. The code counts it, as point 3 of module M4 says, while `MISSING_COVER_FIELD` reports
   the same link as naming no field. No sample finding depends on it. Settling it changes a guide rule and the behaviour,
   so this pass leaves it.
6. Module M8 and the test engineer step each stopped over its ceiling (33 and 38 lines) for the manager to decide. No
   entry in this file records that decision. The build went on, every later step stayed under the hard cap of
   3,450, and `StructureTest` enforces that cap (3444 now).
7. R25, the author field of every commit: unchanged. History is not rewritten, and no email address is written
   into the repo.
8. Declined, with the reasons given where they stand, and unchanged: R14 (usage and error lines on standard
   error), the rest of R30 (clause titles written `Section 1. Definitions`), the code change R34 suggested, the
   `FILES` line of R43, and from the security review the remaining pairwise loops of its M3 and the reviewer's
   three shapes in `LongInputTest`, the compact constructor of m11 and the allowed-tag assertion of m12. For the
   security review's M3, m7, m11 and m12 the reason is room: 6 counted lines are left under the cap.
9. `USED_BEFORE_DEFINED` is still an empty slot with a disabled test (P3), as the README says under "How it
   works".

For Alex to decide, none of them done here: the README role line and its draft lead-in; whether the git history
is rewritten or squashed before any push, since it still holds the build plan and the wording P2 and P3 changed,
and since commit ids in this file and the evidence would then break; a first run of the workflow, on a private
copy first, before the README Limits line about it changes; and the phrase "legal applications team" (P2).

### P7. Checks after the pass (2026-11-26)

- Run in the repo after P1 to P5 were committed, one run at a time, `MAVEN_OPTS` `-Xmx512m`:
  1. `.\mvnw.cmd -B "-DargLine=-Xmx512m" clean verify`: BUILD SUCCESS, `Tests run: 115, Failures: 0, Errors: 0,
     Skipped: 1`, the same as before the pass. The skipped test is `UsedBeforeDefinedTest`, and the Surefire
     report gives the P3 text as its reason. `StructureTest`, `ReadmeBlocksTest`, `ReadmeFirstScreenTest`,
     `OracleCaseTest`, `AsciiSourceTest` and `UserGuideCoverageTest` passed.
  2. `.\demo.cmd`: exit 0. Its output equals the output saved before the pass, byte for byte (`fc /b`), and so do
     the two pages it writes, `report/edited/review.html` and `report/clean-control/review.html`.
  3. `.\demo.cmd counts`: the same bytes as before the pass (`fc /b`), 3444 counted lines in 75 files (cap 3450).
- The publish wording check, a company-name check and a check for both dashes, with the patterns typed on the
  command line only, over every tracked file: no match apart from the ordinary words P2 lists and the record of
  the removed file in P1. Every file this pass touched holds ASCII only, and no line it added uses a word the spec
  bans. Each new commit message was read back with `git log --format=%B` and checked the same way.
- `git remote -v` prints nothing. The repo has no tag, and none was added.
- Free memory was read before every Maven, demo and java run of this pass, against a floor of 1,536 MB: 2885, 2822
  and 2843 MB before the three runs before any edit, 2747 MB before the P3 counts run, then 2793, 2783 and 2985 MB
  before the three runs above, so no run waited. Every reading is in `C:\scratch\round4-memory.log`, outside the
  repo. The final `.\mvnw.cmd -B verify` ran after this entry was written.

### Published (2026-11-30)

- Alex decided on 2026-11-30 to publish the repo now and to learn it later. The README role line is confirmed as
  written and its draft lead-in is removed. History, tags, branches and the author email are left as they are;
  only `main` is pushed, to github.com/aleks-drozy, as a private copy first.
- The workflow's first run on GitHub Actions passed on both legs, Ubuntu and Windows, and the repo was then made
  public. The README line that said the workflow had not run now says so.
