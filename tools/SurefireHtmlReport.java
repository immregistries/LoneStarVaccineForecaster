import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/******************************************************************************/
/* SurefireHtmlReport.java                                                    */
/*                                                                            */
/* Converts saved Maven XML test results into a standalone local HTML report. */
/******************************************************************************/
public final class SurefireHtmlReport {
    private record Case(String suite, String name, String status, String seconds, String details) {}

    /**************************************************************************/
    /* Generates HTML from saved XML without rerunning tests. Accepts an      */
    /* output path followed by optional Surefire report directories.         */
    /**************************************************************************/
    public static void main(String[] args) throws Exception {
        Path output = Path.of(args.length == 0 ? "target/test-report/index.html" : args[0]);
        List<Path> directories = new ArrayList<>();
        if (args.length > 1) {
            for (int i = 1; i < args.length; i++) directories.add(Path.of(args[i]));
        } else {
            for (String module : List.of("lonestar-core", "lonestar-test-support", "lonestar-web"))
                directories.add(Path.of(module, "target", "surefire-reports"));
        }
        List<Path> files = new ArrayList<>();
        for (Path directory : directories) {
            if (!Files.isDirectory(directory)) {
                if (args.length > 1) throw new IOException("Report directory not found: " + directory);
                continue;
            }
            try (var paths = Files.list(directory)) {
                paths.filter(p -> p.getFileName().toString().startsWith("TEST-")
                        && p.getFileName().toString().endsWith(".xml")).forEach(files::add);
            }
        }
        files = files.stream().distinct().sorted(Comparator.comparing(Path::toString)).toList();
        if (files.isEmpty()) throw new IOException("No TEST-*.xml files found. Run Maven tests first.");
        List<Case> cases = new ArrayList<>();
        StringBuilder sources = new StringBuilder();
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        for (Path file : files) {
            var document = factory.newDocumentBuilder().parse(file.toFile());
            sources.append("<li>").append(escape(file.toString())).append(" — ")
                    .append(escape(Files.getLastModifiedTime(file).toString())).append("</li>");
            var suites = document.getElementsByTagName("testsuite");
            for (int i = 0; i < suites.getLength(); i++) {
                Element suite = (Element) suites.item(i);
                for (Node node = suite.getFirstChild(); node != null; node = node.getNextSibling()) {
                    if (!(node instanceof Element test) || !test.getTagName().equals("testcase")) continue;
                    String status = "passed";
                    StringBuilder details = new StringBuilder();
                    for (Node child = test.getFirstChild(); child != null; child = child.getNextSibling()) {
                        if (!(child instanceof Element detail)) continue;
                        String tag = detail.getTagName();
                        if (tag.equals("error")) status = "error";
                        else if (tag.equals("failure") && !status.equals("error")) status = "failed";
                        else if (tag.equals("skipped") && status.equals("passed")) status = "skipped";
                        if (List.of("error", "failure", "skipped", "system-out", "system-err").contains(tag))
                            details.append(tag).append(": ").append(detail.getAttribute("message"))
                                    .append('\n').append(detail.getTextContent()).append('\n');
                    }
                    cases.add(new Case(suite.getAttribute("name"), test.getAttribute("name"), status,
                            test.getAttribute("time"), details.toString()));
                }
            }
        }
        Files.createDirectories(output.toAbsolutePath().getParent());
        Files.writeString(output, render(cases, sources.toString()), StandardCharsets.UTF_8);
        System.out.println("Wrote " + cases.size() + " test results from " + files.size() + " XML files to "
                + output.toAbsolutePath());
    }

