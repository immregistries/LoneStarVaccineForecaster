package org.immregistries.lonestar.core.logic;

import java.util.Date;
import org.immregistries.lonestar.core.ImmunizationInterface;
import org.immregistries.lonestar.core.Transition;

/******************************************************************************/
/* TransitionEvent.java                                                       */
/*                                                                            */
/* Represents an event that can trigger a change of vaccine schedule.         */
/******************************************************************************/
public class TransitionEvent implements ImmunizationInterface {
  private Date date = null;
  private int vaccineId = 0;
  private String name = "";
  private boolean inSeason = false;

  public boolean isInSeason() {
    return inSeason;
  }

  public void setInSeason(boolean inSeason) {
    this.inSeason = inSeason;
  }


  public boolean isSubPotent() {
    return false;
  }

  /****************************************************************************/
  /* Initializes transition event state from the supplied values.             */
  /****************************************************************************/
  public TransitionEvent(Date date, Transition transition) {
    this.date = date;
    this.vaccineId = transition.getVaccineId();
    this.name = transition.getName();
  }

  public Date getDateOfShot() {
    return date;
  }

  public int getVaccineId() {
    return vaccineId;
  }

  public String getCvx() {
    return "";
  }

  public String getLabel() {
    return name;
  }

  public String getMvx() {
    return "";
  }

  public String getVaccinationId() {
    return "";
  }

  // JDK 1.5 Override is not applicable to interfaces
  //@Override
  public boolean isAssumption() {
    return false;
  }

  // JDK 1.5 Override is not applicable to interfaces
  //@Override
  public boolean isForceValid() {
    return false;
  }


}
