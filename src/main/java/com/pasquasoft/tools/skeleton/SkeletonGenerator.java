package com.pasquasoft.tools.skeleton;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Generates the source code for a new Java application.
 */
public final class SkeletonGenerator
{
  private static final String NEW_LINE = System.lineSeparator();

  private static final String[] IMAGE_RESOURCES = { "images/about.gif", "images/exit.gif", "images/open.gif",
      "images/save.gif" };

  private final TemplateRepository templates;

  public SkeletonGenerator()
  {
    this(new TemplateRepository());
  }

  SkeletonGenerator(TemplateRepository templates)
  {
    this.templates = templates;
  }

  public GeneratedProject generate(GeneratorConfig config) throws IOException
  {
    StringWriter mainSource = new StringWriter();
    Map<String, String> auxiliarySources = new LinkedHashMap<>();

    if (config.isConsole())
    {
      generateConsoleApp(mainSource, config.className());
    }
    else
    {
      generateGui(mainSource, config, auxiliarySources);
    }

    List<String> imageResources = config.isGui() && config.isSwing() && config.addMenuBar() && config.addToolBar()
        ? List.of(IMAGE_RESOURCES)
        : List.of();

    return new GeneratedProject(mainSource.toString(), auxiliarySources, imageResources);
  }

  private void generateConsoleApp(Writer fw, String name) throws IOException
  {
    fw.write("public class " + name + NEW_LINE + "{" + NEW_LINE);
    fw.write(" public static void main(String args[])" + NEW_LINE + " {" + NEW_LINE + "  new " + name + "();" + NEW_LINE
        + " }" + NEW_LINE);
    fw.write(NEW_LINE + " public " + name + "()" + NEW_LINE + " {" + NEW_LINE + " }" + NEW_LINE);
    fw.write("}" + NEW_LINE);
  }

