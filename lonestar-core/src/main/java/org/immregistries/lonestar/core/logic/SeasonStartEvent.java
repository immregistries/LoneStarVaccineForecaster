package org.immregistries.lonestar.core.logic;

import java.util.Date;
import org.immregistries.lonestar.core.ImmunizationInterface;

/* SeasonStartEvent
 * Represents the start of a seasonal vaccine evaluation period.
 */
public class SeasonStartEvent implements ImmunizationInterface {
  private Date date = null;

  /* Initializes season start event state from the supplied values. */
  public SeasonStartEvent(Date date) {
    this.date = date;
  }

  /* Returns the date of shot. */
  public Date getDateOfShot() {
    return date;
  }

  /* Returns the vaccine id. */
  public int getVaccineId() {
    return -503;
  }

  /* Returns the cvx. */
  public String getCvx() {
    return "";
  }

  /* Returns the label. */
  public String getLabel() {
    return "Flu Season Start";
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

  /* JDK 1.5 Override is not applicable to interfaces */
  public boolean isSubPotent() {
    return false;
  }

}
