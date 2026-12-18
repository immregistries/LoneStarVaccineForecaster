package org.immregistries.lonestar.core.logic;

import java.util.Date;
import org.immregistries.lonestar.core.ImmunizationInterface;
import org.immregistries.lonestar.core.Transition;

/* TransitionEvent
 * Represents an event that can trigger a change of vaccine schedule.
 */
public class TransitionEvent implements ImmunizationInterface {
  private Date date = null;
  private int vaccineId = 0;
  private String name = "";
  private boolean inSeason = false;

  /* Checks whether in season. */
  public boolean isInSeason() {
    return inSeason;
  }

  /* Updates the in season. */
  public void setInSeason(boolean inSeason) {
    this.inSeason = inSeason;
  }


  /* Checks whether sub potent. */
  public boolean isSubPotent() {
    return false;
  }

  /* Initializes transition event state from the supplied values. */
  public TransitionEvent(Date date, Transition transition) {
    this.date = date;
    this.vaccineId = transition.getVaccineId();
    this.name = transition.getName();
  }

  /* Returns the date of shot. */
  public Date getDateOfShot() {
    return date;
  }

  /* Returns the vaccine id. */
  public int getVaccineId() {
    return vaccineId;
  }

  /* Returns the cvx. */
  public String getCvx() {
    return "";
  }

  /* Returns the label. */
  public String getLabel() {
    return name;
  }

  /* Returns the mvx. */
  public String getMvx() {
    return "";
  }

  /* Returns the vaccination id. */
  public String getVaccinationId() {
    return "";
  }

  /* JDK 1.5 Override is not applicable to interfaces */
  public boolean isAssumption() {
    return false;
  }

  /* JDK 1.5 Override is not applicable to interfaces */
  public boolean isForceValid() {
    return false;
  }


}