  private void generateGui(Writer fw, GeneratorConfig config, Map<String, String> auxiliarySources) throws IOException
  {
    boolean addMenuBarChecked = config.addMenuBar();
    boolean addToolBarChecked = config.addToolBar();
    boolean swing = config.isSwing();
    String name = config.className();

    fw.write("import java.awt.event.*;" + NEW_LINE);
    fw.write("import java.awt.*;" + NEW_LINE);

    if (swing)
    {
      fw.write("import java.net.*;" + NEW_LINE);
      fw.write("import javax.swing.*;" + NEW_LINE);
    }

    fw.write(NEW_LINE + "public class " + name + " {" + NEW_LINE);
    fw.write(NEW_LINE + " public static void main(String args[]) {" + NEW_LINE);

    if (swing)
    {
      fw.write("  SwingUtilities.invokeLater(new Runnable() {" + NEW_LINE);
      fw.write("   public void run() {" + NEW_LINE);
      fw.write("    new " + name + "Frame();" + NEW_LINE);
      fw.write("   }" + NEW_LINE);
      fw.write("  });" + NEW_LINE);
    }
    else
    {
      fw.write("  new " + name + "Frame();" + NEW_LINE);
    }

    fw.write(" }" + NEW_LINE);
    fw.write("}" + NEW_LINE);

    if (swing)
    {
      fw.write(NEW_LINE + "class " + name + "Frame extends JFrame ");
    }
    else
    {
      fw.write(NEW_LINE + "class " + name + "Frame extends Frame ");
    }

    if (addMenuBarChecked)
    {
      fw.write("implements ActionListener {" + NEW_LINE);
    }
    else
    {
      fw.write("{" + NEW_LINE);
    }

    if (addMenuBarChecked)
    {
      if (swing)
      {
        createSwingMenuComponents(fw, config, auxiliarySources);
      }
      else
      {
        createAWTMenuComponents(fw);
      }
    }

    fw.write(NEW_LINE + " public " + name + "Frame() {" + NEW_LINE);
    fw.write("  super();" + NEW_LINE);

    if (swing && addMenuBarChecked)
    {
      addLookAndFeelCode(fw);
    }

    if (swing)
    {
      fw.write(NEW_LINE + "  /* Components should be added to the container's content pane */" + NEW_LINE);
      fw.write("  Container cp = getContentPane();" + NEW_LINE);
      fw.write(NEW_LINE);

      if (addMenuBarChecked)
      {
        String swingImageDefsTemplate = null;
        String swingCommonActionsTemplate;
        String swingExitActionTemplate;

        if (addToolBarChecked)
        {
          swingImageDefsTemplate = templates.get("templates/SwingImageDefs");
        }

        swingCommonActionsTemplate = templates.get("templates/SwingCommonActions");
        swingCommonActionsTemplate = swingCommonActionsTemplate.replace("~name~", name + "Frame");
        swingCommonActionsTemplate = swingCommonActionsTemplate.replace("~open~",
            addToolBarChecked ? "new ImageIcon(openUrl)" : "null");
        swingCommonActionsTemplate = swingCommonActionsTemplate.replace("~save~",
            addToolBarChecked ? "new ImageIcon(saveUrl)" : "null");
        swingCommonActionsTemplate = swingCommonActionsTemplate.replace("~about~",
            addToolBarChecked ? "new ImageIcon(aboutUrl)" : "null");
        swingCommonActionsTemplate = swingCommonActionsTemplate.replace("~exit~",
            addToolBarChecked ? "new ImageIcon(exitUrl)" : "null");
        swingExitActionTemplate = templates.get("templates/SwingExitAction");
        swingExitActionTemplate = swingExitActionTemplate.replace("~name~", name + "Frame");
        swingExitActionTemplate = swingExitActionTemplate.replace("~exit~",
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
        }
      }
    }

    if (addMenuBarChecked)
    {
      addMenuComponents(fw, config);
    }

    if (addMenuBarChecked)
    {
      addActionListeners(fw, config);
    }

    fw.write(NEW_LINE + "  /* Add the window listener */" + NEW_LINE);
    fw.write("  addWindowListener(new WindowAdapter() {" + NEW_LINE);
    fw.write("   public void windowClosing(WindowEvent evt) {" + NEW_LINE);
    fw.write("    dispose(); System.exit(0);}});" + NEW_LINE);

    fw.write(NEW_LINE + "  /* Size the frame */" + NEW_LINE);
    fw.write("  setSize(400,400);" + NEW_LINE);
    fw.write(NEW_LINE + "  /* Center the frame */" + NEW_LINE);
    fw.write("  Dimension screenDim = Toolkit.getDefaultToolkit().getScreenSize();" + NEW_LINE);
    fw.write("  Rectangle frameDim = getBounds();" + NEW_LINE);
    fw.write(
        "  setLocation((screenDim.width - frameDim.width) / 2,(screenDim.height - frameDim.height) / 2);" + NEW_LINE);
    fw.write(NEW_LINE + "  /* Show the frame */" + NEW_LINE);
    fw.write("  setVisible(true);" + NEW_LINE);
    fw.write(" }" + NEW_LINE);

    if (addMenuBarChecked)
    {
      addActionPerformed(fw, config, auxiliarySources);
    }

    fw.write("}" + NEW_LINE);
  }

  private void addLookAndFeelCode(Writer fw) throws IOException
  {
    fw.write(NEW_LINE);
    fw.write("  UIManager.LookAndFeelInfo[] installedLooks = UIManager .getInstalledLookAndFeels();" + NEW_LINE);
    fw.write("  looks = new JRadioButtonMenuItem[installedLooks.length];" + NEW_LINE);
    fw.write(NEW_LINE);
    fw.write("  String defaultLaf = UIManager.getLookAndFeel().getName();" + NEW_LINE);
    fw.write(NEW_LINE);
    fw.write("  /*" + NEW_LINE);
    fw.write("   * Create menu items, add action listener, set the action command to the" + NEW_LINE);
    fw.write("   * Look and Feel class name, set selected menu item, and add to Look and" + NEW_LINE);
    fw.write("   * Feel menu and group." + NEW_LINE);
    fw.write("   */" + NEW_LINE);
    fw.write("  for (int i = 0; i < looks.length; i++)" + NEW_LINE);
    fw.write("  {" + NEW_LINE);
    fw.write("   String installedLaf = installedLooks[i].getName();" + NEW_LINE);
    fw.write(NEW_LINE);
    fw.write("   looks[i] = new JRadioButtonMenuItem(installedLaf);" + NEW_LINE);
    fw.write("   looks[i].addActionListener(this);" + NEW_LINE);
    fw.write("   looks[i].setActionCommand(installedLooks[i].getClassName());" + NEW_LINE);
    fw.write(NEW_LINE);
    fw.write("   if (installedLaf.equals(defaultLaf))" + NEW_LINE);
    fw.write("    looks[i].setSelected(true);" + NEW_LINE);
    fw.write(NEW_LINE);
    fw.write("   looksGroup.add(looks[i]);" + NEW_LINE);
    fw.write("   look.add(looks[i]);" + NEW_LINE);
    fw.write("  }" + NEW_LINE);
  }

