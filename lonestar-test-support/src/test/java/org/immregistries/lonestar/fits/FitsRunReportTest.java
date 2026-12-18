package org.immregistries.lonestar.fits;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/* FitsRunReportTest
 * Verifies fits run report behavior.
 */
class FitsRunReportTest {
    @TempDir
    Path directory;

    /* Performs the records failures and errors and escapes embedded data
     * operation. */
    @Test
    void recordsFailuresAndErrorsAndEscapesEmbeddedData() throws Exception {
        FitsTestCase fixture = new Gson().fromJson("""
                {"uid":"same-id","testPlanId":"local","groupName":"HepA",
                 "title":"</script><script>alert(1)</script>","birthDate":"2020-01-01",
                 "evalDate":"2020-01-15"}
                """, FitsTestCase.class);
        FitsRunReport report = new FitsRunReport(false);
        report.record(fixture, true, null, List.of("expected date differs"), null, 12);
        report.record(fixture, false, null, List.of(), new IllegalArgumentException("bad CVX"), 3);
        report.write(directory);
        JsonObject json = new Gson().fromJson(Files.readString(directory.resolve("results.json")), JsonObject.class);
        assertEquals(2, json.getAsJsonArray("cases").size());
        assertEquals("FAIL", json.getAsJsonArray("cases").get(0).getAsJsonObject().get("status").getAsString());
        assertEquals("ERROR", json.getAsJsonArray("cases").get(1).getAsJsonObject().get("status").getAsString());
        String html = Files.readString(directory.resolve("index.html"));
        assertFalse(html.contains("__FITS_DATA__"));
        assertFalse(html.contains("__THEME_CSS__"));
        assertFalse(html.contains("__THEME_JS__"));
        assertFalse(html.contains("__REPORT_CSS__"));
        assertFalse(html.contains("__REPORT_JS__"));
        assertFalse(html.contains("__BRAND_LOGO__"));
        assertFalse(html.contains("__BRAND_LOGO_DARK__"));
        assertTrue(html.contains("data-logo-theme=\"light\""));
        assertTrue(html.contains("data-logo-theme=\"dark\""));
        assertTrue(html.contains("data:image/png;base64,"));
        assertTrue(html.contains("lonestar-theme"));
        assertTrue(html.contains("Forecast agreement"));
        assertFalse(html.contains("\uFEFF"));
        assertFalse(html.contains("</script><script>alert(1)"));
        assertTrue(html.contains("expected date differs"));
    }
}
