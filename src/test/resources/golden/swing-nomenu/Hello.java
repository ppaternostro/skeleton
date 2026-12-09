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

class HelloFrame extends JFrame {

 public HelloFrame() {
  super();

  /* Components should be added to the container's content pane */
  Container cp = getContentPane();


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
}
