package org.immregistries.lonestar;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

/* ScheduleWorkbenchTest
 * Verifies schedule workbench behavior.
 */
class ScheduleWorkbenchTest {
    @TempDir Path directory;
    private ScheduleWorkbench workbench;
    /* Updates the up. */
    @BeforeEach void setup() throws Exception {
        Path repo=Path.of("").toAbsolutePath();
        if(!Files.isDirectory(repo.resolve("lonestar-core"))) repo=repo.getParent();
        for(String relative:List.of("lonestar-core/src/main/schedules","docs/reference/cdsi/4.66")) {
            try(var files=Files.walk(repo.resolve(relative))) {
                for(Path file:files.toList()) {
                    Path target=directory.resolve(repo.relativize(file));
                    if(Files.isDirectory(file)) Files.createDirectories(target);
                    else Files.copy(file,target);
                }
            }
        }
        Path runtime=directory.resolve("lonestar-core/src/main/resources/ForecastSchedule.xml");
        Files.createDirectories(runtime.getParent());Files.copy(repo.resolve("lonestar-core/src/main/resources/ForecastSchedule.xml"),runtime);
        workbench=new ScheduleWorkbench(directory);
    }
    /* Performs the validates references durations and rejects external
     * entities operation. */
    @Test void validatesReferencesDurationsAndRejectsExternalEntities() throws Exception {
        String xml=(String)workbench.load().get("xml");
        assertNotNull(workbench.validate(xml));
        assertThrows(Exception.class,()->workbench.validate(xml.replace("schedule=\"P2\"","schedule=\"MISSING\"")));
        assertThrows(Exception.class,()->workbench.validate(xml.replace("age=\"12 months\"","age=\"twelve moons\"")));
        assertThrows(Exception.class,()->workbench.validate("<!DOCTYPE forecast SYSTEM 'file:///not-allowed'>"+xml));
        assertThrows(Exception.class,()->workbench.validate(xml.replace("seriesName=\"Varicella\"","seriesName=\"HepA\"")));
    }
    /* Performs the compares saved and draft without changing files
     * operation. */
    @Test @Timeout(120) void comparesSavedAndDraftWithoutChangingFiles() throws Exception {
        String xml=(String)workbench.load().get("xml");
        var identical=workbench.compare(xml);
        assertTrue((int)identical.get("total")>0);assertEquals(0,identical.get("changed"));
        String draft=xml.replace("<due age=\"12 months\"","<due age=\"14 months\"");
        var changed=workbench.compare(draft);
        assertTrue((int)changed.get("changed")>0,changed.toString());
        assertEquals(xml,workbench.load().get("xml"));
        assertTrue((int)changed.get("errors")>0,"Observation cases must remain explicit errors");
    }
    /* Saves s regenerates and rejects stale writes. */
    @Test void savesRegeneratesAndRejectsStaleWrites() throws Exception {
        var loaded=workbench.load();String xml=(String)loaded.get("xml"),revision=(String)loaded.get("revision");
        String draft=xml.replace("label=\"1 year\"","label=\"12 months\"");
        workbench.save(draft,revision);
        assertEquals(draft,workbench.load().get("xml"));
        assertTrue(Files.readString(directory.resolve("lonestar-core/src/main/resources/ForecastSchedule.xml")).contains("label=\"12 months\""));
        assertTrue(Files.exists(directory.resolve("lonestar-web/src/main/webapp/schedules/varicella.html")));
        assertThrows(IllegalStateException.class,()->workbench.save(xml,revision));
        String current=(String)workbench.load().get("revision");
        assertThrows(Exception.class,()->workbench.save(draft.replace("12 months","nonsense"),current));
        assertEquals(draft,workbench.load().get("xml"));
    }
    /* Performs the restores exact source and runtime if generation fails
     * operation. */
    @Test void restoresExactSourceAndRuntimeIfGenerationFails() throws Exception {
        var loaded=workbench.load();
        String xml=(String)loaded.get("xml");
        Path runtime=directory.resolve("lonestar-core/src/main/resources/ForecastSchedule.xml");
        byte[] original=Files.readAllBytes(runtime);
        Files.createDirectories(directory.resolve("lonestar-web/src/main/webapp/schedules/varicella.html"));
        assertThrows(Exception.class,()->workbench.save(xml.replace("label=\"1 year\"","label=\"12 months\""),(String)loaded.get("revision")));
        assertEquals(xml,workbench.load().get("xml"));
        assertArrayEquals(original,Files.readAllBytes(runtime));
    }

