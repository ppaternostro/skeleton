package com.pasquasoft.tools.skeleton;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Writes generated source files without leaving partial output behind.
 */
final class SourceFiles
{
  private SourceFiles()
  {
  }

  static void write(String source, File file, boolean overwrite) throws IOException
  {
    Path target = file.toPath();
    Path temp = Files.createTempFile(target.toAbsolutePath().getParent(), ".skeleton-", ".tmp");

    try
    {
      Files.writeString(temp, source, StandardCharsets.UTF_8);

      if (overwrite)
      {
        try
        {
          Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        }
        catch (AtomicMoveNotSupportedException amnse)
        {
          Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
      }
      else
      {
        Files.move(temp, target);
      }
    }
    finally
    {
      Files.deleteIfExists(temp);
    }
  }
}
