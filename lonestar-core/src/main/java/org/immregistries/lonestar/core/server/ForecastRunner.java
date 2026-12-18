package org.immregistries.lonestar.core.server;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.immregistries.lonestar.core.DateTime;
import org.immregistries.lonestar.core.ImmunizationForecastDataBean;
import org.immregistries.lonestar.core.ImmunizationInterface;
import org.immregistries.lonestar.core.Trace;
import org.immregistries.lonestar.core.VaccinationDoseDataBean;
import org.immregistries.lonestar.core.api.impl.ForecastHandlerCore;
import org.immregistries.lonestar.core.api.impl.ForecastOptions;
import org.immregistries.lonestar.core.api.impl.VaccineForecastManager;
import org.immregistries.lonestar.core.model.PatientRecordDataBean;

/* ForecastRunner
 * Collects forecast inputs, invokes the engine, and groups resulting
 * recommendations.
 */
public class ForecastRunner {
  private VaccineForecastManager vaccineForecastManager;

  private List<VaccinationDoseDataBean> doseList = new ArrayList<VaccinationDoseDataBean>();

  /* Returns the dose list. */
  public List<VaccinationDoseDataBean> getDoseList() {
    return doseList;
  }

  /* Updates the dose list. */
  public void setDoseList(List<VaccinationDoseDataBean> doseList) {
    this.doseList = doseList;
  }

  /* Returns the patient. */
  public PatientRecordDataBean getPatient() {
    return patient;
  }

  /* Updates the patient. */
  public void setPatient(PatientRecordDataBean patient) {
    this.patient = patient;
  }

  /* Returns the imms. */
  public List<ImmunizationInterface> getImms() {
    return imms;
  }

  /* Updates the imms. */
  public void setImms(List<ImmunizationInterface> imms) {
    this.imms = imms;
  }

  /* Returns the forecast date. */
  public Date getForecastDate() {
    return forecastDate;
  }

  /* Updates the forecast date. */
  public void setForecastDate(Date forecastDate) {
    this.forecastDate = forecastDate;
  }

  /* Returns the result list. */
  public List<ImmunizationForecastDataBean> getResultList() {
    return resultList;
  }

  /* Updates the result list. */
  public void setResultList(List<ImmunizationForecastDataBean> resultList) {
    this.resultList = resultList;
  }

  /* Returns the trace map. */
  public Map<String, List<Trace>> getTraceMap() {
    return traceMap;
  }

  /* Updates the trace map. */
  public void setTraceMap(Map<String, List<Trace>> traceMap) {
    this.traceMap = traceMap;
  }

  private PatientRecordDataBean patient = new PatientRecordDataBean();
  private List<ImmunizationInterface> imms = new ArrayList<ImmunizationInterface>();
  private Date forecastDate = null;
  private List<ImmunizationForecastDataBean> resultList = new ArrayList<ImmunizationForecastDataBean>();
  private Map<String, List<Trace>> traceMap = new HashMap<String, List<Trace>>();
  private List<ImmunizationForecastDataBean> forecastListDueToday;
  private List<ImmunizationForecastDataBean> forecastListDueLater;
  private String forecasterScheduleName = "";

  /* Returns the forecaster schedule name. */
  public String getForecasterScheduleName() {
    return forecasterScheduleName;
  }

  /* Returns the forecast list due today. */
  public List<ImmunizationForecastDataBean> getForecastListDueToday() {
    return forecastListDueToday;
  }

  /* Updates the forecast list due today. */
  public void setForecastListDueToday(List<ImmunizationForecastDataBean> forecastListDueToday) {
    this.forecastListDueToday = forecastListDueToday;
  }

  /* Returns the forecast list due later. */
  public List<ImmunizationForecastDataBean> getForecastListDueLater() {
    return forecastListDueLater;
  }

  /* Updates the forecast list due later. */
  public void setForecastListDueLater(List<ImmunizationForecastDataBean> forecastListDueLater) {
    this.forecastListDueLater = forecastListDueLater;
  }

  /* Initializes forecast runner state from the supplied values. */
  public ForecastRunner(VaccineForecastManager vaccineForecastManager) throws Exception {
    this.vaccineForecastManager = vaccineForecastManager;
  }

