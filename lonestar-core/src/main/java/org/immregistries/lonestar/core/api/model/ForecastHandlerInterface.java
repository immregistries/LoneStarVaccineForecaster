package org.immregistries.lonestar.core.api.model;

/******************************************************************************/
/* ForecastHandlerInterface.java                                              */
/*                                                                            */
/* Defines the contract for forecast handler data and operations.             */
/******************************************************************************/
public interface ForecastHandlerInterface {

  /**
   * Forecasts the patient record given in the request and returns a forecast
   * response object. If there is a problem during forecast or if a required
   * value is not supplied this method may return an exception.
   * 
   * @param forecastRequest
   * @return
   * @throws Exception
   */
  /****************************************************************************/
  /* Evaluates vaccination history and produces forecast recommendations and  */
  /* dose details.                                                            */
  /****************************************************************************/
  public ForecastResponseInterface forecast(ForecastRequestInterface forecastRequest)
      throws Exception;
}
