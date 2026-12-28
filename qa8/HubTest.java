import java.nio.file.*;
import java.util.*;
public class HubTest {
 static void require(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args)throws Exception{
  Path home=Files.createTempDirectory("hub8");
  System.setProperty("user.home",home.toString());
  try{
   var closed=new java.util.concurrent.CountDownLatch(1);
   try(var watch=new Update.IdleWatch(new java.io.ByteArrayInputStream(new byte[0]){public void close(){closed.countDown();}},1)){
    require(closed.await(4,java.util.concurrent.TimeUnit.SECONDS));
   }
   javax.swing.SwingUtilities.invokeAndWait(()->{
    for(String side:List.of("both","client","server")){
     Launcher u=new Launcher(side,true);
     u.planRoots=u.cards.stream().map(Launcher.LocalCard::root).toArray(Path[]::new);
     require(u.checked()&&u.totalSize().contains(side.equals("both")?"72":"36"));
     require(!u.summary().contains("D:/")&&u.summary().contains("THIẾU"));
     var plan=u.plans.get(0);
     require(Launcher.filter(plan,"isekai",1).lines().count()==2&&Launcher.filter(plan,"",5).lines().count()==1);
     require(Launcher.filter(plan,"",3).isEmpty());
     u.page=1;u.busy=true;u.step=2;u.pc=68;u.stage="Đang tải gói cập nhật";u.detail="Smart-Client.zip";u.metric="23.6 / 35.0 MiB   •   4.7 MiB/s   •   còn 3 s";
     for(int i=0;i<120;i++)u.sample(4e6+2e6*Math.sin(i*.21)+1e6*Math.cos(i*.56));
     require(u.rates.size()==80);
     for(int w:new int[]{854,1120,1440}){
      int h=w*714/1120;
      u.setSize(w,h);
      var img=new java.awt.image.BufferedImage(w,h,1);
      var g=img.createGraphics();u.paint(g);g.dispose();
      if(w==1120&&side.equals("both"))try{javax.imageio.ImageIO.write(img,"png",new java.io.File("download.png"));}catch(Exception e){throw new RuntimeException(e);}
      for(var hit:u.hits)require(new java.awt.Rectangle(0,0,1120,714).contains(hit.rect()));
     }
     u.cancel=true;
     try{u.gate();throw new AssertionError();}catch(java.io.IOException expected){}catch(Exception e){throw new RuntimeException(e);}
     System.out.println("PASS HUB "+side);
    }
   });
  }finally{Update.clean(home);}
 }
}