    /**************************************************************************/
    /* Builds result totals, searchable rows, and expandable diagnostics.     */
    /**************************************************************************/
    private static String render(List<Case> cases, String sources) {
        StringBuilder html = new StringBuilder("""
                <!doctype html><html lang="en"><head><meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>Lone Star — Test results</title><style>
                *{box-sizing:border-box}body{margin:0;background:#f4f6fa;color:#182536;
                font:16px/1.5 system-ui,sans-serif}main{max-width:1400px;margin:auto;padding:32px}
                h1{margin:0}p{color:#526173}.cards{display:flex;gap:12px;flex-wrap:wrap}
                .card{background:white;padding:16px 24px;border:1px solid #dce2eb;border-radius:8px}
                .card strong{display:block;font-size:28px}.controls{display:flex;gap:12px;margin:24px 0 8px;
                flex-wrap:wrap}input,select{font:inherit;padding:10px;border:1px solid #a8b5c6;border-radius:6px}
                input{flex:1;min-width:200px}.table{overflow:auto;background:white;border:1px solid #dce2eb;
                border-radius:8px}table{border-collapse:collapse;width:100%;text-align:left}
                th,td{padding:12px;border-bottom:1px solid #e4e9f0;vertical-align:top}th{background:#eaf0f7}
                td:first-child{min-width:110px}.passed{color:#176738}.failed,.error{color:#ad2534}
                .skipped{color:#735c17}summary{cursor:pointer}pre{white-space:pre-wrap;overflow-wrap:anywhere;
                font-size:13px;max-height:420px;overflow:auto;background:#f4f6fa;padding:12px}
                .suite{font-size:13px;color:#526173;overflow-wrap:anywhere}.name{overflow-wrap:anywhere}
                footer{margin-top:24px;font-size:13px;overflow-wrap:anywhere}
                @media(max-width:600px){main{padding:16px}th,td{padding:8px}}
                </style></head><body><main><h1>Lone Star test results</h1>
                <p>Snapshot of saved Maven XML results. Only reported cases are included;
                passing results reflect the assertions performed by each test.</p><div class="cards">
                """);
        html.append("<div class=\"card\">Total<strong>").append(cases.size()).append("</strong></div>");
        for (String status : List.of("passed", "failed", "error", "skipped")) {
            long count = cases.stream().filter(c -> c.status().equals(status)).count();
            html.append("<div class=\"card ").append(status).append("\">").append(status)
                    .append("<strong>").append(count).append("</strong></div>");
        }
        html.append("""
                </div><div class="controls"><input id="search" type="search" aria-label="Search tests"
                placeholder="Search case names, suites, or diagnostics">
                <select id="status" aria-label="Filter by result"><option value="">All results</option>
                <option>passed</option><option>failed</option><option>error</option><option>skipped</option>
                </select></div><p id="visible" aria-live="polite"></p><div class="table"><table>
                <thead><tr><th scope="col">Result</th><th scope="col">Test case</th>
                <th scope="col">Seconds</th><th scope="col">Details</th></tr></thead><tbody>
                """);
        for (Case test : cases) {
            html.append("<tr data-status=\"").append(test.status()).append("\"><td class=\"")
                    .append(test.status()).append("\">").append(test.status()).append("</td><td><div class=\"name\">")
                    .append(escape(test.name())).append("</div><div class=\"suite\">")
                    .append(escape(test.suite())).append("</div></td><td>").append(escape(test.seconds()))
                    .append("</td><td>");
            if (!test.details().isBlank()) html.append("<details><summary>View diagnostics</summary><pre>")
                    .append(escape(test.details())).append("</pre></details>");
            else html.append("—");
            html.append("</td></tr>\n");
        }
        html.append("</tbody></table></div><footer><details><summary>Source XML files and modification times</summary><ul>")
                .append(sources).append("</ul></details><p>Generated ")
                .append(escape(java.time.Instant.now().toString())).append("</p></footer>");
        html.append("""
                <script>
                const rows=Array.from(document.querySelectorAll('tbody tr'));
                const search=document.querySelector('#search'),status=document.querySelector('#status');
                function filter(){const query=search.value.toLowerCase();let count=0;
                for(const row of rows){row.hidden=!!((status.value&&row.dataset.status!==status.value)
                ||!row.textContent.toLowerCase().includes(query));if(!row.hidden)count++;}
                document.querySelector('#visible').textContent=`Showing ${count} of ${rows.length} cases`;}
                search.addEventListener('input',filter);status.addEventListener('change',filter);filter();
                </script></main></body></html>
                """);
        return html.toString();
    }

    /**************************************************************************/
    /* Escapes XML-derived text before inserting it into the HTML document.   */
    /**************************************************************************/
    private static String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
