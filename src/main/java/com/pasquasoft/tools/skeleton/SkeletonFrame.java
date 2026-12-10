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
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.prefs.Preferences;

import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;

public class SkeletonFrame extends JFrame implements ActionListener, ItemListener, DocumentListener
{
  /**
   * Generated serial version UID.
   */
  private static final long serialVersionUID = 8274052989693345948L;

  private static final String LOOK_AND_FEEL = "laf";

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

  private JMenuBar mb = new JMenuBar();

  private JMenu view = new JMenu("View");
  private JMenu look = new JMenu("Look & Feel");

  private ButtonGroup looksGroup = new ButtonGroup();

  private JRadioButtonMenuItem looks[];

  private Preferences prefs;

  private final SkeletonGenerator generator = new SkeletonGenerator();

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
    catch (Exception ex)
    {
      // No blood, no foul
    }

    prefs = Preferences.userNodeForPackage(SkeletonFrame.class);

    UIManager.LookAndFeelInfo[] installedLooks = UIManager.getInstalledLookAndFeels();

    looks = new JRadioButtonMenuItem[installedLooks.length];

    String defaultLaf = UIManager.getLookAndFeel().getName();

    defaultLaf = prefs.get(LOOK_AND_FEEL, defaultLaf);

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
      {
        looks[i].setSelected(true);
      }

      looksGroup.add(looks[i]);
      look.add(looks[i]);
    }

    /* Add items to the menu */
    view.add(look);

    /* Add menu to menu bar */
    mb.add(view);

    /* Set menu bar */
    setJMenuBar(mb);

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
    fileName.setEditable(false);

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

    /* Determine selected look and feel and ensure it's applied */
    for (JRadioButtonMenuItem item : looks)
    {
      if (item.isSelected())
      {
        item.doClick();
        break;
      }
    }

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

        fileName.setText(JavaSourceName.ensureExtension(path));
      }
    }
    else if (obj == generate)
    {
      boolean overwrite = false;

      /* Get the file name */
      String strFileName = JavaSourceName.ensureExtension(fileName.getText());
      File file = new File(strFileName);
      String baseName = file.getName();
      String className = baseName.substring(0, baseName.length() - ".java".length());

      /* Ensure the file name is a valid Java class name */
      if (!JavaSourceName.isValidClassName(className))
      {
        String message = "\"" + className + "\" is not a valid Java class name.";
        MessageDialog.showMessageDialog(this, message, "Invalid Class Name", JOptionPane.ERROR_MESSAGE);
        return;
      }

      /* Confirm replacing an existing file */
      try
      {
        if (file.exists())
        {
          int answer = MessageDialog.showConfirmDialog(this, strFileName + " already exists. Overwrite it?",
              "File Exists", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

          if (answer != JOptionPane.YES_OPTION)
          {
            return;
          }

          overwrite = true;
        }
      }
      catch (SecurityException se)
      {
        String message[] = new String[2];
        message[0] = "Security violation creating " + strFileName;
        message[1] = se.getMessage();
        MessageDialog.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
        return;
      }

      /*
       * Generate the source and create the files only when generation succeeds
       */
      try
      {
        GeneratorConfig config = new GeneratorConfig(className,
            console.isSelected() ? GeneratorConfig.ProgramType.CONSOLE : GeneratorConfig.ProgramType.GUI,
            swingComponent.isSelected() ? GeneratorConfig.ComponentType.SWING : GeneratorConfig.ComponentType.AWT,
            guiMenuBar.isSelected(), guiToolBar.isSelected(), guiStatusBar.isSelected());

        GeneratedProject project = generator.generate(config);

        writeProject(project, file, overwrite);

        String message = "Java source file " + strFileName + " was successfully created!";
        MessageDialog.showMessageDialog(this, message, "File Created", JOptionPane.INFORMATION_MESSAGE);
      }
      catch (Exception ex)
      {
        String message[] = new String[2];
        message[0] = "Problem encountered creating " + strFileName;
        message[1] = ex.getMessage();
        MessageDialog.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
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
      MessageDialog.showMessageDialog(this, message, "About Skeleton", JOptionPane.INFORMATION_MESSAGE);
    }
    else if (obj instanceof JRadioButtonMenuItem)
    {
      try
      {
        /*
         * The radio button menu item's action command was set to the associated
         * Look and Feel class name in the constructor.
         */
        AbstractButton ab = ((AbstractButton) obj);
        UIManager.setLookAndFeel(ab.getActionCommand());
        prefs.put(LOOK_AND_FEEL, ab.getText());
        prefs.flush();
        SwingUtilities.updateComponentTreeUI(SkeletonFrame.this);
      }
      catch (final Throwable th)
      {
        MessageDialog.showMessageDialog(SkeletonFrame.this, th.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  private void writeProject(GeneratedProject project, File mainFile, boolean overwrite) throws IOException
  {
    File outputDirectory = mainFile.getAbsoluteFile().getParentFile();

    confirmAuxiliaryOverwrites(project, outputDirectory);
    extractToolBarImages(project.imageResources(), outputDirectory);

    for (Map.Entry<String, String> source : project.auxiliarySources().entrySet())
    {
      SourceFiles.write(source.getValue(), new File(outputDirectory, source.getKey()), true);
    }

    SourceFiles.write(project.mainSource(), mainFile, overwrite);
  }

  private void confirmAuxiliaryOverwrites(GeneratedProject project, File outputDirectory) throws IOException
  {
    for (String name : project.auxiliarySources().keySet())
    {
      File file = new File(outputDirectory, name);

      if (file.exists())
      {
        int answer = MessageDialog.showConfirmDialog(this, file + " already exists. Overwrite it?", "File Exists",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (answer != JOptionPane.YES_OPTION)
        {
          throw new IOException("Generation cancelled because " + file + " already exists.");
        }
      }
    }
  }

  private void extractToolBarImages(List<String> imageResources, File outputDirectory) throws IOException
  {
    if (imageResources.isEmpty())
    {
      return;
    }

    File imageDirectory = new File(outputDirectory, "images");
    Files.createDirectories(imageDirectory.toPath());

    for (String resource : imageResources)
    {
      File destination = new File(outputDirectory, resource);

      if (destination.exists())
      {
        continue;
      }

      try (InputStream is = SkeletonFrame.class.getResourceAsStream("/" + resource))
      {
        if (is == null)
        {
          throw new IOException("Image resource not found: " + resource);
        }

        Files.copy(is, destination.toPath());
      }
    }
  }
}
