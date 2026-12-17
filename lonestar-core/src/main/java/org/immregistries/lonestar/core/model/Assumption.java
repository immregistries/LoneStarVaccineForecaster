package org.immregistries.lonestar.core.model;

/******************************************************************************/
/* Assumption.java                                                            */
/*                                                                            */
/* Stores a clinical assumption description associated with patient           */
/* forecasting.                                                               */
/******************************************************************************/
public class Assumption {
  private String description = "";

  /****************************************************************************/
  /* Initializes assumption state from the supplied values.                   */
  /****************************************************************************/
  public Assumption(String description) {
    this.description = description;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }
}
