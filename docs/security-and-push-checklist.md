# Security first programming and GitHub push checklist

Security is part of design, implementation, review, and release. New code must
reduce avoidable attack surface and preserve existing protections. These rules
apply to Java, browser code, XML tooling, scripts, and GitHub Actions.

## Programming requirements

1. Identify trust boundaries before coding. Note who controls each input, what
   files or services the operation can access, and who may invoke it. Keep
   privileged operations small and separate from the forecasting engine.
2. Validate inputs on the server. Allowlist identifiers, paths, and operations;
   check types, ranges, lengths, and relationships. Bound request bodies, XML
   complexity, selections, background work, downloads, and execution time. Reject
   invalid input with useful errors; never silently substitute unsafe defaults.
3. Harden every XML entry point, including FHIR, schedules, schemas, and tooling.
   Disable DTDs, external entities, and external resource resolution. Restrict
   external access in parser, schema, and transformer factories. Fail closed if
   required protection cannot be configured. Test malicious XML and oversized
   inputs without accessing local secrets or external networks.
4. Encode output for its destination. Prefer `textContent` and DOM construction
   for untrusted browser values. HTML, attributes, URLs, JavaScript, and generated
   reports require appropriate handling for their context. Input validation does
   not replace output encoding. Never evaluate user-supplied code.
5. Authorize privileged operations on the server. Protect state-changing browser
   requests against CSRF and verify allowed origins/hosts where appropriate.
   Keep the development editor loopback-only and outside production artifacts;
   retain its editing token and source revision checks. Local access alone is
   not authorization. Restrict production administrative/test operations to their
   intended audience. Deny access when authorization cannot be established.
6. Constrain file and process access. Resolve paths against an approved base and
   verify containment after normalization and applicable symlink resolution.
   Prefer fixed filenames and atomic writes. Pass process arguments separately;
   never build executable shell commands from untrusted strings. Preserve
   rollback and concurrent-edit protections for schedule writes.
7. Protect sensitive information. Use synthetic or approved public fixtures.
   Keep credentials in environment variables or managed secrets. Exclude real
   patient data, tokens, request payloads, and sensitive filesystem details from
   commits, public reports, client errors, and logs. Use TLS for remote sensitive
   traffic. Revoke or rotate exposed credentials; deleting a file is insufficient.
8. Minimize dependencies and privileges. Review direct and transitive dependency
   changes against current advisories, including test/build tools. Choose
   supported versions and explicit versions. Avoid custom cryptography. Ordinary
   builds use saved clinical inputs; refreshing those inputs is a reviewed step.
9. Make workflow execution trustworthy. Default GitHub tokens to read access and
   grant write access only to jobs that need it. Pin third-party actions to
   verified full commit SHAs. Do not interpolate untrusted event text into shell
   code or execute untrusted PR code with secrets/write permissions. Use job
   timeouts and avoid persisting checkout credentials when unnecessary.
10. Verify security behavior. Test rejection paths as well as valid operations:
    malformed input, unauthorized access, injection, traversal, oversized work,
    and concurrent updates when relevant. Security fixes need a regression test
    that demonstrates the protected behavior. Passing functional tests does not
    establish that code has no vulnerabilities.

## Before every push

Use this checklist for the exact commits being pushed, including automation.
For a later push to an existing PR, repeat checks affected by the new commits.
Mark an item not applicable only with a short explanation.

- [ ] Confirm the target branch/remote and review every outgoing commit and file.
      Stage specific files; exclude unrelated work, logs, temporary files, and
      packaged binaries unless explicitly intended as reviewed project assets.
- [ ] Check the outgoing commits for credentials, private keys, tokens, personal
      data, and real patient records. Run an approved secret scanner over the
      outgoing commit range, not just the final working tree. Do not print
      suspected secret values into shared logs or review comments.
- [ ] Confirm module boundaries and comment rules: 80 characters per comment
      line; class headers have name and description; function headers contain
      only a description and are at most two lines.
- [ ] Review changed trust boundaries, authorization, XML parsing, output
      encoding, paths, resource limits, and error/log handling. Explain new
      exposure and mitigations in the PR when applicable.
- [ ] Review dependency and workflow changes using current advisories and
      resolved transitive dependencies. Run the configured vulnerability and
      static analysis checks; review findings rather than relying on counts.
- [ ] Run `git diff --check` and `git diff --cached --check`. Run appropriate
      focused tests and the normal Maven regression gate (`mvn test`). For
      application/build changes, also run `mvn package` and inspect the artifacts.
      Documentation-only changes need link/content checks, not a full build.
