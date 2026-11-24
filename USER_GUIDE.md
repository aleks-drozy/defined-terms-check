# Defined Terms Check: user guide

This guide says what the checker reads, what each issue code means, and what to do about it. Finer points
of reading that only matter in rare drafts are recorded in `DECISIONS.md`.
Not legal advice. The checker reads Markdown and plain text only; Word files are not read.

## Who it is for

- A lawyer or reviewer who wants the mechanical slips in a draft listed before it goes out: terms used but
  never defined, defined twice or written with the wrong capitals, references to clauses that do not exist,
  and blanks left unfilled.
- A legal applications team that runs the checker in a document workflow and stops on its exit code.

It reports only. It never edits the draft, and it makes no judgement about meaning or enforceability.

## How to run it on a folder

One agreement is one folder. From the repo root:

- Windows: `.\demo.cmd review drafts\edited --html report\edited`
- Other systems: `./demo.sh review drafts/edited --html report/edited`
- Either, without the script: `java src/main/java/terms/Main.java review <folder> [--html <folder>]`

`review` prints the text review. With `--html <folder>` it also writes `review.html` into that folder. When
`review.html` there is a symbolic link, it is refused (exit 2) and never written through, so the page cannot
replace a file somewhere else. `codes` prints the table of issue codes below. With no command, the demo runs
on the two sample drafts and writes their HTML reviews to `report/edited/review.html` and
`report/clean-control/review.html`.
The scripts need JDK 22 or newer.

## What it reads

- Every file in the folder whose name ends in `.md` or `.txt` (in any capitals, so `.MD` too), read as UTF-8,
  in name order. Subfolders and other files are ignored. A file whose name starts with `cover-page` (in any
  capitals, so `Cover-Page.md` too) is a cover page; every other file is a body document. One cover page per
  agreement is supported: a second file whose name starts with `cover-page` is a read error.
- A draft file is read only as a plain file of the folder. A file with one of those names that is a symbolic
  link is a read error, and a link is never followed, so no file outside the folder is read through one. A
  file over 2 MB is a read error too, found before the file is read.
- The text is normalised in memory before any check, and the file itself is never changed:
  - a byte order mark (U+FEFF) at the start of a file, which some Windows editors write, is dropped;
  - curly double quotes (U+201C, U+201D) become `"`, and curly single quotes (U+2018, U+2019) become `'`;
  - a non-breaking space (U+00A0) becomes a space;
  - the bold marker `**` is removed;
  - HTML tags are removed. A tag is `<` or `</`, then a common lower-case HTML tag name (`a`, `b`, `br`, `code`,
    `div`, `em`, `h1` to `h6`, `hr`, `i`, `img`, `label`, `li`, `ol`, `p`, `pre`, `s`, `script`, `small`,
    `span`, `strong`, `style`, `sub`, `sup`, `table`, `tbody`, `td`, `th`, `thead`, `tr`, `u`, `ul`), then a
    space, `/` or `>`, up to the next `>` on the same line. Other angle-bracket text, such as
    `<Party A Name>`, is kept, and `BLANK` reports it;
  - `<span class="coverpage_link">X</span>` keeps the text X and records a link to the cover page field X;
  - `<label>...</label>` on one line is removed together with its text, which is helper text.
- Every position in a report points at the raw file, so a highlight covers the text as it was written.

## Structure

### Clauses

In a body document, a line that starts with a number and a full stop (`5.`), or with two numbers joined by a
full stop (`2.1`), then a space, a tab or the end of the line, starts a numbered clause. Heading marks may
come first, so `## 1. Definitions` starts clause 1. The clause runs to the next clause start in the same file
or to the end of the file. Its number is written without the final full stop: `5`, `2.1`. A title such as
`Section 1. Definitions` does not start a clause (see "What it cannot see"). Only a line feed ends a line,
as everywhere in the checks (a carriage return just before it is allowed), so a number after another line
separator, such as U+0085 or U+2028, starts no clause, and a bracket there starts no sub-clause.

A lettered sub-clause is one lower-case letter in round brackets, such as `(a)`, at the start of a line or
after a space or a tab, inside a clause. It is indexed under that clause, so `(b)` inside clause 6 makes `6(b)`
exist. A bracket straight after a number, as in `Section 6(d)`, starts no sub-clause, and neither does one
after a word ending in `paragraph`, `clause` or `section` in any capitals, as in `under paragraph (d)`, which
names a sub-clause rather than starting one.

