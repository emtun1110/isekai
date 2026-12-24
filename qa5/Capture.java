import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.*;
public class Capture {
 static String last="";
 static int state=0;
 static void snap(JFrame f,String key)throws Exception{
 JComponent c=(JComponent)f.getContentPane();
 BufferedImage im=new BufferedImage(c.getWidth(),c.getHeight(),BufferedImage.TYPE_INT_RGB);
 Graphics2D g=im.createGraphics();c.printAll(g);g.dispose();
 ImageIO.write(im,"png",new File(key+".png"));
 }
 static void tap(JFrame f,int x,int y){
 Component c=f.getContentPane();
 double scale=Math.min(c.getWidth()/1120.,c.getHeight()/714.);
 c.dispatchEvent(new MouseEvent(c,MouseEvent.MOUSE_PRESSED,System.currentTimeMillis(),0,(int)(x*scale),(int)(y*scale),1,false,1));
 }
 public static void premain(String unused){
 new Thread(()->{try{
 while(true){Thread.sleep(90);SwingUtilities.invokeAndWait(()->{
 for(Frame w:Frame.getFrames())if(w instanceof JFrame f&&f.isShowing()&&f.getTitle().startsWith("ISEKAI 5.0"))try{
 Object c=f.getContentPane();Class<?> k=c.getClass();
 int step=k.getDeclaredField("step").getInt(c);
 if(step==2&&state==0&&k.getDeclaredField("pc").getInt(c)>0){snap(f,"download");state=1;}
 if(f.getTitle().endsWith("ERROR")||f.getTitle().endsWith("STOP")){snap(f,"error");System.exit(3);}
 if(f.getTitle().endsWith("OK")){
 if(state<2){snap(f,"home");tap(f,80,367);state=2;}
 else if(state==2){snap(f,"settings");tap(f,80,261);state=3;}
 else if(state==3){snap(f,"repair");state=4;}
 else if(state++>16){f.dispatchEvent(new WindowEvent(f,WindowEvent.WINDOW_CLOSING));}
 }
 }catch(Exception e){e.printStackTrace();System.exit(5);}
 });}
 }catch(Exception e){e.printStackTrace();}},"QA-only Swing window capture").start();
 }
}
