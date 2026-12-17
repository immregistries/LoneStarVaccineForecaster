# Schedule Workflow

The per-series XML files in `lonestar-core/src/main/schedules` are the source of truth for the Lone Star schedule. Each file contains exactly one raw `<forecast>` element and is ordered by its numeric filename prefix.

Before comparing LoneStar schedules to a new CDSi release, refresh the external reference inputs first:

- Update the local StepIntoCDSI reference copy at `C:\dev\cdsi\StepIntoCDSI\cdsi-reference` with the latest CDC CDSi supporting data and commit those changes in that project.
- Update `lonestar-core/src/main/resources/Compiled.xml` from the current source project that maintains the complete CVX/code mapping resource.
- Confirm both inputs are current before running the CDSi-to-LoneStar comparison tooling or FITS regression suite. Schedule XML changes should be judged against current CDSi logic and current CVX/code resources together.

## Refreshing Compiled.xml

`Compiled.xml` should be refreshed as a deliberate release-prep step, not downloaded silently during every Maven build. It is a large reference artifact, and normal builds should remain offline and reproducible from checked-in files.

Manual refresh command:

```powershell
Invoke-WebRequest `
  -Uri https://raw.githubusercontent.com/immregistries/codebase/master/base/Compiled.xml `
  -OutFile lonestar-core\src\main\resources\Compiled.xml
```

After downloading, run:

```powershell
[xml](Get-Content -LiteralPath lonestar-core\src\main\resources\Compiled.xml -Raw) | Out-Null
mvn -pl lonestar-core test
git diff --stat -- lonestar-core\src\main\resources\Compiled.xml
```

Commit the updated resource only after the XML parses and core tests pass. Upstream whitespace in this copied artifact should be left intact unless the source project changes its formatting.

Recommended future automation:

- Add a `lonestar-test-support` command such as `CodebaseRefreshTool`.
- Have it download the raw GitHub file to a temporary path, parse it as XML, compare it to the checked-in copy, and print a summary.
- Support `--check-only` for release readiness checks and `--update` for writing `lonestar-core/src/main/resources/Compiled.xml`.
- Have `--check-only` fail when GitHub has a newer/different file, so release preparation can catch stale code maps without making ordinary Maven builds network-dependent.
- Keep the final commit human-reviewed because CVX/code changes can affect forecast interpretation even when schedule XML does not change.

Run the following from the repository root after changing a series file:

```powershell
mvn -pl lonestar-test-support -am compile
java -cp lonestar-test-support/target/classes org.immregistries.lonestar.tools.ScheduleTool validate
java -cp lonestar-test-support/target/classes org.immregistries.lonestar.tools.ScheduleTool generate
mvn test
```

`validate` checks series names, vaccine references, transition targets, and layout metadata. Legacy duplicate or incomplete layout positions are reported as warnings; they do not alter forecast behavior.

`generate` rebuilds `lonestar-core/src/main/resources/ForecastSchedule.xml` and writes static HTML/SVG views to `lonestar-web/src/main/webapp/schedules`. Check in both generated outputs with the source XML change.

The legacy spreadsheet, PDF, and PNG views are retained under `docs/archive/schedules` only as historical visual references.

## Local schedule workbench

Double-click `launch-ui.cmd` at the repository root for a workspace linking the
XML workbench and test dashboard. See [the quick start](../README.md).


In VS Code, select **LoneStar Varicella workbench** in Run and Debug, then press
**F5**. It opens `http://127.0.0.1:8081/lonestar/schedule-workbench.html`.
Stop any existing IDE server using that port first. The test GUI remains available
on the same server at `/lonestar/test-cases.html`.

The workbench UI and API are in `lonestar-web/src/test`, registered only by
`DevelopmentServer`. They are excluded from the production WAR. The server binds
to loopback and editing requests use a token issued to the local workbench.

The shared editor supports Varicella and HepB. The branch examples below use Varicella:

1. Select P1, P2, or A2 in the branch selector or transition overview.
2. Edit existing rule attributes in the forms. Use advanced XML to add/remove
   rules, change vaccine mappings, or add branches. Unedited elements and rule
   order are preserved. Export XML if you want to keep an unapplied draft.
3. Inspect the read-only CDC childhood and 13+ series, immunity rules, and
   contraindications alongside the draft.
