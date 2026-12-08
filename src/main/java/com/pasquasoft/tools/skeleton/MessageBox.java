package com.pasquasoft.tools.skeleton;

import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MessageBox extends JDialog implements ActionListener
{
  /**
   * Generated serial version UID.
   */
  private static final long serialVersionUID = -8661126293991841909L;

  private JPanel panel1 = new JPanel();
  private JPanel panel2 = new JPanel();

  private JButton ok = new JButton("OK");

  public MessageBox(Frame owner, String title, String[] message)
  {
    /* Create a modal dialog box */
    super(owner, title, true);

    /* Set the layout manager */
    panel1.setLayout(new GridLayout(message.length, 1));

    /* Add the panels */
    getContentPane().add(panel1, BorderLayout.NORTH);
    getContentPane().add(panel2, BorderLayout.SOUTH);

    /* Add components */
    for (int i = 0; i < message.length; i++)
      panel1.add(new JLabel(message[i], SwingConstants.CENTER));
    panel2.add(ok);

    /* Add the listeners */
    ok.addActionListener(this);
    setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

    /* Size the dialog */
    pack();

    /* Make the dialog non-sizable */
    setResizable(false);

    /* Center the dialog */
    setLocationRelativeTo(owner);

    /* Set dialog visible */
    setVisible(true);
  }

  public void actionPerformed(ActionEvent evt)
  {
    Object obj = evt.getSource();

    if (obj == ok)
      dispose();
  }
}
