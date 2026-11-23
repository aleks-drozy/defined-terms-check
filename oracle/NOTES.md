# Oracle notes: edited draft for defined-terms-check

These notes, the edited draft, the new rows in `drafts/CHANGES.md` and `expected/edited.delta.txt` were written
by a separate agent from the user guide and the clean draft, in a folder without the code.

Sources used: `USER_GUIDE.md`, `drafts/clean-control/cover-page.md`, `drafts/clean-control/standard-terms.md`,
`drafts/CHANGES.md` and `BRIEF.md`, all in this folder. Every quotation below marked "Guide" is copied from
`USER_GUIDE.md`. Quotations marked "Draft" are copied from the edited draft.

Counting helper: `work/Scan.java` is my own reading of the guide's `UNDEFINED` phrase rule (words, runs, trim,
size, counted uses) plus a scan for non-exact uses of multi-word defined terms. I ran it on both folders with
`java work/Scan.java drafts/clean-control` and `java work/Scan.java drafts/edited`; the outputs are
`work/scan-clean.txt` and `work/scan-edited.txt`. It only does the counting; every line below was first worked
out by hand from the guide's sentences, and the helper agreed with the hand counts.

Totals: 17 edits (11 in `standard-terms.md`, 6 in `cover-page.md`), 11 delta lines with `+`, 1 delta line
with `-`.

## 1. Facts about the clean control that the delta relies on

Files in name order: `cover-page.md` before `standard-terms.md`.

Guide: "A file whose name starts with `cover-page` is a cover page; every other file is a body document."

Clauses of `standard-terms.md`. Guide: "In a body document, a line that starts with a number and a full stop
(`5.`), or with two numbers joined by a full stop (`2.1`), starts a numbered clause." Lines starting `1.` to
`11.` give clauses 1 to 11. There is no `N.N` clause and no clause 12.

Sub-clauses. Guide: "A lettered sub-clause is one lower-case letter in round brackets, such as `(a)`, at the
start of a line or after a space, inside a clause. It is indexed under that clause, so `(b)` inside clause 6
makes `6(b)` exist." Clean and edited both have: cl 2 (a), (b), (c); cl 3 (a), (b), (c), (d); cl 6 (a), (b),
(c). No other clause has a one-letter bracket after a space.

Cover page fields. Guide: "Each level-3 heading (`### Name`) on a cover page is a field named by the heading
text." and "Inside a field's section, a line that starts with one to four capitalised words followed directly
by a colon (for example `Governing Law:` and `Jurisdiction:`) is also a field, named by those words." Fields:
`Purpose`, `Effective Date`, `MNDA Term`, `Term of Confidentiality`, `Governing Law & Jurisdiction`,
`Governing Law` (label), `Jurisdiction` (label), `MNDA Modifications`. The signature table rows (lines 35 to 42,
each starting `|`) are not fields; one of them reads `Notice Address`.

Defined terms of the clean control (three patterns): from the cover page top, `MNDA`, `Cover Page`,
`Standard Terms` (parenthetical); the eight field names above; from `standard-terms.md` cl 1, `MNDA`,
`Disclosing Party`, `Receiving Party`, `Confidential Information`, `Cover Page`.

The one clean finding that an edit removes is worked out in section 2, line 5.

Clean findings that my edits leave exactly as they were (so they are not in the delta), listed for context:
`DEFINED_TWICE` for `MNDA` and `Cover Page` at `standard-terms.md` cl 1; `CASE` for `receiving party` and
`cover page` at cl 1 and `CONFIDENTIAL INFORMATION` at cl 8; `UNUSED` for `Governing Law & Jurisdiction`;
`UNDEFINED` for `CC BY` (first counted use in the `MNDA Modifications` section of the cover page, below the
signature table). None of their text, position, section or count is touched by an edit.

## 2. The delta, line by line

### Line 1: `+ BLANK|cover-page.md|Effective Date|[date of last signature]`

Draft: the line under `### Effective Date` is now `[date of last signature]` (was `March 1, 2027`).

