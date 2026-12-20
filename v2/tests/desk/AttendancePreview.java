package vn.isekai;

import java.io.File;
import java.util.Arrays;
import javax.imageio.ImageIO;

final class AttendancePreview {
 public static void main(String[] args)throws Exception{
  for(int i=0;i<2;i++){
   var a=new PactAtlas(null);var g=new SecretPreview();
   var f=new net.minecraft.client.gui.Font(){public int m_92895_(String s){return g.ctx.getFontMetrics().stringWidth(s);}};
   PactWire.profile=new String[26];Arrays.fill(PactWire.profile,"");
   PactWire.profile[0]="Hạng D • Pháp sư Lv23 • HP 20/20 • MP 100/100 • XP 30 • SP 5";
   PactWire.profile[1]="107 Tinh sa • 1 ★ • "+(i==0?126:476)+" xu • Thư 0";
   PactWire.profile[2]="Giá 0 • 0s • Mảnh 0 • Tầng 39";
   PactWire.profile[7]="Thể lực 100 • Nộ 0 • Chuỗi 0";
   PactWire.profile[23]=i==0?"2,2,2,1,0,0,0,0,0,1,20810,3,1,3,0":"3,3,3,1,0,0,0,0,0,2,20810,3,0,7,0";
   PactWire.updated=System.nanoTime();a.select(38);
   a.geometry(g.image.getWidth(),g.image.getHeight());
   a.paint(new PactOverlay(g,f),a.left+8+2*((a.width-16)/6)+13,a.top+43);
   ImageIO.write(g.image,"png",new File(args[i]));
  }
 }
}
