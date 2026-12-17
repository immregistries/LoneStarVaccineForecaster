package org.immregistries.lonestar.core;

/******************************************************************************/
/* PatientForecastRecordDataBean.java                                         */
/*                                                                            */
/* Carries patient details required by the forecasting engine.                */
/******************************************************************************/
public interface PatientForecastRecordDataBean {
  public int getImmregid();

  public String getSex();

  public DateTime getDobDateTime();
}
