import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.*;
import java.lang.reflect.*;
public class Capture {
 static int state=0, ticks=0;static boolean downloadCaptured;
 static String mode=System.getenv("QA_MODE");
 static boolean isRepeat(){return "repeat".equals(mode)||"repeat-upgrade".equals(mode);}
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
 static JOptionPane pane(Component c){
  if(c instanceof JOptionPane p)return p;
  if(c instanceof Container root)for(Component ch:root.getComponents()){
   JOptionPane p=pane(ch);if(p!=null)return p;
  }
  return null;
 }
 static void confirmRepeat(){
  for(Window w:Window.getWindows())if(w instanceof JDialog d&&d.isShowing()&&d.getTitle().equals("Xác nhận cài đặt")){
   JOptionPane p=pane(d);if(p==null)throw new AssertionError("Missing install confirmation");
   p.setValue(JOptionPane.YES_OPTION);d.dispose();
  }
 }
 static void repeat(JFrame f,Object c)throws Exception{
  boolean busy=(boolean)field(c,"busy"),planBusy=(boolean)field(c,"planBusy"),ok=(boolean)field(c,"done");
  if(state==0&&!busy&&ok){snap(f,"home");tap(f,560,273);if(!(boolean)field(c,"planBusy"))throw new AssertionError("First comparison not started");state=1;}
  else if((state==1||state==3)&&!planBusy){
   java.util.List<?> plans=(java.util.List<?>)field(c,"plans");
   if(plans.isEmpty())throw new AssertionError("No verified plan: "+field(c,"planNote"));
   int expected=((String)field(c,"side")).equals("both")?2:1;
   if(plans.size()!=expected)throw new AssertionError("Missing side");
   for(Object plan:plans)if(!"Đã mới nhất".equals(call(plan,"status"))||!"Không cần tải".equals(call(plan,"asset")))throw new AssertionError("Unexpected plan: "+call(plan,"status"));
   snap(f,"compare-"+state);tap(f,948,651);
   if(!(boolean)field(c,"busy"))throw new AssertionError("Compare update / repair not started");
   state++;
  }else if((state==2||state==4)&&!busy){
   if(!ok||!f.getTitle().endsWith("OK"))throw new AssertionError("Repeated update failed: "+field(c,"why"));
   snap(f,"repeat-"+state);
   if(state==2){tap(f,555,273);if(!(boolean)field(c,"planBusy"))throw new AssertionError("Second comparison not started");state=3;}
   else{tap(f,100,294);state=5;}
  }else if(state==5){
   tap(f,405,548);if(!(boolean)field(c,"busy"))throw new AssertionError("Repair menu did not start");state=6;
  }else if(state==6&&!busy){
   if(!ok||!f.getTitle().endsWith("OK"))throw new AssertionError("Repeated repair failed: "+field(c,"why"));
   snap(f,"repair-repeat");new File("finished.ok").createNewFile();state=7;
  }else if(state==7&&ticks++>4)close(f);
 }
 public static void premain(String unused){
  new Thread(()->{try{
   while(true){Thread.sleep(125);SwingUtilities.invokeAndWait(()->{
    if(isRepeat())confirmRepeat();
    for(Frame w:Frame.getFrames())if(w instanceof JFrame f&&f.isShowing()&&(f.getTitle().startsWith("ISEKAI 6.1")||!isRepeat()&&f.getTitle().startsWith("ISEKAI 6.0")))try{
     Object c=f.getContentPane();int step=(int)field(c,"step");
     if(isRepeat()){
      if(!((boolean)field(c,"busy"))&&f.getTitle().endsWith("ERROR")){snap(f,"error");throw new AssertionError("Updater failed: "+field(c,"why"));}
      if(step==2){if(!"repeat-upgrade".equals(mode)||state>0)throw new AssertionError("Unnecessary game archive on current release");if(!downloadCaptured&&(int)field(c,"pc")>0){snap(f,"download");downloadCaptured=true;}}
      repeat(f,c);return;
     }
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
