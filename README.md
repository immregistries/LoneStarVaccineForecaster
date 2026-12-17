# Lone Star Vaccine Forecaster

To edit schedule XML and test the results locally, **double-click `launch-ui.cmd`**.
It builds the project, starts the local server, and opens the development workspace
with links to the test dashboard and the Varicella/HepB XML workbench.
Requires Maven and a JDK 17 or later (`JAVA_HOME` should point to the JDK).
Keep the launcher window open; press **Ctrl+C** to stop the server.

From PowerShell: `./tools/launch-ui.ps1`. Options: `-Port 8082` or `-NoBrowser`.
In VS Code, select **LoneStar development workspace** in Run and Debug and press **F5**.
Start one server; all tools are available from that server.

Edit → validate → compare → **Save & regenerate** → open **Test dashboard** and run
cases. New dashboard runs read the saved generated XML without restarting.
Unsaved drafts are tested only by the workbench's comparison. The Forecast and
Test pages require a restart to load schedule changes.

See [schedule editing](docs/schedule-workflow.md) and [FITS testing](docs/fits-workflow.md)
for details, including commands for editing other vaccine groups in an XML editor.

Development follows [the project requirements](AGENTS.md) and the
[security first standard and GitHub push checklist](docs/security-and-push-checklist.md).
Complete the applicable checks before pushing and record the evidence in the PR.
