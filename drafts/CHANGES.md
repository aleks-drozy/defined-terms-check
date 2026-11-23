# Changes from the Common Paper text

The drafts in this folder are derived from the Common Paper Mutual NDA v1.0 (CC BY 4.0), created by a
committee of attorneys per Common Paper. CC BY 4.0 asks that changes are indicated, so every change is listed
here, one line per change: file, location, what changed, why. Sources and attribution are in `NOTICE.md`.

Base text: the standard terms and the cover page as saved on 2026-11-22 from the Common Paper Mutual-NDA
repository (standard terms at repository commit 2a3068b, 2022-06-07).

## Clean control (drafts/clean-control)

The standard terms are unchanged apart from the first two lines below. The cover page has every placeholder
filled with a plain, fictional value so that the clean control shows what the checker reports on a completed
draft. The ticked options (the first option in each group, as published) and the empty signature table are
unchanged.

| File | Location | What changed | Why |
|---|---|---|---|
| standard-terms.md | top of file | The four-line saved-file header (URL, date read, licence note, note on saving) and the blank line after it removed. | The header was added when the text was saved; it is not part of the agreement. |
| standard-terms.md | whole file | Curly double quotes changed to ASCII `"` (8 opening, 8 closing) and curly apostrophes to ASCII `'` (12). | The repo's source and docs are ASCII only. The reader still handles curly quotes. |
| cover-page.md | top of file | The four-line saved-file header and the blank line after it removed. | As for the standard terms. |
| cover-page.md | whole file | Curly double quotes changed to ASCII `"` (4 opening, 4 closing) and the curly apostrophe to ASCII `'` (1). | ASCII only, as above. Three of these sat inside placeholders that the fills below then replaced. |
| cover-page.md | Purpose | The square brackets around the suggested purpose removed, so its wording is the filled value. | Fill the placeholder. |
| cover-page.md | Effective Date | `[Today's date]` replaced by `March 1, 2027`. | Fill the placeholder with a fictional date. |
| cover-page.md | MNDA Term, ticked option | `[1 year(s)]` replaced by `1 year`. | Fill the placeholder. |
| cover-page.md | Term of Confidentiality, ticked option | `[1 year(s)]` replaced by `1 year`. | Fill the placeholder. |
| cover-page.md | Governing Law | The bracketed instruction to fill in a state replaced by `Example State`. | Fill the placeholder with a plainly fictional value. |
| cover-page.md | Jurisdiction | The bracketed instruction to fill in a court location (with its example) replaced by `courts located in Example County, Example State`. | Fill the placeholder with a plainly fictional value. |
| cover-page.md | MNDA Modifications | The instruction line `List any modifications to the MNDA` replaced by `None.` | Fill the field: a completed cover page states that there are no modifications. |

## Edited draft (drafts/edited)

The edited draft is the clean control plus deliberate edits, each listed below. They were written by a
separate agent from `USER_GUIDE.md` and the clean draft, in a folder without the code.

| File | Location | What changed | Why |
|---|---|---|---|
| standard-terms.md | cl 2 | Opening words `The Receiving Party shall:` changed to `The party that receives Confidential Information (the "**Receiving Party**") shall:`. | DEFINED_TWICE: Receiving Party is already defined in cl 1 of the same file, so this second definition is an ERROR at cl 2. |
| standard-terms.md | cl 2 | `("**Representatives**")` added after `other representatives` in (b); the later `these representatives` stays in lower case. | UNUSED: the new term has no exact use, only lower-case ones, and a one-word term never gives CASE. |
| standard-terms.md | cl 2 | `, and follow the security measures in Annex A` added at the end of (c). | Look-alike that must not fire: with the MNDA Modifications row below, `Annex A` has two counted uses but its first word is Annex, which is on the stop list, so no UNDEFINED. |
| standard-terms.md | cl 4 | `Despite Section 2(b), ` added at the start of the first sentence, and `The Receiving Party` lower-cased to `the Receiving Party`. | Valid reference that must not fire: clause 2 has a sub-clause (b), so no BROKEN_XREF. |
| standard-terms.md | cl 6 | In (b), `promptly after` changed to `within ten Business Days after`. | UNDEFINED: first counted use of `Business Days`, a phrase the draft never defines. |
| standard-terms.md | cl 6 | In (c), `within five Business Days` added after `in writing`. | UNDEFINED: second counted use, so the phrase fires once, at its first use in cl 6. |
| standard-terms.md | cl 6 | `As an exception to subsection (b),` changed to `As an exception to Section 6(d),`. | BROKEN_XREF to a sub-clause that does not exist: clause 6 has only (a), (b) and (c). |
| standard-terms.md | cl 7 | `rights in its Confidential Information` changed to `rights in its confidential information`. | CASE: a two-word defined term with other capitals mid-sentence. |
| standard-terms.md | cl 10 | `under Section 12` added after `including an injunction`. | BROKEN_XREF to a clause that does not exist: the draft has clauses 1 to 11. |
| standard-terms.md | cl 11 | `to the email or postal addresses on the Cover Page` changed to `to the <span class="coverpage_link">Notice Address</span> on the Cover Page`. | MISSING_COVER_FIELD: Notice Address is a row of the signature table, not a cover page field. Also a look-alike: the phrase is written twice, but the table copy is never read, so one counted use and no UNDEFINED. |
| standard-terms.md | cl 11 | `(including the Cover Page)` changed to `(including the Cover Page and the <span class="coverpage_link">MNDA Modifications</span>)`. | Removes a finding: the clean control's UNUSED for the MNDA Modifications field, which now has a link in a body document. |
| cover-page.md | Effective Date | `March 1, 2027` changed to `[date of last signature]`. | BLANK rule 1, an unfilled bracket. The field still has a value, so rule 2 does not also fire. |
| cover-page.md | MNDA Term | The second option ticked as well (`- [ ]` changed to `- [x]`), so both boxes are ticked. | BLANK rule 3: an option group with more than one box ticked. |
| cover-page.md | Term of Confidentiality | The tick moved from the first option to `In perpetuity`, written `[X]`. | Look-alike that must not fire: exactly one box is ticked, and `[X]` is a checkbox, not square-bracket text, so no BLANK. |
| cover-page.md | Jurisdiction | The value after `Jurisdiction:` deleted. | BLANK rule 2: a cover page field with no value. |
| cover-page.md | MNDA Modifications | `None.` changed to `Security measures for clause 2(c) are set out in Annex A.` | Look-alike that must not fire: the second counted use of `Annex A` (stop list, no UNDEFINED). The lower-case `clause 2(c)` is not a reference. |
| cover-page.md | MNDA Modifications | In the line above the signature table, `as of the Effective Date.` changed to `as of the effective date.` | CASE: the line sits in the MNDA Modifications section, so the finding points at that field. |
