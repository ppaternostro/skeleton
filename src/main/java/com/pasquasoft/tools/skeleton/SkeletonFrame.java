package com.pasquasoft.tools.skeleton;

import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Taskbar;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

import javax.imageio.ImageIO;
import javax.lang.model.SourceVersion;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;

public class SkeletonFrame extends JFrame implements ActionListener, ItemListener, DocumentListener
{
  /**
   * Generated serial version UID.
   */
  private static final long serialVersionUID = 8274052989693345948L;

  private static final String[] IMAGE_RESOURCES = { "images/about.gif", "images/exit.gif", "images/open.gif",
      "images/save.gif" };

  private JPanel componentTypePanel = new JPanel();
  private JPanel programTypePanel = new JPanel();
  private JPanel optionsPanel = new JPanel();
  private JPanel buttonPanel = new JPanel();

  private JTextField fileName = new JTextField(30);

  private ButtonGroup programType = new ButtonGroup();
  private JRadioButton console = new JRadioButton("Console", true);
  private JRadioButton gui = new JRadioButton("GUI", false);

  private JCheckBox guiMenuBar = new JCheckBox("Add menu bar", false);
  private JCheckBox guiToolBar = new JCheckBox("Add tool bar", false);
  private JCheckBox guiStatusBar = new JCheckBox("Add status bar", false);

  private ButtonGroup componentType = new ButtonGroup();
  private JRadioButton awt = new JRadioButton("AWT", true);
  private JRadioButton swingComponent = new JRadioButton("Swing", false);

  private JButton generate = new JButton("Generate");
  private JButton close = new JButton(" Close  ");
  private JButton about = new JButton("About...");
  private JButton open = new JButton("...");

  private String newLine = System.getProperty("line.separator");
  private String swingCommonActionsTemplate;
  private String swingExitActionTemplate;
  private String swingImageDefsTemplate;
  private String pathName;

