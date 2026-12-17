package org.immregistries.lonestar.core.logic;

import java.util.HashMap;
import java.util.Map;

/******************************************************************************/
/* ActionStepFactory.java                                                     */
/*                                                                            */
/* Registers and retrieves the action steps that drive schedule evaluation.   */
/******************************************************************************/
public class ActionStepFactory {
  private static Map<String, ActionStep> actionStepMap;

  /****************************************************************************/
  /* Retrieves the registered action step for the supplied name.              */
  /****************************************************************************/
  public static ActionStep get(String name) {
    if (actionStepMap == null) {
      actionStepMap = new HashMap<String, ActionStep>();
      addToMap(new StartStep());
      addToMap(new SetupStep());
      addToMap(new ChooseStartIndicatorStep());
      addToMap(new SetupScheduleStep());
      addToMap(new TraverseScheduleStep());
      addToMap(new DetermineRangesStep());
      addToMap(new ChooseIndicatorStep());
      addToMap(new LookForDoseStep());
      addToMap(new TransitionScheduleStep());
      addToMap(new MakeForecastStep());
      addToMap(new FinishScheduleStep());
      addToMap(new FinishStep());
      addToMap(new EndStep());
    }
    return actionStepMap.get(name);
  }

  /****************************************************************************/
  /* Adds to map for this component.                                          */
  /****************************************************************************/
  private static void addToMap(ActionStep actionStep) {
    actionStepMap.put(actionStep.getName(), actionStep);
  }
}
