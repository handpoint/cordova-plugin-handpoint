package com.handpoint.cordova;

import static org.junit.Assert.assertEquals;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.Test;

/** A Java file that plugin.xml does not list is not in the app, so the app build fails if a class needs it. */
public class PluginXmlTest {

  /** Files that the plugin does not ship. They do not compile. */
  private static final List<String> NOT_SHIPPED = Arrays.asList(
      "src/android/com/handpoint/cordova/sim/SimOperation.java",
      "src/android/com/handpoint/cordova/sim/SimOperationFactory.java");

  private static final Path PLUGIN_ROOT = new File("..").toPath().normalize();

  @Test
  public void pluginXml_listsEveryShippedJavaFile() throws IOException {
    TreeSet<String> onDisk = new TreeSet<>();
    try (Stream<Path> files = Files.walk(PLUGIN_ROOT.resolve("src/android"))) {
      onDisk.addAll(files.filter(p -> p.toString().endsWith(".java"))
          .map(p -> PLUGIN_ROOT.relativize(p).toString().replace(File.separatorChar, '/'))
          .collect(Collectors.toList()));
    }
    onDisk.removeAll(NOT_SHIPPED);

    String pluginXml = new String(Files.readAllBytes(PLUGIN_ROOT.resolve("plugin.xml")), StandardCharsets.UTF_8);
    TreeSet<String> listed = new TreeSet<>();
    Matcher matcher = Pattern.compile("src=\"(src/android/[^\"]+\\.java)\"").matcher(pluginXml);
    while (matcher.find()) {
      listed.add(matcher.group(1));
    }

    assertEquals(onDisk, listed);
  }
}
