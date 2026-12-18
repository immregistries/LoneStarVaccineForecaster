package org.immregistries.lonestar.core.api.model;

import java.util.Date;

/**
 *
 * Represents a patient that needs a vaccination forecast.
 *
 * @author Nathan Bunker
 */
/* ForecastPatientInterface
 * Defines the contract for forecast patient data and operations.
 */
public interface ForecastPatientInterface {

  /* The date the patient was born. This is required and is used by the
   * forecaster to determine the patient's schedule. */
  public Date getBirthDate();

  /* The date the patient was born. This is required and is used by the
   * forecaster to determine the patient's schedule. */
  public void setBirthDate(Date birthDate);

  /* A single digit code, usually M or F, indicating the patient's sex for
   * purposes of evaluation. */
  public String getSex();

  /* A single digit code, usually M or F, indicating the patient's sex for
   * purposes of evaluation. */
  public void setSex(String sex);
}
