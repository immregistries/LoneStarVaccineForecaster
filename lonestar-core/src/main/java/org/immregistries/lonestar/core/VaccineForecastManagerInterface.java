package org.immregistries.lonestar.core;

import java.util.List;
import java.util.Map;
import org.immregistries.lonestar.core.VaccineForecastDataBean.Schedule;

/* VaccineForecastManagerInterface
 * Defines access to schedules, vaccine labels, and engine configuration.
 */
public interface VaccineForecastManagerInterface {

  /* Returns the indications map. */
  public Map<String, List<Schedule>> getIndicationsMap();

  /* Returns the indications. */
  public List<Schedule> getIndications(String indication) throws Exception;

  /* Returns the schedule. */
  public Schedule getSchedule(String lineCode) throws Exception;

  /* Returns the vaccine name. */
  public String getVaccineName(int id);

  /* Returns the forecast schedule. */
  public ForecastSchedule getForecastSchedule();

  /* Initializes resources required to handle requests. */
  public void init() throws Exception;

}
