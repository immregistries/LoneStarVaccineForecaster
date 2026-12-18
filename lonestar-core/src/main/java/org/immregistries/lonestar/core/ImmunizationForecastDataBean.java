package org.immregistries.lonestar.core;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.immregistries.lonestar.core.model.Assumption;

/**
 * @author Nathan Bunker
 */
/* ImmunizationForecastDataBean
 * Stores forecast dates, status, and explanatory details for a vaccine series.
 */
public class ImmunizationForecastDataBean {

  public static final String HIB = "Hib";
  public static final String POLIO = "Polio";
  public static final String HEPB = "HepB";
  public static final String DIPHTHERIA = "Diphtheria";
  public static final String ROTAVIRUS = "Rotavirus";
  public static final String PNEUMO = "Pneumo";
  public static final String PNEUMO65 = "Pneumo65";
  public static final String PCV13 = "PCV13";
  public static final String HEPA = "HepA";
  public static final String HPV = "HPV";
  public static final String MENING = "Mening";
  public static final String MCV4 = "MCV4";
  public static final String MENINGOCOCCAL_B = "MeningococcalB";
  public static final String MENING_BEXSERO = "MeningBexsero";
  public static final String MENING_TRUMEMBA = "MeningTrumenba";
  public static final String MEASLES = "Measles";
  public static final String MUMPS = "Mumps";
  public static final String RUBELLA = "Rubella";
  public static final String VARICELLA = "Varicella";
  public static final String PERTUSSIS = "Pertussis";
  public static final String INFLUENZA = "Influenza";
  public static final String INFLUENZA_IIV = "Influenza IIV";
  public static final String INFLUENZA_LAIV = "Influenza LAIV";
  public static final String PPSV = "PPSV";
  public static final String ZOSTER = "Zoster";
  public static final String MMR = "MMR";
  public static final String DTAP = "DTaP";
  public static final String TDAP = "Tdap";
  public static final String TD = "Td";
  public static final String DT = "DT";
  public static final String COVID = "Covid";


  public static final String STATUS_DESCRIPTION_DUE_LATER = "due later";
  public static final String STATUS_DESCRIPTION_DUE_MUCH_LATER = "due much later";
  public static final String STATUS_DESCRIPTION_DUE = "due";
  public static final String STATUS_DESCRIPTION_OVERDUE = "overdue";
  public static final String STATUS_DESCRIPTION_FINISHED = "finished";
  public static final String STATUS_DESCRIPTION_FINISHED_FOR_SEASON = "finished for season";
  public static final String STATUS_DESCRIPTION_COMPLETE = "complete";
  public static final String STATUS_DESCRIPTION_NOT_COMPLETE = "not complete";
  public static final String STATUS_DESCRIPTION_CONTRAINDICATED = "contraindicated";
  public static final String STATUS_DESCRIPTION_COMPLETE_FOR_SEASON = "complete for season";
  public static final String STATUS_DESCRIPTION_ASSUMED_COMPLETE_OR_IMMUNE =
      "assumed complete or immune";

  public static final String SCHEDULE_COMPLETED = "COMP";

  private String forecastNameOriginal = "";
  private String forecastName = "";
  private String forecastLabel = "";
  private int immregid = 0;
  private Date valid = null;
  private Date due = null;
  private Date overdue = null;
  private Date finished = null;
  private String dose = "";
  private String schedule = "";
  private int sortOrder = 0;
  private TraceList traceList = null;
  private String comment = "";
  private String statusDescriptionExternal = "";
  private String statusDescriptionInternal = "";
  private Date seasonStart = null;
  private Date seasonEnd = null;
  private List<Assumption> assumptionList = new ArrayList<Assumption>();

  /* Initializes immunization forecast data bean state from the supplied
   * values. */
  public ImmunizationForecastDataBean() {
    // default constructor
  }

  /* Initializes immunization forecast data bean state from the supplied
   * values. */
  public ImmunizationForecastDataBean(ImmunizationForecastDataBean copy) {
    this.forecastNameOriginal = copy.getForecastNameOriginal();
    this.forecastName = copy.getForecastName();
    this.forecastLabel = copy.getForecastLabel();
    this.immregid = copy.getImmregid();
    this.valid = copy.getValid();
    this.due = copy.getDue();
    this.overdue = copy.getOverdue();
    this.finished = copy.getFinished();
    this.dose = copy.getDose();
    this.schedule = copy.getSchedule();
    this.sortOrder = copy.getSortOrder();
    this.traceList = copy.getTraceList();
    this.comment = copy.getComment();
    this.statusDescriptionExternal = copy.getStatusDescriptionExternal();
    this.statusDescriptionInternal = copy.getStatusDescriptionInternal();
    this.seasonStart = copy.getSeasonStart();
    this.seasonEnd = copy.getSeasonEnd();
    this.assumptionList = copy.getAssumptionList();
  }

