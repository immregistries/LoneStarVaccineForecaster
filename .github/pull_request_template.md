## Change

Describe the problem, resulting behavior, and relevant issue.

## Validation

Record commands/checks run and their results. Explain skipped or unavailable
checks. For schedule changes, describe FITS improvements and regressions.

## Security and push checklist

Follow [the full checklist](../docs/security-and-push-checklist.md).
Mark non-applicable items with a short explanation.

- [ ] Reviewed all outgoing commits; no unrelated files, secrets, or patient data.
- [ ] Checked module boundaries and the class/function comment rules.
- [ ] Reviewed inputs, XML handling, output encoding, access, paths, and limits.
- [ ] Reviewed dependency/workflow changes and relevant security scan results.
- [ ] Completed relevant tests/build checks and documented the evidence above.
- [ ] Regenerated/reviewed schedule outputs and preserved required FITS passes.
- [ ] Checked negative cases and production artifact boundaries when applicable.
- [ ] Documented findings and any explicit, time-limited owner exceptions.
- [ ] Verified required CI checks pass on the latest commit before merging.

## Security impact and rollout

Describe changed exposure, remaining findings, configuration, and rollback needs,
or explain why this change has no security/rollout impact.
