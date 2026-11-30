# Defined Terms Check

Reads a contract draft and lists defined terms that are missing, unused, defined twice or written inconsistently, plus broken references and unfilled blanks.

![The edited sample NDA with each issue highlighted](docs/review.png)

- Not legal advice.
- Not an Irish precedent: the sample agreement is a US-style mutual NDA.
- Reads Markdown and plain text only; Word files (tracked changes, fields, automatic numbering) are the first next step.

What a legal applications team gets: the draft as written with each finding highlighted, and `USER_GUIDE.md`, which explains every issue code.
The picture is a screenshot of `report/edited/review.html`, which `.\demo.cmd` writes; in a browser, each highlight shows its code, severity and detail on hover.
It shows the top of the page: the cover page, with the standard terms and the list of issues further down.

The checks are fixed rules, not an LLM.
Law Society of Ireland guidance (December 2025, item 3): asking an LLM to "verify defined terms, or cross-check defined terms across documents" is not suitable.

What this shows:

- testing a legal tool on an edited draft and a clean control draft
- a working prototype that runs offline from one command
- a user guide for the people who read its output
- an exit code a document workflow can stop on
- Java and JUnit 5

Commissioned by Alex. Researched, chosen, designed, written and tested by AI agents.

## How to run

```
.\demo.cmd
.\demo.cmd review drafts\edited --html report\edited
.\mvnw.cmd -B verify
```

Other systems: `./demo.sh` and `./mvnw -B verify`. Demo needs JDK 22 or newer.

`review` exits 0 when it finds no ERROR, 1 when it finds at least one, and 2 when the folder cannot be read, so
a document workflow can stop on it. `USER_GUIDE.md` lists every issue code with an example and what to do.

Demo time, from `evidence/timings.txt`: a median of 5.032 seconds over three runs of `.\demo.cmd` in a clean
clone, beside a median of 0.643 seconds for a one-line `java Hello.java` timed on the same machine just before.

## The edited draft

The edited draft is the clean control below with edits added by a separate agent: deliberate slips, look-alikes
that must not fire and one edit that removes a finding, each a row in `drafts/CHANGES.md`. Its text review, as
`.\demo.cmd sample edited` prints it, holds the same findings as `report/edited/review.html`, plus the terms
index that the page leaves out:

