package org.immregistries.lonestar;

import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.scan.StandardJarScanner;

/* DevelopmentServer
 * Starts the web application from its source directory for IDE Run/Debug.
 */
public final class DevelopmentServer {
    /* Initializes the development server. */
    private DevelopmentServer() {
    }

    /* Runs the command-line entry point. */
    public static void main(String[] args) throws Exception {
        int port = args.length == 0 ? 8081 : Integer.parseInt(args[0]);
        Path module = Path.of("").toAbsolutePath();
        if (Files.isDirectory(module.resolve("lonestar-web"))) {
            module = module.resolve("lonestar-web");
        }
        Path webapp = module.resolve("src/main/webapp");
        if (!Files.isRegularFile(webapp.resolve("WEB-INF/web.xml"))) {
            throw new IllegalStateException("Run from the repository root or lonestar-web directory");
        }
        Path repository = module.getParent();
        Path work = Files.createDirectories(module.resolve("target/ide-tomcat"));
        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(work.toString());
        tomcat.setHostname("127.0.0.1");
        tomcat.setPort(port);
        tomcat.getConnector().setProperty("address", "127.0.0.1");
        tomcat.setAddDefaultWebXmlToWebapp(false);
        Context context = tomcat.addWebapp("/lonestar", webapp.toString());
        context.addParameter("localDevelopment", "true");
        context.addParameter("localSchedulePath",
                repository.resolve("lonestar-core/src/main/resources/ForecastSchedule.xml").toString());
        var resources = new org.apache.catalina.webresources.StandardRoot(context);
        resources.addPreResources(new org.apache.catalina.webresources.DirResourceSet(resources, "/",
                module.resolve("src/test/webapp").toString(), "/"));
        context.setResources(resources);
        context.setParentClassLoader(DevelopmentServer.class.getClassLoader());
        // Maven supplies the complete dependency classpath.
        ((StandardJarScanner) context.getJarScanner()).setScanManifest(false);
        Tomcat.addServlet(context, "default", "org.apache.catalina.servlets.DefaultServlet");
        context.addServletMappingDecoded("/", "default");
        Tomcat.addDefaultMimeTypeMappings(context);
        Tomcat.addServlet(context, "schedule-workbench", new ScheduleWorkbenchServlet(repository));
        context.addServletMappingDecoded("/schedule-workbench/*", "schedule-workbench");
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                tomcat.stop();
                tomcat.destroy();
            } catch (Exception failure) {
                failure.printStackTrace();
            }
        }, "lonestar-dev-shutdown"));
        tomcat.start();
        if (!context.getState().isAvailable()) {
            tomcat.stop();
            tomcat.destroy();
            throw new IllegalStateException("LoneStar web application failed to start");
        }
        System.out.println("LoneStar test GUI ready at http://127.0.0.1:" + tomcat.getConnector().getLocalPort()
                + "/lonestar/test-cases.html");
        String workspaceUrl = "http://127.0.0.1:" + tomcat.getConnector().getLocalPort()
                + "/lonestar/development.html";
        System.out.println("LoneStar workspace ready at " + workspaceUrl);
        if (args.length > 1 && "--open".equals(args[1]) && java.awt.Desktop.isDesktopSupported()) {
            try {
                java.awt.Desktop.getDesktop().browse(java.net.URI.create(workspaceUrl));
            } catch (Exception failure) {
                System.err.println("Open the workspace URL above in your browser: " + failure.getMessage());
            }
        }
        System.out.println("Varicella workbench at http://127.0.0.1:" + tomcat.getConnector().getLocalPort()
                + "/lonestar/schedule-workbench.html");
        System.out.println("HepB workbench at http://127.0.0.1:" + tomcat.getConnector().getLocalPort()
                + "/lonestar/schedule-workbench.html?group=hepb");
        tomcat.getServer().await();
    }
}
