import java.awt.event.*;
import java.awt.*;

public class Hello {

 public static void main(String args[]) {
  new HelloFrame();
 }
}

class HelloFrame extends Frame implements ActionListener {
 private MenuBar mb = new MenuBar();
 private Menu file = new Menu("File");
 private Menu edit = new Menu("Edit");
 private Menu help = new Menu("Help");
 private MenuItem fileOpen = new MenuItem("Open...");
 private MenuItem fileSave = new MenuItem("Save...");
 private MenuItem fileExit = new MenuItem("Exit");
 private MenuItem editCut = new MenuItem("Cut");
 private MenuItem editCopy = new MenuItem("Copy");
 private MenuItem editPaste = new MenuItem("Paste");
 private MenuItem helpAbout = new MenuItem("About...");

 public HelloFrame() {
  super();

  /* Add menu items to menus */
  edit.add(editCut);
  edit.add(editCopy);
  edit.add(editPaste);
  file.add(fileOpen);
  file.add(new MenuItem("-"));
  file.add(fileSave);
  file.add(new MenuItem("-"));
  file.add(fileExit);
  help.add(helpAbout);

  /* Add menus to menubar */
  mb.add(file);
  mb.add(edit);
  mb.add(help);

  /* Set menubar */
  setMenuBar(mb);

  /* Add the action listeners */
  editCut.addActionListener(this);
  editCopy.addActionListener(this);
  editPaste.addActionListener(this);
  fileOpen.addActionListener(this);
  fileSave.addActionListener(this);
  fileExit.addActionListener(this);
  helpAbout.addActionListener(this);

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
  else if (obj == fileOpen || obj == fileSave)
  {
   FileDialog fd = new FileDialog(this,obj == fileOpen ? "Open" : "Save",
    obj == fileOpen ? FileDialog.LOAD : FileDialog.SAVE);

   fd.setVisible(true);

   String file = fd.getFile();

   if (file != null)
   {
    /* Your code here */
   }
  }
  else if (obj == fileExit)
  {
    dispatchEvent(new WindowEvent(this,WindowEvent.WINDOW_CLOSING));
  }
  else if (obj == helpAbout)
  {
    String message[] = new String[3];
    message[0] = "<Application Name>";
    message[1] = "<Author Name>";
    message[2] = "Copyright © 20XX-20XX";
    new MessageBox(this, "About", message);
  }
 }
}
