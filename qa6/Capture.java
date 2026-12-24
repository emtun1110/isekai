import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.*;
import java.lang.reflect.*;
public class Capture {
 static int state=0, ticks=0;
 static String mode=System.getenv("QA_MODE");
 static Object field(Object x,String key)throws Exception {Field f=x.getClass().getDeclaredField(key);f.setAccessible(true);return f.get(x);}
 static Object call(Object x,String key)throws Exception{Method m=x.getClass().getDeclaredMethod(key);m.setAccessible(true);return m.invoke(x);}
 static void snap(JFrame f,String key)throws Exception{
  JComponent c=(JComponent)f.getContentPane();BufferedImage im=new BufferedImage(c.getWidth(),c.getHeight(),BufferedImage.TYPE_INT_RGB);
  Graphics2D g=im.createGraphics();c.printAll(g);g.dispose();ImageIO.write(im,"png",new File(key+".png"));
 }
 static void tap(JFrame f,int x,int y){
  Component c=f.getContentPane();double scale=Math.min(c.getWidth()/1120.,c.getHeight()/714.);
  int ox=(int)((c.getWidth()-1120*scale)/2),oy=(int)((c.getHeight()-714*scale)/2);
  c.dispatchEvent(new MouseEvent(c,MouseEvent.MOUSE_PRESSED,System.currentTimeMillis(),0,ox+(int)(x*scale),oy+(int)(y*scale),1,false,1));
 }
 static void close(JFrame f){f.dispatchEvent(new WindowEvent(f,WindowEvent.WINDOW_CLOSING));}
 public static void premain(String unused){
  new Thread(()->{try{
   while(true){Thread.sleep(125);SwingUtilities.invokeAndWait(()->{
    for(Frame w:Frame.getFrames())if(w instanceof JFrame f&&f.isShowing()&&f.getTitle().startsWith("ISEKAI 6.0"))try{
     Object c=f.getContentPane();int step=(int)field(c,"step");
     if("compare".equals(mode)){
      if(state==0){snap(f,"before-menu");tap(f,100,200);state=1;}
      else if(state==1){tap(f,990,140);state=2;}
      else if(state==2&&!(boolean)field(c,"planBusy")){
       java.util.List<?> plans=(java.util.List<?>)field(c,"plans");
       if(plans.isEmpty()){String note=(String)field(c,"planNote");if(note.startsWith("Chưa hoàn tất"))throw new AssertionError(note);return;}
       String expected=System.getenv("QA_PLAN");
       int count=((String)field(c,"side")).equals("both")?2:1;
       if(plans.size()!=count)throw new AssertionError("missing plan side");
       for(Object p:plans){
        String asset=(String)call(p,"asset"),status=(String)call(p,"status");
        if(expected.equals("current")&&!status.equals("Đã mới nhất"))throw new AssertionError(status);
        if(expected.equals("smart")&&!asset.startsWith("Smart-"))throw new AssertionError(asset);
        if(expected.equals("full")&&(!asset.endsWith(".zip")&&!asset.endsWith(".mrpack")||asset.startsWith("Smart-")))throw new AssertionError(asset);
        if(!"0.3.24".equals(call(p,"target")))throw new AssertionError("wrong Latest");
       }
       snap(f,"comparison");new File("comparison.ok").createNewFile();close(f);
      }
      return;
     }
     if(step==2&&state==0&&(int)field(c,"pc")>0){snap(f,"download");state=1;}
     if(f.getTitle().endsWith("ERROR")||f.getTitle().endsWith("STOP")){snap(f,"error");System.exit(3);}
     if(f.getTitle().endsWith("OK")){
      if(state<2){snap(f,"home");tap(f,80,388);state=2;}
      else if(state==2){snap(f,"settings");tap(f,80,294);state=3;}
      else if(state==3){snap(f,"repair");tap(f,80,342);state=4;}
      else if(state==4){snap(f,"history");new File("finished.ok").createNewFile();state=5;}
      else if(ticks++>4)close(f);
     }
    }catch(Throwable e){e.printStackTrace();System.exit(5);}
   });}
  }catch(Exception e){e.printStackTrace();System.exit(6);}},"QA-only Windows Swing capture").start();
 }
}
