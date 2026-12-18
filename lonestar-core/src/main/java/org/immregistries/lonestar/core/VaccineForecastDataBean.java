package org.immregistries.lonestar.core;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.immregistries.lonestar.core.api.impl.ForecastAntigen;
import org.immregistries.lonestar.core.decisionLogic.DecisionLogic;
import org.immregistries.lonestar.core.decisionLogic.DecisionLogicFactory;
import org.immregistries.lonestar.core.logic.Event;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

/* VaccineForecastDataBean
 * Represents vaccine schedule definitions, indications, and transitions.
 */
public class VaccineForecastDataBean {
  // private static Map<String, List<Schedule>> indications = new
  // HashMap<String, List<Schedule>>();

  private String forecastCode = "";
  private String forecastLabel = "";
  private int sortOrder = 0;
  private Map<String, NamedVaccine> vaccines = new HashMap<String, NamedVaccine>();
  private Map<String, Schedule> schedules = new HashMap<String, Schedule>();
  private Seasonal seasonal = null;
  private List<Transition> transitionList = new ArrayList<Transition>();
  private Map<String, DecisionLogic> decisionLogicMap = new HashMap<String, DecisionLogic>();
  private List<InvalidateSameDay> invalidateSameDayList = new ArrayList<InvalidateSameDay>();

  /* Returns the invalidate same day list. */
  public List<InvalidateSameDay> getInvalidateSameDayList() {
    return invalidateSameDayList;
  }

  /* Updates the invalidate same day list. */
  public void setInvalidateSameDayList(List<InvalidateSameDay> invalidateSameDayList) {
    this.invalidateSameDayList = invalidateSameDayList;
  }

  /* Initializes vaccine forecast data bean state from the supplied values. */
  protected VaccineForecastDataBean() {
    // default for ForecastSchedule to build object
  }

  /* Initializes vaccine forecast data bean state from the supplied values. */
  public VaccineForecastDataBean(String source, VaccineForecastManagerInterface forecastManager)
      throws Exception {
    try {
      DocumentBuilderFactory factory;
      DocumentBuilder builder;
      factory = org.immregistries.lonestar.core.SecureXml.documentBuilderFactory();
      factory.setIgnoringComments(true);
      factory.setIgnoringElementContentWhitespace(true);
      factory.setNamespaceAware(true);
      builder = factory.newDocumentBuilder();
      InputStream is = this.getClass().getClassLoader().getResourceAsStream(source);
      processDocument(builder.parse(new InputSource(is)), forecastManager);
    } catch (Exception exception) {
      throw new Exception("Unable to read XML definition " + source, exception);
    }
  }

  /* Returns the decision logic. */
  public DecisionLogic getDecisionLogic(String name) {
    return decisionLogicMap.get(name);
  }

  /* Processes document for this component. */
  protected Object processDocument(Document node, VaccineForecastManagerInterface forecastManager)
      throws Exception {
    Node n = node.getFirstChild();
    if (n != null) {
      processNode(n, forecastManager);
    }
    return null;
  }

  /* Processes node for this component. */
  protected void processNode(Node n, VaccineForecastManagerInterface forecastManager)
      throws Exception {
    String name = n.getNodeName();
    if (!name.equals("forecast")) {
      throw new Exception(
          "Root node in definition xml should be 'forecast', instead found '" + name + "'");
    }
    forecastCode = DomUtils.getAttributeValue(n, "seriesName");
    if (forecastCode == null || forecastCode.equals("")) {
      throw new Exception("forecastCode attribute is missing on forecast tag");
    }
    ForecastAntigen forecastAntigen = ForecastAntigen.getForecastAntigen(forecastCode);
    if (forecastAntigen != null) {
      forecastLabel = forecastAntigen.getForecastLabel();
      sortOrder = forecastAntigen.getSortOrder();
    }
    String completesString = DomUtils.getAttributeValue(n, "completes");
    if (completesString.equals("")) {
      completesString = forecastCode;
    }
    String[] completes = completesString.split("\\,");
    if (completes.length == 0 || completes[0] == null || completes[0].equals("")) {
      throw new Exception("completes must indicate at least one completion for forecastCode "
          + forecastCode + ", trying to read '" + completesString + "'");
    }
    List<ForecastAntigen> completesList = new ArrayList<ForecastAntigen>();
    for (String complete : completes) {
      ForecastAntigen fa = ForecastAntigen.getForecastAntigen(complete);
      if (fa == null) {
        throw new Exception("forecastCode '" + complete
            + "' in completes string is not recognized for forecastCode " + forecastCode);
      }
      completesList.add(fa);
    }
    NodeList l = n.getChildNodes();
    for (int i = 0, icount = l.getLength(); i < icount; i++) {
      n = l.item(i);
      name = n.getNodeName();
      processScheduleOrVaccine(n, name, completesList, forecastCode, forecastManager);
    }
  }

