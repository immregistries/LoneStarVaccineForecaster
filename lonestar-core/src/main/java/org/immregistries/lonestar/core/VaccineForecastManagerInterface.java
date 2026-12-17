package org.immregistries.lonestar.core;

import java.util.List;
import java.util.Map;
import org.immregistries.lonestar.core.VaccineForecastDataBean.Schedule;

/******************************************************************************/
/* VaccineForecastManagerInterface.java                                       */
/*                                                                            */
/* Defines access to schedules, vaccine labels, and engine configuration.     */
/******************************************************************************/
public interface VaccineForecastManagerInterface {

  public Map<String, List<Schedule>> getIndicationsMap();

  public List<Schedule> getIndications(String indication) throws Exception;

  public Schedule getSchedule(String lineCode) throws Exception;

  public String getVaccineName(int id);

  public ForecastSchedule getForecastSchedule();

  /****************************************************************************/
  /* Initializes resources required to handle requests.                       */
  /****************************************************************************/
  public void init() throws Exception;

}