  /* Returns the text report. */
  public String getTextReport(boolean dueUseEarly) {
    StringWriter stringOut = new StringWriter();
    PrintWriter out = new PrintWriter(stringOut);
    ForecastReportPrinter forecastReportPrinter = new ForecastReportPrinter(vaccineForecastManager);
    forecastReportPrinter.printNarrowTextVersionOfForecast(resultList, imms, forecasterScheduleName,
        new DateTime(forecastDate), doseList, out, true, patient.getDob());
    out.close();
    return stringOut.toString();
  }

  /* Prints text report for this component. */
  public void printTextReport(PrintWriter out) {
    ForecastReportPrinter forecastReportPrinter = new ForecastReportPrinter(vaccineForecastManager);
    forecastReportPrinter.printNarrowTextVersionOfForecast(resultList, imms, forecasterScheduleName,
        new DateTime(forecastDate), doseList, out, true, patient.getDob());
    out.close();
  }

  private ForecastOptions forecastOptions = new ForecastOptions();

  /* Returns the forecast options. */
  public ForecastOptions getForecastOptions() {
    return forecastOptions;
  }

  /* Updates the forecast options. */
  public void setForecastOptions(ForecastOptions forecastOptions) {
    this.forecastOptions = forecastOptions;
  }

  private boolean keepDetailLog = false;
  private StringBuffer detailLog = null;

  /* Checks whether keep detail log. */
  public boolean isKeepDetailLog() {
    return keepDetailLog;
  }

  /* Updates the keep detail log. */
  public void setKeepDetailLog(boolean keepDetailLog) {
    this.keepDetailLog = keepDetailLog;
  }

  /* Returns the detail log. */
  public StringBuffer getDetailLog() {
    return detailLog;
  }

  /* Evaluates vaccination history and produces forecast recommendations and
   * dose details. */
  public void forecast() throws Exception {

    ForecastHandlerCore forecastHandlerCore = new ForecastHandlerCore(vaccineForecastManager);
    forecastHandlerCore.setKeepDetailLog(keepDetailLog);
    forecasterScheduleName = forecastHandlerCore.forecast(doseList, patient, imms,
        new DateTime(forecastDate), traceMap, resultList, forecastOptions);
    if (keepDetailLog) {
      detailLog = forecastHandlerCore.getDetailLog();
    }

    forecastListDueToday = new ArrayList<ImmunizationForecastDataBean>();
    forecastListDueLater = new ArrayList<ImmunizationForecastDataBean>();
    traceMap.remove(ImmunizationForecastDataBean.PERTUSSIS);
    for (ImmunizationForecastDataBean forecastExamine : resultList) {

      if (forecastExamine.getForecastName().equals(ImmunizationForecastDataBean.MMR)) {
        traceMap.remove(ImmunizationForecastDataBean.MEASLES);
        traceMap.remove(ImmunizationForecastDataBean.MUMPS);
        traceMap.remove(ImmunizationForecastDataBean.RUBELLA);
      }
      if (forecastExamine.getForecastName().equals(ImmunizationForecastDataBean.DTAP)
          || forecastExamine.getForecastName().equals(ImmunizationForecastDataBean.TDAP)
          || forecastExamine.getForecastName().equals(ImmunizationForecastDataBean.TD)) {
        traceMap.remove(ImmunizationForecastDataBean.DIPHTHERIA);
      }

      if (forecastExamine.getStatusDescriptionInternal()
          .equals(ImmunizationForecastDataBean.STATUS_DESCRIPTION_DUE)
          || forecastExamine.getStatusDescriptionInternal()
              .equals(ImmunizationForecastDataBean.STATUS_DESCRIPTION_OVERDUE)) {
        forecastListDueToday.add(forecastExamine);
        traceMap.remove(forecastExamine.getForecastName());
      } else if (forecastExamine.getStatusDescriptionInternal()
          .equals(ImmunizationForecastDataBean.STATUS_DESCRIPTION_DUE_LATER)) {
        forecastListDueLater.add(forecastExamine);
        traceMap.remove(forecastExamine.getForecastName());
      }
    }
    ForecastHandlerCore.sort(forecastListDueToday);
    ForecastHandlerCore.sort(resultList);

  }
}
