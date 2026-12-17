# Modernization branch publication review

Prepared for Nathan Bunker (`nathanbunker`).

Target: `immregistries/LoneStarVaccineForecaster`, base `master`.
Review branch: `review/modernization-workbench-security`.

## Scope

Includes the fourteen modernization commits already on `modernize-2026`, plus
the local test dashboard, offline reports, CDC fixture importer and collection,
Varicella/HepB XML workbench, local launcher, shared appearance, comment headers,
and the project security/push requirements. The production core and web artifact
split and Java 17/Jakarta migration are part of the modernization history.

## Validation

- Full `mvn -q test`: passed. 6,338 tests; zero failures/errors; 3,133 skipped
  exploratory conformance cases. The required regression baseline passed.
- CDC importer unit tests: eight passed.
- Working-tree whitespace check: passed. Archived upstream reference data is
  exempt from whitespace normalization to preserve its recorded checksums.
- Gitleaks 8.30.1 outgoing history scan (`origin/master..HEAD` before the
  publication commit): no findings. Repeat after committing the pending files.
- Gitleaks directory scan: two matches in the downloaded scanner README under
  ignored `target/push-review/gitleaks`; these are outside the outgoing files.
  No scanner allowlist or source suppression was added.
- Earlier launcher smoke test: workspace/dashboard and both editors returned
  HTTP 200; one live dashboard case passed using the generated disk schedule.
- `mvn -q -DskipTests package` passed on an isolated staged-source copy. The
  ordinary output directory is locked by an existing local server. Inspection
  confirmed the production WAR excludes local editor classes, pages, and scripts.
- Gitleaks 8.30.1 scan of the staged-source copy: no findings. The downloaded
  release ZIP was verified against the official release SHA-256 checksum.
- Final outgoing-commit scan results will be recorded in the PR.

## Security findings and merge gate

The dependency scan queried OSV for 91 resolved Maven package/version pairs,
including runtime and test dependencies. It returned 90 package/advisory matches
across 22 packages and 48 distinct advisories: six critical,
21 high, 16 moderate, and five low. Matches are advisory evidence, not proof
that every vulnerable function is reachable in this application.

These findings remain unresolved. This branch must not be treated as approved
for production or merge until Nathan reviews remediation or a scoped exception.
Publishing a review branch does not resolve or suppress these findings.

Other open checklist items:

- No configured static-analysis gate, secret push protection, or required-check
  GitHub ruleset was verified. Manual source review does not replace these.
- The existing CDC refresh workflow writes directly to the default branch and
  uses mutable action tags. It needs conversion to reviewed update PRs and
  immutable action references before activation under the new policy.
- Existing and newly added code has comment headers predating the clarified
  two-line function-header rule. Full comment-convention cleanup is pending.
- XML parser hardening, test endpoint access/resource limits, and generated
  output handling need a focused security audit. This is not a clean security
  attestation, and no dependency findings have been blanket-suppressed.

## Advisory inventory

Scan source: OSV API (`api.osv.dev`); retrieved during this publication review.
Raw local results and resolved dependency inventory are in ignored
`target/push-review`. No credentials or patient payloads are included here.

