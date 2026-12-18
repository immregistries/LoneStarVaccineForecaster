# Modernization branch publication review

Prepared for Nathan Bunker (`nathanbunker`).
Target: `immregistries/LoneStarVaccineForecaster`, base `master`.
Review branch: `review/modernization-workbench-security`.

## Scope

Includes the fourteen modernization commits on `modernize-2026`, the local test
and XML maintenance workspace, reports, CDC fixture import, and project coding
and security requirements. Nathan's approval is required before merge; this
branch does not authorize deployment or automatic merging.

## Security remediation

The initial scan matched 90 package/advisory pairs across 48 distinct advisories
(six critical, 21 high, 16 moderate, five low). The user required remediation
before publication. No publication exception or blanket suppression was taken.

The updated resolved inventory contains 107 Maven packages and has zero OSV
advisory matches. Coordinated updates include HAPI FHIR 9.0.1 and its BOM,
FHIR core 6.10.3, Logback 1.5.38, Gson 2.15.0, Jackson 2.23.1,
OpenTelemetry 1.67.0, and OGNL 3.4.13. Published HAPI metadata targets Java 17;
compilation and runtime metadata checks verified this application's migration.

Other addressed findings:

- Shared bounded XML factories reject DTDs, external entities, external resource
  access, and excessive nesting across core, web, and maintenance entry points.
- Maintenance access requires explicit local development mode or a container
  tester role. Socket/Host and browser-origin checks reject rebinding and
  cross-origin requests. Production proxy loopback connections are not exempt.
- Dashboard runs require a run token; request bodies, selections, and total run
  time are bounded. Public forecast requests are limited to one MiB and 200
  vaccinations. Schedule identifiers cannot contain resource traversal paths.
- The validation form encodes submitted HTML; client error responses no longer
  include exception stack traces. FHIR failure logging excludes request payloads.
- CDC downloads and redirects are restricted to HTTPS CDC hosts, downloads and
  ZIP expansion are bounded, and workbook XML entity declarations are rejected.
- Legacy bundled JAR/WAR downloads are excluded from production packaging.
- The CDC update workflow now creates reviewed PRs with pinned action revisions,
  scoped permissions, and explicitly dispatched checks instead of direct writes
  to the default branch. CODEOWNERS routes changes to Nathan.
- Verify, CodeQL, and Dependabot configurations provide continuing checks.
- Java class/function headers comply with the clarified 80-character/two-line
  rules. Syntax-aware comment cleanup preserved all executable Java tokens.
  Named Python/JavaScript helpers also received short description headers.
- Upstream reference bytes are preserved for provenance checksums. Schedule
  regeneration and whitespace cleanup do not change clinical rule values.

## Validation evidence

- Exact staged-source `mvn verify` build: 6,354 tests, zero failures/errors;
  3,133 exploratory conformance skips. All required regression cases passed.
- Python importer/scanner tests: 16 passed.
- OSV: 107 resolved runtime/test components, zero matches; scan errors fail closed.
- Gitleaks 8.30.1: complete existing history and the staged-source scan passed.
  Repeat for the final outgoing commit. No project secret suppressions were added.
- Java comment audit: zero violations across 1,359 named functions.
- JavaScript syntax checks and checksum-verified actionlint validation passed.
- Local smoke: workspace/dashboard, both XML editors, and HAPI R4 metadata served;
  a token-authorized dashboard case passed; missing tokens and hostile origins
  were rejected, and submitted validation markup was escaped.
- Packaging on isolated source avoids an unrelated running server's locked WAR
  directory. The verified WAR has 214 entries, includes HAPI 9.0.1, and excludes
  development editing components and the three obsolete download artifacts.
- Integrity checks confirmed all 19 clinical source trees unchanged and all
  seven CDC reference checksums preserved in the Git checkout.

## Repository administration and review

The current account has the `maintain` role, not administrator access. A GitHub
administrator must enable required code owner approval, required Verify/CodeQL
checks, restricted bypasses, and available secret push protection. Adding these
workflow and CODEOWNERS files does not claim those settings are already enabled.
CI outcomes are checked after publication; no merge or deployment is authorized.

A zero-match dependency scan is not a guarantee that no vulnerability exists.
The original advisory inventory below is retained as the remediation baseline;
its old affected versions are no longer the resolved publication dependencies.

## Original advisory inventory (remediated)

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
