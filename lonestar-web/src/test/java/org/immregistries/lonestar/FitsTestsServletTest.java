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

/* FitsTestsServletTest
 * Verifies fits tests servlet behavior.
 */
class FitsTestsServletTest {
    private final Gson gson = new Gson();
    private String token;
    private ServletContext requestContext;
    @TempDir
    Path directory;

    /* Performs the runs cases through gui endpoints and serves report
     * operation. */
    @Test
    @Timeout(120)
    void runsCasesThroughGuiEndpointsAndServesReport() throws Exception {
        AtomicReference<String> schedulePath = new AtomicReference<>();
        ServletContext context = proxy(ServletContext.class, (method, args) -> {
            if (method.equals("getInitParameter")) {
                return "localDevelopment".equals(args[0]) ? "true" : schedulePath.get();
            }
            if (method.equals("getAttribute")) {
                return directory.toFile();
            }
            return null;
        });
        requestContext = context;
        ServletConfig config = proxy(ServletConfig.class,
                (method, args) -> method.equals("getServletContext") ? context : null);
        FitsTestsServlet servlet = new FitsTestsServlet();
        servlet.init(config);
        try {
            assertEquals(409, get(servlet, "/report").status);
            JsonArray cases = gson.fromJson(get(servlet, "/cases").text(), JsonArray.class);
            token = gson.fromJson(get(servlet, "/status").text(), JsonObject.class)
                    .get("runToken").getAsString();
            String validToken = token;
            token = "invalid";
            assertEquals(403, post(servlet, "{}").status);
            token = validToken;
            assertEquals(413, post(servlet, " ".repeat(1_048_577)).status);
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
            // A subsequent selected-case run replaces the previous report and
            // honors strict mode.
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
            // Development runs reread disk on each run and never fall back to
            // stale XML.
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

    /* Performs the await run operation. */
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

    /* Performs the get operation. */
    private Response get(FitsTestsServlet servlet, String path) throws Exception {
        Response response = new Response();
        servlet.doGet(request(path, ""), response.proxy());
        return response;
    }

    /* Performs the post operation. */
    private Response post(FitsTestsServlet servlet, String body) throws Exception {
        Response response = new Response();
        servlet.doPost(request("/run", body), response.proxy());
        return response;
    }

    /* Performs the request operation. */
    private HttpServletRequest request(String path, String body) {
        return proxy(HttpServletRequest.class, (method, args) -> {
            if (method.equals("getPathInfo")) {
                return path;
            }
            if (method.equals("getReader")) {
                return new BufferedReader(new StringReader(body));
            }
            if (method.equals("getRemoteAddr") || method.equals("getServerName")) {
                return "127.0.0.1";
            }
            if (method.equals("getServletContext")) {
                return requestContext;
            }
            if (method.equals("getHeader")) {
                return "X-LoneStar-Token".equals(args[0]) ? token : null;
            }
            if (method.equals("isUserInRole")) {
                return false;
            }
            return null;
        });
    }

    /* Invocation
     * Defines the invocation contract.
     */
    private interface Invocation {
        /* Performs the call operation. */
        Object call(String method, Object[] args);
    }

    /* Performs the proxy operation. */
    private static <T> T proxy(Class<T> type, Invocation invocation) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type},
                (object, method, args) -> invocation.call(method.getName(), args)));
    }

    /* Response
     * Represents response data and operations.
     */
    private static class Response {
        private int status = 200;
        private final StringWriter text = new StringWriter();
        private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        /* Performs the proxy operation. */
        HttpServletResponse proxy() {
            return FitsTestsServletTest.proxy(HttpServletResponse.class, (method, args) -> {
                if (method.equals("getWriter")) {
                    return new PrintWriter(text);
                }
                if (method.equals("getOutputStream")) {
                    return new ServletOutputStream() {
                        /* Performs the write operation. */
                        public void write(int value) { bytes.write(value); }
                        /* Checks whether ready. */
                        public boolean isReady() { return true; }
                        /* Updates the write listener. */
                        public void setWriteListener(WriteListener listener) { }
                    };
                }
                if (method.equals("setStatus") || method.equals("sendError")) {
                    status = (Integer) args[0];
                }
                return null;
            });
        }

        /* Performs the text operation. */
        String text() { return text.toString(); }
        /* Performs the bytes operation. */
        String bytes() { return bytes.toString(StandardCharsets.UTF_8); }
    }
}