  private void addActionListeners(Writer fw, GeneratorConfig config) throws IOException
  {
    boolean swing = config.isSwing();

    fw.write(NEW_LINE + "  /* Add the action listeners */" + NEW_LINE);
    fw.write("  editCut.addActionListener(this);" + NEW_LINE);
    fw.write("  editCopy.addActionListener(this);" + NEW_LINE);
    fw.write("  editPaste.addActionListener(this);" + NEW_LINE);

    if (!swing)
    {
      fw.write("  fileOpen.addActionListener(this);" + NEW_LINE);
      fw.write("  fileSave.addActionListener(this);" + NEW_LINE);
      fw.write("  fileExit.addActionListener(this);" + NEW_LINE);
      fw.write("  helpAbout.addActionListener(this);" + NEW_LINE);
    }

    if (swing && config.addStatusBar())
    {
      fw.write("  status.addActionListener(this);" + NEW_LINE);
      fw.write(NEW_LINE + "  /* Show the status bar */" + NEW_LINE);
      fw.write("  cp.add(BorderLayout.SOUTH, statusBar);" + NEW_LINE);
      fw.write("  status.setSelected(true);" + NEW_LINE);
    }

    if (swing && config.addToolBar())
    {
      fw.write("  tool.addActionListener(this);" + NEW_LINE);
      fw.write(NEW_LINE + "  /* Set the state of the Tool bar menu item */" + NEW_LINE);
      fw.write("  tool.setSelected(true);" + NEW_LINE);
    }
  }

