package org.immregistries.lonestar.core.logic;

/* StartStep
 * Initializes the forecasting workflow and selects its next action.
 */
public class StartStep extends ActionStep {
  public static final String NAME = "Start";

  /* Returns the name. */
  @Override
  public String getName() {
    return NAME;
  }

  /* Initializes the forecasting workflow and selects its next action.
   * Returns the next workflow action. */
  @Override
  public String doAction(DataStore dataStore) throws Exception {
    return SetupStep.NAME;
  }

}