### Cover page fields

- Each level-3 heading (`### Name`) on a cover page is a field named by the heading text, when that text is
  at most 60 characters long, the longest a quoted term may be. A longer level-3 heading is no field, but it
  still ends the section before it.
- Inside a field's section, a line that starts with one to four capitalised words followed directly by a colon
  (for example `Governing Law:` and `Jurisdiction:`) is also a field, named by those words, but only when the
  section's first line of text (helper text left out) is such a line, and never when the words are the
  heading's own name. So `Name:` and `Address:` under `### Party 1` are fields, while `Note:` after a line of
  text, or `Purpose:` under `### Purpose`, is part of the value. A signature block written as `Label:` lines
  in a section of its own, rather than as a Markdown table, is checked like any other fields.
- A heading field's section runs from its heading to the next heading of any level, or to the end of the file.
  A `Label:` field's section runs from its line to the next `Label:` line or heading.
- A field's value is the text after its heading line (or after the colon of its `Label:` line) up to the next
  heading, the next `Label:` line or the signature table, leaving out helper text and blank lines.
- When a heading field's section has `Label:` lines, its value is not checked; the value of each label field is.

### Option groups

Under a field, lines that start with `- [x]`, `- [X]` or `- [ ]` form one option group, with or without blank
lines between them, so a loose Markdown list is one group. Any other line of text, a `Label:` line or a
heading ends the group. `[x]` and `[X]` are ticked boxes.

### The signature table

On a cover page, every line that starts with `|` after the last level-3 heading belongs to the signature
table. Every check skips it, because execution details are completed at signing. Text after the table that
is not a table line still belongs to the last field's section and is checked.

### Headings and sentence starts

A heading line starts with one to six `#` and a space. A word starts a sentence when it is the first word on
its line, not counting heading marks, list markers (`-`, `*`, `N.`, `N.N`, `(a)`) and checkbox marks (`[x]`,
`[ ]`), or when the nearest character before it that is not a space is `.`, `?`, `!` or `:` with at least one
space between them.

## The three definition patterns

Exactly three patterns are recognised. Anything else is not a definition, and nothing is guessed.

1. **Parenthetical**: a quoted term in round brackets, optionally after `the`: `("Term")`, `(the "Term")`.
2. **Means**: `"Term" means` or `"Term" shall mean`.
3. **Cover page field**: every cover page field name is a defined term of the agreement.

These apply after normalisation, so `("**Term**")` and curly quotes match. In patterns 1 and 2 the quoted term
starts with a capital letter, stays on one line and is at most 60 characters long. The words between the
parts are separated by single spaces. `(defined below)` is not a definition, and neither is a quoted word in
running text such as `as "confidential"`. Forms such as `(each, a "Party")` or `(together, the "Parties")`
are not recognised.

The definition itself is the quoted term (with its quotes) for patterns 1 and 2, and the field's heading line
or label name for pattern 3.

## Uses

A use is an occurrence of a defined term outside every definition, matched ignoring case, with the same
spacing, with no letter or digit directly before or after it, and with no hyphen directly before it (so
`non-confidential information` is not a use of `Confidential Information`). Reading left to right, at each position the
longest matching term is taken and the reading continues after it, so `MNDA Term` is one use of `MNDA Term`
and not also a use of `MNDA`. A link `<span class="coverpage_link">X</span>` is a use of field X. The
signature table holds no uses. A use is exact when it has the same capitals as the definition.

## Where each finding points

Every finding names a file, a "where" and a subject. These three, with the code, identify it.

- File: the file name, for example `standard-terms.md`.
- Where: in a body document, `cl N` for the numbered clause the finding sits in, with N as written at the
  clause start (`cl 5`, `cl 2.1`), or `top` before the first clause. On a cover page, the name of the field
  whose section the finding sits in (a `Label:` field when the position is in its section), or `top` before
  the first field heading. Text after a heading of another level, which ends a field's section, is also
  `top` until the next field heading.
- Subject: given under each code below.

Files are taken in name order, and findings are listed by file, then position, then code.

## Issue codes