Guide (BLANK rule 1): "Square-bracket text: a `[` and the next `]` on the same line, in any file, unless it is a
Markdown link (the `]` is followed directly by `(`) or a checkbox (`[x]`, `[X]` or `[ ]`). Subject: the text
with its brackets, for example `[Fill in state]`. Where: the place of the `[`."

Guide: "A bracketed placeholder inside a value is one finding (rule 1); the field still has a value, so rule 2
does not also fire."

Working: the `]` is the last character of the line, so it is not followed by `(`; the text is not a checkbox.
The `[` sits in the section of `### Effective Date` (Guide: "A heading field's section runs from its heading
to the next heading of any level, or to the end of the file."). Subject `[date of last signature]`, where
`Effective Date`. Rule 2 does not fire because the value is the bracket text. The words inside are all lower
case, so no `UNDEFINED` candidate is made. One `+` line.

### Line 2: `+ BLANK|cover-page.md|MNDA Term|MNDA Term`

Draft: both lines under `### MNDA Term` now start `- [x]`.

Guide: "Under a field, consecutive lines that start with `- [x]`, `- [X]` or `- [ ]` form one option group. Any
other line, a blank line included, ends the group. `[x]` and `[X]` are ticked boxes."

Guide (BLANK rule 3): "An option group with no box ticked, or with more than one ticked. Subject: the field
name. Where: the field."

Working: the two option lines are consecutive, so one group; ticked boxes = 2, which is more than one.
Subject `MNDA Term`, where `MNDA Term`. Rule 2 does not fire: the option lines are the field's value. Rule 1 does
not fire on `[x]`, a checkbox. One `+` line.

### Line 3: `+ BLANK|cover-page.md|Jurisdiction|Jurisdiction`

Draft: the label line is now just `Jurisdiction:` (was `Jurisdiction: courts located in Example County,
Example State`).

Guide: "A field's value is the text after its heading line (or after the colon of its `Label:` line) up to the
next heading, the next `Label:` line or the signature table, leaving out helper text and blank lines."

Guide (BLANK rule 2): "A cover page field with no value (see "Cover page fields"). Subject: the field name.
Where: the field."

Working: after the colon there is nothing; the next line is blank and the one after is the heading
`### MNDA Modifications`. Value = empty. The line still starts with one capitalised word followed directly by
a colon, so `Jurisdiction` is still a field (and cl 9 still links to it, so no `MISSING_COVER_FIELD` and no
`UNUSED`). The heading field `Governing Law & Jurisdiction` still has label lines, so its own value is not
checked (Guide: "When a heading field's section has `Label:` lines, its value is not checked; the value of each
label field is."). One `+` line.

### Line 4: `+ CASE|cover-page.md|MNDA Modifications|effective date`

Draft: "By signing this Cover Page, each party agrees to enter into this MNDA as of the effective date."

Guide (Uses): "A use is an occurrence of a defined term outside every definition, matched ignoring case, with
the same spacing, and with no letter or digit directly before or after it." and "A use is exact when it has
the same capitals as the definition."

Guide (CASE): "Fires for each use of a defined term of two or more words that is not exact (its capitals differ
from the definition), whose first word does not start a sentence, and that is not on a heading line." and
"Subject: the text as written in the draft."

Guide (Where): "On a cover page, the name of the field whose section the finding sits in (a `Label:` field when
the position is in its section), or `top` before the first field heading."

Working: `effective date` matches the field name `Effective Date` ignoring case; two words; capitals differ, so
not exact. The word before it is `the`, so `effective` does not start a sentence. Not a heading line. The line
comes after `### MNDA Modifications` and before the signature table, with no heading or `Label:` line in
between, so it is in the `MNDA Modifications` section. One `+` line.

### Line 5: `- UNUSED|cover-page.md|MNDA Modifications|MNDA Modifications`

Draft (cl 11): "This MNDA (including the Cover Page and the `<span class="coverpage_link">MNDA
Modifications</span>`) constitutes the entire agreement".

Guide (UNUSED): "Fires when a defined term has no exact use and no link outside its own definitions. For a
cover page field, only uses and links in body documents count. For any other term, uses in every file count.
One finding per term, at its first definition. Subject: the term."

Guide (Uses): "A link `<span class="coverpage_link">X</span>` is a use of field X."

Working, clean control: `MNDA Modifications` is a field (its heading). The only body document,
`standard-terms.md`, contains neither the phrase nor a link to it (the word `Modifications` does not occur in
it). So the clean control has this `UNUSED` finding, at the first definition, which is the heading line
`### MNDA Modifications`. That line opens the field's own section, so where = `MNDA Modifications`.

