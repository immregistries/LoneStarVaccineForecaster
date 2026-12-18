package org.immregistries.lonestar.fits;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/* FitsFixtureTest
 * Verifies fits fixture behavior.
 */
class FitsFixtureTest {
    private static final boolean STRICT = Boolean.getBoolean("fits.full");
    private static final FitsRunReport REPORT = new FitsRunReport(STRICT);

    /* Performs the runs frozen fits fixtures operation. */
    @TestFactory
    List<DynamicTest> runsFrozenFitsFixtures() throws Exception {
        FitsPassBaseline baseline = FitsPassBaseline.load();
        List<FitsTestCase> fixtures = FitsFixtures.loadAll();
        Set<FitsPassBaseline.CaseIdentity> discovered = new HashSet<>();
        for (FitsTestCase fixture : fixtures) {
            if (!discovered.add(FitsPassBaseline.CaseIdentity.from(fixture))) {
                throw new IllegalStateException("Duplicate FITS identity " + fixture.displayName());
            }
        }
        assertTrue(!fixtures.isEmpty(), "No FITS fixtures discovered");
        assertTrue(discovered.containsAll(baseline.identities()), "FITS baseline references missing fixtures");
        Set<FitsPassBaseline.CaseIdentity> required = baseline.identities();
        return fixtures.stream().map(fixture -> DynamicTest.dynamicTest(fixture.displayName(), () -> {
            boolean gated = STRICT || "local".equals(fixture.getTestPlanId())
                    || required.contains(FitsPassBaseline.CaseIdentity.from(fixture));
            long start = System.nanoTime();
            FitsEngineRunner.Result result = null;
            List<String> differences = List.of();
            Throwable error = null;
            try {
                result = FitsEngineRunner.run(fixture);
                differences = FitsComparison.differences(fixture, result);
            } catch (Exception | AssertionError failure) {
                error = failure;
            }
            REPORT.record(fixture, gated, result, differences, error, (System.nanoTime() - start) / 1_000_000);
            String message = fixture.displayName() + ": "
                    + (error == null ? String.join("; ", differences) : error.toString());
            boolean passed = error == null && differences.isEmpty();
            if (gated) {
                assertTrue(passed, message);
            } else {
                assumeTrue(passed, message);
            }
        })).collect(Collectors.toList());
    }

    /* Writes report. */
    @AfterAll
    static void writeReport() throws Exception {
        Path directory = Path.of("target", "fits-report");
        REPORT.write(directory);
        System.out.println("FITS report written to " + directory.resolve("index.html").toAbsolutePath());
    }
}
