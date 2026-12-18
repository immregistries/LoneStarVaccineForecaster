package org.immregistries.lonestar.core.model;

import java.util.Date;
import org.immregistries.lonestar.core.ImmunizationInterface;

/* Immunization
 * Represents an administered vaccine and its identifying and evaluation data.
 */
public class Immunization implements ImmunizationInterface {
  public static final int ASSUME_DTAP_SERIES_COMPLETE = -110;
  public static final int ASSUME_HEPA_COMPLETE = -145;
  public static final int ASSUME_HEPB_COMPLETE = -137;
  public static final int ASSUME_MMR_COMPLETE = -158;
  public static final int ASSUME_VAR_COMPLETE = -178;

  private int vaccineId = 0;
  private Date dateOfShot = null;
  private String label = "";
  private String cvx = "";
  private String mvx = "";
  private String vaccinationId = "";
  private boolean assumption = false;
  private boolean forceValid = false;
  private boolean subPotent = false;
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
    return subPotent;
  }

  /* Updates the sub potent. */
  public void setSubPotent(boolean subPotent) {
    this.subPotent = subPotent;
  }

  /* Checks whether force valid. */
  public boolean isForceValid() {
    return forceValid;
  }

  /* Updates the force valid. */
  public void setForceValid(boolean forceValid) {
    this.forceValid = forceValid;
  }

  /* Checks whether assumption. */
  public boolean isAssumption() {
    return assumption;
  }

  /* Updates the assumption. */
  public void setAssumption(boolean assumption) {
    this.assumption = assumption;
  }

  /* Returns the vaccination id. */
  public String getVaccinationId() {
    return vaccinationId;
  }

  /* Updates the vaccination id. */
  public void setVaccinationId(String vaccinationId) {
    this.vaccinationId = vaccinationId;
  }

  /* Returns the label. */
  public String getLabel() {
    return label;
  }

  /* Updates the label. */
  public void setLabel(String label) {
    this.label = label;
  }

  /* Returns the cvx. */
  public String getCvx() {
    return cvx;
  }

  /* Updates the cvx. */
  public void setCvx(String cvx) {
    this.cvx = cvx;
  }

  /* Returns the mvx. */
  public String getMvx() {
    return mvx;
  }

  /* Updates the mvx. */
  public void setMvx(String mvx) {
    this.mvx = mvx;
  }

  /* Returns the date of shot. */
  public Date getDateOfShot() {
    return dateOfShot;
  }

  /* Updates the date of shot. */
  public void setDateOfShot(Date dateOfShot) {
    this.dateOfShot = dateOfShot;
  }

  /* Returns the vaccine id. */
  public int getVaccineId() {
    return vaccineId;
  }

  /* Updates the vaccine id. */
  public void setVaccineId(int vaccineId) {
    this.vaccineId = vaccineId;
  }
}
