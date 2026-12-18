package org.immregistries.lonestar.core.api.impl;

import java.util.ArrayList;
import java.util.List;
import org.immregistries.lonestar.core.api.model.ForecastRecommendationInterface;
import org.immregistries.lonestar.core.api.model.ForecastResponseInterface;
import org.immregistries.lonestar.core.api.model.ForecastVaccinationInterface;

/* ForecastResponse
 * Collects recommendations and vaccination evaluations returned by the engine.
 */
public class ForecastResponse implements ForecastResponseInterface {
  private List<ForecastRecommendationInterface> recommendationList =
      new ArrayList<ForecastRecommendationInterface>();
  private String evaluationSchedule = "";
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

  /* Returns the evaluation schedule. */
  public String getEvaluationSchedule() {
    return evaluationSchedule;
  }

  /* Updates the evaluation schedule. */
  public void setEvaluationSchedule(String evaluationSchedule) {
    this.evaluationSchedule = evaluationSchedule;
  }

  /* Returns the recommendation list. */
  public List<ForecastRecommendationInterface> getRecommendationList() {
    return recommendationList;
  }

  /* Updates the recommendation list. */
  public void setRecommendationList(List<ForecastRecommendationInterface> recommendationList) {
    this.recommendationList = recommendationList;
  }

}
