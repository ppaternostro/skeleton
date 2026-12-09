import java.awt.event.*;
import java.awt.*;
import java.net.*;
import javax.swing.*;

public class Hello {

 public static void main(String args[]) {
  SwingUtilities.invokeLater(new Runnable() {
   public void run() {
    new HelloFrame();
   }
  });
 }
}

class HelloFrame extends JFrame implements ActionListener {
 private JToolBar jtb = new JToolBar();
 private JButton tbOpen = new JButton();
 private JButton tbSave = new JButton();
 private JButton tbAbout = new JButton();
 private JButton tbExit = new JButton();
 private JMenuBar mb = new JMenuBar();
 private JMenu file = new JMenu("File");
 private JMenu edit = new JMenu("Edit");
 private JMenu view = new JMenu("View");
 private JMenu look = new JMenu("Look & Feel");
 private JMenu help = new JMenu("Help");
 private JMenuItem fileOpen = new JMenuItem("Open...");
 private JMenuItem fileSave = new JMenuItem("Save...");
 private JMenuItem fileExit = new JMenuItem("Exit");
 private JMenuItem editCut = new JMenuItem("Cut");
 private JMenuItem editCopy = new JMenuItem("Copy");
 private JMenuItem editPaste = new JMenuItem("Paste");
 private JMenuItem helpAbout = new JMenuItem("About...");
 private JRadioButtonMenuItem looks[];
 private StatusBar statusBar = new StatusBar("Status bar");
 private JCheckBoxMenuItem status = new JCheckBoxMenuItem("Status Bar");
 private JCheckBoxMenuItem tool = new JCheckBoxMenuItem("Tool Bar");
 private ButtonGroup looksGroup = new ButtonGroup();

