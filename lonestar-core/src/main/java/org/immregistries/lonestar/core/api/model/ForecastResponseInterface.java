package org.immregistries.lonestar.core.api.model;

import java.util.List;

/**
 *
 * Represents the response returned by the forecaster for a single patient
 * forecast.
 *
 * @author Nathan Bunker
 */
/* ForecastResponseInterface
 * Defines the contract for forecast response data and operations.
 */
public interface ForecastResponseInterface {
  /* A human readable description of the evaluation schedule used. */
  public String getEvaluationSchedule();

  /* The CDC assigned MVX code for the manufacturer. */
  public void setEvaluationSchedule(String evaluationSchedule);

  /* A list of recommendations, one for each antigen. */
  public List<ForecastRecommendationInterface> getRecommendationList();

  /* A list of recommendations, one for each vaccination. */
  public void setRecommendationList(List<ForecastRecommendationInterface> recommendationList);

  /* List of vaccinations the patient has received. */
  public List<ForecastVaccinationInterface> getVaccinationList();

  /* List of vaccinations the patient has received. */
  public void setVaccinationList(List<ForecastVaccinationInterface> forecastVaccinationList);
}
