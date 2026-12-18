package org.immregistries.lonestar.core.model;

/* ImmunizationMDA
 * Extends an immunization with dose notes, code errors, and override
 * information.
 */
public class ImmunizationMDA extends Immunization {
  private String doseNote = "";
  private String hl7CodeErrorCode = "";
  private String doseOverride = "";

  /* Returns the dose override. */
  public String getDoseOverride() {
    return doseOverride;
  }

  /* Updates the dose override. */
  public void setDoseOverride(String doseOverride) {
    this.doseOverride = doseOverride;
  }

  /* Returns the hl7 code error code. */
  public String getHl7CodeErrorCode() {
    return hl7CodeErrorCode;
  }

  /* Updates the hl7 code error code. */
  public void setHl7CodeErrorCode(String hl7CodeErrorCode) {
    this.hl7CodeErrorCode = hl7CodeErrorCode;
  }

  /* Returns the dose note. */
  public String getDoseNote() {
    return doseNote;
  }

  /* Updates the dose note. */
  public void setDoseNote(String doseNote) {
    this.doseNote = doseNote;
  }

}
