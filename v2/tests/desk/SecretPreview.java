package vn.isekai;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.io.File;
import java.util.Arrays;
import javax.imageio.ImageIO;
import com.mojang.blaze3d.vertex.PoseStack;

final class SecretPreview extends HudCheck {
 final PoseStack pose=new PoseStack();
 SecretPreview(){
  super(854,410);
  ctx.setFont(new Font("DejaVu Sans",Font.PLAIN,9));
  ctx.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
 }
 @Override public PoseStack m_280168_(){return pose;}
 @Override public int m_280056_(net.minecraft.client.gui.Font f,String s,int x,int y,int c,boolean shadow){
  var m=pose.m_85850_().m_252922_();
  var p=m.transformPosition(new org.joml.Vector3f(x,y,0));
  Graphics2D draw=(Graphics2D)ctx.create();
  draw.translate(p.x,p.y);draw.scale(m.m00(),m.m11());draw.setColor(new Color(c,true));draw.drawString(s,0,8);draw.dispose();
  return 0;
 }
 public static void main(String[] args)throws Exception{
  var a=new PactAtlas(null);a.select(8);
  PactWire.profile=new String[26];
  Arrays.fill(PactWire.profile,"");
  PactWire.profile[0]="Hạng D • Pháp sư Lv23 • HP 20/20 • MP 100/100 • XP 30 • SP 5";
  PactWire.profile[1]="107 Tinh sa • 1 ★ • 161 xu • Thư 0";
  PactWire.profile[2]="Giá 0 • 0s • Mảnh 0 • Tầng 39";
  PactWire.profile[7]="Thể lực 100 • Nộ 0 • Chuỗi 0";
  PactWire.profile[25]="nghean:1:0:1";
  PactWire.updated=System.nanoTime();
  a.pick(PactIndex.entry(8,PactSecretCatalog.COMMAND,"Nghề ẩn"));
  for(int i=0;i<2;i++){
   var g=new SecretPreview();
   var f=new net.minecraft.client.gui.Font(){public int m_92895_(String s){return g.ctx.getFontMetrics().stringWidth(s);}};
   if(i==1)a.m_6375_(a.left+41,a.top+PactSecretCatalog.START+6,0);
   a.paint(new PactOverlay(g,f),1,1);
   ImageIO.write(g.image,"png",new File(args[i]));
  }
 }
}
