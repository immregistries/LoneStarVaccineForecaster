package org.immregistries.lonestar.core;

import java.util.Date;

/* VaccinationDoseDataBean
 * Stores the evaluation of a vaccination against a schedule dose.
 */
public class VaccinationDoseDataBean {

  public static final String STATUS_VALID = "V";
  public static final String STATUS_INVALID = "I";
  public static final String STATUS_MISSED = "M";

  /* Returns the status code label. */
  public static String getStatusCodeLabel(String status) {
    if (status == null) {
      return "";
    }
    if (status.equals(STATUS_VALID)) {
      return "valid";
    }
    if (status.equals(STATUS_INVALID)) {
      return "invalid";
    }
    if (status.equals(STATUS_MISSED)) {
      return "missed";
    }
    return status;
  }

  /* Returns the status code label a. */
  public static String getStatusCodeLabelA(String status) {
    if (status == null) {
      return "";
    }
    if (status.equals(STATUS_VALID)) {
      return "a valid";
    }
    if (status.equals(STATUS_INVALID)) {
      return "an invalid";
    }
    if (status.equals(STATUS_MISSED)) {
      return "a missed";
    }
    return status;
  }

  private int vaccineId = 0;
  private String cvxCode = "";
  private String mvxCode = "";
  private int immregid = 0;
  private Date adminDate = null;
  private String forecastCode = "";
  private String scheduleCode = "";
  private String doseCode = "";
  private String statusCode = "";
  private String reason = "";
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

  /* Returns the reason. */
  public String getReason() {
    return reason;
  }

  /* Updates the reason. */
  public void setReason(String reason) {
    this.reason = reason;
  }

  /* Returns the vaccine id. */
  public int getVaccineId() {
    return vaccineId;
  }

  /* Updates the vaccine id. */
  public void setVaccineId(int vaccineId) {
    this.vaccineId = vaccineId;
  }

  /* Returns the immregid. */
  public int getImmregid() {
    return immregid;
  }

  /* Updates the immregid. */
  public void setImmregid(int immregid) {
    this.immregid = immregid;
  }

  /* Returns the admin date. */
  public Date getAdminDate() {
    return adminDate;
  }

  /* Updates the admin date. */
  public void setAdminDate(Date adminDate) {
    this.adminDate = adminDate;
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

  /* Checks whether status code invalid. */
  public boolean isStatusCodeInvalid() {
    return statusCode != null ? STATUS_INVALID.equalsIgnoreCase(statusCode) : false;
  }

  /* Returns the status code. */
  public String getStatusCode() {
    return statusCode;
  }

  /* Returns the status code label. */
  public String getStatusCodeLabel() {
    return getStatusCodeLabel(statusCode);
  }

  /* Returns the status code label a. */
  public String getStatusCodeLabelA() {
    return getStatusCodeLabelA(statusCode);
  }

  /* Updates the status code. */
  public void setStatusCode(String statusCode) {
    this.statusCode = statusCode;
  }

  /* Returns the forecast code. */
  public String getForecastCode() {
    return forecastCode;
  }

  /* Updates the forecast code. */
  public void setForecastCode(String forecastCode) {
    this.forecastCode = forecastCode;
  }
}
