package org.immregistries.lonestar.core.logic;

/******************************************************************************/
/* FinishScheduleStep.java                                                    */
/*                                                                            */
/* Completes evaluation of the current vaccine schedule.                      */
/******************************************************************************/
public class FinishScheduleStep extends ActionStep {
  public static final String NAME = "Finish Schedule";

  @Override
  public String getName() {
    return NAME;
  }

  /****************************************************************************/
  /* Completes evaluation of the current vaccine schedule. Returns the next   */
  /* workflow action.                                                         */
  /****************************************************************************/
  @Override
  public String doAction(DataStore ds) throws Exception {
    finishSeasonalAndTransitions(ds);
    ds.nextAction = null;
    return ChooseStartIndicatorStep.NAME;
  }

  /****************************************************************************/
  /* Finalizes seasonal timing and applicable schedule transitions.           */
  /****************************************************************************/
  private void finishSeasonalAndTransitions(DataStore ds) {
    ds.seasonal = null;
    if (ds.originalEventList != null) {
      ds.eventList = ds.originalEventList;
      ds.originalEventList = null;
      ds.seasonal = null;
      ds.seasonStartDateTime = null;
      ds.seasonEndDateTime = null;
    }
  }

}