  /* Processes schedule or vaccine for this component. */
  private void processScheduleOrVaccine(Node n, String name, List<ForecastAntigen> completesList,
      String forecastCode, VaccineForecastManagerInterface forecastManager) throws Exception {
    if (name != null) {
      if (name.equals("schedule")) {
        Schedule schedule = new Schedule();
        schedule.setForecastCode(forecastCode);
        schedule.setCompletesList(completesList);
        schedule.setScheduleName(DomUtils.getAttributeValue(n, "scheduleName"));
        schedule.setLabel(DomUtils.getAttributeValue(n, "label"));
        schedule.setDose(DomUtils.getAttributeValue(n, "dose"));
        schedule.setIndication(DomUtils.getAttributeValue(n, "indication"));
        if (schedule.getIndication().toUpperCase().startsWith("AGE ")) {
          schedule.setIndicationAge(new TimePeriod(schedule.getIndication().substring(4)));
          schedule.setIndication("AGE");
        }
        String indicationEndString = DomUtils.getAttributeValue(n, "indicationEnd");
        if (!indicationEndString.equals("")) {
          schedule.setIndicationEndAge(new TimePeriod(indicationEndString));
        }
        addToIndicationList(schedule, forecastManager);
        schedules.put(schedule.getScheduleName(), schedule);
        NodeList l = n.getChildNodes();
        for (int i = 0, icount = l.getLength(); i < icount; i++) {
          n = l.item(i);
          name = n.getNodeName();
          processScheduleItem(n, name, schedule);
          if (schedule.getIndicates() == null) {
            throw new Exception("No indicates defined for schedule " + schedule.getScheduleName());
          }
        }
        schedule.convertIndicateFromListToArray();
        schedule.convertContraindicateFromListToArray();
        schedule.checkForConsistency();
      } else if (name.equals("vaccine")) {
        NamedVaccine namedVaccine = new NamedVaccine();
        String vaccineName = DomUtils.getAttributeValue(n, "vaccineName");
        if (vaccineName == null || vaccineName.equals("")) {
          throw new Exception("vaccineName attribute is missing on vaccine tag");
        }
        String vaccineIds = DomUtils.getAttributeValue(n, "vaccineIds");
        if (vaccineIds == null || vaccineIds.equals("")) {
          throw new Exception("vaccineIds attribute is missing on vaccine tag");
        }
        namedVaccine.setVaccineIds(vaccineIds);
        namedVaccine.setVaccineName(vaccineName);
        String validStartDate = DomUtils.getAttributeValue(n, "validStartDate");
        if (validStartDate != null && validStartDate.length() > 0) {
          SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
          namedVaccine.setValidStartDate(sdf.parse(validStartDate));
        }
        String validAge = DomUtils.getAttributeValue(n, "validAge");
        if (validAge != null && validAge.length() > 0) {
          namedVaccine.setValidAge(new TimePeriod(validAge));
        }
        vaccines.put(vaccineName.toUpperCase(), namedVaccine);
      } else if (name.equals("invalidateSameDay")) {
        InvalidateSameDay invalidateSameDay = new InvalidateSameDay();
        String vaccineName = DomUtils.getAttributeValue(n, "vaccineName");
        invalidateSameDay.setInvalidateVaccineName(vaccineName);
        invalidateSameDay.setInvalidateVaccines(convertToVaccineIds(vaccineName));
        vaccineName = DomUtils.getAttributeValue(n, "ifGiven");
        invalidateSameDay.setIfGivenVaccineName(vaccineName);
        invalidateSameDay.setIfGivenVaccines(convertToVaccineIds(vaccineName));
        invalidateSameDayList.add(invalidateSameDay);
      } else if (name.equals("seasonal")) {
        seasonal = new Seasonal();
        String seasonalDue = DomUtils.getAttributeValue(n, "due");
        String seasonalOverdue = DomUtils.getAttributeValue(n, "overdue");
        String seasonalEnd = DomUtils.getAttributeValue(n, "end");
        String seasonalFinished = DomUtils.getAttributeValue(n, "finished");
        seasonal.setDue(new TimePeriod(seasonalDue));
        seasonal.setOverdue(new TimePeriod(seasonalOverdue));
        seasonal.setEnd(new TimePeriod(seasonalEnd));
        if (seasonalFinished != null && !seasonalFinished.equals("")) {
          seasonal.setFinished(new TimePeriod(seasonalFinished));
        }
      } else if (name.equals("transition")) {
        Transition transition = new Transition();
        String transitionName = DomUtils.getAttributeValue(n, "name");
        String transitionAge = DomUtils.getAttributeValue(n, "age");
        int transitionVaccineId = DomUtils.getAttributeValueInt(n, "vaccineId");
        transition.setName(transitionName);
        transition.setAge(new TimePeriod(transitionAge));
        transition.setVaccineId(transitionVaccineId);
        transitionList.add(transition);
      } else if (name.equals("decisionLogic")) {
        String decisionLogicName = DomUtils.getAttributeValue(n, "name");
        DecisionLogic decisionLogic = DecisionLogicFactory.getDecisionLogic(decisionLogicName);
        if (decisionLogic != null) {
          NodeList l = n.getChildNodes();
          for (int i = 0, icount = l.getLength(); i < icount; i++) {
            n = l.item(i);
            name = n.getNodeName();
            processDecisionLogicItem(n, name, decisionLogic);
          }
          decisionLogicMap.put(decisionLogicName, decisionLogic);
        }
      }
    }
  }

  /* Adds to indication list for this component. */
  private void addToIndicationList(Schedule schedule,
      VaccineForecastManagerInterface forecastManager) throws Exception {
    if (schedule.getIndication() != null && !schedule.getIndication().equals("")) {
      Map<String, List<Schedule>> indicationsMap = forecastManager.getIndicationsMap();
      List<Schedule> indicationList = indicationsMap.get(schedule.getIndication());
      if (indicationList == null) {
        indicationList = new ArrayList<Schedule>();
        indicationsMap.put(schedule.getIndication(), indicationList);
      }
      indicationList.add(schedule);
    }
  }

  /* Processes decision logic item for this component. */
  private void processDecisionLogicItem(Node n, String name, DecisionLogic decisionLogic)
      throws Exception {
    if (name != null) {
      String mapName = DomUtils.getAttributeValue(n, "name");
      String mapValue = DomUtils.getAttributeValue(n, "value");
      if (name.equals("constant")) {
        decisionLogic.getConstantMap().put(mapName, mapValue);
      } else if (name.equals("transition")) {
        decisionLogic.getTransitionMap().put(mapName, mapValue);
      }
    }
  }

