# Decisions: defined-terms-check

Non-obvious calls made while building this repo, with the date. Written by the AI agents that built it.
Sections are added as the build goes on. Every figure here comes from a command run in this repo.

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

## Disagreement log

Empty until `OracleCaseTest` first runs.