  /* Returns the assumption list. */
  public List<Assumption> getAssumptionList() {
    return assumptionList;
  }

  /* Checks for assumptions. */
  public boolean hasAssumptions() {
    return assumptionList.size() > 0;
  }

  /* Returns the season start. */
  public Date getSeasonStart() {
    return seasonStart;
  }

  /* Updates the season start. */
  public void setSeasonStart(Date seasonStart) {
    this.seasonStart = seasonStart;
  }

  /* Returns the season end. */
  public Date getSeasonEnd() {
    return seasonEnd;
  }

  /* Updates the season end. */
  public void setSeasonEnd(Date seasonEnd) {
    this.seasonEnd = seasonEnd;
  }

  /* Returns the forecast name original. */
  public String getForecastNameOriginal() {
    return forecastNameOriginal;
  }

  /* Updates the forecast name original. */
  public void setForecastNameOriginal(String forecastNameOrginal) {
    this.forecastNameOriginal = forecastNameOrginal;
  }

  /* Returns the status description external. */
  public String getStatusDescriptionExternal() {
    return statusDescriptionExternal;
  }

  /* Updates the status description external. */
  public void setStatusDescriptionExternal(String dueDescription) {
    this.statusDescriptionExternal = dueDescription;
  }

  /* Returns the trace list. */
  public TraceList getTraceList() {
    return traceList;
  }

  /* Updates the trace list. */
  public void setTraceList(TraceList traceList) {
    this.traceList = traceList;
  }

  /* Returns the comment. */
  public String getComment() {
    return comment;
  }

  /* Updates the comment. */
  public void setComment(String comment) {
    this.comment = comment;
  }

  /* Returns a readable representation of this value. */
  public String toString() {
    return " {" + immregid + "," + forecastName + ","
        + new DateTime(due == null ? 0 : due.getTime()).toString("M/D/Y") + "}";
  }

  /* Returns the date due. */
  public Date getDateDue() {
    return this.due;
  }

  /* Updates the date due. */
  public void setDateDue(Date dateDue) {
    this.due = dateDue;
  }

  /* Returns the immregid. */
  public int getImmregid() {
    return this.immregid;
  }

  /* Updates the immregid. */
  public void setImmregid(int immregid) {
    this.immregid = immregid;
  }

  /* Returns the forecast name. */
  public String getForecastName() {
    return this.forecastName;
  }

  /* Updates the forecast name. */
  public void setForecastName(String forecastName) {
    if (this.forecastNameOriginal.equals("")) {
      this.forecastNameOriginal = forecastName;
    }
    this.forecastName = forecastName;
  }

  /* Returns the valid. */
  public Date getValid() {
    return valid;
  }

  /* Updates the valid. */
  public void setValid(Date valid) {
    this.valid = valid;
  }

  /* Returns the due. */
  public Date getDue() {
    return due;
  }

  /* Updates the due. */
  public void setDue(Date due) {
    this.due = due;
  }

  /* Returns the overdue. */
  public Date getOverdue() {
    return overdue;
  }

  /* Updates the overdue. */
  public void setOverdue(Date overdue) {
    this.overdue = overdue;
  }

  /* Returns the finished. */
  public Date getFinished() {
    return finished;
  }

  /* Updates the finished. */
  public void setFinished(Date finished) {
    this.finished = finished;
  }

  /* Returns the dose. */
  public String getDose() {
    return dose;
  }

  /* Updates the dose. */
  public void setDose(String dose) {
    this.dose = dose;
  }

  /* Returns the schedule. */
  public String getSchedule() {
    return schedule;
  }

  /* Updates the schedule. */
  public void setSchedule(String schedule) {
    this.schedule = schedule;
  }

  /* Returns the forecast label. */
  public String getForecastLabel() {
    return forecastLabel;
  }

  /* Updates the forecast label. */
  public void setForecastLabel(String forecastLabel) {
    this.forecastLabel = forecastLabel;
  }

  /* Returns the sort order. */
  public int getSortOrder() {
    return sortOrder;
  }

  /* Updates the sort order. */
  public void setSortOrder(int sortOrder) {
    this.sortOrder = sortOrder;
  }

  /* Returns the status description internal. */
  public String getStatusDescriptionInternal() {
    return statusDescriptionInternal;
  }

  /* Updates the status description internal. */
  public void setStatusDescriptionInternal(String statusDescriptionOriginal) {
    this.statusDescriptionInternal = statusDescriptionOriginal;
  }

}
