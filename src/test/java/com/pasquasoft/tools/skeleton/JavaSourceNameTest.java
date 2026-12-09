package com.pasquasoft.tools.skeleton;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class JavaSourceNameTest
{
  @Test
  void addsJavaExtension()
  {
    assertEquals("Foo.java", JavaSourceName.ensureExtension("Foo"));
  }

  @Test
  void keepsExistingExtension()
  {
    assertEquals("Foo.java", JavaSourceName.ensureExtension("Foo.java"));
  }

  @Test
  void normalizesExtensionCase()
  {
    assertEquals("Foo.java", JavaSourceName.ensureExtension("Foo.JAVA"));
    assertEquals("src/Foo.java", JavaSourceName.ensureExtension("src/Foo.JAVA"));
  }

  @ParameterizedTest
  @ValueSource(strings = { "Foo", "A$B", "Ünicode", "X1" })
  void acceptsValidClassNames(String name)
  {
    assertTrue(JavaSourceName.isValidClassName(name));
  }

  @ParameterizedTest
  @ValueSource(strings = { "", "class", "123", "Foo.Bar", "foo-bar", "var", "yield", "record", "sealed", "permits",
      "true", "null", "_" })
  void rejectsInvalidClassNames(String name)
  {
    assertFalse(JavaSourceName.isValidClassName(name));
  }
}