    /* Performs the selects exact case numbers across plans and supports
     * other vaccine groups operation. */
    @Test void selectsExactCaseNumbersAcrossPlansAndSupportsOtherVaccineGroups() throws Exception {
        String xml=(String)workbench.load().get("xml");
        var cases=org.immregistries.lonestar.fits.FitsFixtures.loadAll();
        var example=cases.stream().filter(ScheduleWorkbench::relevant).findFirst().orElseThrow();
        long count=cases.stream().filter(c->c.getUid().equalsIgnoreCase(example.getUid())).count();
        var selected=workbench.compare(xml,"case","  "+example.getUid()+"  ","");
        assertEquals((int)count,selected.get("total"));
        var scoped=workbench.compare(xml,"case",example.getUid(),example.getTestPlanId());
        assertEquals(1,scoped.get("total"));
        var other=cases.stream().filter(c->!ScheduleWorkbench.relevant(c)).findFirst().orElseThrow();
        assertEquals(1,workbench.compare(xml,"case",other.getUid(),other.getTestPlanId()).get("total"));
        assertThrows(IllegalArgumentException.class,()->workbench.compare(xml,"case","missing-case",""));
        assertThrows(IllegalArgumentException.class,()->workbench.compare(xml,"case","",""));
        assertThrows(IllegalArgumentException.class,()->workbench.compare(xml,"invalid","",""));
    }
    /* Performs the includes varicella expectations regardless of group label
     * operation. */
    @Test void includesVaricellaExpectationsRegardlessOfGroupLabel() {
        var gson=new com.google.gson.Gson();
        var fixture=gson.fromJson("{\"groupName\":\"Mixed\",\"expectedForecasts\":[{\"vaccineCvx\":\"21\"}]}",org.immregistries.lonestar.fits.FitsTestCase.class);
        assertTrue(ScheduleWorkbench.relevant(fixture));
        fixture=gson.fromJson("{\"expectedForecasts\":[{\"forecastName\":\"Varicella\"}]}",org.immregistries.lonestar.fits.FitsTestCase.class);
        assertTrue(ScheduleWorkbench.relevant(fixture));
        fixture=gson.fromJson("{\"expectedForecasts\":[{\"vaccineCvx\":\"94\"}]}",org.immregistries.lonestar.fits.FitsTestCase.class);
        assertTrue(ScheduleWorkbench.relevant(fixture));
    }

    /* Performs the compares hep bdrafts using its own fixtures and reference
     * operation. */
    @Test @Timeout(120) void comparesHepBDraftsUsingItsOwnFixturesAndReference() throws Exception {
        var hepb=new ScheduleWorkbench(directory,"hepb");
        var loaded=hepb.load();String xml=(String)loaded.get("xml");
        assertTrue(xml.contains("seriesName=\"HepB\""));
        assertTrue(((String)loaded.get("referenceXml")).contains("HepB Heplisav-B 2-dose series"));
        var unchanged=hepb.compare(xml);
        assertTrue((int)unchanged.get("total")>0);assertEquals(0,unchanged.get("changed"));
        String draft=xml.replace("<due age=\"0 days\"","<due age=\"2 weeks\"");
        var result=hepb.compare(draft);
        assertTrue((int)result.get("changed")>0);
        assertEquals(xml,hepb.load().get("xml"));
        var bundle=ScheduleWorkbench.parse(hepb.bundle(draft));
        var forecasts=bundle.getElementsByTagName("forecast");
        for(int n=0;n<forecasts.getLength();n++) {
            var f=(org.w3c.dom.Element)forecasts.item(n);
            if("Varicella".equals(f.getAttribute("seriesName"))) assertEquals(
                ScheduleWorkbench.xml(ScheduleWorkbench.parse((String)workbench.load().get("xml")).getDocumentElement()),
                ScheduleWorkbench.xml(f));
        }
        var fixtures=org.immregistries.lonestar.fits.FitsFixtures.loadAll();
        var example=fixtures.stream().filter(f->ScheduleWorkbench.relevant(f,ScheduleWorkbench.GROUPS.get("hepb"))).findFirst().orElseThrow();
        assertEquals(1,hepb.compare(draft,"case",example.getUid(),example.getTestPlanId()).get("total"));
    }
    /* Saves s only selected group and rejects cross group drafts. */
    @Test void savesOnlySelectedGroupAndRejectsCrossGroupDrafts() throws Exception {
        var hepb=new ScheduleWorkbench(directory,"hepb");var loaded=hepb.load();
        String varicella=(String)workbench.load().get("xml"),xml=(String)loaded.get("xml");
        assertThrows(IllegalArgumentException.class,()->hepb.validate(varicella));
        assertThrows(IllegalArgumentException.class,()->workbench.validate(xml));
        assertThrows(IllegalArgumentException.class,()->new ScheduleWorkbench(directory,"../hepb"));
        String draft=xml.replace("label=\"birth\"","label=\"At birth\"");
        hepb.save(draft,(String)loaded.get("revision"));
        assertEquals(draft,hepb.load().get("xml"));assertEquals(varicella,workbench.load().get("xml"));
        assertTrue(Files.readString(directory.resolve("lonestar-core/src/main/resources/ForecastSchedule.xml")).contains("label=\"At birth\""));
        assertThrows(IllegalStateException.class,()->hepb.save(xml,(String)loaded.get("revision")));
    }

}
