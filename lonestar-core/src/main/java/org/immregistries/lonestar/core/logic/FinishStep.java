package org.immregistries.lonestar.core.logic;

/******************************************************************************/
/* FinishStep.java                                                            */
/*                                                                            */
/* Finalizes forecast results after schedule evaluation.                      */
/******************************************************************************/
public class FinishStep extends ActionStep {

  public static final String NAME = "Finish";

  @Override
  public String getName() {
    return NAME;
  }

  /****************************************************************************/
  /* Finalizes forecast results after schedule evaluation. Returns the next   */
  /* workflow action.                                                         */
  /****************************************************************************/
  @Override
  public String doAction(DataStore dataStore) throws Exception {
    dataStore.traces = null;
    return EndStep.NAME;
  }

}
