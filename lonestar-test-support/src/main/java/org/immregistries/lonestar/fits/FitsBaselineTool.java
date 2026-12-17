package org.immregistries.lonestar.fits;

import com.google.gson.GsonBuilder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Deliberately regenerates the candidate FITS pass baseline after a full-suite
 * review.
 */
/******************************************************************************/
/* FitsBaselineTool.java                                                      */
/*                                                                            */
/* Runs FITS fixtures and writes a baseline of passing cases.                 */
/******************************************************************************/
public final class FitsBaselineTool {
    /**************************************************************************/
    /* Initializes fits baseline tool state from the supplied values.         */
    /**************************************************************************/
    private FitsBaselineTool() {
    }

    /**************************************************************************/
    /* Runs this command-line entry point using the supplied arguments.       */
    /**************************************************************************/
    public static void main(String[] args) throws Exception {
        if (args.length != 1 || !"--update".equals(args[0])) {
            throw new IllegalArgumentException("Usage: FitsBaselineTool --update");
        }
        List<FitsPassBaseline.CaseIdentity> passing = new ArrayList<FitsPassBaseline.CaseIdentity>();
        Path root = repositoryRoot();
        List<FitsTestCase> fixtures = FitsFixtures.loadAll(
                root.resolve("lonestar-test-support/src/test/resources/fits"));
        if (fixtures.isEmpty()) {
            throw new IllegalStateException("No frozen FITS fixtures found");
        }
        for (FitsTestCase fixture : fixtures) {
            try {
                FitsComparison.assertMatches(fixture, FitsEngineRunner.run(fixture));
                passing.add(FitsPassBaseline.CaseIdentity.from(fixture));
            } catch (Exception exception) {
                // A candidate baseline intentionally includes only cases that currently pass.
            } catch (AssertionError error) {
                // Outcome mismatches remain outside the required regression gate until
                // reviewed.
            }
        }
        Collections.sort(passing);
        FitsPassBaseline baseline = new FitsPassBaseline();
        baseline.setRequiredPassingCases(passing);
        Path output = root.resolve("lonestar-test-support/src/test/resources/fits/pass-baseline.json");
        Files.write(output, new GsonBuilder().setPrettyPrinting().create().toJson(baseline)
                .getBytes(StandardCharsets.UTF_8));
        System.out.println("Wrote " + passing.size() + " required passing FITS cases to " + output);
    }

    /**************************************************************************/
    /* Locates the repository root used by the tooling.                       */
    /**************************************************************************/
    private static Path repositoryRoot() {
        Path root = Paths.get("").toAbsolutePath();
        if (!Files.isDirectory(root.resolve("lonestar-core"))) {
            root = root.getParent();
        }
        if (root == null || !Files.isDirectory(root.resolve("lonestar-core"))) {
            throw new IllegalArgumentException("Run from the repository root or a direct module directory");
        }
        return root;
    }
}