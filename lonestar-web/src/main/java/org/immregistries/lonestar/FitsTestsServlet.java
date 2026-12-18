package org.immregistries.lonestar;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.immregistries.lonestar.fits.FitsComparison;
import org.immregistries.lonestar.fits.FitsEngineRunner;
import org.immregistries.lonestar.fits.FitsFixtures;
import org.immregistries.lonestar.fits.FitsPassBaseline;
import org.immregistries.lonestar.fits.FitsRunReport;
import org.immregistries.lonestar.fits.FitsTestCase;

/* FitsTestsServlet
 * Runs bundled FITS cases in the background and serves their report.
 */
public class FitsTestsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final Gson gson = new Gson();
    private final Map<String, FitsTestCase> fixtures = new LinkedHashMap<>();
    private final Map<String, Object> state = new LinkedHashMap<>();
    private Set<FitsPassBaseline.CaseIdentity> baseline;
    private ExecutorService executor;
    private Path reportDirectory;
    private final String runToken = UUID.randomUUID().toString();

    /* Initializes component resources. */
    @Override
    public void init() throws ServletException {
        try {
            baseline = FitsPassBaseline.load().identities();
            Set<FitsPassBaseline.CaseIdentity> discovered = new LinkedHashSet<>();
            for (FitsTestCase fixture : FitsFixtures.loadAll()) {
                String id = caseId(fixture);
                if (fixtures.putIfAbsent(id, fixture) != null) {
                    throw new IllegalStateException("Duplicate FITS identity " + id);
                }
                discovered.add(FitsPassBaseline.CaseIdentity.from(fixture));
            }
            if (fixtures.isEmpty() || !discovered.containsAll(baseline)) {
                throw new IllegalStateException("FITS fixtures are missing or the regression baseline is incomplete");
            }
            File temp = (File) getServletContext().getAttribute("jakarta.servlet.context.tempdir");
            reportDirectory = Files.createTempDirectory(temp.toPath(), "fits-run-");
            executor = Executors.newSingleThreadExecutor(task -> {
                Thread thread = new Thread(task, "lonestar-fits-tests");
                thread.setDaemon(true);
                return thread;
            });
            state.put("status", "IDLE");
        } catch (Exception failure) {
            throw new ServletException("Unable to initialize FITS test runner", failure);
        }
    }

    /* Handles an HTTP GET request. */
    @Override
    protected synchronized void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!WebAccess.mayTest(request)) {
            response.sendError(403, "Test runner access is restricted");
            return;
        }
        response.setHeader("Cache-Control", "no-store");
        String path = request.getPathInfo();
        if ("/cases".equals(path)) {
            List<Map<String, Object>> cases = new ArrayList<>();
            for (Map.Entry<String, FitsTestCase> entry : fixtures.entrySet()) {
                FitsTestCase fixture = entry.getValue();
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("id", entry.getKey());
                item.put("uid", fixture.getUid());
                item.put("title", fixture.getTitle());
                item.put("group", fixture.getGroupName());
                item.put("plan", fixture.getTestPlanId());
                item.put("planName", fixture.getTestPlanName());
                item.put("required", isRequired(fixture));
                cases.add(item);
            }
            json(response, cases);
        } else if ("/status".equals(path)) {
            Map<String, Object> status = new LinkedHashMap<>(state);
            status.put("development", getServletContext().getInitParameter("localSchedulePath") != null);
            status.put("runToken", runToken);
            json(response, status);
        } else if ("/report".equals(path) || "/results".equals(path)) {
            if (!"COMPLETE".equals(state.get("status"))) {
                response.sendError(409, "A completed test run is required");
                return;
            }
            boolean html = "/report".equals(path);
            response.setContentType(html ? "text/html;charset=UTF-8" : "application/json;charset=UTF-8");
            if (!html) {
                response.setHeader("Content-Disposition", "attachment; filename=\"fits-results.json\"");
            }
            Files.copy(reportDirectory.resolve(html ? "index.html" : "results.json"), response.getOutputStream());
        } else {
            response.sendError(404);
        }
    }

    /* Handles an HTTP POST request. */
    @Override
    protected synchronized void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!WebAccess.mayTest(request)
                || !runToken.equals(request.getHeader("X-LoneStar-Token"))) {
            response.sendError(403, "Reload the test dashboard to authorize a run");
            return;
        }
        response.setHeader("Cache-Control", "no-store");
        if (!"/run".equals(request.getPathInfo())) {
            response.sendError(404);
            return;
        }
        if ("RUNNING".equals(state.get("status"))) {
            response.setStatus(409);
            json(response, Map.of("error", "A test run is already in progress."));
            return;
        }
        StartRequest selection;
        try {
            char[] buffer = new char[1_048_577];
            int length = 0;
            int count;
            var reader = request.getReader();
            while (length < buffer.length
                    && (count = reader.read(buffer, length, buffer.length - length)) != -1) {
                length += count;
            }
            String body = new String(buffer, 0, length);
            if (body.length() > 1_048_576) {
                response.sendError(413, "Test selection exceeds the request limit");
                return;
            }
            selection = gson.fromJson(body, StartRequest.class);
        } catch (JsonParseException failure) {
            response.setStatus(400);
            json(response, Map.of("error", "Invalid test selection."));
            return;
        }
        if (selection == null || selection.caseIds == null || selection.caseIds.isEmpty()
                || selection.caseIds.size() > fixtures.size()
                || !fixtures.keySet().containsAll(selection.caseIds)) {
            response.setStatus(400);
            json(response, Map.of("error", "Select one or more available test cases."));
            return;
        }
        List<FitsTestCase> selected = new ArrayList<>();
        for (String id : new LinkedHashSet<>(selection.caseIds)) {
            selected.add(fixtures.get(id));
        }
        state.clear();
        state.put("status", "RUNNING");
        state.put("runId", UUID.randomUUID().toString());
        state.put("startedAt", Instant.now().toString());
        state.put("strict", selection.strict);
        state.put("total", selected.size());
        state.put("completed", 0);
        state.put("passed", 0);
        state.put("mismatched", 0);
        state.put("errors", 0);
        state.put("requiredFailures", 0);
        executor.submit(() -> runCases(selected, selection.strict));
        response.setStatus(202);
        json(response, state);
    }

    /* Performs the run cases operation. */
    private void runCases(List<FitsTestCase> selected, boolean strict) {
        FitsRunReport report = new FitsRunReport(strict);
        try {
            long deadline = System.nanoTime() + java.time.Duration.ofMinutes(5).toNanos();
            // The local development server supplies the generated source file.
            // Read once so a save during a run cannot mix schedule versions.
            String schedulePath = getServletContext().getInitParameter("localSchedulePath");
            String scheduleXml = schedulePath == null ? null : Files.readString(Path.of(schedulePath));
            for (FitsTestCase fixture : selected) {
                if (System.nanoTime() > deadline) {
                    throw new IllegalStateException("Test run exceeded five minutes");
                }
                if (Thread.currentThread().isInterrupted()) {
                    return;
                }
                long start = System.nanoTime();
                FitsEngineRunner.Result result = null;
                List<String> differences = List.of();
                Throwable error = null;
                try {
                    result = FitsEngineRunner.run(fixture, scheduleXml);
                    differences = FitsComparison.differences(fixture, result);
                } catch (Exception | AssertionError failure) {
                    error = failure;
                }
                boolean required = strict || isRequired(fixture);
                report.record(fixture, required, result, differences, error, (System.nanoTime() - start) / 1_000_000);
                synchronized (this) {
                    increment("completed");
                    increment(error != null ? "errors" : differences.isEmpty() ? "passed" : "mismatched");
                    if (required && (error != null || !differences.isEmpty())) {
                        increment("requiredFailures");
                    }
                    state.put("lastCase", fixture.displayName());
                }
            }
            if (Thread.currentThread().isInterrupted()) {
                return;
            }
            report.write(reportDirectory);
            synchronized (this) {
                state.put("status", "COMPLETE");
                state.put("finishedAt", Instant.now().toString());
            }
        } catch (Exception | AssertionError failure) {
            getServletContext().log("FITS run failed", failure);
            synchronized (this) {
                state.put("status", "ERROR");
                state.put("error", "Test run failed. Check the server diagnostics.");
            }
        }
    }

    /* Checks whether required. */
    private boolean isRequired(FitsTestCase fixture) {
        return "local".equals(fixture.getTestPlanId()) || baseline.contains(FitsPassBaseline.CaseIdentity.from(fixture));
    }

    /* Performs the case id operation. */
    private String caseId(FitsTestCase fixture) {
        return gson.toJson(Arrays.asList(fixture.getTestPlanId(), fixture.getGroupName(), fixture.getUid()));
    }

    /* Performs the increment operation. */
    private void increment(String name) {
        state.put(name, (Integer) state.get(name) + 1);
    }

    /* Performs the json operation. */
    private void json(HttpServletResponse response, Object value) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        gson.toJson(value, response.getWriter());
    }

    /* Releases component resources. */
    @Override
    public void destroy() {
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    /* StartRequest
     * Represents start request data and operations.
     */
    private static class StartRequest {
        private List<String> caseIds;
        private boolean strict;
    }
}
