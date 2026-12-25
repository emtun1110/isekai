import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.*;
import java.lang.instrument.*;
import java.security.ProtectionDomain;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
public class Capture0328 {
 // QA only. Keep the public Latest pointing at the stable release: replace
 // exactly one constant in the disposable launcher JVM, not the BAT bytes,
 // and actually GET the candidate tag page using the unchanged URL parser.
 static final String LATEST="https://github.com/emtun1110/isekai/releases/latest";
 static final String CANDIDATE="https://github.com/emtun1110/isekai/releases/tag/v0.3.28";
 static byte[] pin(byte[] src)throws IOException{
  var in=new DataInputStream(new ByteArrayInputStream(src));
  var bytes=new ByteArrayOutputStream(src.length+32);var out=new DataOutputStream(bytes);
  int magic=in.readInt();if(magic!=0xcafebabe)throw new IOException("Not class");
  out.writeInt(magic);out.writeInt(in.readInt());
  int count=in.readUnsignedShort(); out.writeShort(count);int replaced=0;
  for(int i=1;i<count;i++){
   int tag=in.readUnsignedByte();out.writeByte(tag);
   if(tag==1){
    int n=in.readUnsignedShort();byte[] str=in.readNBytes(n);
    if(java.util.Arrays.equals(str,LATEST.getBytes(StandardCharsets.US_ASCII))){str=CANDIDATE.getBytes(StandardCharsets.US_ASCII);replaced++;}
    out.writeShort(str.length);out.write(str);
   } else {
    int n=switch(tag){case 3,4,9,10,11,12,17,18->4;case 5,6->8;case 7,8,16,19,20->2;case 15->3;default->throw new IOException("Unknown CP tag "+tag);};
    out.write(in.readNBytes(n));if(tag==5||tag==6)i++;
   }
  }
  if(replaced!=1)throw new IOException("Expected one exact Latest URL, got "+replaced);
  in.transferTo(out);out.flush();return bytes.toByteArray();
 }
 static class Pin implements ClassFileTransformer{
  public byte[] transform(ClassLoader l,String name,Class<?> c,ProtectionDomain d,byte[] src){
   if(!"Update".equals(name))return null;
   try{byte[] result=pin(src);Files.writeString(Path.of("pin.ok"),"Exact QA tag URL in disposable JVM\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);return result;}
   catch(Throwable e){try(var w=new PrintWriter("error.txt")){e.printStackTrace(w);}catch(Exception ignored){}Runtime.getRuntime().halt(7);return null;}
  }
 }
 public static void main(String[] args)throws Exception{Files.write(Path.of(args[1]),pin(Files.readAllBytes(Path.of(args[0]))));}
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
   // A deliberate update in the old launcher can restart into the 7.1 JVM.
   // This continuation is not automatic on initial launch; apply.ok is only
   // created after the no-HTTP idle and manual comparison checks.
   if("upgrade".equals(mode)&&f.getTitle().startsWith("ISEKAI 7.1")&&new File("apply.ok").exists()&&!new File("repair-ready.ok").exists()){state=4;return;}
   if("migrate".equals(mode)){if(!busy&&done){snap(f,"migrated");state=5;}return;}
   check(!busy&&!checking&&!((boolean[])field(c,"opts"))[0],"Unexpected startup action"); // corrected below
   if(idle==0)idle=System.currentTimeMillis();
   if(System.currentTimeMillis()-idle<6000)return;
   check(((java.util.List<?>)field(c,"cards")).size()==("both".equals(field(c,"side"))?2:1),"missing local card");
   snap(f,"home-idle");new File("idle.ok").createNewFile();state=1;return;
  }
  if(state==1&&new File("continue.ok").exists()){tap(f,380,240);check((boolean)field(c,"planBusy"),"Check did not start");state=2;return;}
  if(state==2&&!checking){
   var plans=(java.util.List<?>)field(c,"plans");check(plans.size()==("both".equals(field(c,"side"))?2:1),"Planner missing "+field(c,"planNote"));
   for(Object p:plans){check("0.3.28".equals(call(p,"target")),"latest changed");if("current".equals(mode))check("Đã mới nhất".equals(call(p,"status")),"not current");if("upgrade".equals(mode)){
    // 7.0 does not yet know the two external mod pins. Its read-only plan must
    // accurately report Full; the explicit update hands off to 7.1 before
    // choosing and downloading the actual Smart package.
    check(f.getTitle().startsWith("ISEKAI 7.0"),"Unexpected old BAT title");
    String side=call(p,"side").toString();
    check(call(p,"asset").toString().equals("Server".equals(side)?"Isekai-0.3.28-Server.zip":"ISEKAI-0.3.28-Client.mrpack"),"Unexpected 7.0 plan: "+p);
    check((int)call(p,"missing")==3&&(int)call(p,"changed")==0,"Unexpected initial manifest comparison: "+p);
   }}
   snap(f,"comparison");new File("compare.ok").createNewFile();state=3;return;
  }
  if(state==3&&new File("apply.ok").exists()){tap(f,950,651);check((boolean)field(c,"busy"),"Manual update did not start");state=4;return;}
  if(state==4&&!busy){check(done,"manual update failed: "+field(c,"why"));snap(f,"updated");state=5;return;}
  if(state==5){new File("repair-ready.ok").createNewFile();if(!new File("repair.go").exists())return;tap(f,100,373);state=6;return;}
  if(state==6){tap(f,405,548);check((boolean)field(c,"busy"),"Manual repair not started");state=7;return;}
  if(state==7&&!busy){check(done,"repair failed");snap(f,"repair-done");new File("finished.ok").createNewFile();state=8;return;}
  if(state==8){f.dispatchEvent(new WindowEvent(f,WindowEvent.WINDOW_CLOSING));}
 }
 public static void premain(String unused, Instrumentation inst){if("v0.3.28".equals(System.getenv("QA_PIN")))inst.addTransformer(new Pin());new Thread(()->{try{while(true){Thread.sleep(200);SwingUtilities.invokeAndWait(()->{confirm();for(Frame w:Frame.getFrames())if(w instanceof JFrame f&&f.isShowing()&&(f.getTitle().startsWith("ISEKAI 7.0")||f.getTitle().startsWith("ISEKAI 7.1")))try{act(f);}catch(Throwable e){e.printStackTrace();try{snap(f,"error");try(var out=new PrintWriter(new File("error.txt"))){e.printStackTrace(out);}}catch(Exception ignored){}System.exit(5);}});}}catch(Exception e){e.printStackTrace();System.exit(6);}},"QA capture").start();}
}
