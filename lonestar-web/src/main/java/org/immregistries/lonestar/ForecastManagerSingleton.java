package org.immregistries.lonestar;

import java.util.HashMap;
import java.util.Map;
import org.immregistries.lonestar.core.api.impl.ForecastHandlerCore;
import org.immregistries.lonestar.core.api.impl.VaccineForecastManager;

/* ForecastManagerSingleton
 * Lazily initializes and shares forecast handlers for web requests.
 */
public class ForecastManagerSingleton {

  private static ForecastManagerSingleton singleton = null;

  /* Returns the forecast manager singleton. */
  public static ForecastManagerSingleton getForecastManagerSingleton() {
    if (singleton == null) {
      singleton = new ForecastManagerSingleton();
    }
    return singleton;
  }

  protected static final String SCHEDULE_NAME_DEFAULT = "default";

  private static Map<String, ForecastHandlerCore> forecastHandlerCoreMap =
      new HashMap<String, ForecastHandlerCore>();

  /* Returns the forecast handler core. */
  public ForecastHandlerCore getForecastHandlerCore() {
    return getForecastHandlerCore(SCHEDULE_NAME_DEFAULT);
  }

  /* Returns the forecast handler core. */
  protected ForecastHandlerCore getForecastHandlerCore(String scheduleName) {
    if (scheduleName == null || !scheduleName.matches("[A-Za-z0-9_-]{1,80}")) {
      throw new IllegalArgumentException("Invalid schedule identifier");
    }
    ForecastHandlerCore forecastHandlerCore = forecastHandlerCoreMap.get(scheduleName);
    if (forecastHandlerCore == null) {
      VaccineForecastManager forecastManager;
      try {
        if (scheduleName.equals(SCHEDULE_NAME_DEFAULT)) {
          forecastManager = new VaccineForecastManager();
        } else {
          forecastManager = new VaccineForecastManager(scheduleName + ".xml");
        }
      } catch (Exception e) {
        throw new IllegalArgumentException("Unable to initialize forecaster", e);
      }
      forecastHandlerCore = new ForecastHandlerCore(forecastManager);
      forecastHandlerCoreMap.put(scheduleName, forecastHandlerCore);
    }
    return forecastHandlerCore;
  }
}