  /* Processes schedule item for this component. */
  private void processScheduleItem(Node n, String name, Schedule schedule) throws Exception {
    if (name != null) {
      if (name.equals("indicationCriteria")) {
        IndicationCriteria indicationCriteria = new IndicationCriteria();
        schedule.setIndicationCriteria(indicationCriteria);
        indicationCriteria.setAfterAge(new TimePeriod(DomUtils.getAttributeValue(n, "afterAge")));
        indicationCriteria.setBeforeAge(new TimePeriod(DomUtils.getAttributeValue(n, "beforeAge")));
        String vaccineName = DomUtils.getAttributeValue(n, "vaccineName");
        indicationCriteria.setVaccineName(vaccineName);
        indicationCriteria.setVaccines(convertToVaccineIds(vaccineName));
      } else if (name.equals("valid")) {
        schedule.setValidAge(new TimePeriod(DomUtils.getAttributeValue(n, "age")));
        schedule.setValidInterval(new TimePeriod(DomUtils.getAttributeValue(n, "interval")));
        schedule.setValidGrace(new TimePeriod(DomUtils.getAttributeValue(n, "grace")));
        String intervalGraceString = DomUtils.getAttributeValue(n, "intervalGrace");
        if (!intervalGraceString.equals("")) {
          schedule.setValidIntervalGrace(new TimePeriod(intervalGraceString));
        }
      } else if (name.equals("early")) {
        schedule.setEarlyAge(new TimePeriod(DomUtils.getAttributeValue(n, "age")));
        schedule.setEarlyInterval(new TimePeriod(DomUtils.getAttributeValue(n, "interval")));
      } else if (name.equals("due")) {
        schedule.setDueAge(new TimePeriod(DomUtils.getAttributeValue(n, "age")));
        schedule.setDueInterval(new TimePeriod(DomUtils.getAttributeValue(n, "interval")));
      } else if (name.equals("earlyOverdue")) {
        schedule.setEarlyOverdueAge(new TimePeriod(DomUtils.getAttributeValue(n, "age")));
        schedule.setEarlyOverdueInterval(new TimePeriod(DomUtils.getAttributeValue(n, "interval")));
      } else if (name.equals("overdue")) {
        schedule.setOverdueAge(new TimePeriod(DomUtils.getAttributeValue(n, "age")));
        schedule.setOverdueInterval(new TimePeriod(DomUtils.getAttributeValue(n, "interval")));
      } else if (name.equals("finished")) {
        schedule.setFinishedAge(new TimePeriod(DomUtils.getAttributeValue(n, "age")));
        schedule.setFinishedInterval(new TimePeriod(DomUtils.getAttributeValue(n, "interval")));
      } else if (name.equals("assumeComplete")) {
        schedule.setAssumeCompleteAge(new TimePeriod(DomUtils.getAttributeValue(n, "age")));
        schedule.setAssumeCompleteReason(DomUtils.getAttributeValue(n, "reason"));
      } else if (name.equals("after-invalid")) {
        schedule.setAfterInvalidInterval(new TimePeriod(DomUtils.getAttributeValue(n, "interval")));
        schedule.setAfterInvalidGrace(new TimePeriod(DomUtils.getAttributeValue(n, "grace")));
      } else if (name.equals("after-contra")) {
        schedule.setAfterContraInterval(new TimePeriod(DomUtils.getAttributeValue(n, "interval")));
        schedule.setAfterContraGrace(new TimePeriod(DomUtils.getAttributeValue(n, "grace")));
      } else if (name.equals("before-previous")) {
        schedule
            .setBeforePreviousInterval(new TimePeriod(DomUtils.getAttributeValue(n, "interval")));
        schedule.setBeforePreviousGrace(new TimePeriod(DomUtils.getAttributeValue(n, "grace")));
      } else if (name.equals("pos")) {
        schedule.setPosColumn(DomUtils.getAttributeValueInt(n, "column"));
        schedule.setPosRow(DomUtils.getAttributeValueInt(n, "row"));
      } else if (name.equals("recommend")) {
        String recommendString = DomUtils.getAttributeValue(n, "seriesName");
        if (!recommendString.equals("")) {
          ForecastAntigen fa = ForecastAntigen.getForecastAntigen(recommendString);
          schedule.setRecommend(fa);
        }
      } else if (name.equals("completed")) {
        String completedString = DomUtils.getAttributeValue(n, "seriesName");
        if (!completedString.equals("")) {
          ForecastAntigen fa = ForecastAntigen.getForecastAntigen(completedString);
          schedule.setCompleted(fa);
        }
      } else if (name.equals("contraindicate")) {
        Contraindicate contraindicate = new Contraindicate();
        String vaccineName = DomUtils.getAttributeValue(n, "vaccineName");
        contraindicate.setVaccineName(vaccineName);
        contraindicate.setVaccines(convertToVaccineIds(vaccineName));
        contraindicate.setAge(new TimePeriod(DomUtils.getAttributeValue(n, "age")));
        contraindicate
            .setAfterInterval(new TimePeriod(DomUtils.getAttributeValue(n, "afterInterval")));
        contraindicate.setReason(DomUtils.getAttributeValue(n, "reason"));
        contraindicate.setGrace(new TimePeriod(DomUtils.getAttributeValue(n, "grace")));
        contraindicate.setAgainst(DomUtils.getAttributeValue(n, "against"));
        if (contraindicate.hasAgainst()) {
          contraindicate.setAgainstVaccines(convertToVaccineIds(contraindicate.getAgainst()));
          contraindicate.setAgainstContra(DomUtils.getAttributeValue(n, "contra"));
          contraindicate.setAgainstAllowed(DomUtils.getAttributeValue(n, "allowed"));
        }
        schedule.getContraindicateList().add(contraindicate);
      } else if (name.equals("indicate")) {
        Indicate indicate = new Indicate();
        String vaccineName = DomUtils.getAttributeValue(n, "vaccineName");
        indicate.setVaccineName(vaccineName);
        indicate.setVaccines(convertToVaccineIds(vaccineName));
        String previousVaccineName = DomUtils.getAttributeValue(n, "previousVaccineName");
        indicate.setPreviousVaccineName(previousVaccineName);
        indicate.setPreviousVaccines(convertToVaccineIds(previousVaccineName));
        String historyOfVaccineName = DomUtils.getAttributeValue(n, "historyOfVaccineName");
        indicate.setHistoryOfVaccines(convertToVaccineIds(historyOfVaccineName));
        indicate.setHistoryOfVaccineName(historyOfVaccineName);
        indicate.setHistoryOfVaccineValidAge(readValidAge(historyOfVaccineName));
        indicate.setScheduleName(DomUtils.getAttributeValue(n, "schedule"));
        indicate.setAge(new TimePeriod(DomUtils.getAttributeValue(n, "age")));
        indicate.setMinInterval(new TimePeriod(DomUtils.getAttributeValue(n, "minInterval")));
        indicate.setMaxInterval(new TimePeriod(DomUtils.getAttributeValue(n, "maxInterval")));
        indicate.setReason(DomUtils.getAttributeValue(n, "reason"));
        indicate.setSeasonCompleted(
            "Yes".equalsIgnoreCase(DomUtils.getAttributeValue(n, "seasonCompleted")));
        indicate.setHasHad(DomUtils.getAttributeValue(n, "hasHad"));
        if (indicate.isHashHad()) {
          indicate.setHasHadVaccines(convertToVaccineIds(indicate.getHasHad()));
        }
        schedule.getIndicateList().add(indicate);
      }
    }
  }

