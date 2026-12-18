package org.immregistries.lonestar.core;

import java.util.Date;

/* ImmunizationInterface
 * Defines the vaccination data available to schedule evaluation.
 */
public interface ImmunizationInterface {
  /* Returns the date of shot. */
  public Date getDateOfShot();

  /* Returns the vaccine id. */
  public int getVaccineId();

  /* Returns the label. */
  public String getLabel();

  /* Returns the cvx. */
  public String getCvx();

  /* Returns the mvx. */
  public String getMvx();

  /* Returns the vaccination id. */
  public String getVaccinationId();

  /* Checks whether assumption. */
  public boolean isAssumption();

  /* Checks whether force valid. */
  public boolean isForceValid();

  /* Checks whether sub potent. */
  public boolean isSubPotent();

}
