package com.pasquasoft.util.skeleton;

import java.awt.Button;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MessageBox extends Dialog implements ActionListener
{
  /**
   * Generated serial version UID.
   */
  private static final long serialVersionUID = -8661126293991841909L;

  private Panel panel1 = new Panel();
  private Panel panel2 = new Panel();

  private Button ok = new Button("OK");

  public MessageBox(Frame owner, String title, String[] message)
  {
    /* Create a modal dialog box */
    super(owner, title, true);

    /* Set the layout manager */
    panel1.setLayout(new GridLayout(message.length, 1));

    /* Add the panels */
    add("North", panel1);
    add("South", panel2);

    /* Add components */
    for (int i = 0; i < message.length; i++)
      panel1.add(new Label(message[i], Label.CENTER));
    panel2.add(ok);

    /* Add the listeners */
    ok.addActionListener(this);
    addWindowListener(new WindowAdapter()
    {
      public void windowClosing(WindowEvent evt)
      {
        dispose();
      }
    });

    /* Size the dialog */
    pack();

    /* Make the dialog non-sizable */
    setResizable(false);

    /* Get screen and window dimensions and center the window */
    Dimension screenDim = Toolkit.getDefaultToolkit().getScreenSize();
    Rectangle winRect = getBounds();
    setLocation((screenDim.width - winRect.width) / 2,
        (screenDim.height - winRect.height) / 2);

    /* Set dialog visible */
    setVisible(true);
  }

  public void actionPerformed(ActionEvent evt)
  {
    Object obj = evt.getSource();

    if (obj == ok)
      dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING));
  }
}
