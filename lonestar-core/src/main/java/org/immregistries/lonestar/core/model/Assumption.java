package org.immregistries.lonestar.core.model;

/* Assumption
 * Stores a clinical assumption description associated with patient
 * forecasting.
 */
public class Assumption {
  private String description = "";

  /* Initializes assumption state from the supplied values. */
  public Assumption(String description) {
    this.description = description;
  }

  /* Returns the description. */
  public String getDescription() {
    return description;
  }

  /* Updates the description. */
  public void setDescription(String description) {
    this.description = description;
  }
}
