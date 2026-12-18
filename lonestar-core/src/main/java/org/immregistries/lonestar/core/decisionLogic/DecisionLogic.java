package org.immregistries.lonestar.core.decisionLogic;

import java.util.HashMap;
import java.util.Map;
import org.immregistries.lonestar.core.logic.DataStore;

/* DecisionLogic
 * Defines specialized decision logic invoked by vaccine schedule evaluation.
 */
public abstract class DecisionLogic {
  private Map<String, String> constantMap = new HashMap<String, String>();
  private Map<String, String> transitionMap = new HashMap<String, String>();

  /* Returns the constant map. */
  public Map<String, String> getConstantMap() {
    return constantMap;
  }

  /* Returns the constant value. */
  protected String getConstantValue(String value) {
    return constantMap.get(value);
  }

  /* Returns the transition map. */
  public Map<String, String> getTransitionMap() {
    return transitionMap;
  }

  /* Returns the transition value. */
  protected String getTransitionValue(String value) {
    return transitionMap.get(value);
  }

  /* Returns the transition. */
  public abstract String getTransition(DataStore ds);

}
