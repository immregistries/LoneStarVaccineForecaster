package org.immregistries.lonestar;

/* WebOutput
 * Encodes untrusted text for HTML text nodes and quoted attributes.
 */
public final class WebOutput {
    /* Prevents construction of this encoding utility. */
    private WebOutput() {
    }

    /* Escapes HTML delimiters without interpreting input as markup. */
    public static String html(String value) {
        return value == null ? "" : value.replace("&", "&amp;")
                .replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