  private void addActionPerformed(Writer fw, GeneratorConfig config, Map<String, String> auxiliarySources)
      throws IOException
  {
    boolean swing = config.isSwing();

    fw.write(NEW_LINE + " public void actionPerformed(ActionEvent evt) {" + NEW_LINE);
    fw.write("  Object obj = evt.getSource();" + NEW_LINE);
    fw.write(NEW_LINE + "  if (obj == editCut) {" + NEW_LINE);
    fw.write("   /* Your code here */" + NEW_LINE);
    fw.write("  }" + NEW_LINE);
    fw.write("  else if (obj == editCopy) {" + NEW_LINE);
    fw.write("   /* Your code here */" + NEW_LINE);
    fw.write("  }" + NEW_LINE);
    fw.write("  else if (obj == editPaste) {" + NEW_LINE);
    fw.write("   /* Your code here */" + NEW_LINE);
    fw.write("  }" + NEW_LINE);

    if (swing && config.addToolBar())
    {
      fw.write("  else if (obj == tool)" + NEW_LINE);
      fw.write("  {" + NEW_LINE);
      fw.write("   Container cp = getContentPane();" + NEW_LINE);
      fw.write(NEW_LINE);
      fw.write("   if (tool.isSelected())" + NEW_LINE);
      fw.write("   {" + NEW_LINE);
      fw.write("    cp.add(BorderLayout.NORTH, jtb);" + NEW_LINE);
      fw.write("   }" + NEW_LINE);
      fw.write("   else" + NEW_LINE);
      fw.write("   {" + NEW_LINE);
      fw.write("    cp.remove(jtb);" + NEW_LINE);
      fw.write("   }" + NEW_LINE);
      fw.write(NEW_LINE);
      fw.write("   /* Layout components after container change */" + NEW_LINE);
      fw.write("   SwingUtilities.updateComponentTreeUI(this);" + NEW_LINE);
      fw.write("  }" + NEW_LINE);
    }

    if (swing && config.addStatusBar())
    {
      fw.write("  else if (obj == status)" + NEW_LINE);
      fw.write("  {" + NEW_LINE);
      fw.write("   Container cp = getContentPane();" + NEW_LINE);
      fw.write(NEW_LINE);
      fw.write("   if (status.isSelected())" + NEW_LINE);
      fw.write("   {" + NEW_LINE);
      fw.write("    cp.add(BorderLayout.SOUTH, statusBar);" + NEW_LINE);
      fw.write("   }" + NEW_LINE);
      fw.write("   else" + NEW_LINE);
      fw.write("   {" + NEW_LINE);
      fw.write("    cp.remove(statusBar);" + NEW_LINE);
      fw.write("   }" + NEW_LINE);
      fw.write(NEW_LINE);
      fw.write("   /* Layout components after container change */" + NEW_LINE);
      fw.write("   SwingUtilities.updateComponentTreeUI(this);" + NEW_LINE);
      fw.write("  }" + NEW_LINE);
    }

    if (!swing)
    {
      fw.write("  else if (obj == fileOpen || obj == fileSave)" + NEW_LINE);
      fw.write("  {" + NEW_LINE);
      fw.write("   FileDialog fd = new FileDialog(this,obj == fileOpen ? \"Open\" : \"Save\"," + NEW_LINE);
      fw.write("    obj == fileOpen ? FileDialog.LOAD : FileDialog.SAVE);" + NEW_LINE);

      fw.write(NEW_LINE + "   fd.setVisible(true);" + NEW_LINE);

      fw.write(NEW_LINE + "   String file = fd.getFile();" + NEW_LINE);
      fw.write(NEW_LINE + "   if (file != null)" + NEW_LINE);
      fw.write("   {" + NEW_LINE);
      fw.write("    /* Your code here */" + NEW_LINE);
      fw.write("   }" + NEW_LINE);
      fw.write("  }" + NEW_LINE);
      fw.write("  else if (obj == fileExit)" + NEW_LINE);
      fw.write("  {" + NEW_LINE);
      fw.write("    dispatchEvent(new WindowEvent(this,WindowEvent.WINDOW_CLOSING));" + NEW_LINE);
      fw.write("  }" + NEW_LINE);
      fw.write("  else if (obj == helpAbout)" + NEW_LINE);
      fw.write("  {" + NEW_LINE);
      addHelpAboutCode(fw, auxiliarySources);
      fw.write("  }" + NEW_LINE);
    }

    if (swing)
    {
      /* Add look and feel actions */
      fw.write("  else if (obj instanceof JRadioButtonMenuItem)" + NEW_LINE);
      fw.write("  {" + NEW_LINE);
      fw.write("   try" + NEW_LINE);
      fw.write("   {" + NEW_LINE);
      fw.write("    /*" + NEW_LINE);
      fw.write("     * The radio button menu item's action command is set to the" + NEW_LINE);
      fw.write("     * associated Look and Feel class name." + NEW_LINE);
      fw.write("     */" + NEW_LINE);
      fw.write("    UIManager.setLookAndFeel(((AbstractButton) obj).getActionCommand());" + NEW_LINE);
      fw.write("    SwingUtilities.updateComponentTreeUI(this);" + NEW_LINE);
      fw.write("   }" + NEW_LINE);
      fw.write("   catch (final Exception ex)" + NEW_LINE);
      fw.write("   {" + NEW_LINE);
      fw.write(
          "    JOptionPane.showMessageDialog(this, ex.getMessage(), \"Error\", JOptionPane.ERROR_MESSAGE);" + NEW_LINE);
      fw.write("   }" + NEW_LINE);
      fw.write("  }" + NEW_LINE);
    }

    fw.write(" }" + NEW_LINE);
  }

  private void addHelpAboutCode(Writer fw, Map<String, String> auxiliarySources) throws IOException
  {
    fw.write("    String message[] = new String[3];" + NEW_LINE);
    fw.write("    message[0] = \"<Application Name>\";" + NEW_LINE);
    fw.write("    message[1] = \"<Author Name>\";" + NEW_LINE);
    fw.write("    message[2] = \"Copyright © 20XX-20XX\";" + NEW_LINE);
    fw.write("    new MessageBox(this, \"About\", message);" + NEW_LINE);

    auxiliarySources.put("MessageBox.java", templates.get("templates/MessageBox"));
  }

