package com.pasquasoft.tools.skeleton;

import javax.swing.SwingUtilities;

public class Skeleton
{
  public static void main(String args[])
  {
    SwingUtilities.invokeLater(new Runnable()
    {
      public void run()
      {
        new SkeletonFrame("Skeleton");
      }
    });
  }
}