  /* Reads valid age for this component. */
  public TimePeriod readValidAge(String vaccineName) throws Exception {
    if (vaccineName == null || vaccineName.equals("")) {
      return null;
    }
    NamedVaccine namedVaccine = vaccines.get(vaccineName.toUpperCase());
    if (namedVaccine == null) {
      throw new Exception("Unrecognized vaccine name '" + vaccineName + "'");
    }
    return namedVaccine.getValidAge();

  }

  /* Converts to vaccine ids for this component. */
  public ValidVaccine[] convertToVaccineIds(String vaccineName) throws Exception {
    if (vaccineName == null || vaccineName.length() == 0) {
      return new ValidVaccine[0];
    }
    NamedVaccine namedVaccine = vaccines.get(vaccineName.toUpperCase());
    if (namedVaccine == null) {
      throw new Exception("Unrecognized vaccine name '" + vaccineName + "'");
    }
    String vaccineString = namedVaccine.getVaccineIds();
    if (vaccineString == null) {
      throw new Exception("Unrecognized vaccine name '" + vaccineName + "'");
    }
    String[] vaccNames = vaccineString.split("\\,");
    ValidVaccine[] validVaccines = new ValidVaccine[vaccNames.length];
    for (int i = 0; i < vaccNames.length; i++) {
      ValidVaccine validVaccine = new ValidVaccine();
      validVaccines[i] = validVaccine;
      String vaccName = vaccNames[i].trim();
      try {
        validVaccine.setVaccineId(Integer.parseInt(vaccName));
      } catch (NumberFormatException nfe) {
        validVaccine.setVaccineId(0);
      }
      if (validVaccine.getVaccineId() == 0) {
        throw new IllegalArgumentException(
            "Unrecognized vaccine '" + vaccName + "', must be vaccine id");
      }
      validVaccine.setValidStartDate(namedVaccine.getValidStartDate());
      validVaccine.setValidAge(namedVaccine.getValidAge());
    }
    return validVaccines;
  }

  /* Schedule
   * Holds dose timing, indications, and transitions for one schedule state.
   */
  public class Schedule {
    private String forecastCode = "";
    private List<ForecastAntigen> completesList = new ArrayList<ForecastAntigen>();
    private String scheduleName = "";
    private String label = "";
    private TimePeriod validAge = null;
    private TimePeriod validInterval = null;
    private TimePeriod validGrace = null;
    private TimePeriod validIntervalGrace = null;
    private TimePeriod earlyAge = null;
    private TimePeriod earlyInterval = null;
    private TimePeriod earlyOverdueAge = null;
    private TimePeriod earlyOverdueInterval = null;
    private TimePeriod dueAge = null;
    private TimePeriod dueInterval = null;
    private TimePeriod overdueAge = null;
    private TimePeriod overdueInterval = null;
    private TimePeriod finishedAge = null;
    private TimePeriod assumeCompleteAge = null;
    private String assumeCompleteReason = "";
    private TimePeriod finishedInterval = null;
    private TimePeriod afterInvalidInterval = null;
    private TimePeriod afterInvalidGrace = null;
    private TimePeriod afterContraInterval = null;
    private TimePeriod afterContraGrace = null;
    private TimePeriod beforePreviousInterval = null;
    private TimePeriod beforePreviousGrace = null;
    private Indicate[] indicates = new Indicate[0];
    private Contraindicate[] contraindicates = new Contraindicate[0];
    private List<Indicate> indicateList = new ArrayList<Indicate>();
    private List<Contraindicate> contraindicateList = new ArrayList<Contraindicate>();
    private ForecastAntigen recommend = null;
    private ForecastAntigen completed = null;
    private String dose = "";
    private String indication = "";
    private TimePeriod indicationAge = null;
    private TimePeriod indicationEndAge = null;
    private int posColumn = 0;
    private int posRow = 0;
    private IndicationCriteria indicationCriteria = null;

    /* Returns the completes list. */
    public List<ForecastAntigen> getCompletesList() {
      return completesList;
    }

    /* Updates the completes list. */
    public void setCompletesList(List<ForecastAntigen> completesList) {
      this.completesList = completesList;
    }

    /* Returns the indication end age. */
    public TimePeriod getIndicationEndAge() {
      return indicationEndAge;
    }

    /* Updates the indication end age. */
    public void setIndicationEndAge(TimePeriod indicationEndAge) {
      this.indicationEndAge = indicationEndAge;
    }

    /* Returns the indication age. */
    public TimePeriod getIndicationAge() {
      return indicationAge;
    }

    /* Updates the indication age. */
    public void setIndicationAge(TimePeriod indicationAge) {
      this.indicationAge = indicationAge;
    }

    /* Returns the recommend. */
    public ForecastAntigen getRecommend() {
      return recommend;
    }

    /* Updates the recommend. */
    public void setRecommend(ForecastAntigen recommend) {
      this.recommend = recommend;
    }

    /* Returns the assume complete age. */
    public TimePeriod getAssumeCompleteAge() {
      return assumeCompleteAge;
    }

    /* Returns the completed. */
    public ForecastAntigen getCompleted() {
      return completed;
    }

    /* Updates the completed. */
    public void setCompleted(ForecastAntigen completed) {
      this.completed = completed;
    }

    /* Updates the assume complete age. */
    public void setAssumeCompleteAge(TimePeriod assumeCompleteAge) {
      this.assumeCompleteAge = assumeCompleteAge;
    }

    /* Returns the assume complete reason. */
    public String getAssumeCompleteReason() {
      return assumeCompleteReason;
    }

    /* Updates the assume complete reason. */
    public void setAssumeCompleteReason(String assumeCompleteReason) {
      this.assumeCompleteReason = assumeCompleteReason;
    }

    /* Returns the early overdue age. */
    public TimePeriod getEarlyOverdueAge() {
      return earlyOverdueAge;
    }

    /* Updates the early overdue age. */
    public void setEarlyOverdueAge(TimePeriod earlyOverdueAge) {
      this.earlyOverdueAge = earlyOverdueAge;
    }

