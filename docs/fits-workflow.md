# FITS Workflow

Double-click `launch-ui.cmd` at the repository root to build and open the local
[development workspace](../README.md). It links the test dashboard and XML editor.
After **Save & regenerate**, each new dashboard run reads the generated XML from
disk without restarting. Production deployments use their bundled schedule.

## Launch the GUI from VS Code

Use JDK 17 or later with the VS Code Java extensions. Accept the Maven project
reload after opening the workspace or changing the POM.

1. Open **Run and Debug** (`Ctrl+Shift+D`).
2. Select **LoneStar test GUI** and press **F5**.
3. The launcher opens `http://127.0.0.1:8081/lonestar/test-cases.html` when ready.
4. Choose cases and run them from that page. Java breakpoints in the servlet,
   fixture adapter, and forecast engine work during the run.
5. Stop the server with the IDE's red Stop button (`Shift+F5`).

The launch configuration uses the module's test classpath, which includes the
embedded Tomcat development dependency. Static web assets are served from
`lonestar-web/src/main/webapp`. Server work files are under
`lonestar-web/target/ide-tomcat`. Change `args` in `.vscode/launch.json` to use a
different port. The startup URL follows the configured port.

Other Java IDEs can run or debug
`lonestar-web/src/test/java/org/immregistries/lonestar/DevelopmentServer.java`
as a Java application, using the web module's test classpath and either the
repository root or web module as the working directory. Its optional first
argument is the port, defaulting to 8081. Open the URL printed on startup.

## Run cases in the web UI

Build the application with `mvn package`, then deploy
`lonestar-web/target/lonestar.war` to a Jakarta Servlet 6 container.
Open **Test cases** from the home or Test page, or visit
`/lonestar/test-cases.html` within that deployment.

Search cases by ID or title and filter by vaccine group, test plan, or required
baseline/local cases. **Run matching cases** executes everything matching the
current filters. Check individual rows or the page checkbox and use **Run
selected cases** to execute a selection across pages. Selection persists when
filters change. **Clear selection** clears all checked cases.

The runner uses the same frozen fixtures, engine adapter, forecast comparisons,
and report generator as Maven. Fixtures and the reviewed baseline are bundled
in the application. Progress and pass/mismatch/error counts update while it
runs. **Require every selected case to pass** enables strict checking for that
run. On completion, open the interactive report or download the JSON results.
These web runs report their own results independently of Maven build status.

One background run is shared across the application. A concurrent start is
rejected while the current run continues. Refreshing the page reconnects to its
progress. The latest report is kept in the servlet container's temporary
directory and is replaced by the next run. Restarting/redeploying the
application resets the runner. The container stops the worker on undeployment.

## Interactive FITS report

Run `mvn -pl lonestar-test-support -am test` from the repository root.
Every frozen case executes. Cases in `fits/pass-baseline.json` and cases whose
`testPlanId` is `local` must pass. Other mismatches and engine errors are recorded
in the report and appear as aborted/skipped JUnit tests. Use `-Dfits.full=true`
to require every case to pass.

Each completed test-class run writes
`lonestar-test-support/target/fits-report/index.html` and `results.json`, including
when required case assertions fail. The report replaces the previous run and
shows its start/end times and actual schedule names. Open the HTML directly in
a browser. It is self-contained and works offline.

The overview shows executed, passing, mismatched, error, and required-failure
counts, plus a vaccine-group breakdown. Click a group to filter its cases.
The agreement summary and group bars show the distribution of results. Click
a result-total card to filter cases by that outcome.
Search cases and filter by result, plan, group, or build requirement. Expand a
case to inspect patient dates, vaccination history, every forecast difference,
expected forecasts, actual forecasts, and engine dose evaluations. Results are
paged in groups of 40. Download filtered JSON to share a selected subset.

Use the **Dark mode / Light mode** button in the dashboard sidebar, or at the
upper right of other web pages. The initial appearance follows the system preference. A selected
mode is saved in browser storage and synchronized across tabs on the same
origin. The downloaded FITS report embeds its theme and report assets so it
continues to work offline.

Assertions cover supplied forecast status, earliest date, and recommended date.
Past-due dates, dose numbers, and dose evaluations are informational. CDC expected
values are preserved, but comparisons for those fields and latest dates still
need implementation. The report's build gate describes the FITS cases executed,
while Maven remains the authority for the overall build result.

