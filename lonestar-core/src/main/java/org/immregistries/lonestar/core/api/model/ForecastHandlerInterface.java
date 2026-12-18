package org.immregistries.lonestar.core.api.model;

/* ForecastHandlerInterface
 * Defines the contract for forecast handler data and operations.
 */
public interface ForecastHandlerInterface {

  /* Forecasts the patient record given in the request and returns a forecast
   * response object. */
  public ForecastResponseInterface forecast(ForecastRequestInterface forecastRequest)
      throws Exception;
}