    /* Returns the early overdue interval. */
    public TimePeriod getEarlyOverdueInterval() {
      return earlyOverdueInterval;
    }

    /* Updates the early overdue interval. */
    public void setEarlyOverdueInterval(TimePeriod earlyOverdueInterval) {
      this.earlyOverdueInterval = earlyOverdueInterval;
    }

    /* Returns the indication criteria. */
    public IndicationCriteria getIndicationCriteria() {
      return indicationCriteria;
    }

    /* Updates the indication criteria. */
    public void setIndicationCriteria(IndicationCriteria indicateCriteria) {
      this.indicationCriteria = indicateCriteria;
    }

    /* Returns the pos column. */
    public int getPosColumn() {
      return posColumn;
    }

    /* Updates the pos column. */
    public void setPosColumn(int posColumn) {
      this.posColumn = posColumn;
    }

    /* Returns the pos row. */
    public int getPosRow() {
      return posRow;
    }

    /* Updates the pos row. */
    public void setPosRow(int posRow) {
      this.posRow = posRow;
    }

    /* Checks for consistency for this component. */
    private void checkForConsistency() throws Exception {
      if (validAge.isEmpty() && validInterval.isEmpty()) {
        throw new Exception("Valid age or valid interval must be defined");
      }
      if (dueAge.isEmpty() && dueInterval.isEmpty()) {
        throw new Exception("Due age or due interval must be defined");
      }
      if (overdueAge.isEmpty() && overdueInterval.isEmpty()) {
        throw new Exception("Overdue age or overdue interval must be defined");
      }
    }

    /* Returns the forecast code. */
    public String getForecastCode() {
      return forecastCode;
    }

    /* Updates the forecast code. */
    public void setForecastCode(String forecastCode) {
      this.forecastCode = forecastCode;
    }

    /* Returns the vaccine forecast. */
    public VaccineForecastDataBean getVaccineForecast() {
      return VaccineForecastDataBean.this;
    }

    /* Returns the schedule name. */
    public String getScheduleName() {
      return scheduleName;
    }

    /* Updates the schedule name. */
    public void setScheduleName(String scheduleName) {
      this.scheduleName = scheduleName;
    }

    /* Returns the label. */
    public String getLabel() {
      return label;
    }

    /* Updates the label. */
    public void setLabel(String label) {
      this.label = label;
    }

    /* Returns the valid age. */
    public TimePeriod getValidAge() {
      return validAge;
    }

    /* Updates the valid age. */
    public void setValidAge(TimePeriod validAge) {
      this.validAge = validAge;
    }

    /* Returns the valid interval. */
    public TimePeriod getValidInterval() {
      return validInterval;
    }

    /* Updates the valid interval. */
    public void setValidInterval(TimePeriod validInterval) {
      this.validInterval = validInterval;
    }

    /* Returns the due age. */
    public TimePeriod getDueAge() {
      return dueAge;
    }

    /* Updates the due age. */
    public void setDueAge(TimePeriod dueAge) {
      this.dueAge = dueAge;
    }

    /* Returns the due interval. */
    public TimePeriod getDueInterval() {
      return dueInterval;
    }

    /* Updates the due interval. */
    public void setDueInterval(TimePeriod dueInterval) {
      this.dueInterval = dueInterval;
    }

    /* Returns the overdue age. */
    public TimePeriod getOverdueAge() {
      return overdueAge;
    }

    /* Updates the overdue age. */
    public void setOverdueAge(TimePeriod overdueAge) {
      this.overdueAge = overdueAge;
    }

    /* Returns the overdue interval. */
    public TimePeriod getOverdueInterval() {
      return overdueInterval;
    }

    /* Updates the overdue interval. */
    public void setOverdueInterval(TimePeriod overdueInterval) {
      this.overdueInterval = overdueInterval;
    }

    /* Returns the finished age. */
    public TimePeriod getFinishedAge() {
      return finishedAge;
    }

    /* Updates the finished age. */
    public void setFinishedAge(TimePeriod finishedAge) {
      this.finishedAge = finishedAge;
    }

    /* Returns the finished interval. */
    public TimePeriod getFinishedInterval() {
      return finishedInterval;
    }

    /* Updates the finished interval. */
    public void setFinishedInterval(TimePeriod finishedInterval) {
      this.finishedInterval = finishedInterval;
    }

    /* Returns the after invalid interval. */
    public TimePeriod getAfterInvalidInterval() {
      return afterInvalidInterval;
    }

    /* Updates the after invalid interval. */
    public void setAfterInvalidInterval(TimePeriod afterInvalidInterval) {
      this.afterInvalidInterval = afterInvalidInterval;
    }

    /* Returns the after contra interval. */
    public TimePeriod getAfterContraInterval() {
      return afterContraInterval;
    }

    /* Updates the after contra interval. */
    public void setAfterContraInterval(TimePeriod afterContraInterval) {
      this.afterContraInterval = afterContraInterval;
    }

    /* Returns the indicates. */
    public Indicate[] getIndicates() {
      return indicates;
    }

    /* Updates the indicates. */
    public void setIndicates(Indicate[] indicates) {
      this.indicates = indicates;
    }

    /* Returns the contraindicates. */
    public Contraindicate[] getContraindicates() {
      return contraindicates;
    }

    /* Updates the contraindicates. */
    public void setContraindicates(Contraindicate[] contraindicates) {
      this.contraindicates = contraindicates;
    }

    /* Returns the indicate list. */
    private List<Indicate> getIndicateList() {
      return indicateList;
    }

    /* Converts indicate from list to array for this component. */
    private void convertIndicateFromListToArray() {
      indicates = indicateList.toArray(new Indicate[0]);
      indicateList = null;
    }

    /* Returns the contraindicate list. */
    private List<Contraindicate> getContraindicateList() {
      return contraindicateList;
    }

    /* Converts contraindicate from list to array for this component. */
    private void convertContraindicateFromListToArray() {
      contraindicates = contraindicateList.toArray(new Contraindicate[0]);
      contraindicateList = null;
    }

    /* Returns the dose. */
    public String getDose() {
      return dose;
    }

    /* Updates the dose. */
    public void setDose(String dose) {
      this.dose = dose;
    }

