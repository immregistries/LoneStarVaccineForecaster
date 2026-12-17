# Project requirements

## Organization

- Keep the embeddable engine, models, schedule parsing, and Java API in
  `lonestar-core`. Core forecasting must work without a servlet container.
- Keep fixture adapters, comparisons, generators, and maintenance tools in
  `lonestar-test-support`. These are internal development tools.
- Keep servlets, FHIR integration, and browser assets in `lonestar-web`.
- Keep local XML editing UI and APIs under the web module's `src/test` tree,
  registered only by `DevelopmentServer` and excluded from the production WAR.
- Use the parent POM for shared dependency and build configuration.
- Maintain per-series schedule XML as source. Regenerate and review the combined
  runtime XML and HTML/SVG views with schedule changes.
- Keep ordinary builds reproducible with committed fixtures and reference data.
  Refresh external clinical data deliberately, separately from normal builds.

## Comments

- No comment line may exceed 80 characters, including indentation and borders.
- Class headers include the class name and a description.
- Function headers contain descriptions only and use no more than two lines.

## Security first

- Treat security as an implementation requirement for every change.
- Follow [the security standard](docs/security-and-push-checklist.md).
- Validate untrusted inputs on the server and bound resource consumption.
- Use secure XML parsing, context-appropriate output encoding, least privilege,
  and explicit authorization for privileged operations.
- Never commit credentials or real patient data, or expose them in logs/reports.
- Add focused negative tests when changing a security boundary.
- Before each authorized GitHub push, complete the documented push checklist.
  Record checks and unresolved findings; do not claim unrun checks passed.
- Do not bypass failing security checks or quietly suppress findings. Any
  exception needs the project owner's explicit, documented acceptance.
