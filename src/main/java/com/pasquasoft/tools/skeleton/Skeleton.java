package com.pasquasoft.tools.skeleton;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Skeleton
{
  public static void main(String args[])
  {
    SwingUtilities.invokeLater(new Runnable()
    {
      public void run()
      {
        try
        {
          UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        }
        catch (Exception ex)
        {
          // Use the default look and feel
        }

        new SkeletonFrame("Skeleton");
      }
    });
  }
}
