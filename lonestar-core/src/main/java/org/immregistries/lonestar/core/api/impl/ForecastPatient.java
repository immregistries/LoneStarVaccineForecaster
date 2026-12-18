package org.immregistries.lonestar.core.api.impl;

import java.util.Date;
import org.immregistries.lonestar.core.api.model.ForecastPatientInterface;

/* ForecastPatient
 * Carries patient demographics and contraindications for a forecast request.
 */
public class ForecastPatient implements ForecastPatientInterface {
  private Date birthDate = null;
  private String sex = "";

  /* Returns the birth date. */
  public Date getBirthDate() {
    return birthDate;
  }

  /* Updates the birth date. */
  public void setBirthDate(Date birthDate) {
    this.birthDate = birthDate;
  }

  /* Returns the sex. */
  public String getSex() {
    return sex;
  }

  /* Updates the sex. */
  public void setSex(String sex) {
    this.sex = sex;
  }
}
