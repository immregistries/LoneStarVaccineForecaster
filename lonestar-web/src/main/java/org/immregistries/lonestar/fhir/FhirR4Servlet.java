package org.immregistries.lonestar.fhir;

import ca.uhn.fhir.rest.server.RestfulServer;

/******************************************************************************/
/* FhirR4Servlet.java                                                         */
/*                                                                            */
/* Configures the HAPI FHIR R4 server and registers forecasting operations.   */
/******************************************************************************/
public class FhirR4Servlet extends RestfulServer {
  
  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  /****************************************************************************/
  /* Initializes fhir r4 servlet state from the supplied values.              */
  /****************************************************************************/
  public FhirR4Servlet()
  {
    registerProvider(new ImmDSForecastProvider());
  }

}
