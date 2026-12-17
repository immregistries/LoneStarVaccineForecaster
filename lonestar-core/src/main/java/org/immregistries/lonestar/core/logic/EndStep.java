package org.immregistries.lonestar.core.logic;

/******************************************************************************/
/* EndStep.java                                                               */
/*                                                                            */
/* Marks the end of the forecasting workflow.                                 */
/******************************************************************************/
public class EndStep extends ActionStep {
  public static final String NAME = "End";

  @Override
  public String getName() {
    return NAME;
  }

  /****************************************************************************/
  /* Marks the end of the forecasting workflow. Returns the next workflow     */
  /* action.                                                                  */
  /****************************************************************************/
  @Override
  public String doAction(DataStore dataStore) throws Exception {
    return null;
  }

}
