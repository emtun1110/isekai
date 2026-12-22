import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.*;
public class Choose {
 static Set<Window> done=new HashSet<>();
 static int n;
 static void visit(Component c,Window w){
  if(done.contains(w))return;
  if(c instanceof JFileChooser f){
   String key=++n==1?"CLIENT":"HOST";
   System.out.println("Choosing "+key);
   done.add(w);
   f.setSelectedFile(new File(System.getenv(key)));
   f.approveSelection();
  }else if(c instanceof JOptionPane p){
   done.add(w);
   System.out.println("Confirm "+n);
   p.setValue(JOptionPane.YES_OPTION);
  }else if(c instanceof Container cont)for(Component child:cont.getComponents())visit(child,w);
 }
 public static void premain(String args){
  Toolkit.getDefaultToolkit().addAWTEventListener(event->{
   if(event.getID()==java.awt.event.WindowEvent.WINDOW_OPENED && event.getSource() instanceof JDialog w){
    var once=new javax.swing.Timer(600,e->visit(w,w));
    once.setRepeats(false);
    once.start();
   }
  },AWTEvent.WINDOW_EVENT_MASK);
 }
}
