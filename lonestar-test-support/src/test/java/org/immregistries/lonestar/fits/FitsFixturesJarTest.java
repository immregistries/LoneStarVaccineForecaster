package org.immregistries.lonestar.fits;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/* FitsFixturesJarTest
 * Verifies fits fixtures jar behavior.
 */
class FitsFixturesJarTest {
    @TempDir
    Path directory;

    /* Loads s fixtures from packaged jar and excludes baseline. */
    @Test
    void loadsFixturesFromPackagedJarAndExcludesBaseline() throws Exception {
        Path archive = directory.resolve("fixtures.jar");
        try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(archive))) {
            jar.putNextEntry(new JarEntry("fits/"));
            jar.closeEntry();
            jar.putNextEntry(new JarEntry("fits/local/sample.json"));
            jar.write("""
                    {"uid":"sample","birthDate":"2020-01-01","evalDate":"2020-01-15"}
                    """.getBytes(StandardCharsets.UTF_8));
            jar.closeEntry();
            jar.putNextEntry(new JarEntry("fits/pass-baseline.json"));
            jar.write("{}".getBytes(StandardCharsets.UTF_8));
            jar.closeEntry();
            jar.putNextEntry(new JarEntry("fits/cdc/cases.json"));
            jar.write(cdcBundle().getBytes(StandardCharsets.UTF_8));
            jar.closeEntry();
        }
        try (URLClassLoader loader = new URLClassLoader(new URL[] {archive.toUri().toURL()}, null)) {
            var fixtures = FitsFixtures.loadAll(loader);
            assertEquals(2, fixtures.size());
            assertEquals(1, fixtures.stream().filter(item -> "sample".equals(item.getUid())).count());
            assertEquals(1, fixtures.stream().filter(item -> "cdc-sample".equals(item.getUid())).count());
        }
    }

    /* Loads s cdc bundle and reports unsupported observations. */
    @Test
    void loadsCdcBundleAndReportsUnsupportedObservations() throws Exception {
        Files.writeString(directory.resolve("cases.json"), cdcBundle());
        FitsTestCase fixture = FitsFixtures.loadAll(directory).get(0);
        assertEquals("042", fixture.getObservations().get(0).get("code"));
        assertEquals("4.47", fixture.getSource().get("version"));
        assertThrows(UnsupportedOperationException.class, () -> FitsEngineRunner.run(fixture));
    }

    /* Performs the cdc bundle operation. */
    private String cdcBundle() {
        return """
                {"schemaVersion":1,"caseCount":1,"testCases":[
                  {"uid":"cdc-sample","testPlanId":"cdc-conditions","groupName":"PCV",
                   "birthDate":"2020-01-01","evalDate":"2020-01-15",
                   "observations":[{"code":"042","text":"Smoke cigarettes"}],
                   "source":{"version":"4.47"}}
                ]}
                """;
    }
}