Working, edited: cl 11 now links to the field, an exact use in a body document, so the finding goes. One `-`
line. The link names an existing field, so it gives no `MISSING_COVER_FIELD`.

### Line 6: `+ DEFINED_TWICE|standard-terms.md|cl 2|Receiving Party`

Draft (cl 2): "The party that receives Confidential Information (the "**Receiving Party**") shall:".

Guide (pattern 1): "**Parenthetical**: a quoted term in round brackets, optionally after `the`: `("Term")`,
`(the "Term")`." and "These apply after normalisation, so `("**Term**")` and curly quotes match."

Guide (DEFINED_TWICE): "Fires when one term (same text, same capitals) is defined more than once by the three
patterns, cover page field names included. Definitions are taken in reading order (files in name order, then
position). Each definition after the first gives one finding, at that definition. Subject: the term."

Working: after the bold markers are removed the text is `(the "Receiving Party")`, pattern 1. The first
definition is `("**Receiving Party**")` in cl 1 of the same file; the cover page does not define it. Reading
order: cover page (none), cl 1 (first), cl 2 (second). One finding at cl 2, severity ERROR (earlier definition
in the same file), which is not part of the line. One `+` line.

### Line 7: `+ UNUSED|standard-terms.md|cl 2|Representatives`

Draft (cl 2(b)): "contractors and other representatives ("**Representatives**") having a reasonable need to
know for the Purpose, provided these representatives are bound".

Guide (UNUSED): "Fires when a defined term has no exact use and no link outside its own definitions." and "For
any other term, uses in every file count. One finding per term, at its first definition."

Guide (CASE): "Fires for each use of a defined term of two or more words that is not exact".

Working: `Representatives` is a pattern 1 definition. Occurrences ignoring case outside the definition: two,
both written `representatives` (before the bracket and `these representatives`), so 0 exact uses. The singular
`representative` in cl 11 is not a match (the term needs the final `s`). No link. So `UNUSED` at its only
definition, cl 2. It is one word, so the two lower-case uses give no `CASE`. One `+` line.

### Line 8: `+ UNDEFINED|standard-terms.md|cl 6|Business Days`

Draft (cl 6): "(b) within ten Business Days after the Disclosing Party's written request" and "confirm its
compliance with these obligations in writing within five Business Days."

Guide: "Fires when a capitalised phrase of two to five words is used at least twice at counted positions and is
neither a defined term nor on the stop list. One finding per phrase, at its first counted use (files in name
order, then position). Subject: the phrase."

Guide (runs): "A run is a maximal sequence of words on one line, separated only by spaces, in which every word
is capitalised or a linking word." and "a word that is neither capitalised nor linking (including a number)"
ends the run.

Guide (counted uses): "An occurrence counts unless: its first word is the first word of a sentence [...]; it is
on a heading line; or it lies inside a definition".

Working, occurrence 1: `ten` (lower case) ends any run before; `Business Days` is a run; `after` (lower case,
not a linking word) ends it. Two words, so a candidate. The character before `Business` is a space after `ten`,
not `.`, `?`, `!` or `:`, and it is not the first word on the line: counted.

Occurrence 2: `five` ends any run before; `Business Days` then `.`. Counted for the same reasons.

Count = 2. `Business Days` is not a defined term. Stop list: no word is a month or day name (`Days` is not one
of Monday to Sunday), and the first word is not Section, Clause, Paragraph, Schedule or Annex. No other
occurrence in either file (helper: `2 Business Days [C standard-terms.md|cl 6, C standard-terms.md|cl 6]`).
First counted use is in cl 6. One `+` line.

### Line 9: `+ BROKEN_XREF|standard-terms.md|cl 6|Section 6(d)`

