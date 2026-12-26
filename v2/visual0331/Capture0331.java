import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.*;
public class Capture0331 {
 static int state=0;static long idle=0;static String mode=System.getenv("QA_MODE");
 static Object field(Object o,String key)throws Exception{var f=o.getClass().getDeclaredField(key);f.setAccessible(true);return f.get(o);}
 static Object call(Object o,String key)throws Exception{var m=o.getClass().getDeclaredMethod(key);m.setAccessible(true);return m.invoke(o);}
 static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
 static void snap(JFrame f,String s)throws Exception{var c=f.getContentPane();var im=new BufferedImage(c.getWidth(),c.getHeight(),BufferedImage.TYPE_INT_RGB);var g=im.createGraphics();c.printAll(g);g.dispose();ImageIO.write(im,"png",new File(s+".png"));}
 static void tap(JFrame f,int x,int y){var c=f.getContentPane();double q=Math.min(c.getWidth()/1120.,c.getHeight()/714.);int ox=(int)((c.getWidth()-1120*q)/2),oy=(int)((c.getHeight()-714*q)/2);c.dispatchEvent(new MouseEvent(c,MouseEvent.MOUSE_PRESSED,System.currentTimeMillis(),0,ox+(int)(x*q),oy+(int)(y*q),1,false,1));}
 static JOptionPane pane(Component c){if(c instanceof JOptionPane p)return p;if(c instanceof Container a)for(Component b:a.getComponents()){var p=pane(b);if(p!=null)return p;}return null;}
 static void confirm(){for(Window w:Window.getWindows())if(w instanceof JDialog d&&d.isShowing()&&(d.getTitle().equals("Xác nhận cài đặt")||d.getTitle().equals("Cập nhật hoặc sửa chữa"))){var p=pane(d);if(p!=null){p.setValue(JOptionPane.YES_OPTION);d.dispose();}}}
 static void act(JFrame f)throws Exception{
  var c=f.getContentPane();boolean busy=(boolean)field(c,"busy"),checking=(boolean)field(c,"planBusy");boolean done=(boolean)field(c,"done");
  if(f.getTitle().endsWith("ERROR")||f.getTitle().endsWith("STOP"))throw new AssertionError("UI failure "+field(c,"why"));
  if(state==0){
   if("upgrade".equals(mode)&&f.getTitle().startsWith("ISEKAI 7.2")&&new File("apply.ok").exists()&&!new File("repair-ready.ok").exists()){state=4;return;}
   check(!busy&&!checking&&!((boolean[])field(c,"opts"))[0],"Unexpected startup action"); // corrected below
   if(idle==0)idle=System.currentTimeMillis();
   if(System.currentTimeMillis()-idle<6000)return;
   check(((java.util.List<?>)field(c,"cards")).size()==("both".equals(field(c,"side"))?2:1),"missing local card");
   snap(f,"home-idle");new File("idle.ok").createNewFile();state=1;return;
  }
  if(state==1&&new File("continue.ok").exists()){tap(f,380,240);check((boolean)field(c,"planBusy"),"Check did not start");state=2;return;}
  if(state==2&&!checking){
   var plans=(java.util.List<?>)field(c,"plans");check(plans.size()==("both".equals(field(c,"side"))?2:1),"Planner missing "+field(c,"planNote"));
   for(Object p:plans){
    check("0.3.32".equals(call(p,"target")),"latest changed: "+p);
    check(f.getTitle().startsWith("upgrade".equals(mode)?"ISEKAI 7.1":"ISEKAI 7.2"),"Unexpected BAT title");
    if("current".equals(mode)){
     check("0.3.32".equals(call(p,"local"))&&"Đã mới nhất".equals(call(p,"status")),"not current: "+p);
     check((int)call(p,"missing")==0&&(int)call(p,"changed")==0&&(int)call(p,"extra")==0,"current manifest differs: "+p);
    }else if("upgrade".equals(mode)){
     String side=call(p,"side").toString();
     check("0.3.31".equals(call(p,"local"))&&"Có bản cập nhật".equals(call(p,"status")),"Unexpected local plan: "+p);
     check(call(p,"asset").toString().equals("Smart-"+side+".zip"),"Expected Smart plan: "+p);
     check((int)call(p,"missing")==1&&(int)call(p,"changed")==0&&(int)call(p,"extra")==1,"Unexpected manifest comparison: "+p);
    }else throw new AssertionError("Unknown test mode "+mode);
   }
   snap(f,"comparison");new File("compare.ok").createNewFile();state=3;return;
  }
  if(state==3&&new File("apply.ok").exists()){tap(f,950,651);check((boolean)field(c,"busy"),"Manual update did not start");state=4;return;}
  if(state==4&&!busy){check(done,"manual update failed: "+field(c,"why"));snap(f,"updated");state=5;return;}
  if(state==5){new File("repair-ready.ok").createNewFile();if(!new File("repair.go").exists())return;tap(f,100,373);state=6;return;}
  if(state==6){tap(f,405,548);check((boolean)field(c,"busy"),"Manual repair not started");state=7;return;}
  if(state==7&&!busy){check(done,"repair failed");snap(f,"repair-done");new File("finished.ok").createNewFile();state=8;return;}
  if(state==8){f.dispatchEvent(new WindowEvent(f,WindowEvent.WINDOW_CLOSING));}
 }
 public static void premain(String unused){new Thread(()->{try{while(true){Thread.sleep(200);SwingUtilities.invokeAndWait(()->{confirm();for(Frame w:Frame.getFrames())if(w instanceof JFrame f&&f.isShowing()&&f.getTitle().startsWith("ISEKAI 7."))try{act(f);}catch(Throwable e){e.printStackTrace();try{snap(f,"error");try(var out=new PrintWriter(new File("error.txt"))){e.printStackTrace(out);}}catch(Exception ignored){}System.exit(5);}});}}catch(Exception e){e.printStackTrace();System.exit(6);}},"QA capture").start();}
}
