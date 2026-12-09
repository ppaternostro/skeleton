package com.pasquasoft.tools.skeleton;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads templates from the classpath and caches their contents.
 */
final class TemplateRepository
{
  private final Map<String, String> templates = new HashMap<>();

  String get(String template) throws IOException
  {
    String cached = templates.get(template);

    if (cached != null)
    {
      return cached;
    }

    try (InputStream is = TemplateRepository.class.getResourceAsStream("/" + template))
    {
      if (is == null)
      {
        throw new IOException("Template not found: " + template);
      }

      String content = new String(is.readAllBytes(), StandardCharsets.UTF_8);

      templates.put(template, content);

      return content;
    }
  }
}
