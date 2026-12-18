package org.immregistries.lonestar.core.logic;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.immregistries.lonestar.core.DateTime;
import org.immregistries.lonestar.core.ImmunizationForecastDataBean;
import org.immregistries.lonestar.core.ImmunizationInterface;
import org.immregistries.lonestar.core.PatientForecastRecordDataBean;
import org.immregistries.lonestar.core.Seasonal;
import org.immregistries.lonestar.core.TimePeriod;
import org.immregistries.lonestar.core.Trace;
import org.immregistries.lonestar.core.TraceList;
import org.immregistries.lonestar.core.Transition;
import org.immregistries.lonestar.core.VaccinationDoseDataBean;
import org.immregistries.lonestar.core.VaccineForecastDataBean;
import org.immregistries.lonestar.core.VaccineForecastDataBean.Schedule;
import org.immregistries.lonestar.core.VaccineForecastManagerInterface;
import org.immregistries.lonestar.core.api.impl.ForecastOptions;
import org.immregistries.lonestar.core.model.Assumption;

/* DataStore
 * Holds patient data, schedule state, evaluations, and results shared by
 * action steps.
 */
public class DataStore {

  public static final TimePeriod NO_GRACE_PERIOD = new TimePeriod("");

  protected DateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");

  public static final int VARICELLA_HISTORY = 378;

  /* Returns the date format. */
  public DateFormat getDateFormat() {
    return dateFormat;
  }

  /* Updates the date format. */
  public void setDateFormat(DateFormat dateFormat) {
    this.dateFormat = dateFormat;
  }

  protected DateTime beforePreviousEventDate;
  protected List<BlackOut> blackOutDates = null;
  protected StringBuffer detailLog = null;
  protected List<VaccinationDoseDataBean> doseList = null;
  protected List<Assumption> assumptionList = null;
  protected DateTime due = null;
  protected String dueReason = "";
  protected Event event = null;
  protected List<Event> eventList = null;
  protected int eventPosition = 0;
  protected DateTime finished = null;
  protected VaccineForecastDataBean forecast = null;
  protected String forecastCode = null;
  protected DateTime forecastDateTime = new DateTime(new Date());
  protected VaccineForecastManagerInterface forecastManager = null;
  protected boolean hasHistoryOfVaricella = false;
  protected VaccineForecastDataBean.Indicate[] indicates = null;
  protected int indicatesPos = -1;
  protected String nextAction = null;
  protected List<Event> originalEventList = null;
  protected DateTime overdue = null;
  protected PatientForecastRecordDataBean patient = null;
  protected TimePeriod previousAfterInvalidInterval;
  protected DateTime previousEventDate;
  protected DateTime previousEventDateValid;
  protected DateTime previousEventDateValidNotBirth;
  protected boolean previousEventWasContra = false;
  protected Set<Integer> previousVaccineIdHistory = new HashSet<Integer>();
  protected List<Integer> previousVaccineIdList = null;
  protected List<ImmunizationForecastDataBean> resultList = null;
  protected VaccineForecastDataBean.Schedule schedule;
  protected List<Schedule> scheduleList;
  protected int scheduleListPos = -1;
  protected Seasonal seasonal = null;
  protected List<Transition> transitionList = null;
  protected DateTime seasonEndDateTime = null;
  protected DateTime seasonStartDateTime = null;
  protected Trace trace = null;
  protected TraceList traceList = null;
  protected Map<String, List<Trace>> traces = null;
  protected List<ImmunizationInterface> vaccinations;
  protected DateTime valid = null;
  protected DateTime validGrace = null;
  protected int validDoseCount = 0;
  protected String whenValidText = null;
  protected ForecastOptions forecastOptions = null;
  protected Map<Integer, String> invalidatedSameDayVaccineIdMapToReason = null;

  /* Returns the invalidated same day vaccine id map to reason. */
  public Map<Integer, String> getInvalidatedSameDayVaccineIdMapToReason() {
    return invalidatedSameDayVaccineIdMapToReason;
  }

  /* Returns the assumption list. */
  public List<Assumption> getAssumptionList() {
    return assumptionList;
  }

  /* Returns the previous event date valid not birth. */
  public DateTime getPreviousEventDateValidNotBirth() {
    return previousEventDateValidNotBirth;
  }

