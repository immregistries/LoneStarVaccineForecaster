package org.immregistries.lonestar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/* RequestSecurityFilterTest
 * Checks declared and streamed request limits and maintenance isolation.
 */
class RequestSecurityFilterTest {
    /* Rejects oversized declared bodies without invoking the endpoint. */
    @Test
    void rejectsOversizedBodies() throws Exception {
        AtomicBoolean invoked = new AtomicBoolean();
        AtomicInteger status = new AtomicInteger(200);
        new RequestSecurityFilter().doFilter(request("/forecast", 1_048_577, 0),
                response(status), (input, output) -> invoked.set(true));
        assertFalse(invoked.get());
        assertEquals(413, status.get());
    }

    /* Stops an unknown-length body after the bounded stream is exhausted. */
    @Test
    void boundsStreamingBodies() throws Exception {
        AtomicInteger status = new AtomicInteger(200);
        assertThrows(IOException.class, () -> new RequestSecurityFilter().doFilter(
                request("/forecast", -1, 1_048_577), response(status),
                (input, output) -> input.getInputStream().readAllBytes()));
    }

    /* Allows an ordinary public forecast body through the same stream. */
    @Test
    void permitsForecastRequests() throws Exception {
        AtomicBoolean invoked = new AtomicBoolean();
        new RequestSecurityFilter().doFilter(request("/forecast", 10, 10),
                response(new AtomicInteger(200)), (input, output) -> {
                    assertEquals(10, input.getInputStream().readAllBytes().length);
                    invoked.set(true);
                });
        assertTrue(invoked.get());
    }

    /* Keeps maintenance endpoints inaccessible to anonymous remote clients. */
    @Test
    void rejectsAnonymousMaintenance() throws Exception {
        AtomicInteger status = new AtomicInteger(200);
        AtomicBoolean invoked = new AtomicBoolean();
        new RequestSecurityFilter().doFilter(request("/fhirValidate", 0, 0),
                response(status), (input, output) -> invoked.set(true));
        assertEquals(403, status.get());
        assertFalse(invoked.get());
    }

    /* Supplies a remote request with explicit body framing and payload
     * bytes. */
    private HttpServletRequest request(String path, long length, int actual) {
        ByteStream stream = new ByteStream(actual);
        return (HttpServletRequest) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {HttpServletRequest.class}, (proxy, method, args) -> {
                    return switch (method.getName()) {
                        case "getServletPath" -> path;
                        case "getContentLengthLong" -> length;
                        case "getContentType" -> "application/json";
                        case "getInputStream" -> stream;
                        case "getRemoteAddr" -> "192.0.2.1";
                        case "getServerName" -> "example.invalid";
                        case "isUserInRole" -> false;
                        default -> null;
                    };
                });
    }

    /* Captures response status without a servlet container. */
    private HttpServletResponse response(AtomicInteger status) {
        return (HttpServletResponse) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {HttpServletResponse.class}, (proxy, method, args) -> {
                    if (method.getName().equals("sendError")) {
                        status.set((Integer) args[0]);
                    }
                    return null;
                });
    }

    /* ByteStream
     * Supplies predictable request bytes for streaming-limit assertions.
     */
    private static final class ByteStream extends ServletInputStream {
        private final ByteArrayInputStream source;

        /* Creates an in-memory body of the requested size. */
        ByteStream(int size) {
            source = new ByteArrayInputStream(new byte[size]);
        }

        /* Reads the next byte from the test body. */
        public int read() {
            return source.read();
        }

        /* Reports whether the test body has been consumed. */
        public boolean isFinished() {
            return source.available() == 0;
        }

        /* Reports that the in-memory body is ready. */
        public boolean isReady() {
            return true;
        }

        /* Ignores notifications because these tests use synchronous reads. */
        public void setReadListener(ReadListener listener) {
        }
    }
}