Draft (cl 6): "As an exception to Section 6(d), the Receiving Party may retain Confidential Information".

Guide (BROKEN_XREF): "Fires when the word `Section`, `Clause` or `Paragraph`, with that capital letter, is
followed by one space and a reference `N`, `N.N`, `N(x)` or `N.N(x)` (digits, and x one lower-case letter), and
no body document has a clause with that number, or the clause has no sub-clause `(x)`. Subject: the reference
as written, from the word to the end of the reference, for example `Section 14` or `Clause 2(e)`."

Working: `Section`, one space, `6(d)` of the form `N(x)`. Clause 6 exists. Its sub-clauses are (a), (b), (c),
each after a space. The `(d)` inside `6(d)` follows the digit `6`, not a space or a line start, so it does not
make `6(d)` exist (see Gaps, item 3). So no sub-clause (d): finding, subject `Section 6(d)`, in cl 6. One `+`
line. The removed text `subsection (b)` was not a reference in the clean control (Guide: "Not references:
`Section` with no number after it, lower-case `section`, `subsection`"), so nothing is removed.

### Line 10: `+ CASE|standard-terms.md|cl 7|confidential information`

Draft (cl 7): "The Disclosing Party retains all of its intellectual property and other rights in its
confidential information and its disclosure".

Guide (CASE example): "`Confidential Information` is defined, and clause 6 says "return all confidential
information". One finding, subject `confidential information`, at clause 6."

Working: same shape. Two-word defined term, capitals differ, preceded by `its` so not a sentence start, not a
heading line. One `+` line at cl 7. The text replaced was an exact use, which gives no finding, so nothing is
removed.

### Line 11: `+ BROKEN_XREF|standard-terms.md|cl 10|Section 12`

Draft (cl 10): "the Disclosing Party is entitled to seek appropriate equitable relief, including an injunction
under Section 12, in addition to its other remedies."

Guide (BROKEN_XREF example): "the agreement has clauses 1 to 11 and clause 6 says "subject to Section 14". One
finding, subject `Section 14`, at clause 6."

Working: `Section`, one space, `12` (form `N`; the comma after it is not part of the reference). The body
document has clauses 1 to 11 only. Subject `Section 12`, in cl 10. One `+` line.

### Line 12: `+ MISSING_COVER_FIELD|standard-terms.md|cl 11|Notice Address`

Draft (cl 11): "must be sent in writing to the `<span class="coverpage_link">Notice Address</span>` on the
Cover Page".

Guide (MISSING_COVER_FIELD): "Fires when a body document links to a cover page field
(`<span class="coverpage_link">X</span>`) and no cover page field is named exactly X." and "Subject: X."

Guide (signature table): "On a cover page, every line that starts with `|` after the last level-3 heading
belongs to the signature table. Every check skips it, because execution details are completed at signing."

Working: X = `Notice Address`. The cover page has no `### Notice Address` heading and no `Notice Address:`
line; the only `Notice Address` on the cover page is the table row `| Notice Address <label>...</label> | | |`,
which is part of the signature table, not a field. Finding in cl 11. One `+` line.

## 3. Valid reference and look-alikes that must not fire

### Valid reference: `Section 2(b)` in cl 4

Draft (cl 4): "Despite Section 2(b), the Receiving Party may disclose Confidential Information".

Guide: "and no body document has a clause with that number, or the clause has no sub-clause `(x)`" (the
condition for firing) and "`(b)` inside clause 6 makes `6(b)` exist".

Working: clause 2 exists and has `(b)` after a space ("the Purpose; (b) not disclose"), so `2(b)` exists and
neither condition holds: no `BROKEN_XREF`. The new run `Despite Section` (two capitalised words, then `2`) is
not counted for `UNDEFINED`: `Despite` follows `.` and a space ("Required by Law. Despite"), so it starts a
sentence (Guide: "the first word after `.`, `?`, `!` or `:` and a space"). It occurs once anyway.

### Look-alike: stop-list phrase `Annex A` (cl 2(c) and the MNDA Modifications value)

Draft: cl 2(c) "...no less than a reasonable standard of care, and follow the security measures in Annex A."
and cover page "Security measures for clause 2(c) are set out in Annex A."

Guide (stop list): "A phrase is on it when any of its words is a month or day name, or when its first word is
Section, Clause, Paragraph, Schedule or Annex."

Guide (finding): "unless it equals a defined term exactly (same case), or it is on the stop list".

Working: in each place the run is `in Annex A` (the word before `in` is lower case), trimmed to `Annex A`, two
words (`A` is a word whose first character is an upper-case letter). Neither is a sentence start. Counted
uses = 2 across the two files, which would fire, but the first word is Annex: no `UNDEFINED`. I kept `in`
directly before `Annex` and no capitalised word before `in`, so the run cannot grow into a longer phrase.

### Look-alike: ticked checkbox written `[X]` (Term of Confidentiality)

Draft: "- [ ]     1 year from Effective Date, ..." then "- [X]     In perpetuity."

Guide: "`[x]` and `[X]` are ticked boxes." and BLANK rule 1 excludes "a checkbox (`[x]`, `[X]` or `[ ]`)".
Rule 3 fires only for "no box ticked, or with more than one ticked".

Working: one group of two lines, exactly one ticked. No `BLANK` of any rule.

### Look-alike: `Notice Address` written twice, once in the signature table

Guide (UNDEFINED): "Everything is on the normalised text, across all files of the agreement, leaving out the
signature table." and "A link `<span class="coverpage_link">X</span>` is a use of field X." (the link text X
stays in the normalised text: "keeps the text X").

