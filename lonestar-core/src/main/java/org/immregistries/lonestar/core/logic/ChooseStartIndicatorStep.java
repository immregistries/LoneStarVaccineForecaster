package org.immregistries.lonestar.core.logic;

/******************************************************************************/
/* ChooseStartIndicatorStep.java                                              */
/*                                                                            */
/* Selects the initial indication for a vaccine series.                       */
/******************************************************************************/
public class ChooseStartIndicatorStep extends ActionStep {

  public static final String NAME = "Choose Start Indicator";

  @Override
  public String getName() {
    return NAME;
  }

  /****************************************************************************/
  /* Selects the initial indication for a vaccine series. Returns the next    */
  /* workflow action.                                                         */
  /****************************************************************************/
  @Override
  public String doAction(DataStore dataStore) throws Exception {
    dataStore.schedule = null;
    dataStore.scheduleListPos++;
    if (dataStore.scheduleListPos >= dataStore.scheduleList.size()) {
      return FinishStep.NAME;
    }
    dataStore.schedule = dataStore.scheduleList.get(dataStore.scheduleListPos);
    return SetupScheduleStep.NAME;
  }

}
