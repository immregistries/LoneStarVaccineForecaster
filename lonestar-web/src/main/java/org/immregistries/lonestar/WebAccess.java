package org.immregistries.lonestar;

import jakarta.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.URI;
import java.util.Set;

/* WebAccess
 * Restricts maintenance requests and rejects cross-origin browser access.
 */
public final class WebAccess {
    private static final Set<String> LOCAL_HOSTS =
            Set.of("localhost", "127.0.0.1", "::1", "[::1]");

    /* Prevents construction of this access utility. */
    private WebAccess() {
    }

    /* Verifies both the socket address and Host for local maintenance
     * access. */
    public static boolean isLocal(HttpServletRequest request) {
        try {
            return request.getServletContext() != null
                    && "true".equals(request.getServletContext()
                            .getInitParameter("localDevelopment"))
                    && request.getRemoteAddr() != null
                    && InetAddress.getByName(request.getRemoteAddr()).isLoopbackAddress()
                    && LOCAL_HOSTS.contains(request.getServerName())
                    && sameOrigin(request);
        } catch (Exception invalid) {
            return false;
        }
    }

    /* Allows local testing or a container-authenticated tester on its
     * origin. */
    public static boolean mayTest(HttpServletRequest request) {
        return isLocal(request)
                || (request.isUserInRole("lonestar-tester") && sameOrigin(request));
    }

    /* Rejects cross-site browser requests and mismatched Origin headers. */
    private static boolean sameOrigin(HttpServletRequest request) {
        if ("cross-site".equals(request.getHeader("Sec-Fetch-Site"))) {
            return false;
        }
        String origin = request.getHeader("Origin");
        if (origin == null) {
            return true;
        }
        try {
            URI uri = URI.create(origin);
            int port = uri.getPort() == -1
                    ? ("https".equals(uri.getScheme()) ? 443 : 80) : uri.getPort();
            return uri.getUserInfo() == null && uri.getQuery() == null
                    && uri.getFragment() == null
                    && (uri.getPath() == null || uri.getPath().isEmpty())
                    && request.getScheme().equals(uri.getScheme())
                    && request.getServerName().equalsIgnoreCase(uri.getHost())
                    && request.getServerPort() == port;
        } catch (Exception invalid) {
            return false;
        }
    }
}