  public SkeletonFrame(String title)
  {
    super(title);

    try
    {
      URL url = ClassLoader.getSystemResource("images/skeleton.png");
      BufferedImage image = ImageIO.read(url);

      // Windows and Linux window icon
      setIconImage(image);

      // macOS application Dock icon
      if (Taskbar.isTaskbarSupported())
      {
        Taskbar taskbar = Taskbar.getTaskbar();

        if (taskbar.isSupported(Taskbar.Feature.ICON_IMAGE))
        {
          taskbar.setIconImage(image);
        }
      }
    }
    catch (Throwable th)
    {
      // No blood, no foul
    }

    /* Set the layouts */
    setLayout(new GridBagLayout());
    componentTypePanel.setLayout(new FlowLayout(FlowLayout.LEFT, 3, 0));
    programTypePanel.setLayout(new FlowLayout(FlowLayout.LEFT, 3, 0));
    optionsPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 3, 0));
    buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 0));

    /* Group the radio buttons */
    programType.add(console);
    programType.add(gui);
    componentType.add(awt);
    componentType.add(swingComponent);

    /* Disable components */
    guiMenuBar.setEnabled(false);
    guiToolBar.setEnabled(false);
    guiStatusBar.setEnabled(false);
    generate.setEnabled(false);
    fileName.setEnabled(false);

    /* Add components to panels */
    componentTypePanel.add(awt);
    componentTypePanel.add(swingComponent);
    programTypePanel.add(console);
    programTypePanel.add(gui);
    optionsPanel.add(guiMenuBar);
    optionsPanel.add(guiToolBar);
    optionsPanel.add(guiStatusBar);
    buttonPanel.add(generate);
    buttonPanel.add(close);
    buttonPanel.add(about);

    /* Add components to the frame */
    addGridComponent(new JLabel("Java Source File Name:"), 0, 0, 1, 0.0, 1.0, GridBagConstraints.NONE,
        GridBagConstraints.WEST);
    addGridComponent(fileName, 1, 0, 1, 1.0, 1.0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST);
    addGridComponent(open, 2, 0, 1, 0.0, 1.0, GridBagConstraints.NONE, GridBagConstraints.WEST);
    addGridComponent(new JLabel("Component Type:"), 0, 1, 1, 0.0, 1.0, GridBagConstraints.NONE,
        GridBagConstraints.WEST);
    addGridComponent(componentTypePanel, 1, 1, 1, 0.0, 1.0, GridBagConstraints.NONE, GridBagConstraints.WEST);
    addGridComponent(new JLabel("Program Type:"), 0, 2, 1, 0.0, 1.0, GridBagConstraints.NONE, GridBagConstraints.WEST);
    addGridComponent(programTypePanel, 1, 2, 1, 0.0, 1.0, GridBagConstraints.NONE, GridBagConstraints.WEST);
    addGridComponent(new JLabel("Miscellaneous Options:"), 0, 3, 1, 0.0, 1.0, GridBagConstraints.NONE,
        GridBagConstraints.WEST);
    addGridComponent(optionsPanel, 1, 3, 1, 0.0, 1.0, GridBagConstraints.NONE, GridBagConstraints.WEST);
    addGridComponent(buttonPanel, 0, 4, 3, 0.0, 1.0, GridBagConstraints.NONE, GridBagConstraints.CENTER);

    /* Add the listeners */
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    generate.addActionListener(this);
    close.addActionListener(this);
    about.addActionListener(this);
    open.addActionListener(this);
    fileName.getDocument().addDocumentListener(this);
    awt.addItemListener(this);
    swingComponent.addItemListener(this);
    console.addItemListener(this);
    gui.addItemListener(this);
    guiMenuBar.addItemListener(this);

    /* Size the frame */
    pack();

    /* Prevent the frame from being resized smaller than its contents */
    setMinimumSize(getSize());

    /* Center the frame */
    setLocationRelativeTo(null);

    /* Allow the frame to be resized and maximized */
    setResizable(true);

    /* Set frame visible */
    setVisible(true);
  }

  private void addGridComponent(Component component, int gridx, int gridy, int gridwidth, double weightx,
      double weighty, int fill, int anchor)
  {
    GridBagConstraints constraints = new GridBagConstraints();

    constraints.gridx = gridx;
    constraints.gridy = gridy;
    constraints.gridwidth = gridwidth;
    constraints.weightx = weightx;
    constraints.weighty = weighty;
    constraints.fill = fill;
    constraints.anchor = anchor;
    constraints.insets = new Insets(3, 3, 3, 3);

    add(component, constraints);
  }

  @Override
  public void itemStateChanged(ItemEvent evt)
  {
    Object obj = evt.getSource();

    if (obj == swingComponent)
    {
      if (!console.isSelected())
      {
        guiMenuBar.setEnabled(true);

        if (guiMenuBar.isSelected())
        {
          guiToolBar.setEnabled(true);
          guiStatusBar.setEnabled(true);
        }
      }
    }
    else if (obj == guiMenuBar)
    {
      boolean swing = swingComponent.isSelected();

      if (guiMenuBar.isSelected())
      {
        if (swing)
        {
          guiToolBar.setEnabled(true);
          guiStatusBar.setEnabled(true);
        }
      }
      else
      {
        guiToolBar.setSelected(false);
        guiStatusBar.setSelected(false);

        guiToolBar.setEnabled(false);
        guiStatusBar.setEnabled(false);
      }
    }
    else if (obj == awt)
    {
      if (console.isSelected())
      {
        guiMenuBar.setSelected(false);
        guiToolBar.setSelected(false);
        guiStatusBar.setSelected(false);

        guiMenuBar.setEnabled(false);
        guiToolBar.setEnabled(false);
        guiStatusBar.setEnabled(false);
      }

      if (gui.isSelected())
      {
        guiToolBar.setSelected(false);
        guiStatusBar.setSelected(false);

        guiToolBar.setEnabled(false);
        guiStatusBar.setEnabled(false);
      }
    }
    else if (obj == console)
    {
      guiMenuBar.setSelected(false);
      guiToolBar.setSelected(false);
      guiStatusBar.setSelected(false);

      guiMenuBar.setEnabled(false);
      guiToolBar.setEnabled(false);
      guiStatusBar.setEnabled(false);
    }
    else if (obj == gui)
    {
      guiMenuBar.setEnabled(true);

      if (guiMenuBar.isSelected())
      {
        guiStatusBar.setEnabled(!awt.isSelected());
        guiToolBar.setEnabled(!awt.isSelected());
      }
    }
  }

  @Override
  public void insertUpdate(DocumentEvent evt)
  {
    updateGenerateButton();
  }

  @Override
  public void removeUpdate(DocumentEvent evt)
  {
    updateGenerateButton();
  }

  @Override
  public void changedUpdate(DocumentEvent evt)
  {
    updateGenerateButton();
  }

  private void updateGenerateButton()
  {
    generate.setEnabled(fileName.getText().length() > 0);
  }

  private String ensureJavaExtension(String path)
  {
    if (path.toLowerCase(Locale.ROOT).endsWith(".java"))
    {
      return path.substring(0, path.length() - ".java".length()) + ".java";
    }

    return path + ".java";
  }

  private boolean isValidJavaClassName(String name)
  {
    if (!SourceVersion.isIdentifier(name) || SourceVersion.isKeyword(name))
    {
      return false;
    }

    /* These restricted identifiers cannot be used as type names */
    switch (name)
    {
      case "var":
      case "yield":
      case "record":
      case "sealed":
      case "permits":
        return false;
      default:
        return true;
    }
  }

  @Override
  public void actionPerformed(ActionEvent evt)
  {
    Object obj = evt.getSource();

    if (obj == open)
    {
      JFileChooser chooser = new JFileChooser();

      chooser.setAcceptAllFileFilterUsed(false);
      chooser.setFileFilter(new FileNameExtensionFilter("Java Source Files", "java"));

      if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION)
      {
        File selectedFile = chooser.getSelectedFile();
        String path = selectedFile.getAbsolutePath();

        fileName.setText(ensureJavaExtension(path));
      }
    }
    else if (obj == generate)
    {
      boolean created = false;

      /* Get the file name */
      String strFileName = ensureJavaExtension(fileName.getText());
      File file = new File(strFileName);
      String baseName = file.getName();
      String className = baseName.substring(0, baseName.length() - ".java".length());

      /* Ensure the file name is a valid Java class name */
      if (!isValidJavaClassName(className))
      {
        String message = "\"" + className + "\" is not a valid Java class name.";
        JOptionPane.showMessageDialog(this, message, "Invalid Class Name", JOptionPane.ERROR_MESSAGE);
        return;
      }

      /* Check if file exists */
      try
      {
        if (file.exists())
        {
          String message = strFileName + " already exists!";
          JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
          return;
        }
      }
      catch (SecurityException se)
      {
        String message[] = new String[2];
        message[0] = "Security violation creating " + strFileName;
        message[1] = se.getMessage();
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
        return;
      }

      /* Generate the source and create the file only when generation succeeds */
      try
      {
        /* Save the path name */
        pathName = file.getAbsoluteFile().getParent() + File.separator;

        StringWriter source = new StringWriter();

        /* Determine what program type to generate */
        if (console.isSelected())
        {
          created = generateConsoleApp(source, className);
        }
        else if (gui.isSelected())
        {
          created = generateGui(source, className);
        }

        if (created)
        {
          writeSourceFile(source.toString(), file, false);

          String message = "Java source file " + strFileName + " was successfully created!";
          JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
        }
      }
      catch (Throwable th)
      {
        String message[] = new String[2];
        message[0] = "Problem encountered creating " + strFileName;
        message[1] = th.getMessage();
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
      }
    }
    else if (obj == close)
    {
      dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING));
    }
    else if (obj == about)
    {
      String message[] = new String[2];
      message[0] = "Skeleton Application";
      message[1] = "A Java 'Skeleton' Code Generator";
      JOptionPane.showMessageDialog(this, message, "About Skeleton", JOptionPane.INFORMATION_MESSAGE);
    }
  }

  private boolean generateConsoleApp(Writer fw, String name)
  {
    boolean result = true;

    try
    {
      fw.write("public class " + name + newLine + "{" + newLine);
      fw.write(" public static void main(String args[])" + newLine + " {" + newLine + "  new " + name + "();" + newLine
          + " }" + newLine);
      fw.write(newLine + " public " + name + "()" + newLine + " {" + newLine + " }" + newLine);
      fw.write("}" + newLine);
    }
    catch (IOException ioe)
    {
      result = false;

      String message[] = new String[2];
      message[0] = "Problem encountered writing to file " + name;
      message[1] = ioe.getMessage();
      JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    return result;
  }

  private boolean generateGui(Writer fw, String name)
  {
    boolean result = true;
    boolean addMenuBarChecked = guiMenuBar.isSelected();
    boolean addToolBarChecked = guiToolBar.isSelected();
    boolean swing = swingComponent.isSelected();

    try
    {
      fw.write("import java.awt.event.*;" + newLine);
      fw.write("import java.awt.*;" + newLine);

      if (swing)
      {
        fw.write("import java.net.*;" + newLine);
        fw.write("import javax.swing.*;" + newLine);
      }

      fw.write(newLine + "public class " + name + " {" + newLine);
      fw.write(newLine + " public static void main(String args[]) {" + newLine);

      if (swing)
      {
        fw.write("  SwingUtilities.invokeLater(new Runnable() {" + newLine);
        fw.write("   public void run() {" + newLine);
        fw.write("    new " + name + "Frame();" + newLine);
        fw.write("   }" + newLine);
        fw.write("  });" + newLine);
      }
      else
      {
        fw.write("  new " + name + "Frame();" + newLine);
      }

      fw.write(" }" + newLine);
      fw.write("}" + newLine);

      if (swing)
      {
        fw.write(newLine + "class " + name + "Frame extends JFrame ");
      }
      else
      {
        fw.write(newLine + "class " + name + "Frame extends Frame ");
      }

      if (addMenuBarChecked)
      {
        fw.write("implements ActionListener {" + newLine);
      }
      else
      {
        fw.write("{" + newLine);
      }

      if (addMenuBarChecked)
      {
        if (swing)
        {
          createSwingMenuComponents(fw);
        }
        else
        {
          createAWTMenuComponents(fw);
        }
      }

      fw.write(newLine + " public " + name + "Frame() {" + newLine);
      fw.write("  super();" + newLine);

      if (swing && addMenuBarChecked)
      {
        addLookAndFeelCode(fw);
      }

      if (swing)
      {
        fw.write(newLine + "  /* Components should be added to the container's content pane */" + newLine);
        fw.write("  Container cp = getContentPane();" + newLine);
        fw.write(newLine);

        if (addMenuBarChecked)
        {
          if (addToolBarChecked)
          {
            swingImageDefsTemplate = readTemplate("templates/SwingImageDefs");
          }

          swingCommonActionsTemplate = readTemplate("templates/SwingCommonActions");
          swingCommonActionsTemplate = swingCommonActionsTemplate.replaceAll("~name~", name + "Frame");
          swingCommonActionsTemplate = swingCommonActionsTemplate.replaceAll("~open~",
              addToolBarChecked ? "new ImageIcon(openUrl)" : "null");
          swingCommonActionsTemplate = swingCommonActionsTemplate.replaceAll("~save~",
              addToolBarChecked ? "new ImageIcon(saveUrl)" : "null");
          swingCommonActionsTemplate = swingCommonActionsTemplate.replaceAll("~about~",
              addToolBarChecked ? "new ImageIcon(aboutUrl)" : "null");
          swingCommonActionsTemplate = swingCommonActionsTemplate.replaceAll("~exit~",
              addToolBarChecked ? "new ImageIcon(exitUrl)" : "null");
          swingExitActionTemplate = readTemplate("templates/SwingExitAction");
          swingExitActionTemplate = swingExitActionTemplate.replaceAll("~name~", name + "Frame");
          swingExitActionTemplate = swingExitActionTemplate.replaceAll("~exit~",
              addToolBarChecked ? "new ImageIcon(exitUrl)" : "null");

          if (addToolBarChecked)
          {
            fw.write(swingImageDefsTemplate);
          }

          fw.write(swingCommonActionsTemplate);
          fw.write(swingExitActionTemplate);

          if (addToolBarChecked)
          {
            addToolBarComponents(fw);
            extractToolBarImages();
          }
        }
      }

      if (addMenuBarChecked)
      {
        addMenuComponents(fw);
      }

      if (addMenuBarChecked)
      {
        addActionListeners(fw);
      }

      fw.write(newLine + "  /* Add the window listener */" + newLine);
      fw.write("  addWindowListener(new WindowAdapter() {" + newLine);
      fw.write("   public void windowClosing(WindowEvent evt) {" + newLine);
      fw.write("    dispose(); System.exit(0);}});" + newLine);

      fw.write(newLine + "  /* Size the frame */" + newLine);
      fw.write("  setSize(400,400);" + newLine);
      fw.write(newLine + "  /* Center the frame */" + newLine);
      fw.write("  Dimension screenDim = Toolkit.getDefaultToolkit().getScreenSize();" + newLine);
      fw.write("  Rectangle frameDim = getBounds();" + newLine);
      fw.write(
          "  setLocation((screenDim.width - frameDim.width) / 2,(screenDim.height - frameDim.height) / 2);" + newLine);
      fw.write(newLine + "  /* Show the frame */" + newLine);
      fw.write("  setVisible(true);" + newLine);
      fw.write(" }" + newLine);

      if (addMenuBarChecked)
      {
        addActionPerformed(fw);
      }

      fw.write("}" + newLine);
    }
    catch (IOException ioe)
    {
      result = false;

      String message[] = new String[2];
      message[0] = "Problem encountered writing to file " + name;
      message[1] = ioe.getMessage();
      JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    return result;
  }

  public void addLookAndFeelCode(Writer fw) throws IOException
  {
    fw.write(newLine);
    fw.write("  UIManager.LookAndFeelInfo[] installedLooks = UIManager .getInstalledLookAndFeels();" + newLine);
    fw.write("  looks = new JRadioButtonMenuItem[installedLooks.length];" + newLine);
    fw.write(newLine);
    fw.write("  String defaultLaf = UIManager.getLookAndFeel().getName();" + newLine);
    fw.write(newLine);
    fw.write("  /*" + newLine);
    fw.write("   * Create menu items, add action listener, set the action command to the" + newLine);
    fw.write("   * Look and Feel class name, set selected menu item, and add to Look and" + newLine);
    fw.write("   * Feel menu and group." + newLine);
    fw.write("   */" + newLine);
    fw.write("  for (int i = 0; i < looks.length; i++)" + newLine);
    fw.write("  {" + newLine);
    fw.write("   String installedLaf = installedLooks[i].getName();" + newLine);
    fw.write(newLine);
    fw.write("   looks[i] = new JRadioButtonMenuItem(installedLaf);" + newLine);
    fw.write("   looks[i].addActionListener(this);" + newLine);
    fw.write("   looks[i].setActionCommand(installedLooks[i].getClassName());" + newLine);
    fw.write(newLine);
    fw.write("   if (installedLaf.equals(defaultLaf))" + newLine);
    fw.write("    looks[i].setSelected(true);" + newLine);
    fw.write(newLine);
    fw.write("   looksGroup.add(looks[i]);" + newLine);
    fw.write("   look.add(looks[i]);" + newLine);
    fw.write("  }" + newLine);
  }

  public void addActionListeners(Writer fw) throws IOException
  {
    boolean swing = swingComponent.isSelected();

    fw.write(newLine + "  /* Add the action listeners */" + newLine);
    fw.write("  editCut.addActionListener(this);" + newLine);
    fw.write("  editCopy.addActionListener(this);" + newLine);
    fw.write("  editPaste.addActionListener(this);" + newLine);

    if (!swing)
    {
      fw.write("  fileOpen.addActionListener(this);" + newLine);
      fw.write("  fileSave.addActionListener(this);" + newLine);
      fw.write("  fileExit.addActionListener(this);" + newLine);
      fw.write("  helpAbout.addActionListener(this);" + newLine);
    }

    if (swing && guiStatusBar.isSelected())
    {
      fw.write("  status.addActionListener(this);" + newLine);
      fw.write(newLine + "  /* Show the status bar */" + newLine);
      fw.write("  cp.add(BorderLayout.SOUTH, statusBar);" + newLine);
      fw.write("  status.setSelected(true);" + newLine);
    }

    if (swing && guiToolBar.isSelected())
    {
      fw.write("  tool.addActionListener(this);" + newLine);
      fw.write(newLine + "  /* Set the state of the Tool bar menu item */" + newLine);
      fw.write("  tool.setState(true);" + newLine);
    }
  }

  public void addActionPerformed(Writer fw) throws IOException
  {
    boolean swing = swingComponent.isSelected();

    fw.write(newLine + " public void actionPerformed(ActionEvent evt) {" + newLine);
    fw.write("  Object obj = evt.getSource();" + newLine);
    fw.write(newLine + "  if (obj == editCut);" + newLine);
    fw.write("  else if (obj == editCopy);" + newLine);
    fw.write("  else if (obj == editPaste);" + newLine);

    if (guiToolBar.isSelected())
    {
      fw.write("  else if (obj == tool)" + newLine);
      fw.write("  {" + newLine);
      fw.write("   Container cp = getContentPane();" + newLine);
      fw.write(newLine);
      fw.write("   if (tool.getState())" + newLine);
      fw.write("   {" + newLine);
      fw.write("    cp.add(BorderLayout.NORTH, jtb);" + newLine);
      fw.write("   }" + newLine);
      fw.write("   else" + newLine);
      fw.write("   {" + newLine);
      fw.write("    cp.remove(jtb);" + newLine);
      fw.write("   }" + newLine);
      fw.write(newLine);
      fw.write("   /* Layout components after container change */" + newLine);
      fw.write("   SwingUtilities.updateComponentTreeUI(this);" + newLine);
      fw.write("  }" + newLine);
    }

    if (guiStatusBar.isSelected())
    {
      fw.write("  else if (obj == status)" + newLine);
      fw.write("  {" + newLine);
      fw.write("   Container cp = getContentPane();" + newLine);
      fw.write(newLine);
      fw.write("   if (status.getState())" + newLine);
      fw.write("   {" + newLine);
      fw.write("    cp.add(BorderLayout.SOUTH, statusBar);" + newLine);
      fw.write("   }" + newLine);
      fw.write("   else" + newLine);
      fw.write("   {" + newLine);
      fw.write("    cp.remove(statusBar);" + newLine);
      fw.write("   }" + newLine);
      fw.write(newLine);
      fw.write("   /* Layout components after container change */" + newLine);
      fw.write("   SwingUtilities.updateComponentTreeUI(this);" + newLine);
      fw.write("  }" + newLine);
    }

    if (!swing)
    {
      fw.write("  else if (obj == fileOpen || obj == fileSave)" + newLine);
      fw.write("  {" + newLine);
      fw.write("   FileDialog fd = new FileDialog(this,obj == fileOpen ? \"Open\" : \"Save\"," + newLine);
      fw.write("    obj == fileOpen ? FileDialog.LOAD : FileDialog.SAVE);" + newLine);

      fw.write(newLine + "   fd.setVisible(true);" + newLine);

      fw.write(newLine + "   String file = fd.getFile();" + newLine);
      fw.write(newLine + "   if (file != null)" + newLine);
      fw.write("   {" + newLine);
      fw.write("    /* Your code here */" + newLine);
      fw.write("   }" + newLine);
      fw.write("  }" + newLine);
      fw.write("  else if (obj == fileExit)" + newLine);
      fw.write("  {" + newLine);
      fw.write("    dispatchEvent(new WindowEvent(this,WindowEvent.WINDOW_CLOSING));" + newLine);
      fw.write("  }" + newLine);
      fw.write("  else if (obj == helpAbout)" + newLine);
      fw.write("  {" + newLine);
      addHelpAboutCode(fw);
      fw.write("  }" + newLine);
    }

    if (swing)
    {
      /* Add look and feel actions */
      fw.write("  else if (obj instanceof JRadioButtonMenuItem)" + newLine);
      fw.write("  {" + newLine);
      fw.write("   try" + newLine);
      fw.write("   {" + newLine);
      fw.write("    /*" + newLine);
      fw.write("     * The radio button menu item's action command is set to the" + newLine);
      fw.write("     * associated Look and Feel class name." + newLine);
      fw.write("     */" + newLine);
      fw.write("    UIManager.setLookAndFeel(((AbstractButton) obj).getActionCommand());" + newLine);
      fw.write("    SwingUtilities.updateComponentTreeUI(this);" + newLine);
      fw.write("   }" + newLine);
      fw.write("   catch (final Throwable th)" + newLine);
      fw.write("   {" + newLine);
      fw.write(
          "    JOptionPane.showMessageDialog(this, th.getMessage(), \"Error\", JOptionPane.ERROR_MESSAGE);" + newLine);
      fw.write("   }" + newLine);
      fw.write("  }" + newLine);
    }

    fw.write(" }" + newLine);
  }

  private void addHelpAboutCode(Writer fw) throws IOException
  {
    /* Read the message box template */
    String messageBoxTemplate = readTemplate("templates/MessageBox");

    fw.write("    String message[] = new String[3];" + newLine);
    fw.write("    message[0] = \"<Application Name>\";" + newLine);
    fw.write("    message[1] = \"<Author Name>\";" + newLine);
    fw.write("    message[2] = \"Copyright © 20XX-20XX\";" + newLine);
    fw.write("    new MessageBox(this, \"About\", message);" + newLine);

    createSource(messageBoxTemplate, pathName + "MessageBox.java");
  }

  private void createSource(String template, String fileName) throws IOException
  {
    File file = new File(fileName);

    if (file.exists())
    {
      int answer = JOptionPane.showConfirmDialog(this, fileName + " already exists. Overwrite it?", "File Exists",
          JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

      if (answer != JOptionPane.YES_OPTION)
      {
        throw new IOException("Generation cancelled because " + fileName + " already exists.");
      }
    }

    writeSourceFile(template, file, true);
  }

  private void writeSourceFile(String source, File file, boolean overwrite) throws IOException
  {
    Path target = file.toPath();
    Path temp = Files.createTempFile(target.toAbsolutePath().getParent(), ".skeleton-", ".tmp");

    try
    {
      Files.writeString(temp, source, StandardCharsets.UTF_8);

      if (overwrite)
      {
        try
        {
          Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        }
        catch (AtomicMoveNotSupportedException amnse)
        {
          Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
      }
      else
      {
        Files.move(temp, target);
      }
    }
    finally
    {
      Files.deleteIfExists(temp);
    }
  }

  private String readTemplate(String template) throws IOException
  {
    InputStream is = ClassLoader.getSystemResourceAsStream(template);
    String result = "";

    byte[] bytes = new byte[2048];
    int length;

    while ((length = is.read(bytes)) != -1)
    {
      result += new String(bytes, 0, length);
    }

    is.close();

    return result;
  }

  private void createAWTMenuComponents(Writer fw) throws IOException
  {
    fw.write(" private MenuBar mb = new MenuBar();" + newLine);
    fw.write(" private Menu file = new Menu(\"File\");" + newLine);
    fw.write(" private Menu edit = new Menu(\"Edit\");" + newLine);
    fw.write(" private Menu view = new Menu(\"View\");" + newLine);
    fw.write(" private Menu help = new Menu(\"Help\");" + newLine);
    fw.write(" private MenuItem fileOpen = new MenuItem(\"Open...\");" + newLine);
    fw.write(" private MenuItem fileSave = new MenuItem(\"Save...\");" + newLine);
    fw.write(" private MenuItem fileExit = new MenuItem(\"Exit\");" + newLine);
    fw.write(" private MenuItem editCut = new MenuItem(\"Cut\");" + newLine);
    fw.write(" private MenuItem editCopy = new MenuItem(\"Copy\");" + newLine);
    fw.write(" private MenuItem editPaste = new MenuItem(\"Paste\");" + newLine);
    fw.write(" private MenuItem helpAbout = new MenuItem(\"About...\");" + newLine);
  }

  private void createSwingMenuComponents(Writer fw) throws IOException
  {
    if (guiToolBar.isSelected())
    {
      fw.write(" private JToolBar jtb = new JToolBar();" + newLine);
      fw.write(" private JButton tbOpen = new JButton();" + newLine);
      fw.write(" private JButton tbSave = new JButton();" + newLine);
      fw.write(" private JButton tbAbout = new JButton();" + newLine);
      fw.write(" private JButton tbExit = new JButton();" + newLine);
    }

    fw.write(" private JMenuBar mb = new JMenuBar();" + newLine);
    fw.write(" private JMenu file = new JMenu(\"File\");" + newLine);
    fw.write(" private JMenu edit = new JMenu(\"Edit\");" + newLine);
    fw.write(" private JMenu view = new JMenu(\"View\");" + newLine);
    fw.write(" private JMenu look = new JMenu(\"Look & Feel\");" + newLine);
    fw.write(" private JMenu help = new JMenu(\"Help\");" + newLine);
    fw.write(" private JMenuItem fileOpen = new JMenuItem(\"Open...\");" + newLine);
    fw.write(" private JMenuItem fileSave = new JMenuItem(\"Save...\");" + newLine);
    fw.write(" private JMenuItem fileExit = new JMenuItem(\"Exit\");" + newLine);
    fw.write(" private JMenuItem editCut = new JMenuItem(\"Cut\");" + newLine);
    fw.write(" private JMenuItem editCopy = new JMenuItem(\"Copy\");" + newLine);
    fw.write(" private JMenuItem editPaste = new JMenuItem(\"Paste\");" + newLine);
    fw.write(" private JMenuItem helpAbout = new JMenuItem(\"About...\");" + newLine);
    fw.write(" private JRadioButtonMenuItem looks[];" + newLine);

    if (guiStatusBar.isSelected())
    {
      fw.write(" private StatusBar statusBar = new StatusBar(\"Status bar\");" + newLine);

      fw.write(" private JCheckBoxMenuItem status = new JCheckBoxMenuItem(\"Status Bar\");" + newLine);

      String swingStatusBarTemplate = readTemplate("templates/SwingStatusBar");

      createSource(swingStatusBarTemplate, pathName + "StatusBar.java");
    }

    if (guiToolBar.isSelected())
    {
      fw.write(" private JCheckBoxMenuItem tool = new JCheckBoxMenuItem(\"Tool Bar\");" + newLine);
    }

    fw.write(" private ButtonGroup looksGroup = new ButtonGroup();" + newLine);
  }

  private void addToolBarComponents(Writer fw) throws IOException
  {
    fw.write(newLine + "  /* Add actions to toolbar buttons */" + newLine);
    fw.write("  tbOpen.setAction(openAction);" + newLine);
    fw.write("  tbSave.setAction(saveAction);" + newLine);
    fw.write("  tbExit.setAction(exitAction);" + newLine);
    fw.write("  tbAbout.setAction(aboutAction);" + newLine);

    fw.write(newLine + "  /* Add items to the toolbar */" + newLine);
    fw.write("  jtb.add(tbOpen);" + newLine);
    fw.write("  jtb.add(tbSave);" + newLine);
    fw.write("  jtb.add(tbExit);" + newLine);
    fw.write("  jtb.addSeparator();" + newLine);
    fw.write("  jtb.add(tbAbout);" + newLine);

    fw.write(newLine + "  /* Set tooltip text */" + newLine);
    fw.write("  tbOpen.setToolTipText(\"Open\");" + newLine);
    fw.write("  tbSave.setToolTipText(\"Save\");" + newLine);
    fw.write("  tbExit.setToolTipText(\"Exit\");" + newLine);
    fw.write("  tbAbout.setToolTipText(\"About\");" + newLine);

    fw.write(newLine + "  /* Add toolbar to frame */" + newLine);
    fw.write("  cp.add(BorderLayout.NORTH, jtb);" + newLine);

    fw.write(newLine + "  /* Set the toolbar fixed */" + newLine);
    fw.write("  jtb.setFloatable(false);" + newLine);
  }

  private void addMenuComponents(Writer fw) throws IOException
  {
    boolean swing = swingComponent.isSelected();

    if (swing)
    {
      fw.write(newLine + "  /* Set menu item actions */" + newLine);
      fw.write("  fileOpen.setAction(openAction);" + newLine);
      fw.write("  fileSave.setAction(saveAction);" + newLine);
      fw.write("  fileExit.setAction(exitAction);" + newLine);
      fw.write("  helpAbout.setAction(aboutAction);" + newLine);
    }

    fw.write(newLine + "  /* Add menu items to menus */" + newLine);
    fw.write("  edit.add(editCut);" + newLine);
    fw.write("  edit.add(editCopy);" + newLine);
    fw.write("  edit.add(editPaste);" + newLine);

    if (swing)
    {
      /* Add the Look & Feel menu item */
      fw.write("  view.add(look);" + newLine);

      if (guiToolBar.isSelected())
      {
        fw.write("  view.add(tool);" + newLine);
      }
    }

    if (guiStatusBar.isSelected())
    {
      fw.write("  view.add(status);" + newLine);
    }

    fw.write("  file.add(fileOpen);" + newLine);

    if (swing)
    {
      fw.write("  file.addSeparator();" + newLine);
      fw.write("  file.add(fileSave);" + newLine);
      fw.write("  file.addSeparator();" + newLine);
    }
    else
    {
      fw.write("  file.add(new MenuItem(\"-\"));" + newLine);
      fw.write("  file.add(fileSave);" + newLine);
      fw.write("  file.add(new MenuItem(\"-\"));" + newLine);
    }

    fw.write("  file.add(fileExit);" + newLine);
    fw.write("  help.add(helpAbout);" + newLine);

    if (swing)
    {
      fw.write(newLine + "  /*" + newLine);
      fw.write("   * Set 'action' menu item text. This is a required" + newLine);
      fw.write("   * 'action anomaly hack' otherwise no text will be" + newLine);
      fw.write("   * associated with the 'action' menu items. Really!" + newLine);
      fw.write("   */" + newLine);
      fw.write("  fileOpen.setText(\"Open...\");" + newLine);
      fw.write("  fileSave.setText(\"Save...\");" + newLine);
      fw.write("  fileExit.setText(\"Exit\");" + newLine);
      fw.write("  helpAbout.setText(\"About...\");" + newLine);
    }

    fw.write(newLine + "  /* Add menus to menubar */" + newLine);
    fw.write("  mb.add(file);" + newLine);
    fw.write("  mb.add(edit);" + newLine);
    fw.write("  mb.add(view);" + newLine);
    fw.write("  mb.add(help);" + newLine);

    fw.write(newLine + "  /* Set menubar */" + newLine);

    if (awt.isSelected())
    {
      fw.write("  setMenuBar(mb);" + newLine);
    }
    else
    {
      fw.write("  setJMenuBar(mb);" + newLine);
    }
  }

  private void extractToolBarImages()
  {
    File imageDir = new File(pathName, "images");

    if (!imageDir.exists())
    {
      imageDir.mkdirs();
    }

    for (int i = 0; i < IMAGE_RESOURCES.length; i++)
    {
      copyImage(IMAGE_RESOURCES[i], new File(pathName, IMAGE_RESOURCES[i]));
    }
  }

  private void copyImage(String resourceName, File destination)
  {
    if (destination.exists())
    {
      return;
    }

    InputStream is = null;
    OutputStream os = null;

    try
    {
      is = SkeletonFrame.class.getResourceAsStream("/" + resourceName);

      if (is == null)
      {
        return;
      }

      os = new BufferedOutputStream(new FileOutputStream(destination));

      byte[] buffer = new byte[2048];
      int bytes = -1;

      while ((bytes = is.read(buffer)) != -1)
      {
        os.write(buffer, 0, bytes);
      }
    }
    catch (IOException ioe)
    {
      ioe.printStackTrace();
    }
    finally
    {
      try
      {
        if (is != null)
        {
          is.close();
        }
      }
      catch (IOException ioe)
      {
      }

      try
      {
        if (os != null)
        {
          os.close();
        }
      }
      catch (IOException ioe)
      {
      }
    }
  }
}
