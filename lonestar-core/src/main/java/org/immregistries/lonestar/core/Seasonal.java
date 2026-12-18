package org.immregistries.lonestar.core;


/* Seasonal
 * Represents recurring seasonal boundaries used during forecasting.
 */
public class Seasonal {
  private TimePeriod due = null;
  private TimePeriod overdue = null;
  private TimePeriod end = null;
  private TimePeriod finished = null;

  /* Initializes seasonal state from the supplied values. */
  public Seasonal() {
    // default;
  }

  /* Initializes seasonal state from the supplied values. */
  public Seasonal(Seasonal copy) {
    due = copy.getDue();
    overdue = copy.getOverdue();
    end = copy.getEnd();
  }

  /* Returns the due. */
  public TimePeriod getDue() {
    return due;
  }

  /* Updates the due. */
  public void setDue(TimePeriod due) {
    this.due = due;
  }

  /* Returns the overdue. */
  public TimePeriod getOverdue() {
    return overdue;
  }

  /* Updates the overdue. */
  public void setOverdue(TimePeriod overdue) {
    this.overdue = overdue;
  }

  /* Returns the end. */
  public TimePeriod getEnd() {
    return end;
  }

  /* Updates the end. */
  public void setEnd(TimePeriod end) {
    this.end = end;
  }

  /* Returns the finished. */
  public TimePeriod getFinished() {
    return finished;
  }

  /* Updates the finished. */
  public void setFinished(TimePeriod finished) {
    this.finished = finished;
  }



}
