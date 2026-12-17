package org.immregistries.lonestar.fits;

import java.util.ArrayList;
import java.util.List;
import org.immregistries.lonestar.core.ImmunizationForecastDataBean;

/******************************************************************************/
/* FitsComparison.java                                                        */
/*                                                                            */
/* Compares engine recommendations with expected FITS status and dates.       */
/******************************************************************************/
public final class FitsComparison {
    /**************************************************************************/
    /* Initializes fits comparison state from the supplied values.            */
    /**************************************************************************/
    private FitsComparison() {
    }

    /**************************************************************************/
    /* Checks actual forecast output against the expected fixture values.     */
    /**************************************************************************/
    public static void assertMatches(FitsTestCase fixture, FitsEngineRunner.Result result) {
        List<String> differences = differences(fixture, result);
        if (!differences.isEmpty()) {
            throw new AssertionError(fixture.displayName() + ": " + String.join("; ", differences));
        }
    }

    public static List<String> differences(FitsTestCase fixture, FitsEngineRunner.Result result) {
        List<String> differences = new ArrayList<>();
        if (!"TCH-2018-08-24".equals(result.getScheduleName())) {
            throw new AssertionError(fixture.displayName() + ": unexpected schedule " + result.getScheduleName());
        }
        ScheduleCvxIndex cvxIndex;
        try {
            cvxIndex = ScheduleCvxIndex.getInstance();
        } catch (Exception exception) {
            throw new AssertionError(fixture.displayName() + ": unable to load schedule CVX index", exception);
        }
        for (FitsTestCase.ExpectedForecast expected : fixture.getExpectedForecasts()) {
            ImmunizationForecastDataBean actual = find(result, expected, cvxIndex);
            if (actual == null) {
                differences.add("No forecast matched CVX " + expected.getVaccineCvx());
                continue;
            }
            String prefix = "CVX " + expected.getVaccineCvx() + " ";
            compareField(differences, prefix + "status", normalizeStatus(expected.getSerieStatus()),
                    actual.getStatusDescriptionExternal());
            compareField(differences, prefix + "earliest", expected.getEarliestDate(), FitsDates.format(actual.getValid()));
            compareField(differences, prefix + "recommended", expected.getRecommendedDate(), FitsDates.format(actual.getDue()));
        }
        return differences;
    }

    /**************************************************************************/
    /* Finds a matching entry in the source data.                             */
    /**************************************************************************/
    private static ImmunizationForecastDataBean find(FitsEngineRunner.Result result,
            FitsTestCase.ExpectedForecast expected, ScheduleCvxIndex cvxIndex) {
        for (ImmunizationForecastDataBean recommendation : result.getRecommendations()) {
            String forecastName = recommendation.getForecastNameOriginal();
            if (expected.getForecastName() != null && (expected.getForecastName().equals(forecastName)
                    || expected.getForecastName().equals(recommendation.getForecastName()))) {
                return recommendation;
            }
            if (expected.getForecastName() == null
                    && cvxIndex.matchesForecast(expected.getVaccineCvx(), forecastName)) {
                return recommendation;
            }
        }
        return null;
    }

    /**************************************************************************/
    /* Normalizes status for this component.                                  */
    /**************************************************************************/
    private static String normalizeStatus(String status) {
        if (status == null) {
            return null;
        }
        if ("NOT_COMPLETE".equalsIgnoreCase(status)) {
            return "not complete";
        }
        if ("COMPLETE".equalsIgnoreCase(status)) {
            return "complete";
        }
        if ("CONTRAINDICATED".equalsIgnoreCase(status)) {
            return "contraindicated";
        }
        if ("AGED_OUT".equalsIgnoreCase(status)) {
            return "finished";
        }
        return status.replace('_', ' ');
    }

    /**************************************************************************/
    /* Checks one forecast field and reports a descriptive mismatch.          */
    /**************************************************************************/
    private static void compareField(List<String> differences, String field, String expected, String actual) {
        if (expected != null && !expected.equalsIgnoreCase(actual)) {
            differences.add(field + ": expected " + expected + ", actual " + actual);
        }
    }
}
