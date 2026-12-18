package org.immregistries.lonestar.core.api.model;

import java.util.Date;
import java.util.List;

/**
 *
 * Represents the request for a single patient forecast.
 *
 * @author Nathan Bunker
 */
/* ForecastRequestInterface
 * Defines the contract for forecast request data and operations.
 */
public interface ForecastRequestInterface {

  /* List of vaccinations the patient has received. */
  public List<ForecastVaccinationInterface> getVaccinationList();

  /* List of vaccinations the patient has received. */
  public void setVaccinationList(List<ForecastVaccinationInterface> forecastVaccinationList);

  /* The schedule being requested. Optional. */
  public String getEvaluationSchedule();

  /* The schedule being requested. Optional. */
  public void setEvaluationSchedule(String evaluationSchedule);

  /* The date the evaluation and forecast should be run for. Optional. */
  public Date getEvaluationDate();

  /* The date the evaluation and forecast should be run for. Optional. */
  public void setEvaluationDate(Date forecastEvaluationDate);

  /* The patient for which this vaccination forecast is being generated.
   * Required. */
  public ForecastPatientInterface getPatient();

  /* The patient for which this vaccination forecast is being generated.
   * Required. */
  public void setPatient(ForecastPatientInterface forecastPatient);

}
