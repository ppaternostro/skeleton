package com.pasquasoft.tools.skeleton;

import java.awt.Button;
import java.awt.Checkbox;
import java.awt.CheckboxGroup;
import java.awt.FileDialog;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.TextComponent;
import java.awt.TextField;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.TextEvent;
import java.awt.event.TextListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class SkeletonFrame extends Frame
    implements ActionListener, TextListener, ItemListener
{
  /**
   * Generated serial version UID.
   */
  private static final long serialVersionUID = 8274052989693345948L;

  private Panel panel1 = new Panel();
  private Panel panel2 = new Panel();
  private Panel panel3 = new Panel();
  private Panel panel4 = new Panel();
  private Panel panel4a = new Panel();
  private Panel panel5 = new Panel();

  private TextField fileName = new TextField(30);

  private CheckboxGroup programType = new CheckboxGroup();
  private Checkbox console = new Checkbox("Console", programType, true);
  private Checkbox gui = new Checkbox("GUI", programType, false);
  private Checkbox applet = new Checkbox("Applet", programType, false);
  private Checkbox hybrid = new Checkbox("Hybrid (GUI & Applet)", programType,
      false);

  private CheckboxGroup jdkVer = new CheckboxGroup();
  private Checkbox jdk102 = new Checkbox("JDK 1.0.2", jdkVer, true);
  private Checkbox jdk11x = new Checkbox("JDK 1.1.x", jdkVer, false);
  private Checkbox jdk12x = new Checkbox("JDK 1.2.x", jdkVer, false);
  private Checkbox jdk13x = new Checkbox("JDK 1.3.x", jdkVer, false);
  private Checkbox guiMenuBar = new Checkbox("Add menu bar", false);
  private Checkbox guiToolBar = new Checkbox("Add tool bar", false);
  private Checkbox guiStatusBar = new Checkbox("Add status bar", false);

  private CheckboxGroup componentType = new CheckboxGroup();
  private Checkbox awt = new Checkbox("AWT", componentType, true);
  private Checkbox swing103 = new Checkbox("Swing 1.0.3", componentType, false);
  private Checkbox swing11x = new Checkbox("Swing 1.1.x", componentType, false);

  private Button generate = new Button("Generate");
  private Button close = new Button(" Close  ");
  private Button about = new Button("About...");
  private Button open = new Button("...");

  private String newLine = System.getProperty("line.separator");
  private String swingCommonActionsTemplate;
  private String swingExitActionTemplate;
  private String swingImageDefsTemplate;
  private String pathName;

  public SkeletonFrame(String title)
  {
    super(title);

    /* Set the layouts */
    setLayout(new GridLayout(6, 1));
    panel1.setLayout(new FlowLayout(FlowLayout.LEFT, 3, 3));
    panel2.setLayout(new FlowLayout(FlowLayout.LEFT, 3, 3));
    panel3.setLayout(new FlowLayout(FlowLayout.LEFT, 3, 3));
    panel4.setLayout(new FlowLayout(FlowLayout.LEFT, 3, 3));
    panel4a.setLayout(new FlowLayout(FlowLayout.LEFT, 3, 3));
    panel5.setLayout(new FlowLayout());

    /* Disable components */
    guiMenuBar.setEnabled(false);
    guiToolBar.setEnabled(false);
    guiStatusBar.setEnabled(false);
    swing103.setEnabled(false);
    swing11x.setEnabled(false);
    generate.setEnabled(false);
    fileName.setEnabled(false);

    /* Add components to panels */
    panel1.add(new Label("Java Source File Name:"));
    panel1.add(fileName);
    panel1.add(open);
    panel2.add(new Label("JDK Version:"));
    panel2.add(jdk102);
    panel2.add(jdk11x);
    panel2.add(jdk12x);
    panel2.add(jdk13x);
    panel3.add(new Label("Component Type:"));
    panel3.add(awt);
    panel3.add(swing103);
    panel3.add(swing11x);
    panel4.add(new Label("Program Type:"));
    panel4.add(console);
    panel4.add(gui);
    panel4.add(applet);
    panel4.add(hybrid);
    panel4a.add(new Label("Miscellaneous Options:"));
    panel4a.add(guiMenuBar);
    panel4a.add(guiToolBar);
    panel4a.add(guiStatusBar);
    panel5.add(generate);
    panel5.add(close);
    panel5.add(about);

    /* Add panels to frame */
    add(panel1);
    add(panel2);
    add(panel3);
    add(panel4);
    add(panel4a);
    add(panel5);

    /* Add the listeners */
    addWindowListener(new WindowAdapter() {
      public void windowClosing(WindowEvent evt)
      {
        dispose();
        System.exit(0);
      }
    });

    generate.addActionListener(this);
    close.addActionListener(this);
    about.addActionListener(this);
    open.addActionListener(this);
    fileName.addTextListener(this);
    jdk102.addItemListener(this);
    jdk11x.addItemListener(this);
    jdk12x.addItemListener(this);
    jdk13x.addItemListener(this);
    awt.addItemListener(this);
    swing103.addItemListener(this);
    swing11x.addItemListener(this);
    console.addItemListener(this);
    gui.addItemListener(this);
    applet.addItemListener(this);
    hybrid.addItemListener(this);
    guiMenuBar.addItemListener(this);

    /* Size the frame */
    pack();

    /* Center the frame */
    setLocationRelativeTo(null);

    setResizable(false);

    /* Set frame visible */
    setVisible(true);
  }

  public void itemStateChanged(ItemEvent evt)
  {
    Object obj = evt.getSource();

    if (obj == swing103 || obj == swing11x)
    {
      if (!console.getState())
      {
        guiMenuBar.setEnabled(true);

        if (guiMenuBar.getState())
        {
          guiToolBar.setEnabled(true);
          guiStatusBar.setEnabled(true);
        }
      }
    }
    else if (obj == guiMenuBar)
    {
      boolean swing = swing103.getState() || swing11x.getState();

      if (guiMenuBar.getState())
      {
        if (swing)
        {
          guiToolBar.setEnabled(true);
          guiStatusBar.setEnabled(true);
        }
      }
      else
      {
        guiToolBar.setState(false);
        guiStatusBar.setState(false);

        guiToolBar.setEnabled(false);
        guiStatusBar.setEnabled(false);
      }
    }
    else if (obj == awt)
    {
      if (console.getState() || applet.getState())
      {
        guiMenuBar.setState(false);
        guiToolBar.setState(false);
        guiStatusBar.setState(false);

        guiMenuBar.setEnabled(false);
        guiToolBar.setEnabled(false);
        guiStatusBar.setEnabled(false);
      }

      if (gui.getState() || hybrid.getState())
      {
        guiToolBar.setState(false);
        guiStatusBar.setState(false);

        guiToolBar.setEnabled(false);
        guiStatusBar.setEnabled(false);
      }
    }
    else if (obj == applet)
    {
      if (swing103.getState() || swing11x.getState())
      {
        guiMenuBar.setEnabled(true);

        if (guiMenuBar.getState())
        {
          guiToolBar.setEnabled(true);
          guiStatusBar.setEnabled(true);
        }
      }
      else
      {
        guiMenuBar.setState(false);
        guiToolBar.setState(false);
        guiStatusBar.setState(false);

        guiMenuBar.setEnabled(false);
        guiToolBar.setEnabled(false);
        guiStatusBar.setEnabled(false);
      }
    }
    else if (obj == console)
    {
      guiMenuBar.setState(false);
      guiToolBar.setState(false);
      guiStatusBar.setState(false);

      guiMenuBar.setEnabled(false);
      guiToolBar.setEnabled(false);
      guiStatusBar.setEnabled(false);
    }
    else if (obj == gui || obj == hybrid)
    {
      guiMenuBar.setEnabled(true);

      if (guiMenuBar.getState())
      {
        guiStatusBar.setEnabled(!awt.getState());
        guiToolBar.setEnabled(!jdk102.getState() && !awt.getState());
      }
    }
    else if (obj == jdk102)
    {
      awt.setState(true);

      swing103.setState(false);
      swing11x.setState(false);
      guiToolBar.setState(false);
      guiStatusBar.setState(false);

      swing103.setEnabled(false);
      swing11x.setEnabled(false);
      guiToolBar.setEnabled(false);
      guiStatusBar.setEnabled(false);

      if (applet.getState())
      {
        guiMenuBar.setState(false);
        guiStatusBar.setState(false);

        guiMenuBar.setEnabled(false);
        guiStatusBar.setEnabled(false);
      }

      if (gui.getState())
      {
        guiToolBar.setState(false);
        guiToolBar.setEnabled(false);
      }
    }
    else if (obj == jdk11x)
    {
      if (!swing103.isEnabled())
        swing103.setEnabled(true);

      if (!swing11x.isEnabled())
        swing11x.setEnabled(true);
    }
    else if (obj == jdk12x || obj == jdk13x)
    {
      if (swing103.isEnabled())
        swing103.setEnabled(false);

      if (!swing11x.isEnabled())
        swing11x.setEnabled(true);

      if (swing103.getState())
      {
        swing103.setState(false);
        swing11x.setState(true);
      }
    }
  }

  public void textValueChanged(TextEvent evt)
  {
    Object obj = evt.getSource();

    if (((TextComponent) obj).getText().length() > 0 && !generate.isEnabled())
      generate.setEnabled(true);
    else if (((TextComponent) obj).getText().length() == 0
        && generate.isEnabled())
      generate.setEnabled(false);
  }

  public void actionPerformed(ActionEvent evt)
  {
    FileWriter javaClassFile = null;
    Object obj = evt.getSource();

    if (obj == open)
    {
      FileDialog fd = new FileDialog(this);

      fd.setVisible(true);

      String name = fd.getFile();

      if (name != null)
      {
        fileName.setText(fd.getDirectory() + name);
      }
    }
    else if (obj == generate)
    {
      boolean bCreated = false;

      /* Get the file name */
      String strFileName = fileName.getText();

      /* Check for the .java extension in the file */
      if (strFileName.indexOf(".java") == -1)
        strFileName += ".java";

      /* Check if file exists */
      try
      {
        File file = new File(strFileName);

        if (file.exists())
        {
          String message[] = new String[1];
          message[0] = strFileName + " file already exists!";
          new MessageBox(this, "Skeleton", message);
          return;
        }
      }
      catch (SecurityException se)
      {
        String message[] = new String[1];
        message[0] = "Security violation creating " + strFileName + " !";
        new MessageBox(this, "Skeleton", message);
        return;
      }

      /* Create the file */
      try
      {
        /* Get offset of .java extension */
        int extOffset = strFileName.indexOf(".java");

        /* Get offset of the last file separator */
        int fileOffset = strFileName.lastIndexOf(File.separator);

        /*
         * Add one to the offset. This will either set the offset past the file
         * separator if a path was included in the file name or it will set the
         * offset to zero if a path was not included in the file name since the
         * return from the lastIndexOf() method will be -1.
         */
        fileOffset++;

        /* Save the path name */
        pathName = strFileName.substring(0, fileOffset);

        javaClassFile = new FileWriter(strFileName);

        /* Determine what program type to generate */
        if (console.getState())
          bCreated = generateConsoleApp(javaClassFile,
              strFileName.substring(fileOffset, extOffset), null);
        else if (gui.getState())
          bCreated = generateHybrid(javaClassFile,
              strFileName.substring(fileOffset, extOffset),
              jdk102.getState() ? jdk102
                  : (jdk11x.getState() ? jdk11x
                      : (jdk12x.getState() ? jdk12x : jdk13x)),
              true);
        else if (applet.getState())
          bCreated = generateApplet(javaClassFile,
              strFileName.substring(fileOffset, extOffset),
              jdk102.getState() ? jdk102
                  : (jdk11x.getState() ? jdk11x : jdk12x));
        else if (hybrid.getState())
          bCreated = generateHybrid(javaClassFile,
              strFileName.substring(fileOffset, extOffset),
              jdk102.getState() ? jdk102
                  : (jdk11x.getState() ? jdk11x
                      : (jdk12x.getState() ? jdk12x : jdk13x)),
              false);
      }
      catch (Throwable th)
      {
        String message[] = new String[2];
        message[0] = "Problem encountered creating " + strFileName + " file!";
        message[1] = th.getMessage();
        new MessageBox(this, "Skeleton", message);
      }
      finally
      {
        try
        {
          if (javaClassFile != null)
          {
            javaClassFile.close();
          }
        }
        catch (IOException ioe)
        {
        }

        if (bCreated)
        {
          String message[] = new String[1];
          message[0] = "Java source file " + strFileName
              + " was successfully created!";
          new MessageBox(this, "Skeleton", message);
        }
      }
    }
    else if (obj == close)
      dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING));
    else if (obj == about)
    {
      String message[] = new String[2];
      message[0] = "Skeleton Application";
      message[1] = "A Java 'Skeleton' Code Generator";
      new MessageBox(this, "About Skeleton", message);
    }
  }

  private boolean generateConsoleApp(FileWriter fw, String name, Object obj)
  {
    boolean result = true;

    try
    {
      fw.write("public class " + name + newLine + "{" + newLine);
      fw.write(" public static void main(String args[])" + newLine + " {"
          + newLine + "  new " + name + "();" + newLine + " }" + newLine);
      fw.write(newLine + " public " + name + "()" + newLine + " {" + newLine
          + " }" + newLine);
      fw.write("}" + newLine);
    }
    catch (IOException ioe)
    {
      result = false;

      String message[] = new String[1];
      message[0] = "Problem encountered writing to " + name + ".java file!";
      new MessageBox(this, "Skeleton", message);
    }

    return result;
  }

  private boolean generateApplet(FileWriter fw, String name, Object obj)
  {
    boolean result = true;
    boolean swing = swing103.getState() || swing11x.getState();
    boolean addMenuBarChecked = guiMenuBar.getState();
    boolean addToolBarChecked = guiToolBar.getState();

    try
    {
      fw.write("import java.applet.*;" + newLine);
      fw.write("import java.awt.*;" + newLine);

      if (swing)
      {
        fw.write("import java.net.*;" + newLine);

        if (swing103.getState())
          fw.write("import com.sun.java.swing.*;" + newLine);
        else
          fw.write("import javax.swing.*;" + newLine);

        if (addMenuBarChecked)
        {
          if (swing103.getState())
          {
            /*
             * Swing 1.0.3 JFileChooser placed in the "preview" package.
             */
            fw.write("import com.sun.java.swing.preview.*;" + newLine);
          }

          fw.write("import java.awt.event.*;" + newLine);
          fw.write(newLine + "public class " + name
              + " extends JApplet implements ActionListener {" + newLine);
        }
        else
          fw.write(newLine + "public class " + name + " extends JApplet {"
              + newLine);
      }
      else
        fw.write(
            newLine + "public class " + name + " extends Applet {" + newLine);

      if (addMenuBarChecked)
      {
        createSwingMenuComponents(fw);
        fw.write(newLine + " public void init() {" + newLine);

        fw.write(newLine
            + "  /* Components should be added to the container's content pane */"
            + newLine);
        fw.write("  Container cp = getContentPane();" + newLine);

        addLookAndFeelCode(fw);

        fw.write(newLine);

        swingImageDefsTemplate = readTemplate("templates/SwingAppletImageDefs");
        swingCommonActionsTemplate = readTemplate(
            "templates/SwingCommonActions");
        swingCommonActionsTemplate = swingCommonActionsTemplate
            .replaceAll("~name~", name);

        fw.write(swingImageDefsTemplate);
        fw.write(swingCommonActionsTemplate);

        addMenuComponents(fw);

        if (addToolBarChecked)
        {
          addToolBarComponents(fw);
          extractToolBarImages();
        }

        addActionListeners(fw);
        fw.write(" }" + newLine + newLine);
      }
      else
        fw.write(" public void init(){}" + newLine);

      fw.write(" public void start(){}" + newLine);
      fw.write(" public void stop(){}" + newLine);
      fw.write(" public void destroy(){}" + newLine);

      if (!swing)
        fw.write(" public void paint(Graphics g){}" + newLine);

      if (addMenuBarChecked)
        addActionPerformed(fw);

      fw.write("}" + newLine);
    }
    catch (IOException ioe)
    {
      result = false;

      String message[] = new String[1];
      message[0] = "Problem encountered writing to " + name + ".java file!";
      new MessageBox(this, "Skeleton", message);
    }

    return result;
  }

  private boolean generateHybrid(FileWriter fw, String name, Object obj,
      boolean guiOnly)
  {
    boolean result = true;
    boolean addMenuBarChecked = guiMenuBar.getState();
    boolean addToolBarChecked = guiToolBar.getState();
    boolean swing = swing103.getState() || swing11x.getState();

    try
    {
      if (!guiOnly)
        fw.write("import java.applet.*;" + newLine);

      if (obj != jdk102)
        fw.write("import java.awt.event.*;" + newLine);

      fw.write("import java.awt.*;" + newLine);

      if (swing)
      {
        fw.write("import java.net.*;" + newLine);

        if (swing103.getState())
        {
          fw.write("import com.sun.java.swing.*;" + newLine);

          if (addMenuBarChecked)
          {
            /*
             * Swing 1.0.3 JFileChooser placed in the "preview" package.
             */
            fw.write("import com.sun.java.swing.preview.*;" + newLine);
          }

        }
        else
          fw.write("import javax.swing.*;" + newLine);
      }

      if (guiOnly)
        fw.write(newLine + "public class " + name + " {" + newLine);
      else
      {
        if (swing)
          fw.write(newLine + "public class " + name + " extends JApplet {"
              + newLine);
        else
          fw.write(
              newLine + "public class " + name + " extends Applet {" + newLine);
      }

      fw.write(newLine + " public static void main(String args[]) {" + newLine);

      if (!guiOnly)
      {
        fw.write("  " + name + " app = new " + name + "();" + newLine);
        fw.write("  app.init();" + newLine + "  app.start();" + newLine + " }"
            + newLine);
        fw.write(newLine + " public void init() {" + newLine);
        fw.write("  AppletContext ac = null;" + newLine);
        fw.write("  try{ac = getAppletContext();}" + newLine);
        fw.write("  catch(NullPointerException npe){}" + newLine);
        fw.write("  new " + name + "Frame(ac);" + newLine);
      }
      else
        fw.write("  new " + name + "Frame();" + newLine);

      fw.write(" }" + newLine);
      fw.write("}" + newLine);

      if (swing)
        fw.write(newLine + "class " + name + "Frame extends JFrame ");
      else
        fw.write(newLine + "class " + name + "Frame extends Frame ");

      if (addMenuBarChecked && obj != jdk102)
        fw.write("implements ActionListener {" + newLine);
      else
        fw.write("{" + newLine);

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

      if (!guiOnly)
      {
        fw.write(" private AppletContext ac;" + newLine);
        fw.write(newLine + " public " + name + "Frame(AppletContext ac) {"
            + newLine);
      }
      else
        fw.write(newLine + " public " + name + "Frame() {" + newLine);

      fw.write("  super();" + newLine);

      if (!guiOnly)
        fw.write("  this.ac = ac;" + newLine);

      if (swing && addMenuBarChecked)
      {
        addLookAndFeelCode(fw);
      }

      if (swing)
      {
        fw.write(newLine
            + "  /* Components should be added to the container's content pane */"
            + newLine);
        fw.write("  Container cp = getContentPane();" + newLine);
        fw.write(newLine);
        
        if (addMenuBarChecked)
        {
          swingImageDefsTemplate = readTemplate(
              hybrid.getState() ? "templates/SwingHybridImageDefs"
                  : "templates/SwingImageDefs");
          swingImageDefsTemplate = hybrid.getState()
              ? swingImageDefsTemplate.replaceAll("~name~", name)
              : swingImageDefsTemplate;
          swingCommonActionsTemplate = readTemplate(
              "templates/SwingCommonActions");
          swingCommonActionsTemplate = swingCommonActionsTemplate
              .replaceAll("~name~", name + "Frame");
          swingExitActionTemplate = readTemplate("templates/SwingExitAction");
          swingExitActionTemplate = swingExitActionTemplate.replaceAll("~name~",
              name + "Frame");

          fw.write(swingImageDefsTemplate);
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
        addMenuComponents(fw);

      if (obj == jdk102)
      {
        fw.write(newLine + "  /* Size the frame */" + newLine);
        fw.write("  resize(400,400);" + newLine);
        fw.write(newLine + "  /* Center the frame */" + newLine);
        fw.write(
            "  Dimension screenDim = Toolkit.getDefaultToolkit().getScreenSize();"
                + newLine);
        fw.write("  Rectangle frameDim = bounds();" + newLine);
        fw.write(
            "  move((screenDim.width - frameDim.width) / 2,(screenDim.height - frameDim.height) / 2);"
                + newLine);
        fw.write(newLine + "  /* Show the frame */" + newLine);
        fw.write("  show();" + newLine + " }" + newLine);
        fw.write(
            newLine + " public boolean handleEvent(Event evt) {" + newLine);
        fw.write("  if (evt.id == Event.WINDOW_DESTROY) {" + newLine);

        if (!guiOnly)
          fw.write("   dispose(); if (ac == null) System.exit(0);" + newLine);
        else
          fw.write("   dispose(); System.exit(0);" + newLine);

        fw.write("  }" + newLine + "  return super.handleEvent(evt);" + newLine
            + " }" + newLine);

        if (addMenuBarChecked)
        {
          fw.write(newLine + " public boolean action(Event evt, Object obj) {"
              + newLine);
          fw.write("  if (evt.target == fileOpen || evt.target == fileSave)"
              + newLine);
          fw.write("  {" + newLine);
          fw.write(
              "   FileDialog fd = new FileDialog(this,evt.target == fileOpen ? \"Open\" : \"Save\","
                  + newLine);
          fw.write(
              "    evt.target == fileOpen ? FileDialog.LOAD : FileDialog.SAVE);"
                  + newLine);
          fw.write(newLine + "   fd.show();" + newLine);
          fw.write(newLine + "   String file = fd.getFile();" + newLine);
          fw.write(newLine + "   if (file != null)" + newLine);
          fw.write("   {" + newLine);
          fw.write("    /* Your code here */" + newLine);
          fw.write("   }" + newLine);
          fw.write("  }" + newLine);
          fw.write("  else if (evt.target == fileExit)" + newLine);
          fw.write("  {" + newLine);
          fw.write("   dispose();" + newLine);

          if (!guiOnly)
          {
            fw.write("   if (ac == null) System.exit(0);" + newLine);
          }
          else
          {
            fw.write("   System.exit(0);" + newLine);
          }

          fw.write("  }" + newLine);
          fw.write("  else if (evt.target == editCut);" + newLine);
          fw.write("  else if (evt.target == editCopy);" + newLine);
          fw.write("  else if (evt.target == editPaste);" + newLine);
          fw.write("  else if (evt.target == helpAbout)" + newLine);
          fw.write("  {" + newLine);
          addHelpAboutCode(fw);
          fw.write("  }" + newLine);
          fw.write(newLine + "  return true;" + newLine);
          fw.write(" }" + newLine);
        }

        fw.write("}" + newLine);
      }
      else
      {
        if (addMenuBarChecked)
          addActionListeners(fw);

        fw.write(newLine + "  /* Add the window listener */" + newLine);
        fw.write("  addWindowListener(new WindowAdapter() {" + newLine);
        fw.write("   public void windowClosing(WindowEvent evt) {" + newLine);

        if (!guiOnly)
          fw.write("    dispose(); if (" + name
              + "Frame.this.ac == null) System.exit(0);}});" + newLine);
        else
          fw.write("    dispose(); System.exit(0);}});" + newLine);

        fw.write(newLine + "  /* Size the frame */" + newLine);
        fw.write("  setSize(400,400);" + newLine);
        fw.write(newLine + "  /* Center the frame */" + newLine);
        fw.write(
            "  Dimension screenDim = Toolkit.getDefaultToolkit().getScreenSize();"
                + newLine);
        fw.write("  Rectangle frameDim = getBounds();" + newLine);
        fw.write(
            "  setLocation((screenDim.width - frameDim.width) / 2,(screenDim.height - frameDim.height) / 2);"
                + newLine);
        fw.write(newLine + "  /* Show the frame */" + newLine);
        fw.write("  setVisible(true);" + newLine);
        fw.write(" }" + newLine);

        if (addMenuBarChecked)
          addActionPerformed(fw);

        fw.write("}" + newLine);
      }
    }
    catch (IOException ioe)
    {
      result = false;

      String message[] = new String[1];
      message[0] = "Problem encountered writing to " + name + ".java file!";
      new MessageBox(this, "Skeleton", message);
    }

    return result;
  }

  public void addLookAndFeelCode(FileWriter fw) throws IOException
  {
    fw.write(newLine);
    fw.write(
        "  UIManager.LookAndFeelInfo[] installedLooks = UIManager .getInstalledLookAndFeels();"
            + newLine);
    fw.write(
        "  looks = new JRadioButtonMenuItem[installedLooks.length];" + newLine);
    fw.write(newLine);
    fw.write("  String defaultLaf = UIManager.getLookAndFeel().getName();"
        + newLine);
    fw.write(newLine);
    fw.write("  /*" + newLine);
    fw.write(
        "   * Create menu items, add action listener, set the action command to the"
            + newLine);
    fw.write(
        "   * Look and Feel class name, set selected menu item, and add to Look and"
            + newLine);
    fw.write("   * Feel menu and group." + newLine);
    fw.write("   */" + newLine);
    fw.write("  for (int i = 0; i < looks.length; i++)" + newLine);
    fw.write("  {" + newLine);
    fw.write("   String installedLaf = installedLooks[i].getName();" + newLine);
    fw.write(newLine);
    fw.write("   looks[i] = new JRadioButtonMenuItem(installedLaf);" + newLine);
    fw.write("   looks[i].addActionListener(this);" + newLine);
    fw.write("   looks[i].setActionCommand(installedLooks[i].getClassName());"
        + newLine);
    fw.write(newLine);
    fw.write("   if (installedLaf.equals(defaultLaf))" + newLine);
    fw.write("    looks[i].setSelected(true);" + newLine);
    fw.write(newLine);
    fw.write("   looksGroup.add(looks[i]);" + newLine);
    fw.write("   look.add(looks[i]);" + newLine);
    fw.write("  }" + newLine);
  }

  public void addActionListeners(FileWriter fw) throws IOException
  {
    boolean swing = swing103.getState() || swing11x.getState();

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

    if (guiStatusBar.getState())
    {
      fw.write("  status.addActionListener(this);" + newLine);
    }

    if (guiToolBar.getState())
    {
      fw.write("  tool.addActionListener(this);" + newLine);
      fw.write(newLine + "  /* Set the state of the Tool bar menu item */"
          + newLine);
      fw.write("  tool.setState(true);" + newLine);
    }
  }

  public void addActionPerformed(FileWriter fw) throws IOException
  {
    boolean swing = swing103.getState() || swing11x.getState();

    fw.write(
        newLine + " public void actionPerformed(ActionEvent evt) {" + newLine);
    fw.write("  Object obj = evt.getSource();" + newLine);
    fw.write(newLine + "  if (obj == editCut);" + newLine);
    fw.write("  else if (obj == editCopy);" + newLine);
    fw.write("  else if (obj == editPaste);" + newLine);

    if (guiToolBar.getState())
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

    if (guiStatusBar.getState())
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
      fw.write(
          "   FileDialog fd = new FileDialog(this,obj == fileOpen ? \"Open\" : \"Save\","
              + newLine);
      fw.write("    obj == fileOpen ? FileDialog.LOAD : FileDialog.SAVE);"
          + newLine);

      if (jdk102.getState())
      {
        fw.write(newLine + "   fd.show();" + newLine);
      }
      else
      {
        fw.write(newLine + "   fd.setVisible(true);" + newLine);
      }

      fw.write(newLine + "   String file = fd.getFile();" + newLine);
      fw.write(newLine + "   if (file != null)" + newLine);
      fw.write("   {" + newLine);
      fw.write("    /* Your code here */" + newLine);
      fw.write("   }" + newLine);
      fw.write("  }" + newLine);
      fw.write("  else if (obj == fileExit)" + newLine);
      fw.write("  {" + newLine);
      fw.write(
          "    dispatchEvent(new WindowEvent(this,WindowEvent.WINDOW_CLOSING));"
              + newLine);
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
      fw.write(
          "     * The radio button menu item's action command is set to the"
              + newLine);
      fw.write("     * associated Look and Feel class name." + newLine);
      fw.write("     */" + newLine);
      fw.write(
          "    UIManager.setLookAndFeel(((AbstractButton) obj).getActionCommand());"
              + newLine);
      fw.write("    SwingUtilities.updateComponentTreeUI(this);" + newLine);
      fw.write("   }" + newLine);
      fw.write("   catch (final Throwable th)" + newLine);
      fw.write("   {" + newLine);
      fw.write(
          "    JOptionPane.showMessageDialog(this, th.getMessage(), \"Error\", JOptionPane.ERROR_MESSAGE);"
              + newLine);
      fw.write("   }" + newLine);
      fw.write("  }" + newLine);
    }

    fw.write(" }" + newLine);
  }

  private void addHelpAboutCode(FileWriter fw) throws IOException
  {
    /* Read the message box template */
    String messageBoxTemplate = readTemplate(
        jdk102.getState() ? "templates/MessageBox102" : "templates/MessageBox");

    fw.write("    String message[] = new String[3];" + newLine);
    fw.write("    message[0] = \"<Application Name>\";" + newLine);
    fw.write("    message[1] = \"<Author Name>\";" + newLine);
    fw.write("    message[2] = \"Copyright � 20XX-20XX\";" + newLine);
    fw.write("    new MessageBox(this, \"About\", message);" + newLine);

    createSource(messageBoxTemplate, pathName + "MessageBox.java");
  }

  private void createSource(String template, String fileName) throws IOException
  {
    FileWriter source = null;

    try
    {
      /* Create the source file */
      source = new FileWriter(fileName);

      source.write(template);
    }
    finally
    {
      try
      {
        if (source != null)
        {
          source.close();
        }
      }
      catch (IOException ioe)
      {
        // eat to ensure original exception propagates
      }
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

  private void createAWTMenuComponents(FileWriter fw) throws IOException
  {
    fw.write(" private MenuBar mb = new MenuBar();" + newLine);
    fw.write(" private Menu file = new Menu(\"File\");" + newLine);
    fw.write(" private Menu edit = new Menu(\"Edit\");" + newLine);
    fw.write(" private Menu view = new Menu(\"View\");" + newLine);
    fw.write(" private Menu help = new Menu(\"Help\");" + newLine);
    fw.write(
        " private MenuItem fileOpen = new MenuItem(\"Open...\");" + newLine);
    fw.write(
        " private MenuItem fileSave = new MenuItem(\"Save...\");" + newLine);
    fw.write(" private MenuItem separator = new MenuItem(\"-\");" + newLine);
    fw.write(" private MenuItem fileExit = new MenuItem(\"Exit\");" + newLine);
    fw.write(" private MenuItem editCut = new MenuItem(\"Cut\");" + newLine);
    fw.write(" private MenuItem editCopy = new MenuItem(\"Copy\");" + newLine);
    fw.write(
        " private MenuItem editPaste = new MenuItem(\"Paste\");" + newLine);
    fw.write(
        " private MenuItem helpAbout = new MenuItem(\"About...\");" + newLine);
  }

  private void createSwingMenuComponents(FileWriter fw) throws IOException
  {
    if (guiToolBar.getState())
    {
      fw.write(" private JToolBar jtb = new JToolBar();" + newLine);
      fw.write(" private JButton tbOpen = new JButton();" + newLine);
      fw.write(" private JButton tbSave = new JButton();" + newLine);
      fw.write(" private JButton tbAbout = new JButton();" + newLine);

      if (!applet.getState())
      {
        fw.write(" private JButton tbExit = new JButton();" + newLine);
      }
    }

    fw.write(" private JMenuBar mb = new JMenuBar();" + newLine);
    fw.write(" private JMenu file = new JMenu(\"File\");" + newLine);
    fw.write(" private JMenu edit = new JMenu(\"Edit\");" + newLine);
    fw.write(" private JMenu view = new JMenu(\"View\");" + newLine);
    fw.write(" private JMenu look = new JMenu(\"Look & Feel\");" + newLine);
    fw.write(" private JMenu help = new JMenu(\"Help\");" + newLine);
    fw.write(" private JSeparator separator = new JSeparator();" + newLine);
    fw.write(
        " private JMenuItem fileOpen = new JMenuItem(\"Open...\");" + newLine);
    fw.write(
        " private JMenuItem fileSave = new JMenuItem(\"Save...\");" + newLine);

    if (!applet.getState())
    {
      fw.write(
          " private JMenuItem fileExit = new JMenuItem(\"Exit\");" + newLine);
    }

    fw.write(" private JMenuItem editCut = new JMenuItem(\"Cut\");" + newLine);
    fw.write(
        " private JMenuItem editCopy = new JMenuItem(\"Copy\");" + newLine);
    fw.write(
        " private JMenuItem editPaste = new JMenuItem(\"Paste\");" + newLine);
    fw.write(" private JMenuItem helpAbout = new JMenuItem(\"About...\");"
        + newLine);
    fw.write(" private JRadioButtonMenuItem looks[];" + newLine);

    if (guiStatusBar.getState())
    {
      fw.write(" private StatusBar statusBar = new StatusBar(\"Status bar\");"
          + newLine);

      fw.write(
          " private JCheckBoxMenuItem status = new JCheckBoxMenuItem(\"Status Bar\");"
              + newLine);

      String swingStatusBarTemplate = readTemplate("templates/SwingStatusBar");

      /*
       * Ensure the import statements have the proper package naming convention
       * depending on the Swing version.
       */
      if (swing103.getState())
      {
        swingStatusBarTemplate = swingStatusBarTemplate.replaceAll("javax",
            "com.sun.java");
      }

      createSource(swingStatusBarTemplate, pathName + "StatusBar.java");
    }

    if (guiToolBar.getState())
    {
      fw.write(
          " private JCheckBoxMenuItem tool = new JCheckBoxMenuItem(\"Tool Bar\");"
              + newLine);
    }

    fw.write(" private ButtonGroup looksGroup = new ButtonGroup();" + newLine);
  }

  private void addToolBarComponents(FileWriter fw) throws IOException
  {
    if (jdk13x.getState())
    {
      fw.write(newLine + "  /* Add actions to toolbar buttons */" + newLine);
      fw.write("  tbOpen.setAction(openAction);" + newLine);
      fw.write("  tbSave.setAction(saveAction);" + newLine);

      if (!applet.getState())
      {
        fw.write("  tbExit.setAction(exitAction);" + newLine);
      }

      fw.write("  tbAbout.setAction(aboutAction);" + newLine);

      fw.write(newLine + "  /* Add items to the toolbar */" + newLine);
      fw.write("  jtb.add(tbOpen);" + newLine);
      fw.write("  jtb.add(tbSave);" + newLine);

      if (!applet.getState())
      {
        fw.write("  jtb.add(tbExit);" + newLine);
      }

      fw.write("  jtb.addSeparator();" + newLine);
      fw.write("  jtb.add(tbAbout);" + newLine);
    }
    else
    {
      fw.write(newLine + "  /* Add items to the toolbar */" + newLine);
      fw.write("  jtb.add(openAction);" + newLine);
      fw.write("  jtb.add(saveAction);" + newLine);

      if (!applet.getState())
      {
        fw.write("  jtb.add(exitAction);" + newLine);
      }

      fw.write("  jtb.addSeparator();" + newLine);
      fw.write("  jtb.add(aboutAction);" + newLine);
    }

    fw.write(newLine + "  /* Set tooltip text */" + newLine);
    fw.write("  tbOpen.setToolTipText(\"Open\");" + newLine);
    fw.write("  tbSave.setToolTipText(\"Save\");" + newLine);

    if (!applet.getState())
    {
      fw.write("  tbExit.setToolTipText(\"Exit\");" + newLine);
    }

    fw.write("  tbAbout.setToolTipText(\"About\");" + newLine);

    fw.write(newLine + "  /* Add toolbar to frame */" + newLine);
    fw.write("  cp.add(BorderLayout.NORTH, jtb);" + newLine);

    fw.write(newLine + "  /* Set the toolbar fixed */" + newLine);
    fw.write("  jtb.setFloatable(false);" + newLine);
  }

  private void addMenuComponents(FileWriter fw) throws IOException
  {
    boolean swing = swing103.getState() || swing11x.getState();

    if (swing)
    {
      if (jdk13x.getState())
      {
        fw.write(newLine + "  /* Set menu item actions */" + newLine);
        fw.write("  fileOpen.setAction(openAction);" + newLine);
        fw.write("  fileSave.setAction(saveAction);" + newLine);

        if (!applet.getState())
        {
          fw.write("  fileExit.setAction(exitAction);" + newLine);
        }

        fw.write("  helpAbout.setAction(aboutAction);" + newLine);
      }
      else
      {
        fw.write(newLine + "  /* Set menu item actions */" + newLine);
        fw.write("  fileOpen = file.add(openAction);" + newLine);
        fw.write("  file.addSeparator();" + newLine);
        fw.write("  fileSave = file.add(saveAction);" + newLine);

        if (!applet.getState())
        {
          fw.write("  file.addSeparator();" + newLine);
          fw.write("  fileExit = file.add(exitAction);" + newLine);
        }

        fw.write("  helpAbout = help.add(aboutAction);" + newLine);
      }
    }

    fw.write(newLine + "  /* Add menu items to menus */" + newLine);
    fw.write("  edit.add(editCut);" + newLine);
    fw.write("  edit.add(editCopy);" + newLine);
    fw.write("  edit.add(editPaste);" + newLine);

    if (swing)
    {
      /* Add the Look & Feel menu item */
      fw.write("  view.add(look);" + newLine);

      if (guiToolBar.getState())
      {
        fw.write("  view.add(tool);" + newLine);
      }
    }

    if (guiStatusBar.getState())
    {
      fw.write("  view.add(status);" + newLine);
    }

    if (!swing || (swing && jdk13x.getState()))
    {
      fw.write("  file.add(fileOpen);" + newLine);
      fw.write("  file.add(separator);" + newLine);
      fw.write("  file.add(fileSave);" + newLine);

      if (!applet.getState())
      {
        fw.write("  file.add(separator);" + newLine);
        fw.write("  file.add(fileExit);" + newLine);
      }

      fw.write("  help.add(helpAbout);" + newLine);
    }

    if (swing)
    {
      fw.write(newLine + "  /*" + newLine);
      fw.write(
          "   * Set 'action' menu item text. This is a required" + newLine);
      fw.write(
          "   * 'action anomaly hack' otherwise no text will be" + newLine);
      fw.write(
          "   * associated with the 'action' menu items. Really!" + newLine);
      fw.write("   */" + newLine);
      fw.write("  fileOpen.setText(\"Open...\");" + newLine);
      fw.write("  fileSave.setText(\"Save...\");" + newLine);

      if (!applet.getState())
      {
        fw.write("  fileExit.setText(\"Exit\");" + newLine);
      }

      fw.write("  helpAbout.setText(\"About...\");" + newLine);
    }

    fw.write(newLine + "  /* Add menus to menubar */" + newLine);
    fw.write("  mb.add(file);" + newLine);
    fw.write("  mb.add(edit);" + newLine);
    fw.write("  mb.add(view);" + newLine);
    fw.write("  mb.add(help);" + newLine);

    fw.write(newLine + "  /* Set menubar */" + newLine);

    if (awt.getState())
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
    JarFile jar = null;

    try
    {
      String home = getClass().getProtectionDomain().getCodeSource()
          .getLocation().getPath();

      jar = new JarFile(home);

      createImages(jar);
    }
    catch (IOException ioe)
    {
      ioe.printStackTrace();
    }
    finally
    {
      if (jar != null)
      {
        try
        {
          jar.close();
        }
        catch (IOException e)
        {
          e.printStackTrace();
        }
      }
    }
  }

  private void createImages(JarFile jar)
  {
    Enumeration<JarEntry> entries = jar.entries();

    while (entries.hasMoreElements())
    {
      JarEntry entry = entries.nextElement();
      String entryName = entry.getName();

      /* Only interested in the image entries */
      if (entryName.indexOf("images") != -1)
      {
        OutputStream os = null;
        InputStream is = null;
        File path = new File(pathName + "/images");

        /* Create the destination directory if it doesn't exist */
        if (!path.exists())
        {
          path.mkdir();
        }

        try
        {
          File dest = new File(pathName, entryName);

          if (!dest.exists())
          {
            byte[] buffer = new byte[2048];

            is = new BufferedInputStream(jar.getInputStream(entry));
            os = new BufferedOutputStream(new FileOutputStream(dest));

            int bytes = -1;

            while ((bytes = is.read(buffer)) != -1)
            {
              os.write(buffer, 0, bytes);
            }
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
  }
}
