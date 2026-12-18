package org.immregistries.lonestar.core;

/* Transition
 * Represents a possible change from one vaccine schedule to another.
 */
public class Transition {
  private String name = "";
  private TimePeriod age = null;
  private int vaccineId = 0;

  /* Returns the name. */
  public String getName() {
    return name;
  }

  /* Updates the name. */
  public void setName(String name) {
    this.name = name;
  }

  /* Returns the age. */
  public TimePeriod getAge() {
    return age;
  }

  /* Updates the age. */
  public void setAge(TimePeriod age) {
    this.age = age;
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
