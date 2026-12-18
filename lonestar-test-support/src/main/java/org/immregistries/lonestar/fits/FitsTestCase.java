package org.immregistries.lonestar.fits;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/* FitsTestCase
 * A frozen FITS case, independent of NIST client classes and safe for offline
 * tests. Represents patient history and expected forecasts from a FITS
 * fixture.
 */
public class FitsTestCase {
    private String uid;
    private String testPlanId;
    private String testPlanName;
    private String groupName;
    private String title;
    private String patientSex;
    private String birthDate;
    private String evalDate;
    private List<Vaccination> vaccinations = new ArrayList<Vaccination>();
    private List<ExpectedForecast> expectedForecasts = new ArrayList<ExpectedForecast>();
    private List<Map<String, String>> observations = new ArrayList<>();
    private Map<String, Object> source;
    private String unsupportedReason;

    /* Returns the observations. */
    public List<Map<String, String>> getObservations() {
        return observations;
    }

    /* Returns the source. */
    public Map<String, Object> getSource() {
        return source;
    }

    /* Returns the unsupported reason. */
    public String getUnsupportedReason() {
        return unsupportedReason;
    }

    /* Returns the uid. */
    public String getUid() {
        return uid;
    }

    /* Returns the test plan id. */
    public String getTestPlanId() {
        return testPlanId;
    }

    /* Returns the test plan name. */
    public String getTestPlanName() {
        return testPlanName;
    }

    /* Returns the group name. */
    public String getGroupName() {
        return groupName;
    }

    /* Returns the title. */
    public String getTitle() {
        return title;
    }

    /* Returns the patient sex. */
    public String getPatientSex() {
        return patientSex;
    }

    /* Returns the birth date. */
    public String getBirthDate() {
        return birthDate;
    }

    /* Returns the eval date. */
    public String getEvalDate() {
        return evalDate;
    }

    /* Returns the vaccinations. */
    public List<Vaccination> getVaccinations() {
        return vaccinations;
    }

    /* Returns the expected forecasts. */
    public List<ExpectedForecast> getExpectedForecasts() {
        return expectedForecasts;
    }

    /* Returns the human-readable name for this value. */
    public String displayName() {
        return (groupName == null ? "" : groupName) + " " + uid + " "
                + (title == null ? "" : title);
    }

    /* Vaccination
     * Stores a vaccine code and administration date from a FITS fixture.
     */
    public static class Vaccination {
        private String id;
        private String date;
        private String cvx;
        private String mvx;
        private String doseCondition;
        private List<Map<String, String>> expectedEvaluations = new ArrayList<>();

        /* Returns the expected evaluations. */
        public List<Map<String, String>> getExpectedEvaluations() {
            return expectedEvaluations;
        }

        /* Returns the id. */
        public String getId() {
            return id;
        }

        /* Returns the date. */
        public String getDate() {
            return date;
        }

        /* Returns the cvx. */
        public String getCvx() {
            return cvx;
        }

        /* Returns the mvx. */
        public String getMvx() {
            return mvx;
        }

        /* Returns the dose condition. */
        public String getDoseCondition() {
            return doseCondition;
        }
    }

    /*
     * ExpectedForecast
     * Stores the recommendation status and dates expected by a FITS fixture.
     */
    public static class ExpectedForecast {
        private String vaccineCvx;
        private String forecastName;
        private String serieStatus;
        private String earliestDate;
        private String recommendedDate;
        private String pastDueDate;
        private String doseNumber;

        /* Returns the past due date. */
        public String getPastDueDate() {
            return pastDueDate;
        }

        /* Returns the dose number. */
        public String getDoseNumber() {
            return doseNumber;
        }

        /* Returns the vaccine cvx. */
        public String getVaccineCvx() {
            return vaccineCvx;
        }

        /* Returns the forecast name. */
        public String getForecastName() {
            return forecastName;
        }

        /* Returns the serie status. */
        public String getSerieStatus() {
            return serieStatus;
        }

        /* Returns the earliest date. */
        public String getEarliestDate() {
            return earliestDate;
        }

        /* Returns the recommended date. */
        public String getRecommendedDate() {
            return recommendedDate;
        }
    }
}
