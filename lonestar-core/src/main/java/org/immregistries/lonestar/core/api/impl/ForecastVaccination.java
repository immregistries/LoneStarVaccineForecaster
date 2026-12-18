package org.immregistries.lonestar.core.api.impl;

import java.util.Date;
import org.immregistries.lonestar.core.api.model.ForecastVaccinationInterface;

/* ForecastVaccination
 * Exposes an administered dose and its schedule evaluation results.
 */
public class ForecastVaccination implements ForecastVaccinationInterface {

  private Date adminDate = null;
  private String cvxCode = "";
  private String mvxCode = "";

  /* Returns the admin date. */
  public Date getAdminDate() {
    return adminDate;
  }

  /* Updates the admin date. */
  public void setAdminDate(Date adminDate) {
    this.adminDate = adminDate;
  }

  /* Returns the cvx code. */
  public String getCvxCode() {
    return cvxCode;
  }

  /* Updates the cvx code. */
  public void setCvxCode(String cvxCode) {
    this.cvxCode = cvxCode;
  }

  /* Returns the mvx code. */
  public String getMvxCode() {
    return mvxCode;
  }

  /* Updates the mvx code. */
  public void setMvxCode(String mvxCode) {
    this.mvxCode = mvxCode;
  }

  private String internalCode = "";
  private String forecastCode = "";
  private String scheduleCode = "";
  private String doseCode = "";
  private String statusCode = "";
  private String reasonText = "";
  private String whenValidText = "";
  private String vaccinationId = "";

  /* Returns the when valid text. */
  public String getWhenValidText() {
    return whenValidText;
  }

  /* Updates the when valid text. */
  public void setWhenValidText(String whenValidText) {
    this.whenValidText = whenValidText;
  }

  /* Returns the vaccination id. */
  public String getVaccinationId() {
    return vaccinationId;
  }

  /* Updates the vaccination id. */
  public void setVaccinationId(String vaccinationId) {
    this.vaccinationId = vaccinationId;
  }

  /* Returns the internal code. */
  public String getInternalCode() {
    return internalCode;
  }

  /* Updates the internal code. */
  public void setInternalCode(String tchCode) {
    this.internalCode = tchCode;
  }

  /* Returns the forecast code. */
  public String getForecastCode() {
    return forecastCode;
  }

  /* Updates the forecast code. */
  public void setForecastCode(String forecastCode) {
    this.forecastCode = forecastCode;
  }

  /* Returns the schedule code. */
  public String getScheduleCode() {
    return scheduleCode;
  }

  /* Updates the schedule code. */
  public void setScheduleCode(String scheduleCode) {
    this.scheduleCode = scheduleCode;
  }

  /* Returns the dose code. */
  public String getDoseCode() {
    return doseCode;
  }

  /* Updates the dose code. */
  public void setDoseCode(String doseCode) {
    this.doseCode = doseCode;
  }

  /* Returns the status code. */
  public String getStatusCode() {
    return statusCode;
  }

  /* Updates the status code. */
  public void setStatusCode(String statusCode) {
    this.statusCode = statusCode;
  }

  /* Returns the reason text. */
  public String getReasonText() {
    return reasonText;
  }

  /* Updates the reason text. */
  public void setReasonText(String reasonText) {
    this.reasonText = reasonText;
  }

}