```
DRAFT drafts/edited (derived from Common Paper Mutual NDA v1.0, CC BY 4.0; changes in drafts/CHANGES.md)
TERM                          DEFINED IN                                  USES  ISSUES
MNDA                          cover-page.md top                             25  DEFINED_TWICE (WARN)
Cover Page                    cover-page.md top                              9  DEFINED_TWICE (WARN), CASE (WARN)
Standard Terms                cover-page.md top                              6  -
Purpose                       cover-page.md Purpose                          3  -
Effective Date                cover-page.md Effective Date                   3  CASE (WARN)
MNDA Term                     cover-page.md MNDA Term                        1  BLANK (ERROR)
Term of Confidentiality       cover-page.md Term of Confidentiality          1  -
Governing Law & Jurisdiction  cover-page.md Governing Law & Jurisdiction     0  UNUSED (WARN)
Governing Law                 cover-page.md Governing Law                    3  -
Jurisdiction                  cover-page.md Jurisdiction                     3  BLANK (ERROR)
MNDA Modifications            cover-page.md MNDA Modifications               1  -
Disclosing Party              standard-terms.md cl 1                        13  -
Receiving Party               standard-terms.md cl 1                        11  DEFINED_TWICE (ERROR), CASE (WARN)
Confidential Information      standard-terms.md cl 1                        19  CASE (WARN)
Representatives               standard-terms.md cl 2                         0  UNUSED (WARN)
FINDINGS
WARN   UNDEFINED (possible)  cover-page.md MNDA Modifications  "CC BY": 2 counted uses and no definition
WARN   UNDEFINED (possible)  standard-terms.md cl 6  "Business Days": 2 counted uses and no definition
WARN   UNUSED                cover-page.md Governing Law & Jurisdiction  "Governing Law & Jurisdiction": no body document uses or links to this cover page field
WARN   UNUSED                standard-terms.md cl 2  "Representatives": never used outside its own definition
WARN   DEFINED_TWICE         standard-terms.md cl 1  "MNDA": check they agree: also defined in cover-page.md at top
WARN   DEFINED_TWICE         standard-terms.md cl 1  "Cover Page": check they agree: also defined in cover-page.md at top
ERROR  DEFINED_TWICE         standard-terms.md cl 2  "Receiving Party": defined again in this file; the first definition here is at cl 1
WARN   CASE (review)         cover-page.md MNDA Modifications  "effective date": written with other capitals than the defined term Effective Date
WARN   CASE (review)         standard-terms.md cl 1  "receiving party": written with other capitals than the defined term Receiving Party
WARN   CASE (review)         standard-terms.md cl 1  "cover page": written with other capitals than the defined term Cover Page
WARN   CASE (review)         standard-terms.md cl 7  "confidential information": written with other capitals than the defined term Confidential Information
WARN   CASE (review)         standard-terms.md cl 8  "CONFIDENTIAL INFORMATION": written with other capitals than the defined term Confidential Information
ERROR  BROKEN_XREF           standard-terms.md cl 6  "Section 6(d)": clause 6 has no sub-clause (d)
ERROR  BROKEN_XREF           standard-terms.md cl 10  "Section 12": no clause 12; the agreement has clauses 1 to 11
ERROR  MISSING_COVER_FIELD   standard-terms.md cl 11  "Notice Address": the cover page has no field named "Notice Address"
ERROR  BLANK                 cover-page.md Effective Date  "[date of last signature]": bracketed text left unfilled
ERROR  BLANK                 cover-page.md MNDA Term  "MNDA Term": 2 of 2 boxes ticked; tick exactly one
ERROR  BLANK                 cover-page.md Jurisdiction  "Jurisdiction": the cover page field has no value
NOTE UNDEFINED is a heuristic: each such phrase is a possible defined term to check
SUMMARY 7 errors, 11 warnings
```

## The clean control, as it came out

The clean control is the Common Paper text with its cover page filled in with fictional values; every change is
a row in `drafts/CHANGES.md`. Its review, as `.\demo.cmd sample clean` prints it:

```
DRAFT drafts/clean-control (derived from Common Paper Mutual NDA v1.0, CC BY 4.0; changes in drafts/CHANGES.md)
TERM                          DEFINED IN                                  USES  ISSUES
MNDA                          cover-page.md top                             25  DEFINED_TWICE (WARN)
Cover Page                    cover-page.md top                              9  DEFINED_TWICE (WARN), CASE (WARN)
Standard Terms                cover-page.md top                              6  -
Purpose                       cover-page.md Purpose                          3  -
Effective Date                cover-page.md Effective Date                   4  -
MNDA Term                     cover-page.md MNDA Term                        1  -
Term of Confidentiality       cover-page.md Term of Confidentiality          1  -
Governing Law & Jurisdiction  cover-page.md Governing Law & Jurisdiction     0  UNUSED (WARN)
Governing Law                 cover-page.md Governing Law                    3  -
Jurisdiction                  cover-page.md Jurisdiction                     3  -
MNDA Modifications            cover-page.md MNDA Modifications               0  UNUSED (WARN)
Disclosing Party              standard-terms.md cl 1                        13  -
Receiving Party               standard-terms.md cl 1                        12  CASE (WARN)
Confidential Information      standard-terms.md cl 1                        19  CASE (WARN)
FINDINGS
WARN   UNDEFINED (possible)  cover-page.md MNDA Modifications  "CC BY": 2 counted uses and no definition
WARN   UNUSED                cover-page.md Governing Law & Jurisdiction  "Governing Law & Jurisdiction": no body document uses or links to this cover page field
WARN   UNUSED                cover-page.md MNDA Modifications  "MNDA Modifications": no body document uses or links to this cover page field
WARN   DEFINED_TWICE         standard-terms.md cl 1  "MNDA": check they agree: also defined in cover-page.md at top
WARN   DEFINED_TWICE         standard-terms.md cl 1  "Cover Page": check they agree: also defined in cover-page.md at top
WARN   CASE (review)         standard-terms.md cl 1  "receiving party": written with other capitals than the defined term Receiving Party
WARN   CASE (review)         standard-terms.md cl 1  "cover page": written with other capitals than the defined term Cover Page
WARN   CASE (review)         standard-terms.md cl 8  "CONFIDENTIAL INFORMATION": written with other capitals than the defined term Confidential Information
NOTE UNDEFINED is a heuristic: each such phrase is a possible defined term to check
SUMMARY 0 errors, 8 warnings
```

