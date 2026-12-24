import java.awt.*;
import java.awt.image.*;
import javax.imageio.ImageIO;
import java.nio.file.*;
public class Preview {
 public static void main(String[] args)throws Exception{
  Path out=Path.of(args[0]);Files.createDirectories(out);
  javax.swing.SwingUtilities.invokeAndWait(()->{
   try {for(String side:new String[]{"client","server","both"}){
    Launcher l=new Launcher(side,true);
    for(int page:new int[]{0,5,1,2,3,4}){
     l.page=page;
     BufferedImage img=new BufferedImage(1120,714,BufferedImage.TYPE_INT_RGB);Graphics2D g=img.createGraphics();l.paint(g);g.dispose();
     ImageIO.write(img,"png",out.resolve(side+"-"+page+".png").toFile());
     if(l.hits.size()<7)throw new AssertionError("no navigation");
    }
   }}catch(Exception e){throw new RuntimeException(e);}
  });
 }
}
