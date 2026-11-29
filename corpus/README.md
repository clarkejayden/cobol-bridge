# Corpus

Ten small, self-contained programs written for this project (Apache-2.0, like
the rest of the repository). Each is fixed-format COBOL that compiles with
`cobc -x` and reads exactly one fixed-width record from stdin with a single
`ACCEPT`, so test inputs can be derived from the record layout.

| Program | What it exercises |
|---|---|
| `INTEREST` | `PIC 9(7)V99` arithmetic, `ROUNDED`, a `PERFORM VARYING` loop, `ON SIZE ERROR` |
| `PAYROLL` | `COMP-3` work fields, overtime, marginal tax brackets, `EVALUATE`, 88-level status codes |
| `LOAN` | Repayment schedule: truncating vs rounded division, a loop of up to 360 report lines |
| `GRADE` | `EVALUATE TRUE ALSO TRUE`, 88-level `THRU` ranges, capped extra credit |
| `LEDGER` | Signed input (`SIGN LEADING SEPARATE`), `OCCURS`, `+`, `-` and `CR` editing |
| `NAMES` | `STRING ... WITH POINTER ON OVERFLOW`, reference modification, `INSPECT TALLYING / REPLACING / CONVERTING` |
| `CSVSPLIT` | `UNSTRING ... DELIMITED BY ... COUNT IN ... TALLYING IN ON OVERFLOW` |
| `INVENTORY` | An `OCCURS` group of items, a fixed-width report record with `FILLER`, weighted average |
| `SALESTAX` | A table built from literals with `REDEFINES`, `SEARCH ... AT END` with an index |
| `CURRENCY` | Truncated intermediate, `ROUNDED` result, `ON SIZE ERROR`, `DIVIDE ... GIVING ... REMAINDER` |

Input conventions the generator relies on:

* signed input fields use `SIGN IS LEADING SEPARATE` (overpunched signs are rejected);
* input fields are `USAGE DISPLAY` (packed or binary input is rejected);
* 88-level values on input fields describe the values the program expects;
  the generator tests both ends of every `THRU` range, each listed literal,
  and one value that matches none.

## Batch programs (`batch/`)

Four batch-style programs (Phase 3) that read and write LINE SEQUENTIAL files
and share record layouts through copybooks in `batch/copybooks/`. They are a
separate corpus (`make eval-batch`), so the ten programs above stay comparable
across runs.

| Program | Copybook | Reads | Writes | What it exercises |
|---|---|---|---|---|
| `PAYRUN` | `EMPREC` | `EMPFILE` | `PAYFILE` | `READ ... AT END` loop, overtime with `ROUNDED`, `WRITE ... FROM` a report line |
| `HEADCNT` | `EMPREC` | `EMPFILE` | `DEPTSUM` | Same copybook; a `REDEFINES` table with `SEARCH`, `EVALUATE` on 88-levels, rounded averages |
| `TXNSPLIT` | `TXNREC` | `TXNFILE` | `GOODFILE`, `BADFILE` | Two output files, signed amounts, copying the input record unchanged |
| `SALESRPT` | – | `SALESFILE` + a stdin parameter | `REPORT` | Control break on region, a minimum amount `ACCEPT`ed from stdin |

File conventions the tooling relies on:

* `SELECT ... ASSIGN TO "NAME"` with a literal plain file name; the file is
  `NAME` in the program's working directory;
* `ORGANIZATION IS LINE SEQUENTIAL`, opened `INPUT` or `OUTPUT`;
* `COPY name.` without `REPLACING`, found in `copybooks/` next to the program.

Each test case is a set of input files (an empty file, one boundary record,
condition edges, and random files of up to 8 records whose text fields often
repeat the previous record's value, so control breaks happen). Every output
file is compared with GnuCOBOL's, as well as stdout.

## Probe programs (`probes/`)

Sixteen tiny programs, each isolating one construct, so a pass/fail grid of
probe × model shows which COBOL feature a model cannot translate. They print
their results with plain `DISPLAY`, so the display probes (`DISP9`, `DISPS`,
`EDITZ`, `EDITSGN`) are also part of every other probe: read a feature probe's
failure together with the diagnosis tags, which say which field went wrong.

| Probe | Construct |
|---|---|
| `DISP9` | `DISPLAY` of unedited unsigned numbers (leading zeros, implied decimal point) |
| `DISPS` | `DISPLAY` of unedited signed numbers |
| `EDITZ` | Zero suppression, comma insertion, an all-`Z` field, `*` check protection |
| `EDITSGN` | `-`, `+`, trailing sign, `CR`, `DB`, floating `-` and `$` |
| `ROUNDING` | Truncation versus `ROUNDED` in `COMPUTE` and `DIVIDE` |
| `SIZEERR` | `ON SIZE ERROR` / `NOT ON SIZE ERROR`, target left unchanged |
| `REDEF` | `REDEFINES` splitting a date, text tested `IS NUMERIC` |
| `TABSRCH` | A literal table via `REDEFINES`, `OCCURS ... INDEXED BY`, `SEARCH ... AT END` |
| `STRNG` | `STRING ... DELIMITED BY ... WITH POINTER ON OVERFLOW` |
| `UNSTR` | `UNSTRING ... DELIMITED BY ... TALLYING IN` |
| `INSPCT` | `INSPECT TALLYING` (`ALL`, `LEADING`), `REPLACING`, `CONVERTING` |
| `EVAL` | `EVALUATE TRUE ALSO TRUE` with 88-level ranges, `ANY`, `OTHER` |
| `MOVEX` | Alphanumeric padding and truncation, `JUSTIFIED RIGHT`, numeric truncation |
| `READEND` | A `READ ... AT END` loop over a file |
| `WRITEFR` | `WRITE ... FROM` a report line with `FILLER` and edited fields |
| `CTLBRK` | A control break: subtotal on key change, then a grand total |

## Held-out programs (`holdout/`)

Two programs written before any tuning starts (`INVOICE`, `SHIPPING`). They mix
the constructs above the way the main corpus does, and they are only run to
check that a change which helps on the tuning programs also helps on programs
it was not tuned on. Their outputs and diffs are not read while changing
prompts or the harness.

All programs and copybooks here are original; see [`SOURCES.md`](SOURCES.md).