<!-- codes:start -->
```text
CODE                 SEVERITY                        FIRES WHEN
UNDEFINED            WARN (possible)                 a capitalised phrase is used twice or more and never defined
UNUSED               WARN                            a defined term is never used outside its own definition
DEFINED_TWICE        ERROR in one file, WARN across  a term is defined in two places
CASE                 WARN (review)                   a multi-word defined term has other capitals mid-sentence
BROKEN_XREF          ERROR                           a Section, Clause or Paragraph reference matches no clause
MISSING_COVER_FIELD  ERROR                           a body document links to a cover page field that does not exist
BLANK                ERROR                           an unfilled bracket, empty cover page field or bad option group
USED_BEFORE_DEFINED  WARN (planned, not yet active)  a term is used before its definition
```
<!-- codes:end -->

### UNDEFINED

Severity: WARN, labelled "possible". This is a heuristic: it finds capitalised phrases that look like defined
terms, and the report says so.

Fires when a capitalised phrase of two to five words is used at least twice at counted positions and is
neither a defined term nor on the stop list. One finding per phrase, at its first counted use (files in name
order, then position). Subject: the phrase. The detail gives the number of counted uses.

How phrases are cut out of the text. Everything is on the normalised text, across all files of the agreement,
leaving out the signature table. The text of a cover page link counts like any other text.

1. **Words.** A word is a maximal run of letters, digits, apostrophes and hyphens. A trailing `'s` or `'` is
   dropped from a word before anything else (so "Receiving Party's" is read as "Receiving Party"). A word is
   capitalised when its first character is an upper-case letter. Linking words are `of`, `and`, `the`, `to`,
   `for`, `in`, matched in any case.
2. **Runs.** A run is a maximal sequence of words on one line, separated only by spaces, in which every word
   is capitalised or a linking word. Any other character between two words (comma, full stop, colon,
   semicolon, bracket, quote, ampersand, slash) ends the run, and so does a word that is neither capitalised
   nor linking (including a number).
3. **Trim.** Linking words at either end of a run are dropped, so "The Receiving Party" becomes "Receiving
   Party".
4. **Size.** A trimmed run of two to five words is one candidate. A trimmed run of more than five words is
   split at every linking word, and each part of two to five words is a candidate; other parts are dropped.
   So "Confidential Information of the Disclosing Party" (six words) gives "Confidential Information" and
   "Disclosing Party". A single word is never a candidate.
