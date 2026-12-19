package vn.isekai;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import java.awt.Color;
import java.io.File;
import javax.imageio.ImageIO;
public class HudCheck extends GuiGraphics {
 final BufferedImage image;
 final Graphics2D ctx;
 int count;
 HudCheck(int w,int h){
  image=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
  ctx=image.createGraphics();ctx.setFont(new java.awt.Font("SansSerif",0,9));
  ctx.setColor(new Color(68,86,101));ctx.fillRect(0,0,w,h);
 }
 public int m_280182_(){return image.getWidth();}
 public int m_280206_(){return image.getHeight();}
 public void m_280509_(int x,int y,int r,int b,int c){
  if(c==PactOverlay.bg&&b-y<=16&&y>4&&y!=image.getHeight()-102&&(y<20||b>image.getHeight()-102))throw new AssertionError("overlap");
  if(x<0||y<0||r>image.getWidth()||b>image.getHeight())throw new AssertionError("bounds");
  ctx.setColor(new Color(c,true));ctx.fillRect(x,y,r-x,b-y);
 }
 public int m_280056_(Font f,String s,int x,int y,int c,boolean shadow){
  if(x<0||y<0||x+f.m_92895_(s)>image.getWidth()||y+10>image.getHeight())throw new AssertionError(s);
  ctx.setColor(new Color(c,true));ctx.drawString(s,x,y+8);count++;return 0;
 }
 public static void main(String[] args)throws Exception{
  for(int w:new int[]{240,320,480,640})for(int h:new int[]{170,180,200,210,240,290}){
   var g=new HudCheck(w,h);
   Font font=new Font(){public int m_92895_(String s){return g.ctx.getFontMetrics().stringWidth(s);}};
   String[] f="850/1000|88|Thánh Kỵ Sĩ|Trọng Kích|0|Lướt Gió|3|Kiếm Khí|8|Hộ Vệ|12|Vạn Kiếm Quy|45|Hộ tống thương nhân 1/3 · 420s|Ma Vương Thành ◆3 52s|45|↑★Minh · Thánh Kỵ Sĩ|100|↗Nam · Viêm Đế|68|←Linh · Đại Thánh Sứ|82|↓Huy · Ảnh Vương|-12|→Sương · Thần Tiễn|95".split("[|]");
   new PactOverlay(g,font).draw(f);if(g.count!=25)throw new AssertionError(g.count);
   ImageIO.write(g.image,"png",new File(args[0]+w+"-"+h+".png"));System.out.println("HUD "+w+" OK");
  }
 }
}
