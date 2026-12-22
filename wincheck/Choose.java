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
  new javax.swing.Timer(900,e->{for(Window w:Window.getWindows())if(w instanceof JDialog&&w.isShowing())visit(w,w);}).start();
 }
}
