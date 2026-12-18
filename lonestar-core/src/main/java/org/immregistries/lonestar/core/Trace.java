package org.immregistries.lonestar.core;

import java.util.ArrayList;
import java.util.List;
import org.immregistries.lonestar.core.VaccineForecastDataBean.Schedule;

/* Trace
 * Records an explanation of an engine action during schedule evaluation.
 */
public class Trace {
  private boolean complete = false;
  private boolean finished = false;
  private boolean contraindicated = false;
  private boolean invalid = false;
  private Schedule schedule = null;
  private String reason = "";
  private List<VaccinationDoseDataBean> doses = new ArrayList<VaccinationDoseDataBean>();
  private DateTime dueDate = null;
  private DateTime finishedDate = null;
  private DateTime overdueDate = null;
  private DateTime validDate = null;
  private String validReason = "";
  private String validBecause = "";

  /* Returns the valid because. */
  public String getValidBecause() {
    return validBecause;
  }

  /* Updates the valid because. */
  public void setValidBecause(String validBecause) {
    this.validBecause = validBecause;
  }

  /* Returns the doses. */
  public List<VaccinationDoseDataBean> getDoses() {
    return doses;
  }

  /* Updates the doses. */
  public void setDoses(List<VaccinationDoseDataBean> doses) {
    this.doses = doses;
  }

  /* Returns the reason. */
  public String getReason() {
    return reason;
  }

  /* Updates the reason. */
  public void setReason(String reason) {
    this.reason = reason;
  }

  /* Checks whether invalid. */
  public boolean isInvalid() {
    return invalid;
  }

  /* Updates the invalid. */
  public void setInvalid(boolean invalid) {
    this.invalid = invalid;
  }

  /* Checks whether contraindicated. */
  public boolean isContraindicated() {
    return contraindicated;
  }

  /* Updates the contraindicated. */
  public void setContraindicated(boolean contraindicated) {
    this.contraindicated = contraindicated;
  }

  /* Checks whether complete. */
  public boolean isComplete() {
    return complete;
  }

  /* Updates the complete. */
  public void setComplete(boolean complete) {
    this.complete = complete;
  }

  /* Checks whether finished. */
  public boolean isFinished() {
    return finished;
  }

  /* Updates the finished. */
  public void setFinished(boolean finished) {
    this.finished = finished;
  }

  /* Returns the schedule. */
  public Schedule getSchedule() {
    return schedule;
  }

  /* Updates the schedule. */
  public void setSchedule(Schedule schedule) {
    this.schedule = schedule;
  }

  /* Returns the finished date. */
  public DateTime getFinishedDate() {
    return finishedDate;
  }

  /* Updates the finished date. */
  public void setFinishedDate(DateTime finishedDate) {
    this.finishedDate = finishedDate;
  }

  /* Returns the due date. */
  public DateTime getDueDate() {
    return dueDate;
  }

  /* Updates the due date. */
  public void setDueDate(DateTime dueDate) {
    this.dueDate = dueDate;
  }

  /* Returns the overdue date. */
  public DateTime getOverdueDate() {
    return overdueDate;
  }

  /* Updates the overdue date. */
  public void setOverdueDate(DateTime overdueDate) {
    this.overdueDate = overdueDate;
  }

  /* Returns the valid date. */
  public DateTime getValidDate() {
    return validDate;
  }

  /* Updates the valid date. */
  public void setValidDate(DateTime validDate) {
    this.validDate = validDate;
  }

  /* Returns the valid reason. */
  public String getValidReason() {
    return validReason;
  }

  /* Updates the valid reason. */
  public void setValidReason(String validReason) {
    this.validReason = validReason;
  }

}
