package org.immregistries.lonestar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ca.uhn.fhir.rest.server.exceptions.UnprocessableEntityException;
import jakarta.servlet.ServletException;
import java.util.ArrayList;
import java.util.Collections;
import org.hl7.fhir.r4.model.Immunization;
import org.immregistries.lonestar.fhir.ImmDSForecastProvider;
import org.junit.jupiter.api.Test;

/* WebBoundaryTest
 * Checks schedule path isolation and vaccination workload limits.
 */
class WebBoundaryTest {
    /* Rejects path components before any schedule resource can be opened. */
    @Test
    void rejectsScheduleTraversal() {
        assertThrows(IllegalArgumentException.class,
                () -> new ForecastManagerSingleton().getForecastHandlerCore("../../Compiled"));
    }

    /* Rejects oversized legacy FHIR histories before engine initialization. */
    @Test
    void boundsLegacyFhirHistories() {
        FhirServlet.ForecastInput input = new FhirServlet.ForecastInput();
        input.imms = new ArrayList<>(Collections.nCopies(201, null));
        assertThrows(ServletException.class, () -> new FhirServlet().respond(null, input));
    }

    /* Rejects oversized FHIR R4 histories before reading patient data. */
    @Test
    void boundsFhirR4Histories() {
        var error = assertThrows(UnprocessableEntityException.class,
                () -> new ImmDSForecastProvider().ImmDSForecastOperation(null, null,
                        Collections.nCopies(201, new Immunization()), null));
        assertEquals(422, error.getStatusCode());
    }
}
