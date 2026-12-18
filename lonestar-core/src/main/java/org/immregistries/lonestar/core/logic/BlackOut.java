package org.immregistries.lonestar.core.logic;

import org.immregistries.lonestar.core.DateTime;
import org.immregistries.lonestar.core.VaccineForecastDataBean.ValidVaccine;

/* BlackOut
 * Represents a date interval excluded from vaccine administration timing.
 */
public class BlackOut {
  private DateTime startBlackOut = null;
  private DateTime endBlackOut = null;
  private DateTime endBlackOutGrace = null;
  private DateTime eventDate = null;
  private String vaccineName = "";
  private ValidVaccine[] againstVaccineIds = null;
  private String againstContra = "";
  private String againstAllowed = "";
  private String reason = "";

  /* Returns the against contra. */
  public String getAgainstContra() {
    return againstContra;
  }

  /* Updates the against contra. */
  public void setAgainstContra(String againstContra) {
    this.againstContra = againstContra;
  }

  /* Returns the against allowed. */
  public String getAgainstAllowed() {
    return againstAllowed;
  }

  /* Updates the against allowed. */
  public void setAgainstAllowed(String againstAllowed) {
    this.againstAllowed = againstAllowed;
  }

  /* Returns the reason. */
  public String getReason() {
    return reason;
  }

  /* Updates the reason. */
  public void setReason(String reason) {
    this.reason = reason;
  }

  /* Returns the vaccine name. */
  public String getVaccineName() {
    return vaccineName;
  }

  /* Updates the vaccine name. */
  public void setVaccineName(String vaccineName) {
    this.vaccineName = vaccineName;
  }

  /* Returns the against vaccine ids. */
  public ValidVaccine[] getAgainstVaccineIds() {
    return againstVaccineIds;
  }

  /* Checks whether against specific vaccines. */
  public boolean isAgainstSpecificVaccines() {
    return againstVaccineIds != null && againstVaccineIds.length > 0;
  }

  /* Updates the against vaccine ids. */
  public void setAgainstVaccineIds(ValidVaccine[] vaccineIds) {
    this.againstVaccineIds = vaccineIds;
  }

  /* Returns the start black out. */
  public DateTime getStartBlackOut() {
    return startBlackOut;
  }

  /* Updates the start black out. */
  public void setStartBlackOut(DateTime startBlackOut) {
    this.startBlackOut = startBlackOut;
  }

  /* Returns the end black out. */
  public DateTime getEndBlackOut() {
    return endBlackOut;
  }

  /* Updates the end black out. */
  public void setEndBlackOut(DateTime endBlackOut) {
    this.endBlackOut = endBlackOut;
  }

  /* Returns the end black out grace. */
  public DateTime getEndBlackOutGrace() {
    return endBlackOutGrace;
  }

  /* Updates the end black out grace. */
  public void setEndBlackOutGrace(DateTime endBlackOutGrace) {
    this.endBlackOutGrace = endBlackOutGrace;
  }

  /* Returns the event date. */
  public DateTime getEventDate() {
    return eventDate;
  }

  /* Updates the event date. */
  public void setEventDate(DateTime eventDate) {
    this.eventDate = eventDate;
  }
}
