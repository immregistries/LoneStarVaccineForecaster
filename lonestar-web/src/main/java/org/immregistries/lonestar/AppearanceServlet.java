package org.immregistries.lonestar;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.Map;

/* AppearanceServlet
 * Serves the shared appearance assets used by web pages and offline reports.
 */
public class AppearanceServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Map<String, String> ASSETS = Map.of(
            "/theme.css", "/lonestar-theme.css",
            "/theme.js", "/lonestar-theme.js",
            "/logo.png", "/bunker-logo.png",
            "/logo-dark.png", "/bunker-logo-dark.png");

    /* Writes head. */
    public static void writeHead(PrintWriter out, String contextPath) {
        out.println("<link rel=\"stylesheet\" href=\"" + contextPath + "/appearance/theme.css\">");
        out.println("<script src=\"" + contextPath + "/appearance/theme.js\"></script>");
    }

    /* Handles an HTTP GET request. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = request.getPathInfo();
        String resource = path == null ? null : ASSETS.get(path);
        if (resource == null) {
            response.sendError(404);
            return;
        }
        try (InputStream asset = getClass().getResourceAsStream(resource)) {
            if (asset == null) {
                response.sendError(404);
                return;
            }
            response.setContentType(path.endsWith(".png") ? "image/png" : path.endsWith(".css") ? "text/css;charset=UTF-8"
                    : "text/javascript;charset=UTF-8");
            response.setHeader("Cache-Control", "no-cache");
            asset.transferTo(response.getOutputStream());
        }
    }
}