## Optional local HTML report

After running tests, use JDK 17 or later from the repository root:

```powershell
java tools/SurefireHtmlReport.java
```

Open `target/test-report/index.html` in a browser. The generated file contains
its own styles and search/filter controls, works offline, and can be copied or
shared as a single file. It includes result counts, case names, execution times,
and expandable failure messages and stack traces. No server is needed.

This command only reads existing `TEST-*.xml` files in the three modules'
`target/surefire-reports` directories; it does not rerun tests or change the
baseline. Run it after either baseline tests or the full FITS suite, including
after a failed test run. Missing module report directories are skipped.
Source XML modification times are shown so older results can be identified.
Clean before a test run if you need a report containing only that run's results.
The HTML can display only information present in the XML; it does not add
patient histories or comparisons that the test harness did not record.

To choose an output file and specific XML report directories:

```powershell
java tools/SurefireHtmlReport.java target/fits-report.html lonestar-test-support/target/surefire-reports
```

## Running FITS tests

Frozen FITS-compatible JSON fixtures are stored under `lonestar-test-support/src/test/resources/fits`. `FitsFixtureTest` loads every fixture and runs it directly against `ForecastHandlerCore`; Maven test execution does not need a servlet container, browser, NIST account, or network access.

Fixtures follow the StepIntoCDSI `cdsi-fits-tests` JSON contract: test-plan identifiers, patient sex and dates, vaccination history, and expected forecasts. `forecastName` is a LoneStar extension that bridges an expected FITS CVX to LoneStar's forecast grouping while a full CVX equivalence table is introduced. Status and date assertions are optional during this initial best-effort mapping pass.

Run the suite from the repository root:

```powershell
mvn -pl lonestar-test-support -am test
```

The initial checked-in fixture, `local/HepA/LONESTAR-EMPTY-HEPA.json`, proves fixture discovery and a no-history forecast. Add authorized NIST downloads only as reviewed, individual frozen fixture files. The StepIntoCDSI reference downloader at `C:\dev\cdsi\StepIntoCDSI\cdsi-fits-tests` shows the required `fits-client` integration and expects `NIST_FITS_URL`, `NIST_FITS_USERNAME`, and `NIST_FITS_PASSWORD`; credentials must remain environment variables and must never be committed.

## Weekly CDC refresh

The CDC bundle at `lonestar-test-support/src/test/resources/fits/cdc/cases.json`
contains 1,088 Healthy Childhood and Adult v4.47 cases and 337 Underlying
Conditions v4.6 cases in the initial import. Both sets appear in the GUI plan
filter as `cdc-healthy` and `cdc-conditions` after rebuilding and restarting.
Builds use this saved bundle offline. New CDC cases do not automatically enter
the reviewed passing baseline.

`.github/workflows/refresh-cdc-test-cases.yml` checks the
[CDC CDSi page](https://www.cdc.gov/iis/cdsi/) every Monday at 07:00 Phoenix time
(14:00 UTC). It discovers versioned links, downloads both workbooks, validates
them, and commits a changed bundle directly to the default branch. The workflow
becomes active when these changes reach that branch. Repository rules must allow
the workflow's `contents: write` token to push. You can also run it manually with
GitHub Actions **Run workflow**.

For a manual check from the repository root with Python 3.10 or later:

```powershell
python tools/update_cdc_test_cases.py
```

CDC has returned HTTP 403 to automated downloads in this environment. If that
happens in Actions, the job fails visibly and retains the saved cases. Download
both XLSX files using the CDC page, then import their directory locally:

```powershell
python tools/update_cdc_test_cases.py --local-workbooks "$env:USERPROFILE/Downloads"
```

The importer selects the highest version of each local workbook. It records
versions, URLs, SHA-256 checksums, worksheet names, row numbers, and original
nonempty row fields. Excel dates use cached workbook values. Both files must
validate before the bundle is atomically replaced. Unchanged files create no
commit, lower versions are rejected, and retired cases disappear on replacement.

Patient observations and expected dose evaluations are preserved. Cases needing
an observation-to-engine adapter or an unknown vaccine-group mapping report an
explicit unsupported error. They remain visible for investigation without
changing the reviewed build gate. Run importer checks with:

```powershell
python -m unittest discover -s tools -p test_update_cdc_test_cases.py
```
