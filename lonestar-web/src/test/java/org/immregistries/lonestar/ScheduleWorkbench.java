package org.immregistries.lonestar;

import com.google.gson.Gson;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.*;
import org.xml.sax.InputSource;
import org.immregistries.lonestar.core.TimePeriod;
import org.immregistries.lonestar.core.api.impl.VaccineForecastManager;
import org.immregistries.lonestar.fits.*;
import org.immregistries.lonestar.tools.ScheduleTool;

/* ScheduleWorkbench
 * Repository editing is available only through the loopback development
 * server.
 */
final class ScheduleWorkbench {
    private final Path root;
    private final Path source;
    private final Group group;
    /* Group
     * Represents group data and operations.
     */
    record Group(String id, String name, String file, Set<String> aliases, Set<String> cvx, String notes) {}
    static final Map<String,Group> GROUPS = Map.of(
        "varicella", new Group("varicella", "Varicella", "01-varicella.xml", Set.of("VAR","VARICELLA"), Set.of("21","94"),
            "Map childhood and 13+ series to the appropriate branches. Preferable and allowable intervals have distinct meanings."),
        "hepb", new Group("hepb", "HepB", "07-hepb.xml", Set.of("HEPB","HEP B","HEPATITIS B"), Set.of("45"),
            "The saved LoneStar model has three dose branches. CDC 4.66 has 18 HepB series including Heplisav-B, Twinrix, adolescent, and risk-based pathways. Their presence in the reference does not mean those pathways are implemented. Review product-specific ages, intervals, conditional skips, and risk observations before mapping them."));
    private final Gson gson = new Gson();
    /* Initializes the schedule workbench. */
    ScheduleWorkbench(Path root) {
        this(root, "varicella");
    }
    /* Initializes the schedule workbench. */
    ScheduleWorkbench(Path root, String groupId) {
        this.root = root;
        group = GROUPS.get(groupId);
        if (group == null) throw new IllegalArgumentException("Unsupported vaccine group: " + groupId);
        source = root.resolve("lonestar-core/src/main/schedules/" + group.file());
    }
    /* Performs the parse operation. */
    static Document parse(String xml) throws Exception {
        var factory = org.immregistries.lonestar.core.SecureXml.documentBuilderFactory();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        return factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
    }
    /* Performs the xml operation. */
    static String xml(Node document) throws Exception {
        var transformer = org.immregistries.lonestar.core.SecureXml.transformerFactory().newTransformer();
        transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
        var output = new StringWriter();
        transformer.transform(new DOMSource(document), new StreamResult(output));
        return output.toString();
    }
    /* Performs the revision operation. */
    static String revision(String value) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    }
    /* Performs the load operation. */
    synchronized Map<String,Object> load() throws Exception {
        String saved = Files.readString(source);
        Path reference = root.resolve("docs/reference/cdsi/4.66");
        var catalogue = new ArrayList<Map<String,Object>>();
        for (var fixture : FitsFixtures.loadAll()) catalogue.add(Map.of(
            "uid",fixture.getUid(), "plan",fixture.getTestPlanId(),
            "planName",Objects.toString(fixture.getTestPlanName(),fixture.getTestPlanId()),
            "title",Objects.toString(fixture.getTitle(),""), "group",Objects.toString(fixture.getGroupName(),""),
            "relevant",relevant(fixture, group)));
        return Map.of("group", Map.of("id",group.id(),"name",group.name(),"sourceFile",group.file(),"notes",group.notes()),
                "groups", GROUPS.values().stream().sorted(Comparator.comparing(Group::name)).map(g -> Map.of("id",g.id(),"name",g.name())).toList(), "cases", catalogue, "xml", saved, "revision", revision(saved), "referenceXml",
                Files.readString(reference.resolve("AntigenSupportingData- " + group.name() + "-508.xml")),
                "manifest", gson.fromJson(Files.readString(reference.resolve("manifest.json")), Map.class));
    }
    /* Performs the bundle operation. */
    String bundle(String draft) throws Exception {
        var document = parse("<schedule/>");
        // Match the actual runtime root attributes, including its schedule
        // identifier.
        var runtime = parse(Files.readString(root.resolve("lonestar-core/src/main/resources/ForecastSchedule.xml")));
        var attributes = runtime.getDocumentElement().getAttributes();
        for (int i=0;i<attributes.getLength();i++) {
            Node a=attributes.item(i); document.getDocumentElement().setAttribute(a.getNodeName(), a.getNodeValue());
        }
        try (var files = Files.list(source.getParent())) {
            for (Path path : files.filter(p->p.toString().endsWith(".xml")).sorted().toList()) {
                Document series = parse(path.equals(source) ? draft : Files.readString(path));
                document.getDocumentElement().appendChild(document.importNode(series.getDocumentElement(), true));
            }
        }
        return xml(document);
    }
    /* Performs the validate operation. */
    String validate(String draft) throws Exception {
        var document = parse(draft);
        if (!group.name().equals(document.getDocumentElement().getAttribute("seriesName")))
            throw new IllegalArgumentException("Expected " + group.name() + " series for the selected vaccine group");
        ScheduleTool.validateSeriesXml(draft);
        var nodes = document.getElementsByTagName("*");
        Set<String> periods=Set.of("age","grace","interval","afterInterval","minInterval");
        for(int i=0;i<nodes.getLength();i++) {
            var attrs=nodes.item(i).getAttributes();
            for(int a=0;a<attrs.getLength();a++) {
                Node attr=attrs.item(a);
                if(periods.contains(attr.getNodeName()) && !attr.getNodeValue().isBlank()) new TimePeriod(attr.getNodeValue());
            }
        }
        String bundle=bundle(draft);
        var manager=new VaccineForecastManager(); manager.setForecastScheduleText(bundle); manager.init();
        return bundle;
    }
    /* Performs the outcome operation. */
    private Map<String,Object> outcome(FitsTestCase fixture, String schedule) {
        try {
            var result=FitsEngineRunner.run(fixture,schedule);
            var forecasts=new ArrayList<Map<String,Object>>();
            for(var f:result.getRecommendations()) {
                forecasts.add(Map.of("group", Objects.toString(f.getForecastName(),""),
                    "status", Objects.toString(f.getStatusDescriptionExternal(),""),
                    "earliest", Objects.toString(FitsDates.format(f.getValid()),""),
                    "recommended", Objects.toString(FitsDates.format(f.getDue()),""),
                    "pastDue", Objects.toString(FitsDates.format(f.getOverdue()),""),
                    "dose", Objects.toString(f.getDose(),"")));
            }
            var evaluations=new ArrayList<Map<String,Object>>();
            for(var e:result.getEvaluations()) evaluations.add(Map.of(
                "cvx",Objects.toString(e.getCvxCode(),""), "date",Objects.toString(FitsDates.format(e.getAdminDate()),""),
                "status",Objects.toString(e.getStatusCode(),""), "reason",Objects.toString(e.getReason(),""),
                "schedule",Objects.toString(e.getScheduleCode(),""), "dose",Objects.toString(e.getDoseCode(),"")));
            var differences=FitsComparison.differences(fixture,result);
            return Map.of("status",differences.isEmpty()?"pass":"mismatch","differences",differences,
                "forecasts",forecasts,"evaluations",evaluations);
        } catch(Exception | AssertionError error) {
            return Map.of("status","error","error",Objects.toString(error.getMessage(),error.getClass().getSimpleName()));
        }
    }
    /* Performs the relevant operation. */
    static boolean relevant(FitsTestCase fixture) {
        return relevant(fixture, GROUPS.get("varicella"));
    }
    /* Performs the relevant operation. */
    static boolean relevant(FitsTestCase fixture, Group group) {
        if (group.aliases().contains(Objects.toString(fixture.getGroupName(), "").toUpperCase(Locale.ROOT))) return true;
        for (var forecast : fixture.getExpectedForecasts()) {
            if (group.name().equalsIgnoreCase(forecast.getForecastName()) || group.cvx().contains(Objects.toString(forecast.getVaccineCvx(), ""))) return true;
        }
        return false;
    }
    /* Performs the compare operation. */
    synchronized Map<String,Object> compare(String draft) throws Exception {
        return compare(draft, "relevant", "", "");
    }
    /* Performs the compare operation. */
    synchronized Map<String,Object> compare(String draft, String scope, String caseNumber, String plan) throws Exception {
        if (!Set.of("relevant", "all", "case").contains(scope)) throw new IllegalArgumentException("Unknown comparison scope");
        caseNumber=caseNumber.trim(); plan=plan.trim();
        if ("case".equals(scope) && caseNumber.isEmpty()) throw new IllegalArgumentException("Enter an exact case number");
        var selected = new ArrayList<FitsTestCase>();
        for (var fixture : FitsFixtures.loadAll()) {
            boolean matches = "all".equals(scope) || ("relevant".equals(scope) && relevant(fixture, group))
                || ("case".equals(scope) && caseNumber.equalsIgnoreCase(fixture.getUid()));
            if (matches && (plan.isEmpty() || plan.equalsIgnoreCase(fixture.getTestPlanId()))) selected.add(fixture);
        }
        if (selected.isEmpty()) throw new IllegalArgumentException("No matching cases. Check the case number and optional test plan.");
        String candidate=validate(draft), saved=bundle(Files.readString(source));
        var rows=new ArrayList<Map<String,Object>>();
        int changed=0, regressions=0, improvements=0, errors=0;
        for(var fixture:selected) {
            var before=outcome(fixture,saved); var after=outcome(fixture,candidate);
            boolean different=!before.equals(after);
            if(different) changed++;
            if(before.get("status").equals("pass") && !after.get("status").equals("pass")) regressions++;
            if(!before.get("status").equals("pass") && after.get("status").equals("pass")) improvements++;
            if(after.get("status").equals("error")) errors++;
            rows.add(Map.of("uid",fixture.getUid(),"plan",fixture.getTestPlanId(),"planName",Objects.toString(fixture.getTestPlanName(),fixture.getTestPlanId()),"title",Objects.toString(fixture.getTitle(),""),
                "input",fixture,"before",before,"after",after,"changed",different));
        }
        return Map.of("total",rows.size(),"changed",changed,"regressions",regressions,"improvements",improvements,
            "errors",errors,"cases",rows,"draftRevision",revision(draft), "scope",scope,
            "selection", group.name() + " / " + ("case".equals(scope) ? caseNumber : scope));
    }
    /* Performs the save operation. */
    synchronized Map<String,Object> save(String draft,String expectedRevision) throws Exception {
        String old=Files.readString(source);
        if(!revision(old).equals(expectedRevision)) throw new IllegalStateException("The source changed on disk. Reload before saving.");
        validate(draft);
        Map<Path,byte[]> backup = new LinkedHashMap<>();
        backup.put(source, Files.readAllBytes(source));
        Path runtime = root.resolve("lonestar-core/src/main/resources/ForecastSchedule.xml");
        backup.put(runtime, Files.readAllBytes(runtime));
        Path views = root.resolve("lonestar-web/src/main/webapp/schedules");
        if (Files.isDirectory(views)) try (var files = Files.list(views)) {
            for (Path file : files.filter(Files::isRegularFile).toList()) backup.put(file, Files.readAllBytes(file));
        }
        replace(source,draft);
        try { ScheduleTool.generate(root); }
        catch(Exception failure) {
            try {
                if (Files.isDirectory(views)) try (var files = Files.list(views)) {
                    for (Path file : files.filter(Files::isRegularFile).toList())
                        if (!backup.containsKey(file)) Files.delete(file);
                }
                for (var entry : backup.entrySet()) Files.write(entry.getKey(),entry.getValue());
            } catch(Exception rollback) { failure.addSuppressed(rollback); }
            throw failure;
        }
        return Map.of("revision",revision(draft),"message","Saved " + group.name() + " and regenerated runtime XML and schedule views. The next test dashboard run uses this saved schedule. Restart for the Forecast and Test pages.");
    }
    /* Performs the replace operation. */
    private static void replace(Path path,String text) throws Exception {
        Path temporary=Files.createTempFile(path.getParent(),"schedule-",".tmp");
        try {
            Files.writeString(temporary,text);
            Files.move(temporary,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(temporary); }
    }
}