What each finding is:

- `UNDEFINED` "CC BY": false positive. It is the licence name in the notice line at the end of each file, not a
  term the agreement uses.
- `UNUSED` "Governing Law & Jurisdiction": false positive. The heading groups the `Governing Law` and
  `Jurisdiction` fields, which clause 9 links to; nothing links to the heading itself.
- `UNUSED` "MNDA Modifications": fires because only body-document links count. No clause of the standard terms
  links to this field, but it works through the cover page's opening paragraph, so it is a point to review
  rather than a slip in the published text.
- `DEFINED_TWICE` "MNDA": a real point to review. The cover page and the standard terms each define the term,
  and the warning asks the reader to check that the two definitions agree.
- `DEFINED_TWICE` "Cover Page": a real point to review, for the same reason.
- `CASE` "receiving party": false positive. The words in lower case are the description that the definition
  straight after them names: `the receiving party ("Receiving Party")`.
- `CASE` "cover page": false positive, the same pattern: `a cover page incorporating these Standard Terms
  ("Cover Page")`.
- `CASE` "CONFIDENTIAL INFORMATION": false positive. The disclaimer in clause 8 is written all in capitals, a
  common style for disclaimers, and the guide does not exempt text in capitals.

The Common Paper standard terms contain no numeric cross-references, so broken references show only on the
edited draft.

## Numbers

From `.\demo.cmd counts`:

```
Java lines (non-blank, non-comment, src/main plus src/test): 3444 in 75 files (cap 3450)
Longest line: 120 characters at src/main/java/terms/check/DefinedTwiceCheck.java:30 (limit 120)
Largest class: 163 lines in src/test/java/terms/MetamorphicTest.java (limit 200)
```

## How it works

Reading. Every `.md` and `.txt` file in the folder is read as UTF-8, in name order, and a file whose name starts
with `cover-page` is the cover page. Curly quotes, non-breaking spaces, bold markers, HTML tags and `<label>`
helper text are normalised in memory. An offset map leads from each normalised character back to the raw file,
so every finding points at the text as written. A symbolic link is never followed, and a file over 2 MB is
refused before it is read.

Structure. In a body document, a line that starts `5.` or `2.1` starts a numbered clause, and `(a)` marks a
lettered sub-clause. On the cover page, each `###` heading and each `Label:` line is a field with a value,
checkbox lines form option groups, and the signature table is skipped.

Definitions. Exactly three patterns are recognised: a quoted term in brackets, `("Term")` or `(the "Term")`;
`"Term" means` or `"Term" shall mean`; and every cover page field name. Nothing else is guessed. Uses are
matched ignoring case, longest term first, and a `coverpage_link` span is a use of its field.

Checks. There is one class per issue code. `BROKEN_XREF`, `MISSING_COVER_FIELD`, `BLANK` and a `DEFINED_TWICE`
inside one file are errors. `UNUSED`, `CASE`, a `DEFINED_TWICE` across files and the `UNDEFINED` heuristic are
warnings. `USED_BEFORE_DEFINED` is an empty slot whose test is disabled.

HTML review. `--html` writes the draft as written, HTML-escaped, with each finding in a `<mark>` whose title
gives the code, severity and detail. A finding inside another is nested in it, and two that overlap partly are
drawn as adjacent pieces. The list of issues below the draft links to each highlight. The page has no script
and loads nothing from anywhere, and its Content-Security-Policy tells the browser so. A `review.html` that is
a symbolic link is refused, never written through.

## How the tests were checked

- The edited draft and its expected findings (`expected/edited.delta.txt`) were written by a separate agent from
  the user guide and the clean draft, in a folder without the code. Its working for each line is in
  `oracle/NOTES.md`.
