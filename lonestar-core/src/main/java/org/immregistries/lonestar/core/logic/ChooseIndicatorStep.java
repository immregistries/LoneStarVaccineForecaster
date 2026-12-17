package org.immregistries.lonestar.core.logic;


/******************************************************************************/
/* ChooseIndicatorStep.java                                                   */
/*                                                                            */
/* Selects the applicable indication for the current schedule state.          */
/******************************************************************************/
public class ChooseIndicatorStep extends ActionStep {
  public static final String NAME = "Choose Indicator";

  @Override
  public String getName() {
    return NAME;
  }

  /****************************************************************************/
  /* Selects the applicable indication for the current schedule state.        */
  /* Returns the next workflow action.                                        */
  /****************************************************************************/
  @Override
  public String doAction(DataStore ds) throws Exception {
    ds.log("Choose Indicator Step");
    ds.nextAction = null;
    ds.indicatesPos++;
    if (ds.indicatesPos < ds.indicates.length) {
      ds.log("Looking for dose that matches next indicator");
      ds.invalidatedSameDayVaccineIdMapToReason = null;
      return LookForDoseStep.NAME;
    }
    ds.log("No more indicators to look at, going to finish schedule");
    return FinishScheduleStep.NAME;
  }

}
