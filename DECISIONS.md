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
