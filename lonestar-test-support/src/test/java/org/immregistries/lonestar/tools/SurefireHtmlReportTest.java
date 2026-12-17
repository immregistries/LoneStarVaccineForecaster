package org.immregistries.lonestar.tools;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/******************************************************************************/
/* SurefireHtmlReportTest.java                                                */
/*                                                                            */
/* Checks local report generation, outcome handling, and XML text escaping.  */
/******************************************************************************/
class SurefireHtmlReportTest {
    @TempDir Path temporary;

    /**************************************************************************/
    /* Checks every outcome and preserves diagnostics as escaped text.       */
    /**************************************************************************/
    @Test
    void rendersOutcomesAndEscapesXmlText() throws Exception {
        Files.writeString(temporary.resolve("TEST-example.xml"), """
                <testsuites><testsuite name="FITS &amp; regression">
                <testcase name="pass" time="0.1"/>
                <testcase name="dose &lt;script&gt;" time="0.2">
                <failure message="expected &quot;date&quot; &amp; status">trace &lt;script&gt;alert(1)&lt;/script&gt;</failure>
                </testcase><testcase name="unsupported CVX"><error message="mapping missing">stack trace</error></testcase>
                <testcase name="skip"><skipped message="not enabled"/></testcase>
                </testsuite></testsuites>
                """);
        assertEquals(0, generate());
        String html = Files.readString(temporary.resolve("report.html"));
        for (String status : new String[] {"passed", "failed", "error", "skipped"}) {
            assertTrue(html.contains("data-status=\"" + status + "\""));
            assertTrue(html.contains(status + "<strong>1</strong>"));
        }
        assertTrue(html.contains("Total<strong>4</strong>"));
        assertTrue(html.contains("trace &lt;script&gt;alert(1)&lt;/script&gt;"));
        assertTrue(html.contains("expected &quot;date&quot; &amp; status"));
        assertFalse(html.contains("<script>alert(1)</script>"));
        assertFalse(html.contains("<script src="));
        assertFalse(html.contains("<link "));
    }

    /**************************************************************************/
    /* Rejects an empty input directory instead of reporting a passing run.  */
    /**************************************************************************/
    @Test
    void rejectsMissingResults() throws Exception {
        assertNotEquals(0, generate());
        assertFalse(Files.exists(temporary.resolve("report.html")));
    }

    /**************************************************************************/
    /* Rejects external entity declarations in supplied report XML.          */
    /**************************************************************************/
    @Test
    void rejectsExternalEntities() throws Exception {
        Files.writeString(temporary.resolve("TEST-unsafe.xml"), """
                <!DOCTYPE testsuite [<!ENTITY external SYSTEM "file:///nonexistent">]>
                <testsuite name="unsafe"><testcase name="&external;"/></testsuite>
                """);
        assertNotEquals(0, generate());
        assertFalse(Files.exists(temporary.resolve("report.html")));
    }

    /**************************************************************************/
    /* Runs the standalone generator using the same JDK as the Maven tests.  */
    /**************************************************************************/
    private int generate() throws Exception {
        Path tool = Path.of("../tools/SurefireHtmlReport.java").toAbsolutePath().normalize();
        Path javaExecutable = Path.of(System.getProperty("java.home"), "bin", "java");
        Process process = new ProcessBuilder(javaExecutable.toString(), tool.toString(),
                temporary.resolve("report.html").toString(), temporary.toString())
                .redirectErrorStream(true).redirectOutput(temporary.resolve("command.log").toFile()).start();
        if (!process.waitFor(30, java.util.concurrent.TimeUnit.SECONDS)) {
            process.destroyForcibly();
            fail("Report generator timed out");
        }
        return process.exitValue();
    }
}
