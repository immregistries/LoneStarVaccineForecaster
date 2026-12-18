package org.immregistries.lonestar.fits;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.immregistries.lonestar.core.ImmunizationForecastDataBean;
import org.immregistries.lonestar.core.VaccinationDoseDataBean;

/* FitsRunReport
 * Collects case results and writes a portable, offline HTML report.
 */
public final class FitsRunReport {
    private final String startedAt = Instant.now().toString();
    private final boolean strict;
    private final List<Map<String, Object>> cases = new ArrayList<>();

    /* Initializes the fits run report. */
    public FitsRunReport(boolean strict) {
        this.strict = strict;
    }

    /* Performs the record operation. */
    public synchronized void record(FitsTestCase fixture, boolean required, FitsEngineRunner.Result result,
            List<String> differences, Throwable error, long durationMs) {
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("input", fixture);
        entry.put("required", required);
        entry.put("status", error != null ? "ERROR" : differences.isEmpty() ? "PASS" : "FAIL");
        entry.put("differences", differences);
        entry.put("error", error == null ? null : error.toString());
        entry.put("durationMs", durationMs);
        entry.put("schedule", result == null ? null : result.getScheduleName());
        List<Map<String, Object>> forecasts = new ArrayList<>();
        List<Map<String, Object>> evaluations = new ArrayList<>();
        if (result != null) {
            for (ImmunizationForecastDataBean forecast : result.getRecommendations()) {
                Map<String, Object> actual = new LinkedHashMap<>();
                actual.put("name", forecast.getForecastNameOriginal());
                actual.put("status", forecast.getStatusDescriptionExternal());
                actual.put("earliest", FitsDates.format(forecast.getValid()));
                actual.put("recommended", FitsDates.format(forecast.getDue()));
                actual.put("pastDue", FitsDates.format(forecast.getOverdue()));
                actual.put("dose", forecast.getDose());
                forecasts.add(actual);
            }
            for (VaccinationDoseDataBean dose : result.getEvaluations()) {
                Map<String, Object> actual = new LinkedHashMap<>();
                actual.put("vaccinationId", dose.getVaccinationId());
                actual.put("cvx", dose.getCvxCode());
                actual.put("date", FitsDates.format(dose.getAdminDate()));
                actual.put("forecast", dose.getForecastCode());
                actual.put("status", dose.getStatusCodeLabel());
                actual.put("reason", dose.getReason());
                evaluations.add(actual);
            }
        }
        entry.put("forecasts", forecasts);
        entry.put("evaluations", evaluations);
        cases.add(entry);
    }

    /* Performs the write operation. */
    public synchronized void write(Path directory) throws IOException {
        Files.createDirectories(directory);
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("startedAt", startedAt);
        report.put("finishedAt", Instant.now().toString());
        report.put("strict", strict);
        report.put("cases", cases);
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String json = gson.toJson(report);
        // Default Gson HTML escaping protects script data, including closing
        // tags.
        String html = resource("fits-report.html")
                .replace("__THEME_CSS__", resource("lonestar-theme.css"))
                .replace("__THEME_JS__", resource("lonestar-theme.js"))
                .replace("__REPORT_CSS__", resource("fits-report.css"))
                .replace("__REPORT_JS__", resource("fits-report.js"))
                .replace("__BRAND_LOGO__", "data:image/png;base64,"
                        + Base64.getEncoder().encodeToString(resourceBytes("bunker-logo.png")))
                .replace("__BRAND_LOGO_DARK__", "data:image/png;base64,"
                        + Base64.getEncoder().encodeToString(resourceBytes("bunker-logo-dark.png")))
                .replace("__FITS_DATA__", json);
        Files.writeString(directory.resolve("index.html"), html);
        Files.writeString(directory.resolve("results.json"), json);
    }

    /* Performs the resource operation. */
    private static String resource(String name) throws IOException {
        return new String(resourceBytes(name), StandardCharsets.UTF_8);
    }

    /* Performs the resource bytes operation. */
    private static byte[] resourceBytes(String name) throws IOException {
        try (InputStream input = FitsRunReport.class.getResourceAsStream("/" + name)) {
            if (input == null) {
                throw new IOException("Missing " + name + " resource");
            }
            return input.readAllBytes();
        }
    }
}
