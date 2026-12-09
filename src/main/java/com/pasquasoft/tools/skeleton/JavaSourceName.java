package com.pasquasoft.tools.skeleton;

import java.util.Locale;

import javax.lang.model.SourceVersion;

/**
 * Helpers for Java source file names.
 */
final class JavaSourceName
{
  private static final String EXTENSION = ".java";

  private JavaSourceName()
  {
  }

  static String ensureExtension(String path)
  {
    if (path.toLowerCase(Locale.ROOT).endsWith(EXTENSION))
    {
      return path.substring(0, path.length() - EXTENSION.length()) + EXTENSION;
    }

    return path + EXTENSION;
  }

  static boolean isValidClassName(String name)
  {
    if (!SourceVersion.isIdentifier(name) || SourceVersion.isKeyword(name))
    {
      return false;
    }

    /* These restricted identifiers cannot be used as type names */
    switch (name)
    {
      case "var":
      case "yield":
      case "record":
      case "sealed":
      case "permits":
        return false;
      default:
        return true;
    }
  }
}