    /* Returns the indication. */
    public String getIndication() {
      return indication;
    }

    /* Updates the indication. */
    public void setIndication(String indication) {
      this.indication = indication;
    }

    /* Returns the early age. */
    public TimePeriod getEarlyAge() {
      return earlyAge;
    }

    /* Updates the early age. */
    public void setEarlyAge(TimePeriod earlyAge) {
      this.earlyAge = earlyAge;
    }

    /* Returns the early interval. */
    public TimePeriod getEarlyInterval() {
      return earlyInterval;
    }

    /* Updates the early interval. */
    public void setEarlyInterval(TimePeriod earlyInterval) {
      this.earlyInterval = earlyInterval;
    }

    /* Returns the before previous interval. */
    public TimePeriod getBeforePreviousInterval() {
      return beforePreviousInterval;
    }

    /* Updates the before previous interval. */
    public void setBeforePreviousInterval(TimePeriod beforePreviousInterval) {
      this.beforePreviousInterval = beforePreviousInterval;
    }

    /* Returns the valid interval grace. */
    public TimePeriod getValidIntervalGrace() {
      return validIntervalGrace;
    }

    /* Updates the valid interval grace. */
    public void setValidIntervalGrace(TimePeriod validIntervalGrace) {
      this.validIntervalGrace = validIntervalGrace;
    }

    /* Returns the valid grace. */
    public TimePeriod getValidGrace() {
      return validGrace;
    }

    /* Updates the valid grace. */
    public void setValidGrace(TimePeriod validGrace) {
      this.validGrace = validGrace;
    }

    /* Returns the after invalid grace. */
    public TimePeriod getAfterInvalidGrace() {
      return afterInvalidGrace;
    }

    /* Updates the after invalid grace. */
    public void setAfterInvalidGrace(TimePeriod afterInvalidGrace) {
      this.afterInvalidGrace = afterInvalidGrace;
    }

    /* Returns the after contra grace. */
    public TimePeriod getAfterContraGrace() {
      return afterContraGrace;
    }

    /* Updates the after contra grace. */
    public void setAfterContraGrace(TimePeriod afterContraGrace) {
      this.afterContraGrace = afterContraGrace;
    }

    /* Returns the before previous grace. */
    public TimePeriod getBeforePreviousGrace() {
      return beforePreviousGrace;
    }

    /* Updates the before previous grace. */
    public void setBeforePreviousGrace(TimePeriod beforePreviousGrace) {
      this.beforePreviousGrace = beforePreviousGrace;
    }

    /* Updates the indicate list. */
    public void setIndicateList(List<Indicate> indicateList) {
      this.indicateList = indicateList;
    }

    /* Updates the contraindicate list. */
    public void setContraindicateList(List<Contraindicate> contraindicateList) {
      this.contraindicateList = contraindicateList;
    }

    /* Returns the vaccines. */
    public Map<String, NamedVaccine> getVaccines() {
      return vaccines;
    }

  }

  /* Contraindicate
   * Describes a contraindication condition for a vaccine schedule.
   */
  public class Contraindicate {
    private ValidVaccine[] vaccines = new ValidVaccine[0];
    private String vaccineName = "";
    private TimePeriod age = null;
    private TimePeriod afterInterval = null;
    private TimePeriod grace = null;
    private String reason = "";
    private String against = "";
    private ValidVaccine[] againstVaccines = new ValidVaccine[0];
    private String againstContra = "";
    private String againstAllowed = "";

    /* Returns the against contra. */
    public String getAgainstContra() {
      return againstContra;
    }

    /* Updates the against contra. */
    public void setAgainstContra(String againstContra) {
      this.againstContra = againstContra;
    }

    /* Returns the against allowed. */
    public String getAgainstAllowed() {
      return againstAllowed;
    }

    /* Updates the against allowed. */
    public void setAgainstAllowed(String againstAllowed) {
      this.againstAllowed = againstAllowed;
    }

    /* Returns the against vaccines. */
    public ValidVaccine[] getAgainstVaccines() {
      return againstVaccines;
    }

    /* Updates the against vaccines. */
    public void setAgainstVaccines(ValidVaccine[] againstVaccines) {
      this.againstVaccines = againstVaccines;
    }

    /* Returns the against. */
    public String getAgainst() {
      return against;
    }

    /* Checks for against. */
    public boolean hasAgainst() {
      return against != null && against.length() > 0;
    }

    /* Updates the against. */
    public void setAgainst(String against) {
      this.against = against;
    }

    /* Returns the grace. */
    public TimePeriod getGrace() {
      return grace;
    }

    /* Updates the grace. */
    public void setGrace(TimePeriod grace) {
      this.grace = grace;
    }

    /* Returns the vaccine name. */
    public String getVaccineName() {
      return vaccineName;
    }

    /* Updates the vaccine name. */
    public void setVaccineName(String vaccineName) {
      this.vaccineName = vaccineName;
    }

    /* Returns the vaccines. */
    public ValidVaccine[] getVaccines() {
      return vaccines;
    }

    /* Updates the vaccines. */
    public void setVaccines(ValidVaccine[] vaccines) {
      this.vaccines = vaccines;
    }

    /* Returns the age. */
    public TimePeriod getAge() {
      return age;
    }

    /* Updates the age. */
    public void setAge(TimePeriod age) {
      this.age = age;
    }

    /* Returns the after interval. */
    public TimePeriod getAfterInterval() {
      return afterInterval;
    }

    /* Updates the after interval. */
    public void setAfterInterval(TimePeriod afterInterval) {
      this.afterInterval = afterInterval;
    }

    /* Returns the reason. */
    public String getReason() {
      return reason;
    }

    /* Updates the reason. */
    public void setReason(String reason) {
      this.reason = reason;
    }

  }

  /* IndicationCriteria
   * Defines a condition used to select an applicable schedule indication.
   */
  public class IndicationCriteria {
    private TimePeriod afterAge = null;
    private TimePeriod beforeAge = null;
    private String vaccineName = "";
    private ValidVaccine[] vaccines = new ValidVaccine[0];

    /* Returns the vaccine name. */
    public String getVaccineName() {
      return vaccineName;
    }

    /* Updates the vaccine name. */
    public void setVaccineName(String vaccineName) {
      this.vaccineName = vaccineName;
    }

