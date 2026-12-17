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

This document and the PR template establish the review process. They do not
install a local push hook, enable scanners, or change GitHub repository settings.
Hooks may help locally but can be bypassed; enforce merge gates on GitHub.

Configure the following checks before treating the process as automated:

- Java 17 Maven build/regression checks and relevant script tests on PRs/pushes.
- Java and JavaScript static analysis (for example, CodeQL where available).
- Dependency review for PR changes and scheduled scans of the full resolved
  dependency tree, with advisory databases refreshed during security scans.
- Secret scanning/push protection where available, plus a scanner that covers
  the outgoing commit range locally or in CI.
- Dependency update automation for Maven and GitHub Actions.
- A ruleset requiring review, these checks, and restricted bypass permissions.

GitHub feature availability depends on repository visibility and account plan.
Choose supported alternatives when a hosted feature is unavailable. Verify tool
versions and permissions when implementing workflows; do not copy stale examples.

The existing CDC refresh workflow directly commits and pushes to the default
branch. Move it to a reviewable update PR with importer tests and the same merge
gates. Until migrated, record this as a process gap; the current job is not proof
that the full checklist is enforced. A future automatic merge must use the same
required checks and an explicitly defined bot policy.

Initial audit targets are XML entry points, test/report endpoint access and work
limits, HTML generation, resolved dependency advisories, and workflow permissions
and action pinning. These are review targets, not confirmed vulnerability reports.

## References

- [OWASP input validation][validation]
- [OWASP XML external entity prevention][xml]
- [GitHub Actions secure use][actions]
- [GitHub dependency review][dependencies]

[validation]: https://cheatsheetseries.owasp.org/cheatsheets/Input_Validation_Cheat_Sheet.html
[xml]: https://cheatsheetseries.owasp.org/cheatsheets/XML_External_Entity_Prevention_Cheat_Sheet.html
[actions]: https://docs.github.com/en/actions/reference/security/secure-use
[dependencies]: https://docs.github.com/en/code-security/concepts/supply-chain-security/dependency-review