  /* Updates the previous event date valid not birth. */
  public void setPreviousEventDateValidNotBirth(DateTime previousEventDateValidNotBirth) {
    this.previousEventDateValidNotBirth = previousEventDateValidNotBirth;
  }

  /* Returns the forecast options. */
  public ForecastOptions getForecastOptions() {
    return forecastOptions;
  }

  /* Updates the forecast options. */
  public void setForecastOptions(ForecastOptions forecastOptions) {
    this.forecastOptions = forecastOptions;
  }

  /* Initializes data store state from the supplied values. */
  public DataStore(VaccineForecastManagerInterface forecastManager) {
    this.forecastManager = forecastManager;
  }

  /* Returns the before previous event date. */
  public DateTime getBeforePreviousEventDate() {
    return beforePreviousEventDate;
  }

  /* Returns the black out dates. */
  public List<BlackOut> getBlackOutDates() {
    return blackOutDates;
  }

  /* Returns the detail log. */
  public StringBuffer getDetailLog() {
    return detailLog;
  }

  /* Returns the dose list. */
  public List<VaccinationDoseDataBean> getDoseList() {
    return doseList;
  }

  /* Returns the due. */
  public DateTime getDue() {
    return due;
  }

  /* Returns the due reason. */
  public String getDueReason() {
    return dueReason;
  }

  /* Returns the event. */
  public Event getEvent() {
    return event;
  }

  /* Returns the event list. */
  public List<Event> getEventList() {
    return eventList;
  }

  /* Returns the event position. */
  public int getEventPosition() {
    return eventPosition;
  }

  /* Returns the finished. */
  public DateTime getFinished() {
    return finished;
  }

  /* Returns the forecast. */
  public VaccineForecastDataBean getForecast() {
    return forecast;
  }

  /* Returns the forecast code. */
  public String getForecastCode() {
    return forecastCode;
  }

  /* Returns the forecast date. */
  public Date getForecastDate() {
    return forecastDateTime.getDate();
  }

  /* Returns the forecast manager. */
  public VaccineForecastManagerInterface getForecastManager() {
    return forecastManager;
  }

  /* Returns the indicates. */
  public VaccineForecastDataBean.Indicate[] getIndicates() {
    return indicates;
  }

  /* Returns the indicates pos. */
  public int getIndicatesPos() {
    return indicatesPos;
  }

  /* Returns the next action. */
  public String getNextAction() {
    return nextAction;
  }

  /* Returns the original event list. */
  public List<Event> getOriginalEventList() {
    return originalEventList;
  }

  /* Returns the overdue. */
  public DateTime getOverdue() {
    return overdue;
  }

  /* Returns the patient. */
  public PatientForecastRecordDataBean getPatient() {
    return patient;
  }

  /* Returns the previous after invalid interval. */
  public TimePeriod getPreviousAfterInvalidInterval() {
    return previousAfterInvalidInterval;
  }

  /* Returns the previous event date. */
  public DateTime getPreviousEventDate() {
    return previousEventDate;
  }

  /* Returns the previous event date valid. */
  public DateTime getPreviousEventDateValid() {
    return previousEventDateValid;
  }

  /* Returns the previous vaccine id history. */
  public Set<Integer> getPreviousVaccineIdHistory() {
    return previousVaccineIdHistory;
  }

  /* Returns the previous vaccine id list. */
  public List<Integer> getPreviousVaccineIdList() {
    return previousVaccineIdList;
  }

  /* Returns the result list. */
  public List<ImmunizationForecastDataBean> getResultList() {
    return resultList;
  }

  /* Returns the schedule. */
  public VaccineForecastDataBean.Schedule getSchedule() {
    return schedule;
  }

  /* Returns the schedule list. */
  public List<Schedule> getScheduleList() {
    return scheduleList;
  }

  /* Returns the schedule list pos. */
  public int getScheduleListPos() {
    return scheduleListPos;
  }

  /* Returns the seasonal. */
  public Seasonal getSeasonal() {
    return seasonal;
  }

  /* Updates the transition list. */
  public void setTransitionList(List<Transition> transitionList) {
    this.transitionList = transitionList;
  }

  /* Returns the transition list. */
  public List<Transition> getTransitionList() {
    return transitionList;
  }

