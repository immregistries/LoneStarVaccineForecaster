package org.immregistries.lonestar.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.StringReader;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.stream.StreamSource;
import org.junit.jupiter.api.Test;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

/* SecureXmlTest
 * Checks XML resource isolation, parser limits, and ordinary documents.
 */
class SecureXmlTest {
  /* Rejects DTDs before an external entity can be resolved. */
  @Test
  void rejectsExternalEntities() throws Exception {
    String xml = "<!DOCTYPE data [<!ENTITY x SYSTEM 'file:///does-not-exist'>]>"
        + "<data>&x;</data>";
    assertThrows(SAXException.class, () -> parse(xml));
  }

  /* Rejects nested documents that exceed the configured depth bound. */
  @Test
  void rejectsExcessiveDepth() {
    assertThrows(SAXException.class,
        () -> parse("<a>".repeat(129) + "</a>".repeat(129)));
  }

  /* Rejects stylesheets that attempt to import an external resource. */
  @Test
  void rejectsExternalStylesheets() {
    String stylesheet = "<xsl:stylesheet version='1.0' "
        + "xmlns:xsl='http://www.w3.org/1999/XSL/Transform'>"
        + "<xsl:import href='file:///does-not-exist'/></xsl:stylesheet>";
    assertThrows(TransformerConfigurationException.class,
        () -> SecureXml.transformerFactory().newTransformer(
            new StreamSource(new StringReader(stylesheet))));
  }

  /* Accepts ordinary schedule XML with its expected root element. */
  @Test
  void acceptsNormalXml() throws Exception {
    assertEquals("schedule", parse("<schedule><forecast/></schedule>"));
  }

  /* Parses a document with the shared secure factory and returns its root. */
  private String parse(String xml) throws Exception {
    return SecureXml.documentBuilderFactory().newDocumentBuilder()
        .parse(new InputSource(new StringReader(xml)))
        .getDocumentElement().getTagName();
  }
}