| Advisory | Severity | Affected resolved packages |
| --- | --- | --- |
| [GHSA-2f55-g35j-5jmf](https://osv.dev/vulnerability/GHSA-2f55-g35j-5jmf) | CRITICAL | ca.uhn.hapi.fhir:org.hl7.fhir.utilities@6.3.11 |
| [GHSA-c9ph-gxww-7744](https://osv.dev/vulnerability/GHSA-c9ph-gxww-7744) | CRITICAL | org.thymeleaf:thymeleaf@3.1.2.RELEASE |
| [GHSA-p7m9-v2cm-2h7m](https://osv.dev/vulnerability/GHSA-p7m9-v2cm-2h7m) | CRITICAL | ca.uhn.hapi.fhir:org.hl7.fhir.convertors@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.dstu2@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.dstu2016may@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.dstu3@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.r4@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.r4b@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.r5@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.utilities@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.validation@6.3.11 |
| [GHSA-r4v4-5mwr-2fwr](https://osv.dev/vulnerability/GHSA-r4v4-5mwr-2fwr) | CRITICAL | org.thymeleaf:thymeleaf@3.1.2.RELEASE |
| [GHSA-vr79-8m62-wh98](https://osv.dev/vulnerability/GHSA-vr79-8m62-wh98) | CRITICAL | ca.uhn.hapi.fhir:org.hl7.fhir.validation@6.3.11 |
| [GHSA-xjw8-8c5c-9r79](https://osv.dev/vulnerability/GHSA-xjw8-8c5c-9r79) | CRITICAL | org.thymeleaf:thymeleaf@3.1.2.RELEASE |
| [GHSA-3653-68v6-rq57](https://osv.dev/vulnerability/GHSA-3653-68v6-rq57) | HIGH | ca.uhn.hapi.fhir:org.hl7.fhir.dstu2@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.dstu2016may@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.dstu3@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.r4@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.r4b@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.r5@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.validation@6.3.11 |
| [GHSA-3w98-rrpr-fprr](https://osv.dev/vulnerability/GHSA-3w98-rrpr-fprr) | HIGH | ca.uhn.hapi.fhir:org.hl7.fhir.r5@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.validation@6.3.11 |
| [GHSA-4cf2-cxp3-rjr7](https://osv.dev/vulnerability/GHSA-4cf2-cxp3-rjr7) | HIGH | ca.uhn.hapi.fhir:org.hl7.fhir.convertors@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.dstu2@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.dstu2016may@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.dstu3@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.r4@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.r4b@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.r5@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.utilities@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.validation@6.3.11 |
| [GHSA-6cr6-ph3p-f5rf](https://osv.dev/vulnerability/GHSA-6cr6-ph3p-f5rf) | HIGH | ca.uhn.hapi.fhir:org.hl7.fhir.dstu2016may@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.dstu3@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.r4@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.r4b@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.r5@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.utilities@6.3.11 |
| [GHSA-7cmj-v6x8-frvv](https://osv.dev/vulnerability/GHSA-7cmj-v6x8-frvv) | HIGH | ca.uhn.hapi.fhir:org.hl7.fhir.dstu2@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.dstu2016may@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.dstu3@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.r4@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.r4b@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.r5@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.validation@6.3.11 |
| [GHSA-7hhh-6rmp-j9qf](https://osv.dev/vulnerability/GHSA-7hhh-6rmp-j9qf) | HIGH | com.fasterxml.jackson.core:jackson-core@2.17.1 |
| [GHSA-cxp5-3px4-pw24](https://osv.dev/vulnerability/GHSA-cxp5-3px4-pw24) | HIGH | com.fasterxml.jackson.core:jackson-databind@2.17.1 |
| [GHSA-fgv2-4q4g-wc35](https://osv.dev/vulnerability/GHSA-fgv2-4q4g-wc35) | HIGH | ca.uhn.hapi.fhir:org.hl7.fhir.utilities@6.3.11 |
| [GHSA-fxj4-p9xp-37v5](https://osv.dev/vulnerability/GHSA-fxj4-p9xp-37v5) | HIGH | ca.uhn.hapi.fhir:org.hl7.fhir.convertors@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.dstu2@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.validation@6.3.11 |
| [GHSA-g9gq-3pfx-2gw2](https://osv.dev/vulnerability/GHSA-g9gq-3pfx-2gw2) | HIGH | com.googlecode.owasp-java-html-sanitizer:owasp-java-html-sanitizer@20211018.2 |
| [GHSA-gq9c-wmrm-5hvr](https://osv.dev/vulnerability/GHSA-gq9c-wmrm-5hvr) | HIGH | ca.uhn.hapi.fhir:org.hl7.fhir.r5@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.validation@6.3.11 |
| [GHSA-gr3c-q7xf-47vh](https://osv.dev/vulnerability/GHSA-gr3c-q7xf-47vh) | HIGH | ca.uhn.hapi.fhir:org.hl7.fhir.dstu2016may@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.dstu3@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.r4@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.r4b@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.r5@6.3.11, ca.uhn.hapi.fhir:org.hl7.fhir.utilities@6.3.11 |
| [GHSA-j3rv-43j4-c7qm](https://osv.dev/vulnerability/GHSA-j3rv-43j4-c7qm) | HIGH | com.fasterxml.jackson.core:jackson-databind@2.17.1 |
| [GHSA-jmp9-x22r-554x](https://osv.dev/vulnerability/GHSA-jmp9-x22r-554x) | HIGH | org.springframework:spring-core@6.1.8 |
| [GHSA-p6pp-m3f8-5c89](https://osv.dev/vulnerability/GHSA-p6pp-m3f8-5c89) | HIGH | com.fasterxml.jackson.core:jackson-core@2.17.1 |
| [GHSA-q4xh-88c3-wmh7](https://osv.dev/vulnerability/GHSA-q4xh-88c3-wmh7) | HIGH | com.fasterxml.jackson.core:jackson-databind@2.17.1 |
| [GHSA-r7wm-3cxj-wff9](https://osv.dev/vulnerability/GHSA-r7wm-3cxj-wff9) | HIGH | com.fasterxml.jackson.core:jackson-core@2.17.1 |
| [GHSA-rmj7-2vxq-3g9f](https://osv.dev/vulnerability/GHSA-rmj7-2vxq-3g9f) | HIGH | com.fasterxml.jackson.core:jackson-databind@2.17.1 |
| [GHSA-w9j7-phm3-f97j](https://osv.dev/vulnerability/GHSA-w9j7-phm3-f97j) | HIGH | org.fhir:ucum@1.0.8 |
| [GHSA-wv8q-qhhj-9h54](https://osv.dev/vulnerability/GHSA-wv8q-qhhj-9h54) | HIGH | com.fasterxml.jackson.core:jackson-databind@2.17.1 |
| [GHSA-xxph-c9ww-hj94](https://osv.dev/vulnerability/GHSA-xxph-c9ww-hj94) | HIGH | com.google.guava:guava@33.2.1-jre |
| [GHSA-659m-px2c-25wj](https://osv.dev/vulnerability/GHSA-659m-px2c-25wj) | LOW | org.springframework:spring-core@6.1.8 |
| [GHSA-6v67-2wr5-gvf4](https://osv.dev/vulnerability/GHSA-6v67-2wr5-gvf4) | LOW | ch.qos.logback:logback-core@1.5.6 |
| [GHSA-jhq6-gfmj-v8fx](https://osv.dev/vulnerability/GHSA-jhq6-gfmj-v8fx) | LOW | ch.qos.logback:logback-core@1.5.6 |
| [GHSA-p47f-322f-whfh](https://osv.dev/vulnerability/GHSA-p47f-322f-whfh) | LOW | ch.qos.logback:logback-core@1.5.6 |
| [GHSA-qqpg-mvqg-649v](https://osv.dev/vulnerability/GHSA-qqpg-mvqg-649v) | LOW | ch.qos.logback:logback-core@1.5.6 |
| [GHSA-25qh-j22f-pwp8](https://osv.dev/vulnerability/GHSA-25qh-j22f-pwp8) | MODERATE | ch.qos.logback:logback-core@1.5.6 |
| [GHSA-3pjw-73gf-8qr5](https://osv.dev/vulnerability/GHSA-3pjw-73gf-8qr5) | MODERATE | com.fasterxml.jackson.core:jackson-databind@2.17.1 |
| [GHSA-5gvw-p9qm-jgwh](https://osv.dev/vulnerability/GHSA-5gvw-p9qm-jgwh) | MODERATE | com.fasterxml.jackson.core:jackson-databind@2.17.1 |
| [GHSA-5jmj-h7xm-6q6v](https://osv.dev/vulnerability/GHSA-5jmj-h7xm-6q6v) | MODERATE | com.fasterxml.jackson.core:jackson-databind@2.17.1 |
| [GHSA-72hv-8253-57qq](https://osv.dev/vulnerability/GHSA-72hv-8253-57qq) | MODERATE | com.fasterxml.jackson.core:jackson-core@2.17.1 |
| [GHSA-9342-92gg-6v29](https://osv.dev/vulnerability/GHSA-9342-92gg-6v29) | MODERATE | com.sun.mail:jakarta.mail@1.6.5 |
| [GHSA-ccrj-gw8r-854m](https://osv.dev/vulnerability/GHSA-ccrj-gw8r-854m) | MODERATE | io.opentelemetry:opentelemetry-api@1.38.0 |
| [GHSA-crwc-vw2r-qr6m](https://osv.dev/vulnerability/GHSA-crwc-vw2r-qr6m) | MODERATE | ognl:ognl@3.3.4 |
| [GHSA-gx83-3vf8-gh7j](https://osv.dev/vulnerability/GHSA-gx83-3vf8-gh7j) | MODERATE | com.fasterxml.jackson.core:jackson-databind@2.17.1 |
| [GHSA-hgj6-7826-r7m5](https://osv.dev/vulnerability/GHSA-hgj6-7826-r7m5) | MODERATE | com.fasterxml.jackson.core:jackson-databind@2.17.1 |
| [GHSA-j288-q9x7-2f5v](https://osv.dev/vulnerability/GHSA-j288-q9x7-2f5v) | MODERATE | org.apache.commons:commons-lang3@3.17.0 |
| [GHSA-pr98-23f8-jwxv](https://osv.dev/vulnerability/GHSA-pr98-23f8-jwxv) | MODERATE | ch.qos.logback:logback-core@1.5.6 |
| [GHSA-rcgg-9c38-7xpx](https://osv.dev/vulnerability/GHSA-rcgg-9c38-7xpx) | MODERATE | io.opentelemetry:opentelemetry-api@1.38.0 |
| [GHSA-vvgp-rfg2-7rr6](https://osv.dev/vulnerability/GHSA-vvgp-rfg2-7rr6) | MODERATE | com.fasterxml.jackson.core:jackson-databind@2.17.1 |
| [GHSA-wjgm-6hv5-3cvf](https://osv.dev/vulnerability/GHSA-wjgm-6hv5-3cvf) | MODERATE | com.fasterxml.jackson.core:jackson-databind@2.17.1 |
| [GHSA-xwmg-2g98-w7v9](https://osv.dev/vulnerability/GHSA-xwmg-2g98-w7v9) | MODERATE | com.nimbusds:nimbus-jose-jwt@9.37.3 |
