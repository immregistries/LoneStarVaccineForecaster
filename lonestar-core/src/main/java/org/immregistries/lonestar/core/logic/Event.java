package org.immregistries.lonestar.core.logic;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.immregistries.lonestar.core.ImmunizationInterface;

/* Event
 * Represents a dated event considered during schedule evaluation.
 */
public class Event {
  protected Date eventDate = null;
  protected boolean hasEvent = false;
  protected List<ImmunizationInterface> immList = new ArrayList<ImmunizationInterface>();

  /* Returns the event date. */
  public Date getEventDate() {
    return eventDate;
  }

  /* Returns the imm list. */
  public List<ImmunizationInterface> getImmList() {
    return immList;
  }

  /* Checks whether has event. */
  public boolean isHasEvent() {
    return hasEvent;
  }

  /* Updates the event date. */
  public void setEventDate(Date eventDate) {
    this.eventDate = eventDate;
  }

  /* Updates the has event. */
  public void setHasEvent(boolean hasEvent) {
    this.hasEvent = hasEvent;
  }

  /* Updates the imm list. */
  public void setImmList(List<ImmunizationInterface> immList) {
    this.immList = immList;
  }
}
