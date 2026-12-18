package org.immregistries.lonestar.core;

/* PatientForecastRecordDataBean
 * Carries patient details required by the forecasting engine.
 */
public interface PatientForecastRecordDataBean {
  /* Returns the immregid. */
  public int getImmregid();

  /* Returns the sex. */
  public String getSex();

  /* Returns the dob date time. */
  public DateTime getDobDateTime();
}