- [ ] For XML/rule changes, validate and regenerate the combined schedule and
      HTML/SVG views. Review the source/generated diff and FITS changes. Preserve
      required baseline passes; do not remove cases to conceal regressions.
- [ ] For security-sensitive changes, run relevant negative tests and review the
      evidence. Verify local editor classes, assets, and write APIs remain absent
      from the production WAR when packaging or development tooling changes.
- [ ] Record what ran, its results, relevant scanner/advisory dates, and any
      limitations. A failed or unavailable check is not a passing check.
- [ ] Resolve blocking findings or obtain a documented owner-approved exception
      with scope, rationale, mitigation, owner, and an expiry/review date.

Review the commits with `git log <upstream>..HEAD --oneline` and
`git diff <upstream>...HEAD`, replacing `<upstream>` with the verified base.
Include newly staged and untracked files in local review before committing.
Keep reports free of patient data and secrets.

## After push and before merge

- [ ] Verify that CI ran against the latest commit and required checks passed.
      Revisit new findings; local checks do not replace CI results.
- [ ] Use a PR for default-branch changes. Require review and passing checks
      through a GitHub ruleset; do not force-push the default branch or bypass
      protections as a routine workflow.
- [ ] Prevent new unresolved high/critical vulnerabilities and all severity
      findings with a credible exploit path affecting this change. Existing
      findings need tracked remediation. False positives and temporary exceptions
      require evidence and explicit owner acceptance; avoid blanket suppressions.
- [ ] Include change impact, test evidence, security considerations, and any
      necessary rollback or configuration instructions in the PR.

## Automation and enforcement rollout

The repository includes a PR template, Nathan's CODEOWNERS entry, and pinned
GitHub Actions workflows for Maven/Python regression checks, OSV dependency
scanning, Gitleaks history scanning, and Java/JavaScript CodeQL analysis.
Dependabot proposes Maven and workflow updates weekly. These workflows take
effect after publication; their actual run results must still be reviewed.

Run the local dependency check before pushing:

```powershell
mvn verify dependency:list '-DincludeScope=test' '-DoutputFile=target/security-dependencies.txt' '-DappendOutput=false'
python tools/security_scan.py
```

Run Gitleaks against the outgoing commit range, with secret values redacted.
Follow the comment rules and execute relevant negative tests as well as the
normal regression suite. Scanner results are evidence, not proof of complete
security or clinical conformance. OSV queries public Maven package coordinates;
do not submit private patient input or credentials to scanners.

The CDC refresh job creates a separate update PR, requests Nathan's review, and
explicitly dispatches its checks. It does not push to the default branch or merge
updates. Its write permissions are restricted to the update job; checkout does
not persist credentials. All referenced actions use verified commit SHAs.

A GitHub administrator must configure a default-branch ruleset requiring Nathan's
code owner approval, passing Verify and CodeQL checks, and restricted bypasses.
CODEOWNERS and workflow files alone do not enforce merge protection. The current
maintainer account cannot configure administrator-only settings. Secret push
protection should also be enabled when available. Local hooks are optional aids
and cannot replace server-side merge rules.

Production maintenance endpoints require the container's `lonestar-tester` role.
Anonymous loopback access is available only when the test-only development
launcher explicitly enables development mode. A production reverse proxy's
loopback socket must never grant that exemption. Configure an authentication
realm and constraints for remote maintenance, and preserve the container's
accurate scheme/host information for origin checking. Public forecast APIs are
separate and accept bounded requests without granting maintenance privileges.

Known findings and remediation evidence belong in
`docs/reviews/modernization-push-review.md`. An advisory scan failure, unavailable
service, or missing inventory must fail the dependency check rather than produce
a passing result. No blanket vulnerability suppression is permitted.

## References

- [OWASP input validation][validation]
- [OWASP XML external entity prevention][xml]
- [GitHub Actions secure use][actions]
- [GitHub dependency review][dependencies]

[validation]: https://cheatsheetseries.owasp.org/cheatsheets/Input_Validation_Cheat_Sheet.html
[xml]: https://cheatsheetseries.owasp.org/cheatsheets/XML_External_Entity_Prevention_Cheat_Sheet.html
[actions]: https://docs.github.com/en/actions/reference/security/secure-use
[dependencies]: https://docs.github.com/en/code-security/concepts/supply-chain-security/dependency-review