 public HelloFrame() {
  super();

  UIManager.LookAndFeelInfo[] installedLooks = UIManager .getInstalledLookAndFeels();
  looks = new JRadioButtonMenuItem[installedLooks.length];

  String defaultLaf = UIManager.getLookAndFeel().getName();

  /*
   * Create menu items, add action listener, set the action command to the
   * Look and Feel class name, set selected menu item, and add to Look and
   * Feel menu and group.
   */
  for (int i = 0; i < looks.length; i++)
  {
   String installedLaf = installedLooks[i].getName();

   looks[i] = new JRadioButtonMenuItem(installedLaf);
   looks[i].addActionListener(this);
   looks[i].setActionCommand(installedLooks[i].getClassName());

   if (installedLaf.equals(defaultLaf))
    looks[i].setSelected(true);

   looksGroup.add(looks[i]);
   look.add(looks[i]);
  }

  /* Components should be added to the container's content pane */
  Container cp = getContentPane();

  URL openUrl = ClassLoader.getSystemResource("images/open.gif");
  URL saveUrl = ClassLoader.getSystemResource("images/save.gif");
  URL aboutUrl = ClassLoader.getSystemResource("images/about.gif");
  URL exitUrl = ClassLoader.getSystemResource("images/exit.gif");

  /* Create actions for common menu and tool bar items */
  Action openAction = new AbstractAction("", new ImageIcon(openUrl))
  {
    public void actionPerformed(ActionEvent evt)
    {
      JFileChooser jfc = new JFileChooser();

      int approve = jfc.showOpenDialog(HelloFrame.this);

      if (approve == JFileChooser.APPROVE_OPTION)
      {
        java.io.File file = jfc.getSelectedFile();

        if (file != null)
        {
          /* Your code here */
        }
      }
    }
  };

  Action saveAction = new AbstractAction("", new ImageIcon(saveUrl))
  {
    public void actionPerformed(ActionEvent evt)
    {
      JFileChooser jfc = new JFileChooser();

      int approve = jfc.showSaveDialog(HelloFrame.this);

      if (approve == JFileChooser.APPROVE_OPTION)
      {
        java.io.File file = jfc.getSelectedFile();

        if (file != null)
        {
          /* Your code here */
        }
      }
    }
  };
    
  Action aboutAction = new AbstractAction("", new ImageIcon(aboutUrl))
  {
    public void actionPerformed(ActionEvent evt)
    {
      JOptionPane
          .showMessageDialog(
              HelloFrame.this,
              "<html><center>HelloFrame<br>&lt;Author Name&gt;<br>Copyright &copy; 20XX-20XX</center></html>",
              "About HelloFrame", JOptionPane.INFORMATION_MESSAGE);
    }
  };

  Action exitAction = new AbstractAction("", new ImageIcon(exitUrl))
  {
    public void actionPerformed(ActionEvent evt)
    {
      dispatchEvent(new WindowEvent(HelloFrame.this,
          WindowEvent.WINDOW_CLOSING));
    }
  };

  /* Add actions to toolbar buttons */
  tbOpen.setAction(openAction);
  tbSave.setAction(saveAction);
  tbExit.setAction(exitAction);
  tbAbout.setAction(aboutAction);

  /* Add items to the toolbar */
  jtb.add(tbOpen);
  jtb.add(tbSave);
  jtb.add(tbExit);
  jtb.addSeparator();
  jtb.add(tbAbout);

  /* Set tooltip text */
  tbOpen.setToolTipText("Open");
  tbSave.setToolTipText("Save");
  tbExit.setToolTipText("Exit");
  tbAbout.setToolTipText("About");

  /* Add toolbar to frame */
  cp.add(BorderLayout.NORTH, jtb);

  /* Set the toolbar fixed */
  jtb.setFloatable(false);

  /* Set menu item actions */
  fileOpen.setAction(openAction);
  fileSave.setAction(saveAction);
  fileExit.setAction(exitAction);
  helpAbout.setAction(aboutAction);

  /* Add menu items to menus */
  edit.add(editCut);
  edit.add(editCopy);
  edit.add(editPaste);
  view.add(look);
  view.add(tool);
  view.add(status);
  file.add(fileOpen);
  file.addSeparator();
  file.add(fileSave);
  file.addSeparator();
  file.add(fileExit);
  help.add(helpAbout);

  /*
   * Set 'action' menu item text. This is a required
   * 'action anomaly hack' otherwise no text will be
   * associated with the 'action' menu items. Really!
   */
  fileOpen.setText("Open...");
  fileSave.setText("Save...");
  fileExit.setText("Exit");
  helpAbout.setText("About...");

  /* Add menus to menubar */
  mb.add(file);
  mb.add(edit);
  mb.add(view);
  mb.add(help);

  /* Set menubar */
  setJMenuBar(mb);

  /* Add the action listeners */
  editCut.addActionListener(this);
  editCopy.addActionListener(this);
  editPaste.addActionListener(this);
  status.addActionListener(this);

  /* Show the status bar */
  cp.add(BorderLayout.SOUTH, statusBar);
  status.setSelected(true);
  tool.addActionListener(this);

  /* Set the state of the Tool bar menu item */
  tool.setSelected(true);

  /* Add the window listener */
  addWindowListener(new WindowAdapter() {
   public void windowClosing(WindowEvent evt) {
    dispose(); System.exit(0);}});

  /* Size the frame */
  setSize(400,400);

  /* Center the frame */
  Dimension screenDim = Toolkit.getDefaultToolkit().getScreenSize();
  Rectangle frameDim = getBounds();
  setLocation((screenDim.width - frameDim.width) / 2,(screenDim.height - frameDim.height) / 2);

  /* Show the frame */
  setVisible(true);
 }

 public void actionPerformed(ActionEvent evt) {
  Object obj = evt.getSource();

  if (obj == editCut) {
   /* Your code here */
  }
  else if (obj == editCopy) {
   /* Your code here */
  }
  else if (obj == editPaste) {
   /* Your code here */
  }
  else if (obj == tool)
  {
   Container cp = getContentPane();

   if (tool.isSelected())
   {
    cp.add(BorderLayout.NORTH, jtb);
   }
   else
   {
    cp.remove(jtb);
   }

   /* Layout components after container change */
   SwingUtilities.updateComponentTreeUI(this);
  }
  else if (obj == status)
  {
   Container cp = getContentPane();

   if (status.isSelected())
   {
    cp.add(BorderLayout.SOUTH, statusBar);
   }
   else
   {
    cp.remove(statusBar);
   }

   /* Layout components after container change */
   SwingUtilities.updateComponentTreeUI(this);
  }
  else if (obj instanceof JRadioButtonMenuItem)
  {
   try
   {
    /*
     * The radio button menu item's action command is set to the
     * associated Look and Feel class name.
     */
    UIManager.setLookAndFeel(((AbstractButton) obj).getActionCommand());
    SwingUtilities.updateComponentTreeUI(this);
   }
   catch (final Exception ex)
   {
    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
   }
  }
 }
}
