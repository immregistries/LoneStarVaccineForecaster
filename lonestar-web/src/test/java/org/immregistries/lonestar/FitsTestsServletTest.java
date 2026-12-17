package org.immregistries.lonestar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

class FitsTestsServletTest {
    private final Gson gson = new Gson();
    @TempDir
    Path directory;

    @Test
    @Timeout(120)
    void runsCasesThroughGuiEndpointsAndServesReport() throws Exception {
        AtomicReference<String> schedulePath = new AtomicReference<>();
        ServletContext context = proxy(ServletContext.class, (method, args) -> {
            if (method.equals("getInitParameter")) {
                return schedulePath.get();
            }
            if (method.equals("getAttribute")) {
                return directory.toFile();
            }
            return null;
        });
        ServletConfig config = proxy(ServletConfig.class,
                (method, args) -> method.equals("getServletContext") ? context : null);
        FitsTestsServlet servlet = new FitsTestsServlet();
        servlet.init(config);
        try {
            assertEquals(409, get(servlet, "/report").status);
            JsonArray cases = gson.fromJson(get(servlet, "/cases").text(), JsonArray.class);
            assertTrue(cases.size() > 4000);
            assertEquals(400, post(servlet, "{invalid").status);
            assertEquals(400, post(servlet, "{\"caseIds\":[]}").status);
            assertEquals(400, post(servlet, "{\"caseIds\":[\"missing\"]}").status);
            JsonArray ids = new JsonArray();
            String localId = null;
            for (var item : cases) {
                JsonObject fixture = item.getAsJsonObject();
                ids.add(fixture.get("id"));
                if (fixture.get("plan").getAsString().equals("local")) {
                    localId = fixture.get("id").getAsString();
                }
            }
            assertEquals(202, post(servlet, gson.toJson(Map.of("caseIds", ids))).status);
            assertEquals(409, post(servlet, gson.toJson(Map.of("caseIds", ids))).status);
            JsonObject state = awaitRun(servlet);
            assertEquals("COMPLETE", state.get("status").getAsString(), state.toString());
            assertEquals(cases.size(), state.get("completed").getAsInt());
            assertEquals(0, state.get("requiredFailures").getAsInt());
            Response report = get(servlet, "/report");
            assertEquals(200, report.status);
            assertTrue(report.bytes().contains("LoneStar FITS results"));
            assertFalse(report.bytes().contains("__FITS_DATA__"));
            JsonObject results = gson.fromJson(get(servlet, "/results").bytes(), JsonObject.class);
            assertEquals(cases.size(), results.getAsJsonArray("cases").size());
            // A subsequent selected-case run replaces the previous report and honors strict mode.
            assertTrue(localId != null);
            assertEquals(202, post(servlet, gson.toJson(Map.of("caseIds", new String[] {localId, localId},
                    "strict", true))).status);
            state = awaitRun(servlet);
            assertEquals("COMPLETE", state.get("status").getAsString());
            assertEquals(1, state.get("completed").getAsInt());
            assertTrue(state.get("strict").getAsBoolean());
            assertEquals(0, state.get("requiredFailures").getAsInt());
            results = gson.fromJson(get(servlet, "/results").bytes(), JsonObject.class);
            assertEquals(1, results.getAsJsonArray("cases").size());
            // Development runs reread disk on each run and never fall back to stale XML.
            Path liveSchedule = directory.resolve("live-schedule.xml");
            schedulePath.set(liveSchedule.toString());
            assertTrue(gson.fromJson(get(servlet, "/status").text(), JsonObject.class)
                    .get("development").getAsBoolean());
            assertEquals(202, post(servlet, gson.toJson(Map.of("caseIds", new String[] {localId}))).status);
            assertEquals("ERROR", awaitRun(servlet).get("status").getAsString());
            try (var resource = getClass().getResourceAsStream("/ForecastSchedule.xml")) {
                Files.copy(resource, liveSchedule);
            }
            assertEquals(202, post(servlet, gson.toJson(Map.of("caseIds", new String[] {localId}))).status);
            state = awaitRun(servlet);
            assertEquals("COMPLETE", state.get("status").getAsString());
            assertEquals(0, state.get("requiredFailures").getAsInt());
        } finally {
            servlet.destroy();
        }
    }

    private JsonObject awaitRun(FitsTestsServlet servlet) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(90).toNanos();
        JsonObject state;
        do {
            state = gson.fromJson(get(servlet, "/status").text(), JsonObject.class);
            if (!state.get("status").getAsString().equals("RUNNING")) {
                return state;
            }
            Thread.sleep(25);
        } while (System.nanoTime() < deadline);
        throw new AssertionError("GUI test run timed out: " + state);
    }

    private Response get(FitsTestsServlet servlet, String path) throws Exception {
        Response response = new Response();
        servlet.doGet(request(path, ""), response.proxy());
        return response;
    }

    private Response post(FitsTestsServlet servlet, String body) throws Exception {
        Response response = new Response();
        servlet.doPost(request("/run", body), response.proxy());
        return response;
    }

    private HttpServletRequest request(String path, String body) {
        return proxy(HttpServletRequest.class, (method, args) -> {
            if (method.equals("getPathInfo")) {
                return path;
            }
            if (method.equals("getReader")) {
                return new BufferedReader(new StringReader(body));
            }
            return null;
        });
    }

    private interface Invocation {
        Object call(String method, Object[] args);
    }

    private static <T> T proxy(Class<T> type, Invocation invocation) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type},
                (object, method, args) -> invocation.call(method.getName(), args)));
    }

    private static class Response {
        private int status = 200;
        private final StringWriter text = new StringWriter();
        private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        HttpServletResponse proxy() {
            return FitsTestsServletTest.proxy(HttpServletResponse.class, (method, args) -> {
                if (method.equals("getWriter")) {
                    return new PrintWriter(text);
                }
                if (method.equals("getOutputStream")) {
                    return new ServletOutputStream() {
                        public void write(int value) { bytes.write(value); }
                        public boolean isReady() { return true; }
                        public void setWriteListener(WriteListener listener) { }
                    };
                }
                if (method.equals("setStatus") || method.equals("sendError")) {
                    status = (Integer) args[0];
                }
                return null;
            });
        }

        String text() { return text.toString(); }
        String bytes() { return bytes.toString(StandardCharsets.UTF_8); }
    }
}
