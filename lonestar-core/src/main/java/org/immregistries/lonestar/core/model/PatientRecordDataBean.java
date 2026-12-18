package org.immregistries.lonestar.core.model;

import java.util.Date;
import org.immregistries.lonestar.core.DateTime;
import org.immregistries.lonestar.core.PatientForecastRecordDataBean;

/* PatientRecordDataBean
 * Stores patient demographics and assumptions used during forecasting.
 */
public class PatientRecordDataBean implements PatientForecastRecordDataBean {

  private DateTime dob = null;
  private String sex = "";
  private int immregid = 0;
  private String id = "";

  /* Returns the immregid. */
  public int getImmregid() {
    return immregid;
  }

  /* Updates the immregid. */
  public void setImmregid(int immregid) {
    this.immregid = immregid;
  }

  /* Returns the sex. */
  public String getSex() {
    return sex;
  }

  /* Updates the sex. */
  public void setSex(String sex) {
    this.sex = sex;
  }

  /* Returns the dob date time. */
  public DateTime getDobDateTime() {
    return dob;
  }

  /* The redundancy is made to avoid refactoring of all referances in file
   * showScheduleTable.jspf */
  public Date getDob() {
    return dob == null ? null : dob.getDate();
  }

  /* Updates the dob. */
  public void setDob(DateTime dob) {
    this.dob = dob;
  }

  /* Returns the id. */
  public String getId() {
    return id;
  }

  /* Updates the id. */
  public void setId(String id) {
    this.id = id;
  }
}
