package org.immregistries.lonestar.core.api.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.immregistries.lonestar.core.api.model.ForecastPatientInterface;
import org.immregistries.lonestar.core.api.model.ForecastRequestInterface;
import org.immregistries.lonestar.core.api.model.ForecastVaccinationInterface;

/* ForecastRequest
 * Collects patient data, vaccinations, and options for a forecast invocation.
 */
public class ForecastRequest implements ForecastRequestInterface {
  private Date forecastEvaluationDate = null;
  private String evaluationSchedule = "";
  private ForecastPatientInterface forecastPatient = null;
  private List<ForecastVaccinationInterface> forecastVaccinationList =
      new ArrayList<ForecastVaccinationInterface>();

  /* Returns the vaccination list. */
  public List<ForecastVaccinationInterface> getVaccinationList() {
    return forecastVaccinationList;
  }

  /* Updates the vaccination list. */
  public void setVaccinationList(List<ForecastVaccinationInterface> forecastVaccinationList) {
    this.forecastVaccinationList = forecastVaccinationList;
  }

  /* Returns the patient. */
  public ForecastPatientInterface getPatient() {
    return forecastPatient;
  }

  /* Updates the patient. */
  public void setPatient(ForecastPatientInterface forecastPatient) {
    this.forecastPatient = forecastPatient;
  }

  /* Returns the evaluation schedule. */
  public String getEvaluationSchedule() {
    return evaluationSchedule;
  }

  /* Updates the evaluation schedule. */
  public void setEvaluationSchedule(String evaluationSchedule) {
    this.evaluationSchedule = evaluationSchedule;
  }

  /* Returns the evaluation date. */
  public Date getEvaluationDate() {
    return forecastEvaluationDate;
  }

  /* Updates the evaluation date. */
  public void setEvaluationDate(Date forecastEvaluationDate) {
    this.forecastEvaluationDate = forecastEvaluationDate;
  }

}
