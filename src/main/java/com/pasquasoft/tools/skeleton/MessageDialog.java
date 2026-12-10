package com.pasquasoft.tools.skeleton;

import java.awt.Color;
import java.awt.Component;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.UIManager;

/**
 * Reusable option panes that show their messages in a scrollable text area so
 * long messages do not stretch the dialog beyond the screen. The text area uses
 * the option pane background so it blends into the dialog.
 */
final class MessageDialog
{
  private static final int MIN_COLUMNS = 25;
  private static final int MAX_COLUMNS = 50;
  private static final int MAX_ROWS = 15;

  private MessageDialog()
  {
  }

  static void showMessageDialog(Component parent, Object message, String title, int messageType)
  {
    JOptionPane.showMessageDialog(parent, createMessageComponent(message), title, messageType);
  }

  static int showConfirmDialog(Component parent, Object message, String title, int optionType, int messageType)
  {
    return JOptionPane.showConfirmDialog(parent, createMessageComponent(message), title, optionType, messageType);
  }

  static JScrollPane createMessageComponent(Object message)
  {
    String text = messageText(message);
    JTextArea textArea = new JTextArea(text);

    textArea.setEditable(false);
    textArea.setLineWrap(true);
    textArea.setWrapStyleWord(true);
    textArea.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));

    int columns = messageColumns(text);
    textArea.setColumns(columns);
    textArea.setRows(messageRows(text, columns));

    JScrollPane scrollPane = new JScrollPane(textArea, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
        ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

    Color background = optionPaneBackground(textArea);
    textArea.setBackground(background);
    scrollPane.setBackground(background);
    scrollPane.getViewport().setBackground(background);
    scrollPane.setBorder(BorderFactory.createEmptyBorder());

    return scrollPane;
  }

  private static Color optionPaneBackground(JTextArea textArea)
  {
    Color background = UIManager.getColor("OptionPane.background");

    if (background == null)
    {
      background = UIManager.getColor("Panel.background");
    }

    if (background == null)
    {
      background = textArea.getBackground();
    }

    /*
     * Synth-based look and feels (for example Nimbus) ignore UIResource
     * background colors when painting text areas, so use a plain copy.
     */
    return background != null ? new Color(background.getRGB()) : null;
  }

  private static String messageText(Object message)
  {
    if (message instanceof Object[] lines)
    {
      StringBuilder text = new StringBuilder();

      for (Object line : lines)
      {
        if (text.length() > 0)
        {
          text.append('\n');
        }

        text.append(line);
      }

      return text.toString();
    }

    return String.valueOf(message);
  }

  private static int messageColumns(String text)
  {
    int longestLine = 0;

    for (String line : text.split("\n", -1))
    {
      longestLine = Math.max(longestLine, line.length());
    }

    return Math.max(MIN_COLUMNS, Math.min(MAX_COLUMNS, longestLine));
  }

  private static int messageRows(String text, int columns)
  {
    int rows = 0;

    for (String line : text.split("\n", -1))
    {
      rows += Math.max(1, (line.length() + columns - 1) / columns);
    }

    return Math.max(1, Math.min(MAX_ROWS, rows));
  }
}