  /* Returns the season end date time. */
  public DateTime getSeasonEndDateTime() {
    return seasonEndDateTime;
  }

  /* Returns the season start date time. */
  public DateTime getSeasonStartDateTime() {
    return seasonStartDateTime;
  }

  /* Returns the trace. */
  public Trace getTrace() {
    return trace;
  }

  /* Returns the trace list. */
  public TraceList getTraceList() {
    return traceList;
  }

  /* Returns the traces. */
  public Map<String, List<Trace>> getTraces() {
    return traces;
  }

  /* Returns the vaccinations. */
  public List<ImmunizationInterface> getVaccinations() {
    return vaccinations;
  }

  /* Returns the valid. */
  public DateTime getValid() {
    return valid;
  }

  /* Returns the valid dose count. */
  public int getValidDoseCount() {
    return validDoseCount;
  }

  /* Returns the valid grace. */
  public DateTime getValidGrace() {
    return validGrace;
  }

  /* Checks whether has history of varicella. */
  public boolean isHasHistoryOfVaricella() {
    return hasHistoryOfVaricella;
  }

  /* Checks whether previous event was contra. */
  public boolean isPreviousEventWasContra() {
    return previousEventWasContra;
  }

  /* Records a diagnostic message. */
  public void log(String s) {
    if (s != null && detailLog != null) {
      detailLog.append(s);
      detailLog.append("\n");
    }
  }

  /* Checks whether log. */
  public boolean isLog() {
    return detailLog != null;
  }

  /* Updates the before previous event date. */
  public void setBeforePreviousEventDate(DateTime beforePreviousEventDate) {
    this.beforePreviousEventDate = beforePreviousEventDate;
  }

  /* Updates the black out dates. */
  public void setBlackOutDates(List<BlackOut> blackOutDates) {
    this.blackOutDates = blackOutDates;
  }

  /* Updates the detail log. */
  public void setDetailLog(StringBuffer detailLog) {
    this.detailLog = detailLog;
  }

  /* Updates the dose list. */
  public void setDoseList(List<VaccinationDoseDataBean> doseList) {
    this.doseList = doseList;
  }

  /* Updates the due. */
  public void setDue(DateTime due) {
    this.due = due;
  }

  /* Updates the due reason. */
  public void setDueReason(String dueReason) {
    this.dueReason = dueReason;
  }

  /* Updates the event. */
  public void setEvent(Event event) {
    this.event = event;
  }

  /* Updates the event list. */
  public void setEventList(List<Event> eventList) {
    this.eventList = eventList;
  }

  /* Updates the event position. */
  public void setEventPosition(int eventPosition) {
    this.eventPosition = eventPosition;
  }

  /* Updates the finished. */
  public void setFinished(DateTime finished) {
    this.finished = finished;
  }

  /* Updates the forecast. */
  public void setForecast(VaccineForecastDataBean forecast) {
    this.forecast = forecast;
  }

  /* Updates the forecast code. */
  public void setForecastCode(String forecastCode) {
    this.forecastCode = forecastCode;
  }

  /* Updates the forecast date. */
  public void setForecastDate(Date forecastDate) {
    this.forecastDateTime = new DateTime(forecastDate);
  }

  /* Updates the forecast manager. */
  public void setForecastManager(VaccineForecastManagerInterface forecastManager) {
    this.forecastManager = forecastManager;
  }

  /* Updates the has history of varicella. */
  public void setHasHistoryOfVaricella(boolean hasHistoryOfVaricella) {
    this.hasHistoryOfVaricella = hasHistoryOfVaricella;
  }

  /* Updates the indicates. */
  public void setIndicates(VaccineForecastDataBean.Indicate[] indicates) {
    this.indicates = indicates;
  }

  /* Updates the indicates pos. */
  public void setIndicatesPos(int indicatesPos) {
    this.indicatesPos = indicatesPos;
  }

  /* Updates the next action. */
  public void setNextAction(String nextAction) {
    this.nextAction = nextAction;
  }

  /* Updates the original event list. */
  public void setOriginalEventList(List<Event> originalEventList) {
    this.originalEventList = originalEventList;
  }

  /* Updates the overdue. */
  public void setOverdue(DateTime overdue) {
    this.overdue = overdue;
  }