- `OracleCaseTest` takes the edited draft's findings minus the clean control's and compares them with that file,
  line for line. On its first run they matched. The builders read the oracle's delta and notes while writing
  the checks, and followed the oracle's reading on the points its notes list as gaps, so the match shows
  agreement rather than a separate check. `DECISIONS.md` names each of those readings.
- `MetamorphicTest` makes seeded edits to the clean control, each with an exact expected change in the findings.
  M1: rename a multi-word defined term everywhere, and nothing changes but its name. M2: delete the brackets that
  define a term used at least twice, and exactly one `UNDEFINED` is added for it, with only findings about that
  term removed. M3: add a definition of a fresh term that is never used, and exactly one `UNUSED` is added. M5:
  blank a filled cover page value with a bracketed placeholder, and exactly one `BLANK` is added. Two relations
  in the spec, swapping clause numbers and lower-casing a term, were cut for size. Every draw uses a fixed seed.
  An edit counts once however often it is drawn, by what it targets (the term, the definition, the clause and
  wording, the field), so repeated draws do not raise the figure. One line per relation, as printed by
  `.\mvnw.cmd -B -Dtest=MetamorphicTest test`:

  ```
  M1 rename a multi-word defined term everywhere: no violation found in 9 distinct edits (25 seeded draws); D is at least 5, of 11 the draft allows
  M2 delete the parentheses that define a term used twice: no violation found in 4 distinct edits (25 seeded draws); D is every distinct edit the draft allows (4)
  M3 add a definition of a fresh term that is never used: no violation found in 16 distinct edits (25 seeded draws); D is at least 5, of 22 the draft allows
  M5 blank a filled cover page value: no violation found in 5 distinct edits (25 seeded draws); D is every distinct edit the draft allows (5)
  ```

- `LongInputTest` reviews a generated draft of more than 200 KB, text and HTML, within a 30 second limit set wide
  on purpose: it is there to catch runaway pattern matching, not to time the tool. It does not cover drafts
  built to be slow (see Limits).
- The clean control is the false-alarm check. Its review is committed as `expected/clean-control.report.txt`
  exactly as first printed, and `CleanControlGoldenTest` compares every run with it.
- Disagreements between the checker and the expected findings are logged in `DECISIONS.md`, with which side
  changed.

## Limits

- Word files are not read: tracked changes, comments, fields and automatic numbering are the first next step.
- Drafting styles beyond the three definition patterns are not recognised, for example a definitions list
  written without `means`.
- `UNDEFINED` is a heuristic. It never reports a capitalised phrase used once, treats a plural as a different
  phrase, and can flag a name such as "CC BY".
- One agreement at a time: separate agreements are not read together.
- No judgement of meaning, adequacy or enforceability.
- The signature table is not checked; a signature block written as `Label:` lines outside a table is.
- Hard-wrapped Markdown is read line by line: a `CASE` slip at the start of a wrapped line is not reported, and
  a quoted term wrapped inside its quotes is not a definition.
- Blanks without brackets (underscores, `TBD`), clause titles written `Section 1. Definitions`, and references
  deeper than `N.N` are not read.
- Drafts built to be slow: some 200 KB drafts made for the purpose take much longer than ordinary drafts,
  about 8 minutes for the slowest measured. `USER_GUIDE.md` ("What it cannot see") and `DECISIONS.md` give the
  shapes and measured times.
- Bidirectional control characters in a draft can reorder a line as the HTML page shows it. The escaping still
  holds, so no draft text becomes markup, and the text review prints them as escapes.
- `KNOWN_GAP` lines: none in `expected/edited.delta.txt` at this commit.
- Built and run on JDK 26 locally. The workflow in `.github/workflows/ci.yml` first ran on GitHub Actions on 2026-11-30 and passed on Ubuntu and Windows.

## Licence

The code is under the MIT licence in `LICENSE`. The sample agreement in `drafts/` is derived from the Common
Paper Mutual NDA v1.0 (CC BY 4.0), created by a committee of attorneys per Common Paper. `NOTICE.md` has the
attribution and `drafts/CHANGES.md` lists every change.
