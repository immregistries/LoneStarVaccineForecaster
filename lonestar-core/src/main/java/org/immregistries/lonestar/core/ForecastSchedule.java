package org.immregistries.lonestar.core;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

/******************************************************************************/
/* ForecastSchedule.java                                                      */
/*                                                                            */
/* Loads and organizes vaccine schedules and their configured rules.          */
/******************************************************************************/
public class ForecastSchedule {
  private List<VaccineForecastDataBean> vaccineForecastList =
      new ArrayList<VaccineForecastDataBean>();
  private String scheduleName = "";

  public List<VaccineForecastDataBean> getVaccineForecastList() {
    return vaccineForecastList;
  }

  public void setVaccineForecastList(List<VaccineForecastDataBean> vaccineForecastList) {
    this.vaccineForecastList = vaccineForecastList;
  }

  public String getScheduleName() {
    return scheduleName;
  }

  public void setScheduleName(String scheduleName) {
    this.scheduleName = scheduleName;
  }

  /****************************************************************************/
  /* Initializes forecast schedule state from the supplied values.            */
  /****************************************************************************/
  public ForecastSchedule() {
    // default
  }

  /****************************************************************************/
  /* Initializes from text for this component.                                */
  /****************************************************************************/
  public void initFromText(String text, VaccineForecastManagerInterface forecastManager)
      throws Exception {
    InputStream is = new ByteArrayInputStream(text.getBytes());
    try {
      init(is, forecastManager);
    } catch (Exception exception) {
      throw new Exception("Unable to read XML definition ", exception);
    }
  }

  /****************************************************************************/
  /* Initializes from resource for this component.                            */
  /****************************************************************************/
  public ForecastSchedule initFromResource(String resource,
      VaccineForecastManagerInterface forecastManager) throws Exception {
    InputStream is = this.getClass().getClassLoader().getResourceAsStream(resource);
    if (is == null) {
      throw new Exception(
          "Unable to find XML definition " + resource + " that is required to run forecaster");
    }

    try {
      init(is, forecastManager);
    } catch (Exception exception) {
      throw new Exception("Unable to read XML definition " + resource, exception);
    }
    return this;
  }

  /****************************************************************************/
  /* Initializes resources required to handle requests.                       */
  /****************************************************************************/
  public void init(InputStream is, VaccineForecastManagerInterface forecastManager)
      throws ParserConfigurationException, Exception, SAXException, IOException {
    DocumentBuilderFactory factory;
    DocumentBuilder builder;
    factory = DocumentBuilderFactory.newInstance();
    factory.setIgnoringComments(true);
    factory.setIgnoringElementContentWhitespace(true);
    factory.setNamespaceAware(true);
    builder = factory.newDocumentBuilder();
    processDocument(builder.parse(new InputSource(is)), forecastManager);
  }

  /****************************************************************************/
  /* Processes document for this component.                                   */
  /****************************************************************************/
  protected Object processDocument(Document node, VaccineForecastManagerInterface forecastManager)
      throws Exception {
    Node n = node.getFirstChild();
    if (n != null) {
      processNode(n, forecastManager);
    }
    return null;
  }

  /****************************************************************************/
  /* Processes node for this component.                                       */
  /****************************************************************************/
  private void processNode(Node n, VaccineForecastManagerInterface forecastManager)
      throws Exception {
    String name = n.getNodeName();
    if (!name.equals("schedule")) {
      throw new Exception(
          "Root node in definition xml should be 'schedule', instead found '" + name + "'");
    }
    scheduleName = DomUtils.getAttributeValue(n, "scheduleName");
    if (scheduleName == null) {
      scheduleName = "";
    }
    NodeList l = n.getChildNodes();
    for (int i = 0, icount = l.getLength(); i < icount; i++) {
      n = l.item(i);
      name = n.getNodeName();
      if (name.equals("forecast")) {
        VaccineForecastDataBean vaccineForecast = new VaccineForecastDataBean();
        vaccineForecastList.add(vaccineForecast);
        vaccineForecast.processNode(n, forecastManager);
      }
    }
  }



}
