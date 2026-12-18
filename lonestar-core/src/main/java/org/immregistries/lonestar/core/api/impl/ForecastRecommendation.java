package org.immregistries.lonestar.core.api.impl;

import java.util.Date;
import org.immregistries.lonestar.core.api.model.ForecastRecommendationInterface;

/* ForecastRecommendation
 * Exposes forecast dates, status, vaccine codes, and decision explanations.
 */
public class ForecastRecommendation implements ForecastRecommendationInterface {

  private String displayLabel = "";
  private String antigenName = "";
  private String doseNumber = "";
  private Date dueDate = null;
  private Date validDate = null;
  private Date overdueDate = null;
  private Date finishedDate = null;
  private String statusDescription = "";
  private String evaluationExplanation = "";
  private String decisionProcessTextHTML = "";

  /* Returns the decision process text html. */
  public String getDecisionProcessTextHTML() {
    return decisionProcessTextHTML;
  }

  /* Updates the decision process text html. */
  public void setDecisionProcessTextHTML(String decisionProcessTextHTML) {
    this.decisionProcessTextHTML = decisionProcessTextHTML;
  }

  /* Returns the antigen name. */
  public String getAntigenName() {
    return antigenName;
  }

  /* Updates the antigen name. */
  public void setAntigenName(String antigenName) {
    this.antigenName = antigenName;
  }

  /* Returns the display label. */
  public String getDisplayLabel() {
    return displayLabel;
  }

  /* Updates the display label. */
  public void setDisplayLabel(String displayLabel) {
    this.displayLabel = displayLabel;
  }

  /* Returns the evaluation explanation. */
  public String getEvaluationExplanation() {
    return evaluationExplanation;
  }

  /* Updates the evaluation explanation. */
  public void setEvaluationExplanation(String evaluationExplanation) {
    this.evaluationExplanation = evaluationExplanation;
  }

  /* Returns the dose number. */
  public String getDoseNumber() {
    return doseNumber;
  }

  /* Updates the dose number. */
  public void setDoseNumber(String doseNumber) {
    this.doseNumber = doseNumber;
  }

  /* Returns the due date. */
  public Date getDueDate() {
    return dueDate;
  }

  /* Updates the due date. */
  public void setDueDate(Date dueDate) {
    this.dueDate = dueDate;
  }

  /* Returns the valid date. */
  public Date getValidDate() {
    return validDate;
  }

  /* Updates the valid date. */
  public void setValidDate(Date validDate) {
    this.validDate = validDate;
  }

  /* Returns the overdue date. */
  public Date getOverdueDate() {
    return overdueDate;
  }

  /* Updates the overdue date. */
  public void setOverdueDate(Date overdueDate) {
    this.overdueDate = overdueDate;
  }

  /* Returns the finished date. */
  public Date getFinishedDate() {
    return finishedDate;
  }

  /* Updates the finished date. */
  public void setFinishedDate(Date finishedDate) {
    this.finishedDate = finishedDate;
  }

  /* Returns the status description. */
  public String getStatusDescription() {
    return statusDescription;
  }

  /* Updates the status description. */
  public void setStatusDescription(String statusDescription) {
    this.statusDescription = statusDescription;
  }
}
