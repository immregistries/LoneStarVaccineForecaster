package org.immregistries.lonestar;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.ReadListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/* RequestSecurityFilter
 * Bounds incoming bodies and restricts interactive maintenance endpoints.
 */
public final class RequestSecurityFilter implements Filter {
    static final int MAX_BODY_BYTES = 1_048_576;
    private static final Set<String> MAINTENANCE = Set.of(
            "/fits-tests", "/fhirValidate", "/fhirTest", "/step", "/fv/step");

    /* Applies access, response-header, and body-size protections. */
    @Override
    public void doFilter(ServletRequest input, ServletResponse output, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) input;
        HttpServletResponse response = (HttpServletResponse) output;
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("Referrer-Policy", "same-origin");
        response.setHeader("Content-Security-Policy", "object-src 'none'; "
                + "base-uri 'self'; frame-ancestors 'none'; form-action 'self'");
        String path = request.getServletPath();
        boolean maintenance = MAINTENANCE.stream()
                .anyMatch(prefix -> path.equals(prefix) || path.startsWith(prefix + "/"));
        if (maintenance && !WebAccess.mayTest(request)) {
            response.sendError(403, "Maintenance access is restricted");
            return;
        }
        if (request.getContentLengthLong() > MAX_BODY_BYTES) {
            response.sendError(413, "Request body exceeds one MiB");
            return;
        }
        String type = request.getContentType();
        if (type != null && type.startsWith("application/x-www-form-urlencoded")
                && request.getContentLengthLong() < 0
                && !Set.of("GET", "HEAD").contains(request.getMethod())) {
            response.sendError(411, "Form submissions require Content-Length");
            return;
        }
        if (path.startsWith("/fhir") || path.equals("/forecast") || maintenance) {
            response.setHeader("Cache-Control", "no-store");
        }
        chain.doFilter(new BoundedRequest(request), response);
    }

    /* BoundedRequest
     * Routes servlet readers through the same bounded request stream.
     */
    private static final class BoundedRequest extends HttpServletRequestWrapper {
        private ServletInputStream stream;

        /* Wraps the incoming request without changing its parsed parameters. */
        BoundedRequest(HttpServletRequest request) {
            super(request);
        }

        /* Returns a bounded view of the request's raw body. */
        @Override
        public ServletInputStream getInputStream() throws IOException {
            if (stream == null) {
                stream = new BoundedStream(super.getInputStream());
            }
            return stream;
        }

        /* Decodes request text while retaining the byte limit. */
        @Override
        public BufferedReader getReader() throws IOException {
            String encoding = getCharacterEncoding();
            return new BufferedReader(new InputStreamReader(getInputStream(),
                    encoding == null ? StandardCharsets.UTF_8.name() : encoding));
        }
    }

    /* BoundedStream
     * Stops streaming request bodies when the byte budget is exceeded.
     */
    private static final class BoundedStream extends ServletInputStream {
        private final ServletInputStream source;
        private int consumed;

        /* Retains the original servlet stream for bounded reads. */
        BoundedStream(ServletInputStream source) {
            this.source = source;
        }

        /* Reads a byte and rejects bodies beyond the configured limit. */
        @Override
        public int read() throws IOException {
            int value = source.read();
            if (value != -1 && ++consumed > MAX_BODY_BYTES) {
                throw new IOException("Request body exceeds one MiB");
            }
            return value;
        }

        /* Reads a bounded block without allocating from the declared length. */
        @Override
        public int read(byte[] bytes, int offset, int length) throws IOException {
            if (length == 0) {
                return 0;
            }
            int count = source.read(bytes, offset,
                    Math.min(length, MAX_BODY_BYTES - consumed + 1));
            if (count > 0 && (consumed += count) > MAX_BODY_BYTES) {
                throw new IOException("Request body exceeds one MiB");
            }
            return count;
        }

        /* Reports whether the underlying body has been consumed. */
        @Override
        public boolean isFinished() {
            return source.isFinished();
        }

        /* Reports the underlying stream's readiness. */
        @Override
        public boolean isReady() {
            return source.isReady();
        }

        /* Delegates asynchronous stream notifications to the container. */
        @Override
        public void setReadListener(ReadListener listener) {
            source.setReadListener(listener);
        }
    }
}