    /* Returns the after age. */
    public TimePeriod getAfterAge() {
      return afterAge;
    }

    /* Updates the after age. */
    public void setAfterAge(TimePeriod afterAge) {
      this.afterAge = afterAge;
    }

    /* Returns the before age. */
    public TimePeriod getBeforeAge() {
      return beforeAge;
    }

    /* Updates the before age. */
    public void setBeforeAge(TimePeriod beforeAge) {
      this.beforeAge = beforeAge;
    }

    /* Returns the vaccines. */
    public ValidVaccine[] getVaccines() {
      return vaccines;
    }

    /* Updates the vaccines. */
    public void setVaccines(ValidVaccine[] vaccines) {
      this.vaccines = vaccines;
    }

  }

  /* Indicate
   * Groups criteria and actions for a schedule indication.
   */
  public class Indicate {
    private ValidVaccine[] vaccines = new ValidVaccine[0];
    private String scheduleName = "";
    private TimePeriod age = null;
    private TimePeriod minInterval = null;
    private TimePeriod maxInterval = null;
    private String vaccineName = "";
    private String previousVaccineName = "";
    private String historyOfVaccineName = "";
    private TimePeriod historyOfVaccineValidAge = null;
    private ValidVaccine[] previousVaccines = new ValidVaccine[0];
    private ValidVaccine[] historyOfVaccines = new ValidVaccine[0];
    private String reason = "";
    private boolean seasonCompleted = false;
    private String hasHad = "";
    public ValidVaccine[] hasHadVaccines = new ValidVaccine[0];

    public String SCHEDULE_INVALID = "INVALID";
    public String SCHEDULE_CONTRA = "CONTRA";
    public String SCHEDULE_COMPLETE = "COMPLETE";
    public String SCHEDULE_FINISHED = "FINISHED";

    /* Returns the history of vaccine valid age. */
    public TimePeriod getHistoryOfVaccineValidAge() {
      return historyOfVaccineValidAge;
    }

    /* Updates the history of vaccine valid age. */
    public void setHistoryOfVaccineValidAge(TimePeriod historyOfVaccineValidAge) {
      this.historyOfVaccineValidAge = historyOfVaccineValidAge;
    }

    /* Returns the has had vaccines. */
    public ValidVaccine[] getHasHadVaccines() {
      return hasHadVaccines;
    }

    /* Updates the has had vaccines. */
    public void setHasHadVaccines(ValidVaccine[] hasHadVaccines) {
      this.hasHadVaccines = hasHadVaccines;
    }

    /* Returns the reason. */
    public String getReason() {
      return reason;
    }

    /* Updates the reason. */
    public void setReason(String reason) {
      this.reason = reason;
    }

    /* Checks whether invalid. */
    public boolean isInvalid() {
      return scheduleName != null && scheduleName.equalsIgnoreCase(SCHEDULE_INVALID);
    }

    /* Checks whether contra. */
    public boolean isContra() {
      return scheduleName != null && scheduleName.equalsIgnoreCase(SCHEDULE_CONTRA);
    }

    /* Checks whether complete. */
    public boolean isComplete() {
      return scheduleName != null && scheduleName.equalsIgnoreCase(SCHEDULE_COMPLETE);
    }

    /* Returns the vaccines. */
    public ValidVaccine[] getVaccines() {
      return vaccines;
    }

    /* Updates the vaccines. */
    public void setVaccines(ValidVaccine[] vaccines) {
      this.vaccines = vaccines;
    }

    /* Returns the previous vaccines. */
    public ValidVaccine[] getPreviousVaccines() {
      return previousVaccines;
    }

    /* Updates the previous vaccines. */
    public void setPreviousVaccines(ValidVaccine[] previousVaccines) {
      this.previousVaccines = previousVaccines;
    }

    /* Returns the history of vaccines. */
    public ValidVaccine[] getHistoryOfVaccines() {
      return historyOfVaccines;
    }

    /* Updates the history of vaccines. */
    public void setHistoryOfVaccines(ValidVaccine[] historyOfVaccines) {
      this.historyOfVaccines = historyOfVaccines;
    }

    /* Returns the schedule name. */
    public String getScheduleName() {
      return scheduleName;
    }

    /* Updates the schedule name. */
    public void setScheduleName(String scheduleName) {
      this.scheduleName = scheduleName;
    }

    /* Returns the age. */
    public TimePeriod getAge() {
      return age;
    }

    /* Updates the age. */
    public void setAge(TimePeriod age) {
      this.age = age;
    }

    /* Returns the min interval. */
    public TimePeriod getMinInterval() {
      return minInterval;
    }

    /* Returns the has had. */
    public String getHasHad() {
      return hasHad;
    }

    /* Checks whether hash had. */
    public boolean isHashHad() {
      return hasHad != null && !hasHad.equals("");
    }

    /* Updates the has had. */
    public void setHasHad(String hasHad) {
      this.hasHad = hasHad;
    }

    /* Updates the min interval. */
    public void setMinInterval(TimePeriod minInterval) {
      this.minInterval = minInterval;
    }

    /* Returns the max interval. */
    public TimePeriod getMaxInterval() {
      return maxInterval;
    }

    /* Updates the max interval. */
    public void setMaxInterval(TimePeriod maxInterval) {
      this.maxInterval = maxInterval;
    }

    /* Returns the vaccine name. */
    public String getVaccineName() {
      return vaccineName;
    }

    /* Returns the previous vaccine name. */
    public String getPreviousVaccineName() {
      return previousVaccineName;
    }

    /* Returns the history of vaccine name. */
    public String getHistoryOfVaccineName() {
      return historyOfVaccineName;
    }

    /* Updates the vaccine name. */
    public void setVaccineName(String vaccineName) {
      this.vaccineName = vaccineName;
    }

    /* Updates the previous vaccine name. */
    public void setPreviousVaccineName(String previousVaccineName) {
      this.previousVaccineName = previousVaccineName;
    }

    /* Updates the history of vaccine name. */
    public void setHistoryOfVaccineName(String historyOfVaccineName) {
      this.historyOfVaccineName = historyOfVaccineName;
    }

    /* Checks whether season completed. */
    public boolean isSeasonCompleted() {
      return seasonCompleted;
    }

