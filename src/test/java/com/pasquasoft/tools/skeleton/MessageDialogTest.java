package com.pasquasoft.tools.skeleton;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.plaf.UIResource;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;

import org.junit.jupiter.api.Test;

class MessageDialogTest
{
  @Test
  void textAreaUsesOptionPaneBackgroundUnderNimbus() throws Exception
  {
    LookAndFeel previous = UIManager.getLookAndFeel();

    try
    {
      UIManager.setLookAndFeel(new NimbusLookAndFeel());

      JScrollPane scrollPane = MessageDialog.createMessageComponent("A message long enough to wrap.");
      JTextArea textArea = (JTextArea) scrollPane.getViewport().getView();
      Color expected = UIManager.getColor("OptionPane.background");

      assertFalse(textArea.getBackground() instanceof UIResource);
      assertEquals(expected.getRGB() & 0xFFFFFF, textArea.getBackground().getRGB() & 0xFFFFFF);

      textArea.setSize(240, 60);

      BufferedImage image = new BufferedImage(240, 60, BufferedImage.TYPE_INT_RGB);
      Graphics2D graphics = image.createGraphics();
      textArea.paint(graphics);
      graphics.dispose();

      assertEquals(expected.getRGB() & 0xFFFFFF, image.getRGB(230, 50) & 0xFFFFFF);
    }
    finally
    {
      if (previous != null)
      {
        UIManager.setLookAndFeel(previous);
      }
    }
  }
}