  private void createAWTMenuComponents(Writer fw) throws IOException
  {
    fw.write(" private MenuBar mb = new MenuBar();" + NEW_LINE);
    fw.write(" private Menu file = new Menu(\"File\");" + NEW_LINE);
    fw.write(" private Menu edit = new Menu(\"Edit\");" + NEW_LINE);
    fw.write(" private Menu help = new Menu(\"Help\");" + NEW_LINE);
    fw.write(" private MenuItem fileOpen = new MenuItem(\"Open...\");" + NEW_LINE);
    fw.write(" private MenuItem fileSave = new MenuItem(\"Save...\");" + NEW_LINE);
    fw.write(" private MenuItem fileExit = new MenuItem(\"Exit\");" + NEW_LINE);
    fw.write(" private MenuItem editCut = new MenuItem(\"Cut\");" + NEW_LINE);
    fw.write(" private MenuItem editCopy = new MenuItem(\"Copy\");" + NEW_LINE);
    fw.write(" private MenuItem editPaste = new MenuItem(\"Paste\");" + NEW_LINE);
    fw.write(" private MenuItem helpAbout = new MenuItem(\"About...\");" + NEW_LINE);
  }

  private void createSwingMenuComponents(Writer fw, GeneratorConfig config, Map<String, String> auxiliarySources)
      throws IOException
  {
    if (config.addToolBar())
    {
      fw.write(" private JToolBar jtb = new JToolBar();" + NEW_LINE);
      fw.write(" private JButton tbOpen = new JButton();" + NEW_LINE);
      fw.write(" private JButton tbSave = new JButton();" + NEW_LINE);
      fw.write(" private JButton tbAbout = new JButton();" + NEW_LINE);
      fw.write(" private JButton tbExit = new JButton();" + NEW_LINE);
    }

    fw.write(" private JMenuBar mb = new JMenuBar();" + NEW_LINE);
    fw.write(" private JMenu file = new JMenu(\"File\");" + NEW_LINE);
    fw.write(" private JMenu edit = new JMenu(\"Edit\");" + NEW_LINE);
    fw.write(" private JMenu view = new JMenu(\"View\");" + NEW_LINE);
    fw.write(" private JMenu look = new JMenu(\"Look & Feel\");" + NEW_LINE);
    fw.write(" private JMenu help = new JMenu(\"Help\");" + NEW_LINE);
    fw.write(" private JMenuItem fileOpen = new JMenuItem(\"Open...\");" + NEW_LINE);
    fw.write(" private JMenuItem fileSave = new JMenuItem(\"Save...\");" + NEW_LINE);
    fw.write(" private JMenuItem fileExit = new JMenuItem(\"Exit\");" + NEW_LINE);
    fw.write(" private JMenuItem editCut = new JMenuItem(\"Cut\");" + NEW_LINE);
    fw.write(" private JMenuItem editCopy = new JMenuItem(\"Copy\");" + NEW_LINE);
    fw.write(" private JMenuItem editPaste = new JMenuItem(\"Paste\");" + NEW_LINE);
    fw.write(" private JMenuItem helpAbout = new JMenuItem(\"About...\");" + NEW_LINE);
    fw.write(" private JRadioButtonMenuItem looks[];" + NEW_LINE);

    if (config.addStatusBar())
    {
      fw.write(" private StatusBar statusBar = new StatusBar(\"Status bar\");" + NEW_LINE);

      fw.write(" private JCheckBoxMenuItem status = new JCheckBoxMenuItem(\"Status Bar\");" + NEW_LINE);

      auxiliarySources.put("StatusBar.java", templates.get("templates/SwingStatusBar"));
    }

    if (config.addToolBar())
    {
      fw.write(" private JCheckBoxMenuItem tool = new JCheckBoxMenuItem(\"Tool Bar\");" + NEW_LINE);
    }

    fw.write(" private ButtonGroup looksGroup = new ButtonGroup();" + NEW_LINE);
  }

