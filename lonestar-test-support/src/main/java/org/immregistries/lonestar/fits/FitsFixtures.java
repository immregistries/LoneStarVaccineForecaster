package org.immregistries.lonestar.fits;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.net.URL;
import java.net.JarURLConnection;
import java.nio.charset.StandardCharsets;
import java.util.jar.JarFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/******************************************************************************/
/* FitsFixtures.java                                                          */
/*                                                                            */
/* Discovers and loads frozen FITS JSON test fixtures.                        */
/******************************************************************************/
public final class FitsFixtures {
    /**************************************************************************/
    /* Initializes fits fixtures state from the supplied values.              */
    /**************************************************************************/
    private FitsFixtures() {
    }

    /**************************************************************************/
    /* Loads all for this component.                                          */
    /**************************************************************************/
    public static List<FitsTestCase> loadAll() throws Exception {
        return loadAll(FitsFixtures.class.getClassLoader());
    }

    public static List<FitsTestCase> loadAll(ClassLoader loader) throws Exception {
        URL resource = loader.getResource("fits");
        if (resource == null) {
            return Collections.emptyList();
        }
        if ("file".equals(resource.getProtocol())) {
            return loadAll(Paths.get(resource.toURI()));
        }
        if (!"jar".equals(resource.getProtocol())) {
            throw new IllegalStateException("Unsupported FITS resource URL " + resource);
        }
        JarURLConnection connection = (JarURLConnection) resource.openConnection();
        connection.setUseCaches(false);
        List<FitsTestCase> fixtures = new ArrayList<>();
        try (JarFile jar = connection.getJarFile()) {
            List<String> names = jar.stream().map(entry -> entry.getName())
                    .filter(name -> name.startsWith("fits/") && name.endsWith(".json"))
                    .filter(name -> !name.endsWith("/pass-baseline.json"))
                    .sorted().collect(java.util.stream.Collectors.toList());
            for (String name : names) {
                try (java.io.InputStream input = jar.getInputStream(jar.getJarEntry(name))) {
                    fixtures.addAll(parse(new String(input.readAllBytes(), StandardCharsets.UTF_8), name));
                }
            }
        }
        return fixtures;
    }

    /**************************************************************************/
    /* Loads all for this component.                                          */
    /**************************************************************************/
    public static List<FitsTestCase> loadAll(Path directory) throws Exception {
        if (!Files.isDirectory(directory)) {
            return Collections.emptyList();
        }
        List<Path> files = new ArrayList<Path>();
        try (java.util.stream.Stream<Path> paths = Files.walk(directory)) {
            paths.filter(path -> path.toString().endsWith(".json"))
                    .filter(path -> !"pass-baseline.json".equals(path.getFileName().toString()))
                    .forEach(files::add);
        }
        Collections.sort(files);
        List<FitsTestCase> fixtures = new ArrayList<FitsTestCase>();
        for (Path file : files) {
            fixtures.addAll(parse(Files.readString(file, StandardCharsets.UTF_8), file.toString()));
        }
        return fixtures;
    }

    private static List<FitsTestCase> parse(String json, String source) {
        JsonElement root = JsonParser.parseString(json);
        JsonArray entries = new JsonArray();
        if (root.isJsonObject() && root.getAsJsonObject().has("testCases")) {
            entries = root.getAsJsonObject().getAsJsonArray("testCases");
        } else if (root.isJsonArray()) {
            entries = root.getAsJsonArray();
        } else {
            entries.add(root);
        }
        Gson gson = new Gson();
        List<FitsTestCase> fixtures = new ArrayList<>();
        for (JsonElement entry : entries) {
            FitsTestCase fixture = gson.fromJson(entry, FitsTestCase.class);
            if (fixture == null || fixture.getUid() == null || fixture.getBirthDate() == null
                    || fixture.getEvalDate() == null) {
                throw new IllegalArgumentException("Incomplete FITS fixture " + source);
            }
            fixtures.add(fixture);
        }
        return fixtures;
    }
}