  /* Updates the patient. */
  public void setPatient(PatientForecastRecordDataBean patient) {
    this.patient = patient;
  }

  /* Updates the previous after invalid interval. */
  public void setPreviousAfterInvalidInterval(TimePeriod previousAfterInvalidInterval) {
    this.previousAfterInvalidInterval = previousAfterInvalidInterval;
  }

  /* Updates the previous event date. */
  public void setPreviousEventDate(DateTime previousEventDate) {
    this.previousEventDate = previousEventDate;
  }

  /* Updates the previous event date valid. */
  public void setPreviousEventDateValid(DateTime previousEventDateValid) {
    this.previousEventDateValid = previousEventDateValid;
  }

  /* Updates the previous event was contra. */
  public void setPreviousEventWasContra(boolean previousEventWasContra) {
    this.previousEventWasContra = previousEventWasContra;
  }

  /* Updates the previous vaccine id history. */
  public void setPreviousVaccineIdHistory(Set<Integer> previousVaccineIdHistory) {
    this.previousVaccineIdHistory = previousVaccineIdHistory;
  }

  /* Updates the previous vaccine id list. */
  public void setPreviousVaccineIdList(List<Integer> previousVaccineIdList) {
    this.previousVaccineIdList = previousVaccineIdList;
  }

  /* Updates the result list. */
  public void setResultList(List<ImmunizationForecastDataBean> resultList) {
    this.resultList = resultList;
  }

  /* Updates the schedule. */
  public void setSchedule(VaccineForecastDataBean.Schedule schedule) {
    this.schedule = schedule;
  }

  /* Updates the schedule list. */
  public void setScheduleList(List<Schedule> scheduleList) {
    this.scheduleList = scheduleList;
  }

  /* Updates the schedule list pos. */
  public void setScheduleListPos(int scheduleListPos) {
    this.scheduleListPos = scheduleListPos;
  }

  /* Updates the seasonal. */
  public void setSeasonal(Seasonal seasonal) {
    this.seasonal = seasonal;
  }

  /* Updates the season end date time. */
  public void setSeasonEndDateTime(DateTime seasonEnd) {
    this.seasonEndDateTime = seasonEnd;
  }

  /* Updates the season start date time. */
  public void setSeasonStartDateTime(DateTime seasonStart) {
    this.seasonStartDateTime = seasonStart;
  }

  /* Updates the trace. */
  public void setTrace(Trace trace) {
    this.trace = trace;
  }

  /* Updates the trace list. */
  public void setTraceList(TraceList traceList) {
    this.traceList = traceList;
  }

  /* Updates the traces. */
  public void setTraces(Map<String, List<Trace>> traces) {
    this.traces = traces;
  }

  /* Updates the vaccinations. */
  public void setVaccinations(List<ImmunizationInterface> vaccList) {
    this.vaccinations = new ArrayList<ImmunizationInterface>(vaccList);
    vaccList = new ArrayList<ImmunizationInterface>(vaccList);
    Collections.sort(vaccList, new Comparator<ImmunizationInterface>() {
      /* Compares expected and actual values and records differences. */
      public int compare(ImmunizationInterface imm1, ImmunizationInterface imm2) {
        return imm1.getDateOfShot().compareTo(imm2.getDateOfShot());
      }
    });
    eventList = new ArrayList<Event>();
    Event event = null;
    hasHistoryOfVaricella = false;
    for (Iterator<ImmunizationInterface> it = vaccList.iterator(); it.hasNext();) {
      ImmunizationInterface imm = it.next();
      if (event == null || !event.eventDate.equals(imm.getDateOfShot())) {
        event = new Event();
        eventList.add(event);
        event.eventDate = imm.getDateOfShot();
      }
      if (imm.getVaccineId() == VARICELLA_HISTORY) {
        hasHistoryOfVaricella = true;
      }
      event.immList.add(imm);
    }
  }

  /* Updates the valid. */
  public void setValid(DateTime valid) {
    this.valid = valid;
  }

  /* Updates the valid dose count. */
  public void setValidDoseCount(int validDoseCount) {
    this.validDoseCount = validDoseCount;
  }

  /* Updates the valid grace. */
  public void setValidGrace(DateTime validGrace) {
    this.validGrace = validGrace;
  }

}
