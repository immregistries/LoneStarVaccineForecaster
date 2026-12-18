package org.immregistries.lonestar.core.api.impl;

import java.util.HashSet;
import java.util.Set;
import org.immregistries.lonestar.core.DecisionProcessFormat;
import org.immregistries.lonestar.core.ImmunizationForecastDataBean;
import org.immregistries.lonestar.core.TimePeriod;

/* ForecastOptions
 * Controls grace periods, seasonal timing, explanations, and recommendation
 * options.
 */
public class ForecastOptions {

  private TimePeriod fluSeasonDue = null;
  private TimePeriod fluSeasonOverdue = null;
  private TimePeriod fluSeasonEnd = null;
  private TimePeriod fluSeasonFinished = null;

  private boolean ignoreFourDayGrace = false;
  private DecisionProcessFormat decisionProcessFormat = DecisionProcessFormat.HTML;
  private boolean useEarlyDue = false;
  private boolean useEarlyOverdue = false;
  private boolean recommendWhenValid = false;
  private Set<String> recommendWhenValidSet = null;
  private boolean useInternalEvaluationStatus = false;

  /* Checks whether use internal evaluation status. */
  public boolean isUseInternalEvaluationStatus() {
    return useInternalEvaluationStatus;
  }

  /* Updates the use internal evaluation status. */
  public void setUseInternalEvaluationStatus(boolean useOriginalEvaluationStatus) {
    this.useInternalEvaluationStatus = useOriginalEvaluationStatus;
  }

  /* Returns the recommend when valid set. */
  public Set<String> getRecommendWhenValidSet() {
    return recommendWhenValidSet;
  }

  /* Updates the recommend when valid set. */
  public void setRecommendWhenValidSet(Set<String> recommendWhenValidSet) {
    this.recommendWhenValidSet = recommendWhenValidSet;
  }

  /* Checks whether recommend when valid. */
  public boolean isRecommendWhenValid() {
    return recommendWhenValid;
  }

  /* Checks whether recommend when valid. */
  public boolean isRecommendWhenValid(ImmunizationForecastDataBean forecastBean) {
    if (recommendWhenValid && recommendWhenValidSet != null) {
      return recommendWhenValidSet
          .contains(forecastBean.getForecastName() + "-" + forecastBean.getDose());
    }
    return recommendWhenValid;
  }

  /* Updates the recommend when valid. */
  public void setRecommendWhenValid(boolean recommendWhenValid) {
    this.recommendWhenValid = recommendWhenValid;
  }

  private Set<String> assumeCompleteScheduleNameSet = new HashSet<String>();

  /* Updates the assume complete schedule name. */
  public void setAssumeCompleteScheduleName(String scheduleName) {
    assumeCompleteScheduleNameSet.add(scheduleName);
  }

  /* Returns the assume complete schedule name set. */
  public Set<String> getAssumeCompleteScheduleNameSet() {
    return assumeCompleteScheduleNameSet;
  }

  /* Checks whether use early due. */
  public boolean isUseEarlyDue() {
    return useEarlyDue;
  }

  /* Updates the use early due. */
  public void setUseEarlyDue(boolean useEarlyDue) {
    this.useEarlyDue = useEarlyDue;
  }

  /* Checks whether use early overdue. */
  public boolean isUseEarlyOverdue() {
    return useEarlyOverdue;
  }

  /* Updates the use early overdue. */
  public void setUseEarlyOverdue(boolean useEarlyOverdue) {
    this.useEarlyOverdue = useEarlyOverdue;
  }

  /* Returns the decision process format. */
  public DecisionProcessFormat getDecisionProcessFormat() {
    return decisionProcessFormat;
  }

  /* Updates the decision process format. */
  public void setDecisionProcessFormat(DecisionProcessFormat decisionProcessFormat) {
    this.decisionProcessFormat = decisionProcessFormat;
  }

  /* Checks whether ignore four day grace. */
  public boolean isIgnoreFourDayGrace() {
    return ignoreFourDayGrace;
  }

  /* Updates the ignore four day grace. */
  public void setIgnoreFourDayGrace(boolean ignoreFourDayGrace) {
    this.ignoreFourDayGrace = ignoreFourDayGrace;
  }

  /* Returns the flu season due. */
  public TimePeriod getFluSeasonDue() {
    return fluSeasonDue;
  }

  /* Updates the flu season due. */
  public void setFluSeasonDue(TimePeriod fluSeasonDue) {
    this.fluSeasonDue = fluSeasonDue;
  }

  /* Returns the flu season overdue. */
  public TimePeriod getFluSeasonOverdue() {
    return fluSeasonOverdue;
  }

  /* Updates the flu season overdue. */
  public void setFluSeasonOverdue(TimePeriod fluSeasonOverdue) {
    this.fluSeasonOverdue = fluSeasonOverdue;
  }

  /* Returns the flu season end. */
  public TimePeriod getFluSeasonEnd() {
    return fluSeasonEnd;
  }

  /* Updates the flu season end. */
  public void setFluSeasonEnd(TimePeriod fluSeasonEnd) {
    this.fluSeasonEnd = fluSeasonEnd;
  }

  /* Returns the flu season finished. */
  public TimePeriod getFluSeasonFinished() {
    return fluSeasonFinished;
  }

  /* Updates the flu season finished. */
  public void setFluSeasonFinished(TimePeriod fluSeasonFinished) {
    this.fluSeasonFinished = fluSeasonFinished;
  }

}
