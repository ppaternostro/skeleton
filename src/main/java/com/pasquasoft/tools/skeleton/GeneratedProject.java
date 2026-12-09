package com.pasquasoft.tools.skeleton;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Result of generating one application.
 *
 * @param mainSource the source of the application entry point
 * @param auxiliarySources source files keyed by file name
 * @param imageResources classpath resources required by the generated code
 */
public record GeneratedProject(String mainSource, Map<String, String> auxiliarySources, List<String> imageResources)
{
  public GeneratedProject
  {
    Objects.requireNonNull(mainSource, "mainSource");
    Objects.requireNonNull(auxiliarySources, "auxiliarySources");
    Objects.requireNonNull(imageResources, "imageResources");

    auxiliarySources = Map.copyOf(auxiliarySources);
    imageResources = List.copyOf(imageResources);
  }
}
