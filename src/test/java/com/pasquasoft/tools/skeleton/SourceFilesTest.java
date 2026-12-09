package com.pasquasoft.tools.skeleton;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SourceFilesTest
{
  @TempDir
  Path directory;

  @Test
  void writesNewFile() throws IOException
  {
    Path file = directory.resolve("Hello.java");

    SourceFiles.write("public class Hello {}", file.toFile(), false);

    assertEquals("public class Hello {}", Files.readString(file, StandardCharsets.UTF_8));
  }

  @Test
  void refusesToOverwriteExistingFile() throws IOException
  {
    Path file = directory.resolve("Hello.java");
    Files.writeString(file, "original", StandardCharsets.UTF_8);

    assertThrows(IOException.class, () -> SourceFiles.write("replacement", file.toFile(), false));
    assertEquals("original", Files.readString(file, StandardCharsets.UTF_8));
  }

  @Test
  void overwritesExistingFileWhenRequested() throws IOException
  {
    Path file = directory.resolve("Hello.java");
    Files.writeString(file, "original", StandardCharsets.UTF_8);

    SourceFiles.write("replacement", file.toFile(), true);

    assertEquals("replacement", Files.readString(file, StandardCharsets.UTF_8));
  }

  @Test
  void leavesNoTemporaryFilesBehind() throws IOException
  {
    Path file = directory.resolve("Hello.java");

    SourceFiles.write("public class Hello {}", file.toFile(), false);
    SourceFiles.write("public class Hello { }", file.toFile(), true);

    try (Stream<Path> files = Files.list(directory))
    {
      assertTrue(files.noneMatch(path -> path.getFileName().toString().startsWith(".skeleton-")));
    }
  }
}