    /* Updates the season completed. */
    public void setSeasonCompleted(boolean seasonCompleted) {
      this.seasonCompleted = seasonCompleted;
    }

  }

  /* Returns the forecast code. */
  public String getForecastCode() {
    return forecastCode;
  }

  /* Updates the forecast code. */
  public void setForecastCode(String forecastCode) {
    this.forecastCode = forecastCode;
  }

  /* Returns the schedules. */
  public Map<String, Schedule> getSchedules() {
    return schedules;
  }

  /* Updates the schedules. */
  public void setSchedules(Map<String, Schedule> schedules) {
    this.schedules = schedules;
  }

  /* Returns the seasonal. */
  public Seasonal getSeasonal() {
    return seasonal;
  }

  /* Returns the transition list. */
  public List<Transition> getTransitionList() {
    return transitionList;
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

  /* Returns the vaccines. */
  public Map<String, NamedVaccine> getVaccines() {
    return vaccines;
  }

  /* Determines if the specified vaccineId appears in the list of the
   * vaccines for this forecast */
  public boolean isVaccinePresent(String vaccineId) {
    boolean isVaccinePresent = false;
    for (NamedVaccine namedVaccine : vaccines.values()) {
      isVaccinePresent |= namedVaccine.getVaccineIds().contains(vaccineId);
    }
    return isVaccinePresent;
  }

  /* NamedVaccine
   * Associates a vaccine name with its internal identifier.
   */
  public class NamedVaccine {
    private String vaccineIds = "";
    private String vaccineName = "";
    private Date validStartDate = null;
    private TimePeriod validAge = null;

    /* Returns the valid age. */
    public TimePeriod getValidAge() {
      return validAge;
    }

    /* Updates the valid age. */
    public void setValidAge(TimePeriod validAge) {
      this.validAge = validAge;
    }

    /* Returns the vaccine ids. */
    public String getVaccineIds() {
      return vaccineIds;
    }

    /* Updates the vaccine ids. */
    public void setVaccineIds(String vaccineIds) {
      this.vaccineIds = vaccineIds;
    }

    /* Returns the vaccine name. */
    public String getVaccineName() {
      return vaccineName;
    }

    /* Updates the vaccine name. */
    public void setVaccineName(String vaccineName) {
      this.vaccineName = vaccineName;
    }

    /* Returns the valid start date. */
    public Date getValidStartDate() {
      return validStartDate;
    }

    /* Updates the valid start date. */
    public void setValidStartDate(Date validStartDate) {
      this.validStartDate = validStartDate;
    }
  }

  /* InvalidateSameDay
   * Defines vaccine combinations that invalidate doses given on the same day.
   */
  public class InvalidateSameDay {
    private String invalidateVaccineName = "";
    private ValidVaccine[] invalidateVaccines = new ValidVaccine[0];
    private String ifGivenVaccineName = "";
    private ValidVaccine[] ifGivenVaccines = new ValidVaccine[0];

    /* Returns the invalidate vaccine name. */
    public String getInvalidateVaccineName() {
      return invalidateVaccineName;
    }

    /* Updates the invalidate vaccine name. */
    public void setInvalidateVaccineName(String invalidateVaccineName) {
      this.invalidateVaccineName = invalidateVaccineName;
    }

    /* Returns the invalidate vaccines. */
    public ValidVaccine[] getInvalidateVaccines() {
      return invalidateVaccines;
    }

    /* Updates the invalidate vaccines. */
    public void setInvalidateVaccines(ValidVaccine[] invalidateVaccines) {
      this.invalidateVaccines = invalidateVaccines;
    }

    /* Returns the if given vaccine name. */
    public String getIfGivenVaccineName() {
      return ifGivenVaccineName;
    }

    /* Updates the if given vaccine name. */
    public void setIfGivenVaccineName(String ifGivenVaccineName) {
      this.ifGivenVaccineName = ifGivenVaccineName;
    }

    /* Returns the if given vaccines. */
    public ValidVaccine[] getIfGivenVaccines() {
      return ifGivenVaccines;
    }

    /* Updates the if given vaccines. */
    public void setIfGivenVaccines(ValidVaccine[] ifGivenVaccines) {
      this.ifGivenVaccines = ifGivenVaccines;
    }

  }

  /*
   * ValidVaccine
   * Defines a vaccine accepted for a schedule dose and its timing constraints.
   */
  public class ValidVaccine {
    private int vaccineId = 0;
    private Date validStartDate = null;
    private Date validEndDate = null;
    private TimePeriod validAge = null;

    /* Returns the valid age. */
    public TimePeriod getValidAge() {
      return validAge;
    }

    /* Updates the valid age. */
    public void setValidAge(TimePeriod validAge) {
      this.validAge = validAge;
    }

    /* Returns a text representation of this value. */
    @Override
    public String toString() {
      if (validStartDate != null) {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
        return Integer.toString(vaccineId) + " given before " + sdf.format(validStartDate);
      }
      return Integer.toString(vaccineId);
    }

    /* Returns the vaccine id. */
    public int getVaccineId() {
      return vaccineId;
    }

    /* Updates the vaccine id. */
    public void setVaccineId(int vaccineId) {
      this.vaccineId = vaccineId;
    }

    /* Returns the valid start date. */
    public Date getValidStartDate() {
      return validStartDate;
    }

    /* Updates the valid start date. */
    public void setValidStartDate(Date validStartDate) {
      this.validStartDate = validStartDate;
    }

    /* Returns the valid end date. */
    public Date getValidEndDate() {
      return validEndDate;
    }

    /* Updates the valid end date. */
    public void setValidEndDate(Date validEndDate) {
      this.validEndDate = validEndDate;
    }

    /* Checks whether same. */
    public boolean isSame(ImmunizationInterface imm, Event event) {
      return isSame(imm.getVaccineId(), event == null ? null : event.getEventDate());
    }

    /* Checks whether same. */
    public boolean isSame(int vaccineId, Date adminDate) {
      if (this.vaccineId != vaccineId) {
        return false;
      }
      if (adminDate != null) {
        if (validStartDate != null) {
          if (adminDate.before(validStartDate)) {
            return false;
          }
        }
        if (validEndDate != null) {
          if (validEndDate.before(adminDate)) {
            return false;
          }
        }
      }
      return true;
    }
  }

}
