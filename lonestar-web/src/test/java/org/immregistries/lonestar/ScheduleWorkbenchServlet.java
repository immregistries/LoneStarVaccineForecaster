package org.immregistries.lonestar;

import com.google.gson.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

/* ScheduleWorkbenchServlet
 * Registered explicitly by DevelopmentServer, never by the production WAR.
 */
public final class ScheduleWorkbenchServlet extends HttpServlet {
    private final Map<String,ScheduleWorkbench> workbenches = new HashMap<>();
    private final String token=UUID.randomUUID().toString();
    /* Initializes the schedule workbench servlet. */
    public ScheduleWorkbenchServlet(Path repository) {
        for (String id : ScheduleWorkbench.GROUPS.keySet()) workbenches.put(id,new ScheduleWorkbench(repository,id));
    }
    /* Performs the workbench operation. */
    private ScheduleWorkbench workbench(String group) {
        var result=workbenches.get(group == null ? "varicella" : group);
        if(result == null) throw new IllegalArgumentException("Unsupported vaccine group");
        return result;
    }
    private final Gson gson=new Gson();
    /* Handles an incoming HTTP request. */
    @Override protected synchronized void service(HttpServletRequest request,HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control","no-store");
        try {
            if(!WebAccess.isLocal(request)) {
                response.setStatus(403); throw new IllegalArgumentException("Local development access only");
            }
            Object result;
            if("GET".equals(request.getMethod()) && (request.getPathInfo()==null || "/".equals(request.getPathInfo()))) {
                var state=new HashMap<>(workbench(request.getParameter("group")).load()); state.put("token",token); result=state;
            } else if("POST".equals(request.getMethod())) {
                if(!token.equals(request.getHeader("X-Workbench-Token"))) {
                    response.setStatus(403); throw new IllegalArgumentException("Reload the workbench to authorize editing");
                }
                char[] buffer=new char[200001]; int length=0, n;
                var reader=request.getReader();
                while(length<buffer.length && (n=reader.read(buffer,length,buffer.length-length))!=-1) length+=n;
                if(length>200000) throw new IllegalArgumentException("Draft exceeds 200 KB");
                var body=JsonParser.parseString(new String(buffer,0,length)).getAsJsonObject();
                String xml=body.get("xml").getAsString();
                var workbench=workbench(body.has("group") ? body.get("group").getAsString() : null);
                switch(Objects.toString(request.getPathInfo(),"")) {
                    case "/validate": workbench.validate(xml); result=Map.of("message","Valid references, durations, and engine-readable schedule. Clinical equivalence requires test review."); break;
                    case "/compare": result=workbench.compare(xml,
                        body.has("scope") ? body.get("scope").getAsString() : "relevant",
                        body.has("caseNumber") ? body.get("caseNumber").getAsString() : "",
                        body.has("plan") ? body.get("plan").getAsString() : ""); break;
                    case "/save": result=workbench.save(xml,body.get("revision").getAsString()); break;
                    default: response.setStatus(404); result=Map.of("error","Unknown workbench action");
                }
            } else { response.setStatus(405); result=Map.of("error","Method not allowed"); }
            gson.toJson(result,response.getWriter());
        } catch(Exception error) {
            if(response.getStatus()==200) response.setStatus(error instanceof IllegalStateException?409:400);
            gson.toJson(Map.of("error",Objects.toString(error.getMessage(),error.getClass().getSimpleName())),response.getWriter());
        }
    }
}
