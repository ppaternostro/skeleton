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

    if (programType == ProgramType.CONSOLE)
    {
      addMenuBar = false;
      addToolBar = false;
      addStatusBar = false;
    }
    else if (componentType == ComponentType.AWT)
    {
      /* Tool bars and status bars are Swing-only options */
      addToolBar = false;
      addStatusBar = false;
    }
    else if (!addMenuBar)
    {
      /* The tool and status bars are toggled from the View menu */
      addToolBar = false;
      addStatusBar = false;
    }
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
