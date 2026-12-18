package org.immregistries.lonestar;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.ServletContext;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;

/* WebAccessTest
 * Checks maintenance access, DNS rebinding, and browser origin isolation.
 */
class WebAccessTest {
    /* Denies production loopback requests without explicit development mode. */
    @Test
    void doesNotTrustProductionProxySockets() {
        HttpServletRequest request = request("127.0.0.1", "127.0.0.1", null, false, false);
        assertFalse(WebAccess.isLocal(request));
        assertFalse(WebAccess.mayTest(request));
    }
    /* Allows ordinary local requests with no Origin or the exact origin. */
    @Test
    void permitsLocalAccess() {
        assertTrue(WebAccess.isLocal(request("127.0.0.1", "127.0.0.1", null, false)));
        assertTrue(WebAccess.isLocal(request("127.0.0.1", "127.0.0.1",
                "http://127.0.0.1:8081", false)));
    }

    /* Denies remote sockets, hostile Host headers, and cross-origin
     * requests. */
    @Test
    void rejectsUntrustedRequests() {
        assertFalse(WebAccess.mayTest(request("192.0.2.1", "server", null, false)));
        assertFalse(WebAccess.isLocal(request("127.0.0.1", "attacker.invalid", null, false)));
        assertFalse(WebAccess.isLocal(request("127.0.0.1", "127.0.0.1",
                "https://attacker.invalid", false)));
        assertFalse(WebAccess.isLocal(request("127.0.0.1", "127.0.0.1", "null", false)));
    }

    /* Requires a container role for remote testing while keeping editing
     * local. */
    @Test
    void permitsAuthorizedRemoteTesting() {
        HttpServletRequest request = request("192.0.2.1", "server", null, true);
        assertTrue(WebAccess.mayTest(request));
        assertFalse(WebAccess.isLocal(request));
    }

    /* Builds a request with explicit network, host, origin, and role values. */
    private HttpServletRequest request(String address, String host, String origin,
            boolean tester) {
        return request(address, host, origin, tester, true);
    }

    /* Builds a request with an explicit development-mode configuration. */
    private HttpServletRequest request(String address, String host, String origin,
            boolean tester, boolean development) {
        ServletContext context = (ServletContext) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] {ServletContext.class},
                (proxy, method, args) -> method.getName().equals("getInitParameter")
                        && "localDevelopment".equals(args[0]) && development ? "true" : null);
        return (HttpServletRequest) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {HttpServletRequest.class}, (proxy, method, args) -> {
                    return switch (method.getName()) {
                        case "getServletContext" -> context;
                        case "getRemoteAddr" -> address;
                        case "getServerName" -> host;
                        case "getServerPort" -> 8081;
                        case "getScheme" -> "http";
                        case "getHeader" -> "Origin".equals(args[0]) ? origin : null;
                        case "isUserInRole" -> tester;
                        default -> null;
                    };
                });
    }
}