4. Validate syntax, references, duration expressions, and engine loading.
5. Compare all available Varicella fixtures against saved source and draft
   source. Both runs assemble all current per-series files, replacing only
   Varicella for the candidate. No runtime schedule is changed during comparison.
6. Filter changed outcomes, regressions, improvements, or errors. Expand a case
   to inspect its patient input, expectations, forecast values, differences, and
   dose evaluations. Export the comparison JSON to retain the results.
7. **Save & regenerate** becomes available after comparing the current draft.
   It writes the series file, regenerates `ForecastSchedule.xml` and schedule
   views, and rejects a save if the source was changed externally since loading.
   Generation failures restore the previous source and generated files.
8. Review the Git diff and run the build tests. Open **Test dashboard** and start
   a new run to test the saved generated schedule without restarting. The Forecast
   and Test pages still require a rebuild/restart to refresh their schedule.

The CDC 4.66 Varicella XML, its companion workbook, both schemas, and shared
schedule data are preserved under `docs/reference/cdsi/4.66`. The manifest records
source information and SHA-256 checksums. They are reference inputs, not runtime
replacements. The editor does not automatically translate CDC fields into
LoneStar rules. Preferable versus allowable intervals, immunity, observations,
and product-specific rules require explicit mapping and engine support.

Comparison assertions currently cover forecast status, earliest date, and
recommended date. Other returned forecast fields and dose evaluations are
included in change detection and shown for inspection. Existing observation
adapter limitations remain explicit errors. Comparison results do not establish
complete clinical equivalence. Ordinary build regression requirements remain
unchanged.

### Choosing cases in the workbench

**Relevant to Varicella** selects every saved case labeled VAR/Varicella or with
an expected Varicella forecast (CVX 21/94 or the Varicella forecast name), across
all test plans. The selector is evaluated again each run, so newly imported
fixtures are included without maintaining a list of case numbers.

Choose **Specific case number** and enter the exact identifier, such as
`2013-0795`. Suggestions are provided from the saved fixtures. A shared number
runs all matching plans. Choose a named **Test plan (optional)** to narrow it to one plan. Plan IDs remain visible to distinguish releases with the same name.
Unknown numbers produce an error rather than falling back to a broader run.
This mode also accepts cases from other vaccine groups.

Choose **All fixtures** for a draft-versus-saved comparison across all vaccine
groups, including possible live-virus interactions. This takes longer than a
Varicella-only run. The matching count is shown before starting. Results are
paged in groups of 40; the JSON export retains the entire comparison. All modes
use the saved offline fixture collection and the current unsaved draft.

## HepB and shared vaccine-group editing

The workbench now supports **Varicella** and **HepB** through the **Vaccine group**
selector. Choose **LoneStar HepB workbench** in VS Code and press F5 to open HepB
directly, or use `/lonestar/schedule-workbench.html?group=hepb` on an existing
IDE server. The default URL continues to open Varicella.

Each group has its own allowlisted source file, CDC reference, relevant-case
selection, draft validation, download filenames, and save target. Changing groups
prompts before discarding an unsaved draft. Requests identify the group explicitly,
so separate browser tabs cannot change each other's active group. The local API
serializes operations because generated schedule outputs are shared.

HepB edits `lonestar-core/src/main/schedules/07-hepb.xml` and displays CDC 4.66's
18 HepB series, including Heplisav-B, Twinrix, adolescent, and risk-based pathways.
The original LoneStar HepB model has three dose branches. This editor extension
does not implement or automatically convert the additional CDC pathways.
Product-specific rules and patient-observation support still need explicit
mapping, implementation, and behavior review.

**Vaccine mappings** exposes the existing source's vaccine identifiers and aliases.
Branch forms preserve other rule elements, including `assumeComplete` and
`before-previous`. Advanced XML remains available for adding or removing branches
and rules. Validation rejects a different group's XML in the selected editor.

HepB's relevant-case selection includes group names HepB, Hep B, and Hepatitis B,
expected forecasts named HepB, and expected group CVX 45. It currently selects
503 saved fixtures across CDC and NIST/AIRA plans. Exact-number selection and the
all-fixture cross-vaccine comparison remain available for both groups. Comparisons
replace only the selected group's forecast in the candidate bundle. Saving
regenerates the shared runtime and views while preserving the other group's source.

The reference manifest now also records checksums for the original HepB XML and
companion workbook from the supplied CDC archive. Both editors remain development
resources excluded from the production WAR.