  private void addToolBarComponents(Writer fw) throws IOException
  {
    fw.write(NEW_LINE + "  /* Add actions to toolbar buttons */" + NEW_LINE);
    fw.write("  tbOpen.setAction(openAction);" + NEW_LINE);
    fw.write("  tbSave.setAction(saveAction);" + NEW_LINE);
    fw.write("  tbExit.setAction(exitAction);" + NEW_LINE);
    fw.write("  tbAbout.setAction(aboutAction);" + NEW_LINE);

    fw.write(NEW_LINE + "  /* Add items to the toolbar */" + NEW_LINE);
    fw.write("  jtb.add(tbOpen);" + NEW_LINE);
    fw.write("  jtb.add(tbSave);" + NEW_LINE);
    fw.write("  jtb.add(tbExit);" + NEW_LINE);
    fw.write("  jtb.addSeparator();" + NEW_LINE);
    fw.write("  jtb.add(tbAbout);" + NEW_LINE);

    fw.write(NEW_LINE + "  /* Set tooltip text */" + NEW_LINE);
    fw.write("  tbOpen.setToolTipText(\"Open\");" + NEW_LINE);
    fw.write("  tbSave.setToolTipText(\"Save\");" + NEW_LINE);
    fw.write("  tbExit.setToolTipText(\"Exit\");" + NEW_LINE);
    fw.write("  tbAbout.setToolTipText(\"About\");" + NEW_LINE);

    fw.write(NEW_LINE + "  /* Add toolbar to frame */" + NEW_LINE);
    fw.write("  cp.add(BorderLayout.NORTH, jtb);" + NEW_LINE);

    fw.write(NEW_LINE + "  /* Set the toolbar fixed */" + NEW_LINE);
    fw.write("  jtb.setFloatable(false);" + NEW_LINE);
  }

  private void addMenuComponents(Writer fw, GeneratorConfig config) throws IOException
  {
    boolean swing = config.isSwing();

    if (swing)
    {
      fw.write(NEW_LINE + "  /* Set menu item actions */" + NEW_LINE);
      fw.write("  fileOpen.setAction(openAction);" + NEW_LINE);
      fw.write("  fileSave.setAction(saveAction);" + NEW_LINE);
      fw.write("  fileExit.setAction(exitAction);" + NEW_LINE);
      fw.write("  helpAbout.setAction(aboutAction);" + NEW_LINE);
    }

    fw.write(NEW_LINE + "  /* Add menu items to menus */" + NEW_LINE);
    fw.write("  edit.add(editCut);" + NEW_LINE);
    fw.write("  edit.add(editCopy);" + NEW_LINE);
    fw.write("  edit.add(editPaste);" + NEW_LINE);

    if (swing)
    {
      /* Add the Look & Feel menu item */
      fw.write("  view.add(look);" + NEW_LINE);

      if (config.addToolBar())
      {
        fw.write("  view.add(tool);" + NEW_LINE);
      }
    }

    if (swing && config.addStatusBar())
    {
      fw.write("  view.add(status);" + NEW_LINE);
    }

    fw.write("  file.add(fileOpen);" + NEW_LINE);

    if (swing)
    {
      fw.write("  file.addSeparator();" + NEW_LINE);
      fw.write("  file.add(fileSave);" + NEW_LINE);
      fw.write("  file.addSeparator();" + NEW_LINE);
    }
    else
    {
      fw.write("  file.add(new MenuItem(\"-\"));" + NEW_LINE);
      fw.write("  file.add(fileSave);" + NEW_LINE);
      fw.write("  file.add(new MenuItem(\"-\"));" + NEW_LINE);
    }

    fw.write("  file.add(fileExit);" + NEW_LINE);
    fw.write("  help.add(helpAbout);" + NEW_LINE);

    if (swing)
    {
      fw.write(NEW_LINE + "  /*" + NEW_LINE);
      fw.write("   * Set 'action' menu item text. This is a required" + NEW_LINE);
      fw.write("   * 'action anomaly hack' otherwise no text will be" + NEW_LINE);
      fw.write("   * associated with the 'action' menu items. Really!" + NEW_LINE);
      fw.write("   */" + NEW_LINE);
      fw.write("  fileOpen.setText(\"Open...\");" + NEW_LINE);
      fw.write("  fileSave.setText(\"Save...\");" + NEW_LINE);
      fw.write("  fileExit.setText(\"Exit\");" + NEW_LINE);
      fw.write("  helpAbout.setText(\"About...\");" + NEW_LINE);
    }

    fw.write(NEW_LINE + "  /* Add menus to menubar */" + NEW_LINE);
    fw.write("  mb.add(file);" + NEW_LINE);
    fw.write("  mb.add(edit);" + NEW_LINE);

    if (swing)
    {
      fw.write("  mb.add(view);" + NEW_LINE);
    }

    fw.write("  mb.add(help);" + NEW_LINE);

    fw.write(NEW_LINE + "  /* Set menubar */" + NEW_LINE);

    if (swing)
    {
      fw.write("  setJMenuBar(mb);" + NEW_LINE);
    }
    else
    {
      fw.write("  setMenuBar(mb);" + NEW_LINE);
    }
  }
}
