import java.awt.*;
import java.awt.event.InputEvent;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javax.swing.*;
public final class GuiLauncher100Check {
 static Launcher app;
 static void ok(boolean v,String m){if(!v)throw new AssertionError(m);}
 static void click(Robot robot,int x,int y)throws Exception{
  final Point[] where={null};SwingUtilities.invokeAndWait(()->{Point p=app.getLocationOnScreen();where[0]=new Point(p.x+app.ox+(int)(x*app.scale),p.y+app.oy+(int)(y*app.scale));});
  robot.mouseMove(where[0].x,where[0].y);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);robot.waitForIdle();Thread.sleep(150);
 }
 static JDialog activeDialog(String title)throws Exception{
  for(int i=0;i<80;i++){
   final JDialog[] found={null};
   SwingUtilities.invokeAndWait(()->{for(Window w:Window.getWindows())if(w instanceof JDialog d&&d.isShowing()&&title.equals(d.getTitle()))found[0]=d;});
   if(found[0]!=null)return found[0];Thread.sleep(100);
  }throw new AssertionError("Missing native dialog "+title);
 }
 static JButton findButton(Container c,String text){
  for(Component child:c.getComponents()){
   if(child instanceof JButton b&&text.equals(b.getText()))return b;
   if(child instanceof Container sub){JButton b=findButton(sub,text);if(b!=null)return b;}
  }return null;
 }
 static void decision(Robot robot,boolean yes)throws Exception{
  FutureTask<Boolean> task=new FutureTask<>(()->app.allow("0.3.49","0.3.50"));
  Thread worker=new Thread(task,"launcher-test-confirm");worker.setDaemon(true);worker.start();
  JDialog d=activeDialog("Cập nhật hoặc sửa chữa");
  final Point[] point={null};
  SwingUtilities.invokeAndWait(()->{
   String label=UIManager.getString(yes?"OptionPane.yesButtonText":"OptionPane.noButtonText");
   JButton b=findButton(d,label);ok(b!=null&&b.isShowing(),"native decision button");
   Point p=b.getLocationOnScreen();point[0]=new Point(p.x+b.getWidth()/2,p.y+b.getHeight()/2);
   ok(GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().contains(point[0]),"decision reachable");
  });
  robot.mouseMove(point[0].x,point[0].y);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
  ok(task.get(12,TimeUnit.SECONDS)==yes,"confirm/cancel result");
 }
 public static void main(String[] args)throws Exception{
  if(GraphicsEnvironment.isHeadless())throw new AssertionError("Desktop required; cannot count offscreen render as native GUI.");
  ok("1".equals(System.getenv("ISEKAI_PREVIEW")),"preview only");
  Path evidence=Path.of(args[0]);Files.createDirectories(evidence);
  SwingUtilities.invokeAndWait(()->{app=new Launcher("both");app.win.toFront();app.requestFocusInWindow();});
  try{
   Robot robot=new Robot();robot.setAutoDelay(100);robot.waitForIdle();Thread.sleep(1000);
   ok(app.win.isShowing()&&app.win.getTitle().contains("1.0.0"),"real window");
   ok(!app.busy&&!app.planBusy,"manual startup");
   click(robot,27,154+2*44+20);ok(app.page==2,"diagnostic navigation");
   click(robot,400,568);ok(app.healthRows.size()==2,"preview diagnostics rendered");
   click(robot,35,154+3*44+20);ok(app.page==7&&!app.downloadRows.isEmpty(),"download navigation");
   click(robot,35,154+4*44+20);ok(app.page==6,"backup navigation");
   click(robot,30,174);ok(app.page==0,"home navigation");
   click(robot,842,377);ok(app.modeSide().equals("client"),"client selector");
   click(robot,932,377);ok(app.modeSide().equals("server"),"server selector");
   click(robot,1022,377);ok(app.modeSide().equals("both"),"both selector");
   ImageIO.write(robot.createScreenCapture(app.win.getBounds()),"png",evidence.resolve("launcher-native.png").toFile());
   SwingUtilities.invokeAndWait(()->{app.win.setSize(860,555);app.win.setLocationRelativeTo(null);});
   robot.waitForIdle();Thread.sleep(600);
   ok(app.scale<0.9,"compact panel scaled");
   click(robot,35,154+2*44+20);ok(app.page==2,"compact diagnostic navigation");
   click(robot,30,174);ok(app.page==0,"compact home navigation");
   decision(robot,false);decision(robot,true);
   ImageIO.write(robot.createScreenCapture(app.win.getBounds()),"png",evidence.resolve("launcher-native-compact.png").toFile());
   ok(!Files.exists(Update.state),"preview created updater state");
   System.out.println("NATIVE GUI CLICK PASS");
  }finally{SwingUtilities.invokeAndWait(()->app.win.dispose());}
  System.exit(0);
 }
}
