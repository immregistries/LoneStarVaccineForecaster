package org.immregistries.lonestar.core.api.impl;

import java.util.Map;
import java.util.Set;

/* CvxCode
 * Represents a CVX vaccine code and its internal vaccine mapping.
 */
public class CvxCode {
  /* UseStatus
   * Enumerates usage states associated with a CVX code.
   */
  public static enum UseStatus {
                                SUPPORTED,
                                NOT_SUPPORTED,
                                PENDING
  };

  private String cvxCode = "";
  private String cvxLabel = "";
  private String vaccineLabel = "";
  private int vaccineId = 0;
  private UseStatus useStatus = null;
  private boolean locationSet = false;

  /* Checks whether location set. */
  public boolean isLocationSet() {
    return locationSet;
  }

  /* Updates the location set. */
  public void setLocationSet(boolean locationSet) {
    this.locationSet = locationSet;
  }

  private Map<String, Set<String>> locationMapSet = null;

  /* Returns the location map set. */
  public Map<String, Set<String>> getLocationMapSet() {
    return locationMapSet;
  }

  /* Updates the location map set. */
  public void setLocationMapSet(Map<String, Set<String>> locationMapSet) {
    this.locationMapSet = locationMapSet;
  }

  /* Returns the vaccine label. */
  public String getVaccineLabel() {
    return vaccineLabel;
  }

  /* Updates the vaccine label. */
  public void setVaccineLabel(String vaccineLabel) {
    this.vaccineLabel = vaccineLabel;
  }

  /* Returns the cvx label. */
  public String getCvxLabel() {
    return cvxLabel;
  }

  /* Updates the cvx label. */
  public void setCvxLabel(String cvxLabel) {
    this.cvxLabel = cvxLabel;
  }

  /* Returns the cvx code. */
  public String getCvxCode() {
    return cvxCode;
  }

  /* Updates the cvx code. */
  public void setCvxCode(String cvxCode) {
    this.cvxCode = cvxCode;
  }

  /* Returns the vaccine id. */
  public int getVaccineId() {
    return vaccineId;
  }

  /* Updates the vaccine id. */
  public void setVaccineId(int vaccineId) {
    this.vaccineId = vaccineId;
  }

  /* Returns the use status. */
  public UseStatus getUseStatus() {
    return useStatus;
  }

  /* Updates the use status. */
  public void setUseStatus(UseStatus useStatus) {
    this.useStatus = useStatus;
  }

}
