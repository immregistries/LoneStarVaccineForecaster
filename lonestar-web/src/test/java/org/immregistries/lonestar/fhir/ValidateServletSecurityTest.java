package org.immregistries.lonestar.fhir;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/* ValidateServletSecurityTest
 * Verifies submitted FHIR text cannot escape the validation form's textarea.
 */
class ValidateServletSecurityTest {
    /* Escapes malicious markup without reflecting executable HTML. */
    @Test
    void escapesSubmittedMarkup() throws Exception {
        String payload = "</textarea><script>alert('input')</script>";
        ServletContext context = proxy(ServletContext.class, (method, args) ->
                method.equals("getContextPath") ? "/lonestar" : null);
        ServletConfig config = proxy(ServletConfig.class, (method, args) ->
                method.equals("getServletContext") ? context : null);
        ValidateServlet servlet = new ValidateServlet();
        servlet.init(config);
        HttpServletRequest request = proxy(HttpServletRequest.class, (method, args) ->
                method.equals("getParameter") && "fhirContent".equals(args[0])
                        ? payload : null);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        HttpServletResponse response = proxy(HttpServletResponse.class, (method, args) ->
                method.equals("getOutputStream") ? new Output(bytes) : null);
        servlet.doGet(request, response);
        String html = bytes.toString(StandardCharsets.UTF_8);
        assertFalse(html.contains(payload));
        assertTrue(html.contains("&lt;/textarea&gt;&lt;script&gt;"));
    }

    /* Invocation
     * Describes the servlet methods needed by the focused test doubles.
     */
    private interface Invocation {
        /* Supplies a result for a named servlet method. */
        Object call(String name, Object[] arguments);
    }

    /* Creates a servlet test double with explicitly supplied behavior. */
    private <T> T proxy(Class<T> type, Invocation invocation) {
        return type.cast(Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {type}, (object, method, args) ->
                        invocation.call(method.getName(), args)));
    }

    /* Output
     * Captures synchronously rendered HTML for injection assertions.
     */
    private static final class Output extends ServletOutputStream {
        private final ByteArrayOutputStream bytes;

        /* Retains the test output buffer. */
        Output(ByteArrayOutputStream bytes) {
            this.bytes = bytes;
        }

        /* Records the next rendered byte. */
        public void write(int value) {
            bytes.write(value);
        }

        /* Reports that the in-memory output is ready. */
        public boolean isReady() {
            return true;
        }

        /* Ignores callbacks for this synchronous response. */
        public void setWriteListener(WriteListener listener) {
        }
    }
}