5. **Counted uses.** Each place where steps 2 to 4 produce a candidate is one occurrence of it; a candidate is
   never searched for inside a longer run. An occurrence counts unless: its first word is the first word of a
   sentence (the first word on a line after any heading marks or list marker such as `-`, `*`, `N.`, `N.N` or
   `(a)`, or the first word after `.`, `?`, `!` or `:` and a space; see "Headings and sentence starts"); it is
   on a heading line; or it lies inside a definition (the quoted term of a parenthetical or means definition,
   or a cover page field's own heading or label). The test is made at the candidate's own first word after
   trimming, so in `The Receiving Party` at the start of a sentence the candidate `Receiving Party` counts.
6. **Finding.** A candidate with at least two counted uses gives one `UNDEFINED` finding, at its first counted
   use, unless it equals a defined term exactly (same case), or it is on the stop list (any of its words is a
   month or day name, or it starts with Section, Clause, Paragraph, Schedule or Annex). Defined terms are
   compared after step 1's possessive rule, so `Seller's Knowledge` is defined when `("Seller's Knowledge")`
   is. A candidate whose parts between linking words are each a defined term, such as `Disclosing Party and
   Receiving Party`, counts as defined too.

Candidates are compared with the same capitals: "Data Room" and "DATA ROOM" are two different phrases.

Known limits: plurals are not matched to their singular ("Disclosing Parties" is a different phrase from
"Disclosing Party"), and a capitalised phrase used only once is never reported.

Example: clause 4 says "the parties will share files in the Data Room" and clause 7 says "remove them from the
Data Room", and no clause defines "Data Room". One finding, subject `Data Room`, at clause 4.

What to do: if the phrase is meant as a defined term, define it with one of the three patterns. If it is
ordinary wording, write it in lower case. If it is a name that needs no definition, leave it.

### UNUSED

Severity: WARN.

Fires when a defined term has no exact use and no link outside its own definitions. For a cover page field,
only uses and links in body documents count. For any other term, uses in every file count. One finding per
term, at its first definition. Subject: the term.

Example: clause 2 defines `("Permitted Recipients")` and the phrase never appears again.

What to do: use the term where it was meant, or delete the definition.

### DEFINED_TWICE

Severity: ERROR when an earlier definition of the same term is in the same file; WARN, with the detail "check
they agree", when the earlier definitions are all in other files of the agreement.

Fires when one term (same text, compared ignoring capitals) is defined more than once by the three patterns,
cover page field names included. Definitions are taken in reading order (files in name order, then position).
Each definition after the first gives one finding, at that definition, and its detail says "with other
capitals" when the capitals differ from the earlier definition it names. Subject: the term as written in this
definition. Two `Label:` fields under different headings, such as `Name:` under `### Party 1` and under
`### Party 2`, are different fields and give no finding.

Two-part agreements often repeat a key definition on the cover page, so a repeat across files is a point to
review, not an error.

Example: clause 1 defines `("Effective Date")` while the cover page has a field `### Effective Date`. One WARN
at clause 1 of the body document.

What to do: keep one definition. If both must stay, make sure the wording agrees.

### CASE

Severity: WARN, labelled "review".

Fires for each use of a defined term of two or more words that is not exact (its capitals differ from the
definition) and that is not on a heading line. At the start of a sentence only the first letter may differ, so
`Confidential information` there still fires. Text written entirely in capitals is not exempt. A link written
in other capitals is not a `CASE` finding, because `MISSING_COVER_FIELD` reports it. One finding per such use.
Subject: the text as written in the draft.

Example: `Confidential Information` is defined, and clause 6 says "return all confidential information". One
finding, subject `confidential information`, at clause 6.

What to do: write the term with its defined capitals, or reword if the ordinary meaning was intended.

### BROKEN_XREF

Severity: ERROR.

Fires when the word `Section`, `Clause` or `Paragraph`, with that capital letter, is followed by one space and
a reference `N`, `N.N`, `N(x)` or `N.N(x)` (digits, and x one lower-case letter), and no body document has a
clause with that number, or the clause has no sub-clause `(x)`. References are read in every file, the cover
page included, outside the signature table. Subject: the reference as written, from the word to the end of
the reference, for example `Section 14` or `Clause 2(e)`. When no body document has a clause that the
"Clauses" rule recognises, the detail says so.

Not references: `Section` with no number after it, lower-case `section`, `subsection`, plurals such as
`Sections 2 and 3`, a number deeper than `N.N` such as `Section 2.1.3` (it is not read at all), and references
to other documents: one straight after `U.S.C.` or `C.F.R.`, one followed by `of` and a statute (`of the
Companies Act 2014`, any capitalised words ending in Act, Code, Regulation, Regulations or Directive), and one
followed by `of Schedule` or `of Annex`. `Section 6(d) of this MNDA` is still a reference.

Example: the agreement has clauses 1 to 11 and clause 6 says "subject to Section 14". One finding, subject
`Section 14`, at clause 6.

What to do: correct the number, or add the clause it was meant to point at.

### MISSING_COVER_FIELD

Severity: ERROR.

Fires when a body document links to a cover page field (`<span class="coverpage_link">X</span>`) and no cover
page field is named exactly X. This is the check across the two parts of the agreement. Subject: X. When the
folder has no cover page file at all, the detail says so.

Example: clause 5 links to `Renewal Term` and the cover page has no `### Renewal Term` heading or
`Renewal Term:` line.

What to do: add the field to the cover page, or link to the field that exists.

### BLANK

Severity: ERROR.

Fires for each of these, outside the signature table:

1. Square-bracket text: a `[` and the next `]` on the same line, in any file, unless it is a Markdown link
   (the `]` is followed directly by `(`) or the checkbox of an option line (`[x]`, `[X]` or `[ ]` straight
   after `- ` at the start of a line). Elsewhere `[X]` and `[ ]` are blanks, as they often are in UK and Irish
   drafting. Angle-bracket text is a blank too: a `<`, one to 200 characters with no `<` or `>`, and a `>` on
   the same line, such as `<Party A Name>`, unless it is an HTML tag the reader removed, a web or mail address
   (it holds `://` or `@`) or a comment (`<!`). Subject: the text with its brackets, for example
   `[Fill in state]`. Where: the place of the opening bracket.
2. A cover page field with no value (see "Cover page fields"). Subject: the field name. Where: the field.
3. An option group with no box ticked, or with more than one ticked. Subject: the field name. Where: the field.

A bracketed placeholder inside a value is one finding (rule 1); the field still has a value, so rule 2 does
not also fire.

Example: the cover page says `Governing Law: [Fill in state]`. One finding, subject `[Fill in state]`, at
`Governing Law`.

What to do: fill the blank, or tick exactly one option.

### USED_BEFORE_DEFINED

Severity: WARN. Planned, not yet active: the check exists and returns no findings until it is written.

When active it will fire when the first use of a term comes before its definition in reading order, with
cover page fields exempt.

## Severities and the exit code

- ERROR: a slip that should be fixed before the draft goes out.
- WARN: a point to review. `UNDEFINED` is labelled "possible", `CASE` "review", and a `DEFINED_TWICE` across
  files "check they agree".

Exit codes of `review`: 0 when there is no ERROR, 1 when there is at least one ERROR, 2 for a usage, read or
write error (for example a folder with no `.md` or `.txt` file, a file that is not UTF-8 or is over 2 MB, a
symbolic link, or a path the system does not accept), printed as one line, 3 when the JDK is too
old (through `demo.cmd` or `demo.sh`; without a script, an old JDK fails with the launcher's own exit code).
The demo exits 0 after printing.

## The stop list

`UNDEFINED` never reports a phrase that is on the stop list. A phrase is on it when any of its words is a
month or day name, or when its first word is Section, Clause, Paragraph, Schedule or Annex. Words are compared
ignoring case.

- Months: January, February, March, April, May, June, July, August, September, October, November, December.
- Days: Monday, Tuesday, Wednesday, Thursday, Friday, Saturday, Sunday.
- First words: Section, Clause, Paragraph, Schedule, Annex.

The list was fixed before the checker was first run. Nothing is added to it because a sample draft happens to
use a phrase, and any later addition is recorded in `DECISIONS.md` with its reason.

## What it cannot see

- Meaning, adequacy or enforceability. It checks mechanics only.
- Word files: tracked changes, comments, fields and automatic numbering.
- Drafting styles beyond the three definition patterns, for example a definitions clause written as a list of
  terms without `means`.
- Other agreements. Only the files of one folder are read together.
- The signature table.
- Plurals, and capitalised phrases used once (see `UNDEFINED`).
- Hard-wrapped Markdown, where one sentence runs over several lines. Every line start counts as a sentence
  start, so a `CASE` slip at the start of a wrapped line is not reported, and a quoted term wrapped inside its
  quotes is not a definition.
- Blanks written without brackets, such as a run of underscores or `TBD`.
- Clause titles written as `Section 1. Definitions` (they start no clause), and references deeper than `N.N`.
- Drafts built to be slow. An ordinary draft of 200 KB is reviewed in seconds (`LongInputTest`), but some
  drafts of that size built for the purpose take much longer than ordinary drafts: one line holding 20,000
  different defined terms took about 8 minutes for the text review and about 9 with the HTML review, and 6,000
  cover page headings or 8,000 clauses with broken references took 26 to 61 seconds. `DECISIONS.md`
  ("Security review findings 2026-11-24") lists the shapes and their measured times.

## How to read the HTML review

`review.html` shows each file of the draft as written, with every finding highlighted. Hover over a highlight
to see its code, severity and detail. A highlight inside another is drawn inside it, and two that overlap
partly are drawn as adjacent pieces with the same title. A finding that covers no text, such as an empty link,
has an empty highlight at its place. Below the drafts is the list of issues, each linked to its highlight.
The terms index (each defined term, where it is defined, how many exact uses it has and its issues) is in the
text review that `review` prints, not in the HTML page; there a term or a place longer than 60 characters is
cut to 60 and ends in `...`. The page is a single file with no script and no external resource, so it opens
offline, and its Content-Security-Policy tells the browser to load and run nothing. Its title and heading
name the draft folder by its own name, not by its full path, so a page that is passed on does not show where
the draft was kept.
