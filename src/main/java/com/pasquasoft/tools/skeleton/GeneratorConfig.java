package com.pasquasoft.tools.skeleton;

import java.util.Objects;

/**
 * Immutable configuration for a generated application.
 */
public record GeneratorConfig(String className, ProgramType programType, ComponentType componentType,
    boolean addMenuBar, boolean addToolBar, boolean addStatusBar)
{
  public enum ProgramType
  {
    CONSOLE, GUI
  }

  public enum ComponentType
  {
    AWT, SWING
  }

  public GeneratorConfig
  {
    Objects.requireNonNull(className, "className");
    Objects.requireNonNull(programType, "programType");
    Objects.requireNonNull(componentType, "componentType");
  }

  public boolean isConsole()
  {
    return programType == ProgramType.CONSOLE;
  }

  public boolean isGui()
  {
    return programType == ProgramType.GUI;
  }

  public boolean isSwing()
  {
    return componentType == ComponentType.SWING;
  }
}
