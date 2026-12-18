package org.immregistries.lonestar.core.api.model;

import java.util.Date;

/**
 * Represents a vaccination given to a patient.
 *
 * @author Nathan Bunker
 *
 */
/* ForecastVaccinationInterface
 * Defines the contract for forecast vaccination data and operations.
 */
public interface ForecastVaccinationInterface {

  public static final String STATUS_VALID = "V";
  public static final String STATUS_INVALID = "I";
  public static final String STATUS_MISSED = "M";

  /* The date the vaccination was administered. */
  public Date getAdminDate();

  /* The date the vaccination was administered. */
  public void setAdminDate(Date adminDate);

  /* The CDC assigned CVX code for the vaccination. */
  public String getCvxCode();

  /* The CDC assigned CVX code for the vaccination. */
  public void setCvxCode(String cvxCode);

  /* The CDC assigned MVX code for the manufacturer. */
  public String getMvxCode();

  /* The CDC assigned MVX code for the manufacturer. */
  public void setMvxCode(String mvxCode);

  /* The internal code assigned to this dose for the purposes of forecasting. */
  public String getInternalCode();

  /* The internal code assigned to this dose for the purposes of forecasting. */
  public void setInternalCode(String internalCode);

  /* The type of antigen this vaccination was evaluated against. */
  public String getForecastCode();

  /* The type of antigen this vaccination was evaluated against. */
  public void setForecastCode(String forecastCode);

  /* The specific schedule this dose was evaluated against. */
  public String getScheduleCode();

  /* The specific schedule this dose was evaluated against. */
  public void setScheduleCode(String scheduleCode);

  /* The dose code that this vacccination was matched to. */
  public String getDoseCode();

  /* The dose code that this vacccination was matched to. */
  public void setDoseCode(String doseCode);

  /* Indicates the validity of the vaccination for the specific forecast. A
   * combination may be valid for one forecast and invalid for another. */
  public String getStatusCode();

  /* Indicates the validity of the vaccination for the specific forecast. A
   * combination may be valid for one forecast and invalid for another. */
  public void setStatusCode(String statusCode);

  /* Gives a human readable description of the reason why the determination
   * was made. */
  public String getReasonText();

  /* Gives a human readable description of the reason why the determination
   * was made. */
  public void setReasonText(String reasonText);

  /* A unique identifier for this particular vaccination event that is
   * assigned by the submitter in order to connect the validation of the. */
  public String getVaccinationId();

  /* A unique identifier for this particular vaccination event that is
   * assigned by the submitter in order to connect the validation of the. */
  public void setVaccinationId(String vaccinationId);

  /* A human readable text that describes which valid date was chosen and
   * why. */
  public String getWhenValidText();

  /* A human readable text that describes which valid date was chosen and
   * why. */
  public void setWhenValidText(String whenValidText);
}
