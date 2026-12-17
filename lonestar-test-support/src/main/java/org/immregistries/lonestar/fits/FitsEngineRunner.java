package org.immregistries.lonestar.fits;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.immregistries.lonestar.core.DateTime;
import org.immregistries.lonestar.core.ImmunizationForecastDataBean;
import org.immregistries.lonestar.core.ImmunizationInterface;
import org.immregistries.lonestar.core.Trace;
import org.immregistries.lonestar.core.VaccinationDoseDataBean;
import org.immregistries.lonestar.core.api.impl.ForecastHandlerCore;
import org.immregistries.lonestar.core.api.impl.ForecastOptions;
import org.immregistries.lonestar.core.api.impl.VaccineForecastManager;
import org.immregistries.lonestar.core.model.Immunization;
import org.immregistries.lonestar.core.model.PatientRecordDataBean;

/******************************************************************************/
/* FitsEngineRunner.java                                                      */
/*                                                                            */
/* Converts frozen FITS cases into engine inputs and captures forecast        */
/* results.                                                                   */
/******************************************************************************/
public final class FitsEngineRunner {
    /**************************************************************************/
    /* Initializes fits engine runner state from the supplied values.         */
    /**************************************************************************/
    private FitsEngineRunner() {
    }

    /**************************************************************************/
    /* Executes the work assigned to this thread.                             */
    /**************************************************************************/
    public static Result run(FitsTestCase fixture) throws Exception {
        return run(fixture, null);
    }

    /** Runs against an isolated schedule without changing application configuration. */
    public static Result run(FitsTestCase fixture, String scheduleXml) throws Exception {
        if (fixture.getUnsupportedReason() != null) {
            throw new UnsupportedOperationException(fixture.getUnsupportedReason());
        }
        if (!fixture.getObservations().isEmpty()) {
            throw new UnsupportedOperationException("Patient observations require a CDC observation-to-engine adapter: "
                    + fixture.getObservations());
        }
        PatientRecordDataBean patient = new PatientRecordDataBean();
        patient.setDob(new DateTime(FitsDates.parse(fixture.getBirthDate())));
        patient.setSex(fixture.getPatientSex() == null ? "F" : fixture.getPatientSex());
        List<ImmunizationInterface> immunizations = new ArrayList<ImmunizationInterface>();
        ScheduleCvxIndex cvxIndex = ScheduleCvxIndex.getInstance();
        for (FitsTestCase.Vaccination source : fixture.getVaccinations()) {
            Immunization immunization = new Immunization();
            immunization.setVaccinationId(source.getId());
            immunization.setCvx(source.getCvx());
            immunization.setMvx(source.getMvx());
            immunization.setVaccineId(cvxIndex.vaccineId(source.getCvx()));
            immunization.setDateOfShot(FitsDates.parse(source.getDate()));
            immunization.setForceValid("F".equalsIgnoreCase(source.getDoseCondition()));
            immunization.setSubPotent("S".equalsIgnoreCase(source.getDoseCondition()));
            immunizations.add(immunization);
        }
        List<VaccinationDoseDataBean> evaluations = new ArrayList<VaccinationDoseDataBean>();
        List<ImmunizationForecastDataBean> recommendations = new ArrayList<ImmunizationForecastDataBean>();
        VaccineForecastManager manager = new VaccineForecastManager();
        if (scheduleXml != null) manager.setForecastScheduleText(scheduleXml);
        String scheduleName = new ForecastHandlerCore(manager).forecast(evaluations, patient,
                immunizations, new DateTime(FitsDates.parse(fixture.getEvalDate())),
                new HashMap<String, List<Trace>>(), recommendations, new ForecastOptions());
        ForecastHandlerCore.sort(recommendations);
        return new Result(scheduleName, recommendations, evaluations);
    }

    /**************************************************************************/
    /* FitsEngineRunner.java: Result                                          */
    /*                                                                        */
    /* Holds recommendations returned by a FITS engine invocation.            */
    /**************************************************************************/
    public static final class Result {
        private final String scheduleName;
        private final List<ImmunizationForecastDataBean> recommendations;
        private final List<VaccinationDoseDataBean> evaluations;

        /**********************************************************************/
        /* Initializes result state from the supplied values.                 */
        /**********************************************************************/
        Result(String scheduleName, List<ImmunizationForecastDataBean> recommendations,
                List<VaccinationDoseDataBean> evaluations) {
            this.scheduleName = scheduleName;
            this.recommendations = recommendations;
            this.evaluations = evaluations;
        }

        public String getScheduleName() {
            return scheduleName;
        }

        public List<ImmunizationForecastDataBean> getRecommendations() {
            return recommendations;
        }

        public List<VaccinationDoseDataBean> getEvaluations() {
            return evaluations;
        }
    }
}