Working: counted occurrences of `Notice Address` = 1 (the link text in cl 11, after `the`); the table row is
left out. 1 is below 2: no `UNDEFINED`. (Helper: `1 Notice Address [C standard-terms.md|cl 11]`.)

### Look-alike: a term inside its own definition, and lower-case uses of a one-word term

`Representatives` (line 7 above): the quoted term is inside its definition, which the guide excludes ("A use
is an occurrence of a defined term outside every definition"), and the lower-case uses are not exact, so they
do not save it from `UNUSED`; being one word, they give no `CASE`.

### Look-alike: lower-case `clause 2(c)` on the cover page

Guide: "the word `Section`, `Clause` or `Paragraph`, with that capital letter". Lower-case `clause` is not a
reference. (It would also be valid, since `2(c)` exists.) No `BROKEN_XREF`.

### Look-alike: a bracket `(d)` inside a reference does not create a sub-clause

Covered under line 9: `Section 6(d)` must fire even though the text `(d)` now appears inside clause 6.

## 4. Findings checked that do not move

- `Example County` and `Example State` (Jurisdiction value, deleted): clean counted uses 1 each (the
  `Example State` after `Governing Law: ` follows `:` and a space, so it starts a sentence and is not counted).
  Edited: 0. Never 2 or more, so no `UNDEFINED` either side.
- cl 11 run `the Cover Page and the MNDA Modifications`: 7 words, trimmed to 6, so split at every linking word
  (Guide: "A trimmed run of more than five words is split at every linking word"), giving `Cover Page` and
  `MNDA Modifications`, both defined terms. No `UNDEFINED`.
- cl 2 opening: `Confidential Information` and `Receiving Party` are defined terms, so changes to their counts
  never make an `UNDEFINED` finding. `party that receives` is not a use of `Receiving Party` (different words
  and order), so no `CASE`.
- cl 4: the first word changes from `The` to `Despite`; `Disclosures Required` (clause title, sentence start)
  is unchanged.
- The cover page `MNDA Modifications` value line (`Security measures ...`) has no colon after its first words,
  so it is not a `Label:` field, and the section boundaries, including where the clean `CC BY` finding points,
  stay as they were.
- No edit adds or removes a heading, a clause start or a `Label:` line, so no clean finding changes its where.
- Every other defined term keeps at least one exact use or link (`Effective Date` cl 5, `MNDA Term` cl 5,
  `Term of Confidentiality` cl 5, `Governing Law` and `Jurisdiction` cl 9, `Purpose` cl 1 and cl 2).

## 5. Arithmetic summary

| Item | Clean | Edited |
|---|---|---|
| Clauses in `standard-terms.md` | 1 to 11 | 1 to 11 |
| Sub-clauses of clause 6 | (a), (b), (c) | (a), (b), (c) |
| Sub-clauses of clause 2 | (a), (b), (c) | (a), (b), (c) |
| Definitions of `Receiving Party` | 1 (cl 1) | 2 (cl 1, cl 2) |
| Exact uses of `Representatives` | not defined | 0 (2 lower-case) |
| Body links or uses of `MNDA Modifications` | 0 | 1 (cl 11) |
| Counted uses of `Business Days` | 0 | 2 (both cl 6) |
| Counted uses of `Annex A` | 0 | 2 (cover, cl 2), on the stop list |
| Counted uses of `Notice Address` | 0 | 1 (cl 11) |
| Counted uses of `Despite Section` | 0 | 0 (sentence start) |
| Ticked boxes, MNDA Term group | 1 | 2 |
| Ticked boxes, Term of Confidentiality group | 1 | 1 |
| Value of `Jurisdiction` | filled | empty |

Delta: 11 `+` lines (BLANK 3, CASE 2, BROKEN_XREF 2, DEFINED_TWICE 1, UNUSED 1, UNDEFINED 1,
MISSING_COVER_FIELD 1) and 1 `-` line (UNUSED). Every active code has at least one `+` line;
`USED_BEFORE_DEFINED` has none.

Edits: 17 rows in `drafts/CHANGES.md`, 11 in `standard-terms.md` (cl 2 three, cl 4 one, cl 6 three, cl 7 one,
cl 10 one, cl 11 two) and 6 in `cover-page.md` (Effective Date, MNDA Term, Term of Confidentiality,
Jurisdiction, MNDA Modifications two).

## Gaps and ambiguities

1. Sentence start of a trimmed candidate. Step 5 says an occurrence does not count when "its first word is the
   first word of a sentence". For a run such as `The Receiving Party` at the start of a sentence, the trimmed
   candidate is `Receiving Party`, whose own first word is not the sentence's first word. Reading used: the test
   looks at the candidate's own first word after trimming, so such an occurrence counts. No delta line depends
   on this: every candidate my edits add or move is either a defined term or sits mid-sentence with no linking
   word before it at a sentence start.
2. Where a finding on a field's own heading line points. Reading used: the heading line is the first line of
   that field's section ("A heading field's section runs from its heading to the next heading"), so the clean
   `UNUSED` for `MNDA Modifications` points at `MNDA Modifications`, not `top`. Line 5 depends on this.
3. A bracket inside a reference. `Section 6(d)` contains `(d)` inside clause 6. The guide indexes a sub-clause
   only when the bracket is "at the start of a line or after a space"; here it follows the digit `6`. Reading
   used: it does not create sub-clause 6(d), so the reference is broken. Line 9 depends on this.
4. References written on the cover page. The guide does not say in which files `Section`, `Clause` and
   `Paragraph` references are looked for; it only says which clauses they are matched against ("no body
   document has a clause with that number"). Reading used: references are read in every file. No line depends
   on it: the only reference-like text I put on the cover page is the lower-case `clause 2(c)`, which is not a
   reference by the guide's capital-letter rule and would be valid anyway.
5. Link text in the `UNDEFINED` count. The guide says a link keeps "the text X" in the normalised text and does
   not exclude it from phrase cutting. Reading used: the text of a link counts like any other text. No line
   depends on it: `Notice Address` has 1 counted use under this reading and 0 under the other, so no finding
   either way, and `MNDA Modifications` is a defined term.
6. Lines after a field's value but before the signature table. The `By signing this Cover Page ...` line is
   part of the `MNDA Modifications` section by "A heading field's section runs from its heading to the next
   heading of any level, or to the end of the file." Reading used: a finding on that line points at
   `MNDA Modifications`. Line 4 depends on this; I consider it settled by that sentence but list it because a
   reader might expect a sentence about signing to sit outside the field.
7. One-letter capitalised words. `A` in `Annex A` is a word that is capitalised under step 1. If a reader did
   not treat `A` as a word, `Annex` would be a single word and never a candidate, so there is still no finding:
   the look-alike holds either way.
