package org.immregistries.lonestar.core.api.model;

import java.util.Date;

/**
 *
 *
 * Represents a recommendation for a dose of vaccine.
 *
 * @author Nathan Bunker
 */
/* ForecastRecommendationInterface
 * Defines the contract for forecast recommendation data and operations.
 */
public interface ForecastRecommendationInterface {
  /* A human readable label for this recommendation (for example 'DTaP') */
  public String getDisplayLabel();

  /* A human readable label for this recommendation (for example 'DTaP') */
  public void setDisplayLabel(String displayLabel);

  /* The name of the antigen being forecast for. This name is more stable
   * than the display label. */
  public String getAntigenName();

  /* The name of the antigen being forecast for. This name is more stable
   * than the display label. */
  public void setAntigenName(String antigenName);

  /* A human readable description of how the result was obtained. */
  public String getEvaluationExplanation();

  /* A human readable description of how the result was obtained. */
  public void setEvaluationExplanation(String evaluationExplanation);

  /* The next dose number recommended. */
  public String getDoseNumber();

  /* The next dose number recommended. */
  public void setDoseNumber(String doseNumber);

  /* The earliest date the vaccination is recommended to be given. */
  public Date getDueDate();

  /* The earliest date the vaccination is recommended to be given. */
  public void setDueDate(Date dueDate);

  /* The date the vaccination could be given and be considered valid. */
  public Date getValidDate();

  /* The date the vaccination could be given and be considered valid. */
  public void setValidDate(Date validDate);

  /* The earliest date the vaccination would be considered overdue to have
   * been given. */
  public Date getOverdueDate();

  /* The earliest date the vaccination would be considered overdue to have
   * been given. */
  public void setOverdueDate(Date overdueDate);

  /* The date this vaccination should not longer be given or is not expected
   * to be given. */
  public Date getFinishedDate();

  /* The date this vaccination should not longer be given or is not expected
   * to be given. */
  public void setFinishedDate(Date finishedDate);

  /* A human readable status indicating whether a dose is due today or not. */
  public String getStatusDescription();

  /* A human readable status indicating whether a dose is due today or not. */
  public void setStatusDescription(String statusDescription);

  /* An HTML formatted list of steps the forecaster took to arrive at the
   * results. */
  public String getDecisionProcessTextHTML();

  /* An HTML formatted list of steps the forecaster took to arrive at the
   * results. */
  public void setDecisionProcessTextHTML(String decisionProcessTextHTML);

}
