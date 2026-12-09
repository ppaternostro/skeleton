package com.pasquasoft.tools.skeleton;

import static com.pasquasoft.tools.skeleton.GeneratorConfig.ComponentType.AWT;
import static com.pasquasoft.tools.skeleton.GeneratorConfig.ComponentType.SWING;
import static com.pasquasoft.tools.skeleton.GeneratorConfig.ProgramType.CONSOLE;
import static com.pasquasoft.tools.skeleton.GeneratorConfig.ProgramType.GUI;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class SkeletonGeneratorTest
{
  private static final String MAIN_FILE = "Hello.java";

  private final SkeletonGenerator generator = new SkeletonGenerator();

  static Stream<Arguments> configurations()
  {
    return Stream.of(
        arguments("console", new GeneratorConfig("Hello", CONSOLE, AWT, false, false, false)),
        arguments("awt-nomenu", new GeneratorConfig("Hello", GUI, AWT, false, false, false)),
        arguments("awt-menu", new GeneratorConfig("Hello", GUI, AWT, true, false, false)),
        arguments("swing-nomenu", new GeneratorConfig("Hello", GUI, SWING, false, false, false)),
        arguments("swing-menu", new GeneratorConfig("Hello", GUI, SWING, true, false, false)),
        arguments("swing-menu-toolbar", new GeneratorConfig("Hello", GUI, SWING, true, true, false)),
        arguments("swing-menu-status", new GeneratorConfig("Hello", GUI, SWING, true, false, true)),
        arguments("swing-menu-toolbar-status", new GeneratorConfig("Hello", GUI, SWING, true, true, true)));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("configurations")
  void generatesExpectedSources(String name, GeneratorConfig config) throws Exception
  {
    GeneratedProject project = generator.generate(config);
    Path golden = goldenDirectory(name);

    assertEquals(read(golden.resolve(MAIN_FILE)), normalize(project.mainSource()));

    Set<String> expectedAuxiliarySources = new HashSet<>();

    try (Stream<Path> files = Files.list(golden))
    {
      files.map(file -> file.getFileName().toString())
          .filter(file -> file.endsWith(".java") && !file.equals(MAIN_FILE))
          .forEach(expectedAuxiliarySources::add);
    }

    assertEquals(expectedAuxiliarySources, project.auxiliarySources().keySet());

    for (Map.Entry<String, String> source : project.auxiliarySources().entrySet())
    {
      assertEquals(read(golden.resolve(source.getKey())), normalize(source.getValue()));
    }

    int expectedImages = config.isSwing() && config.addMenuBar() && config.addToolBar() ? 4 : 0;

    assertEquals(expectedImages, project.imageResources().size());
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("configurations")
  void generatedSourcesCompile(String name, GeneratorConfig config) throws Exception
  {
    GeneratedProject project = generator.generate(config);
    Path directory = Files.createTempDirectory("skeleton-compile-");

    try
    {
      Files.writeString(directory.resolve(MAIN_FILE), project.mainSource(), StandardCharsets.UTF_8);

      for (Map.Entry<String, String> source : project.auxiliarySources().entrySet())
      {
        Files.writeString(directory.resolve(source.getKey()), source.getValue(), StandardCharsets.UTF_8);
      }

      Path classes = Files.createDirectories(directory.resolve("classes"));
      JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();

      assertNotNull(compiler, "A JDK is required to run this test");

      List<String> arguments = new ArrayList<>(List.of("-encoding", "UTF-8", "-d", classes.toString()));

      try (Stream<Path> files = Files.list(directory))
      {
        files.filter(file -> file.getFileName().toString().endsWith(".java"))
            .forEach(file -> arguments.add(file.toString()));
      }

      assertEquals(0, compiler.run(null, null, null, arguments.toArray(new String[0])),
          "Generated sources must compile");
    }
    finally
    {
      deleteRecursively(directory);
    }
  }

  @Test
  void acceptsDollarInClassName() throws Exception
  {
    GeneratedProject project = generator.generate(new GeneratorConfig("A$B", GUI, SWING, true, true, false));

    assertTrue(project.mainSource().contains("class A$BFrame"));
    assertTrue(project.mainSource().contains("new A$BFrame();"));
  }

  @Test
  void ignoresSwingOnlyOptionsForAwt() throws Exception
  {
    GeneratorConfig config = new GeneratorConfig("Hello", GUI, AWT, true, true, true);

    assertFalse(config.addToolBar());
    assertFalse(config.addStatusBar());

    GeneratedProject project = generator.generate(config);

    assertFalse(project.mainSource().contains("JToolBar"));
    assertFalse(project.mainSource().contains("statusBar"));
    assertTrue(project.imageResources().isEmpty());
  }

  @Test
  void consoleIgnoresGuiOptions()
  {
    GeneratorConfig config = new GeneratorConfig("Hello", CONSOLE, SWING, true, true, true);

    assertFalse(config.addMenuBar());
    assertFalse(config.addToolBar());
    assertFalse(config.addStatusBar());
  }

  private static Path goldenDirectory(String name) throws URISyntaxException
  {
    return Paths.get(SkeletonGeneratorTest.class.getResource("/golden/" + name).toURI());
  }

  private static String read(Path path) throws IOException
  {
    return normalize(Files.readString(path, StandardCharsets.UTF_8));
  }

  private static String normalize(String source)
  {
    return source.replace("\r\n", "\n");
  }

  private static void deleteRecursively(Path directory) throws IOException
  {
    try (Stream<Path> files = Files.walk(directory))
    {
      files.sorted(Comparator.reverseOrder()).forEach(file -> {
        try
        {
          Files.deleteIfExists(file);
        }
        catch (IOException ioe)
        {
          throw new UncheckedIOException(ioe);
        }
      });
    }
  }
}
