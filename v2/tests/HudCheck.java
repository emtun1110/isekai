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
 int count,profilePanel,detailPanel;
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
  if(s.startsWith("HỒ SƠ"))profilePanel++;
  if(s.equals("CHI TIẾT"))detailPanel++;
  ctx.setColor(new Color(c,true));ctx.drawString(s,x,y+8);count++;return 0;
 }
 static void rightPanel(HudCheck g,PactAtlas a,PactOverlay p,int x,int y,boolean profile,boolean detail){
  g.profilePanel=0;g.detailPanel=0;
  a.paint(p,x,y);
  if(g.profilePanel!=(profile?1:0)||g.detailPanel!=(detail?1:0))
   throw new AssertionError("Sổ Dị Giới: Hồ sơ="+g.profilePanel+", Chi tiết="+g.detailPanel+", expected="+profile+"/"+detail);
 }
 static void checkRightPanel(){
  for(int width:new int[]{599,600,640,854}){
   var g=new HudCheck(width,340);
   var f=new Font(){public int m_92895_(String s){return g.ctx.getFontMetrics().stringWidth(s);}};
   var p=new PactOverlay(g,f);var a=new PactAtlas(null);a.select(0);
   boolean wide=width>=600;
   rightPanel(g,a,p,1,1,wide,false);
   int tested=0;
   for(int n=0;n<Math.min(a.capacity,a.shownRows.size());n++){
    var e=a.shownRows.get(n);
    if(!e.label().contains("Nhiệm vụ")&&!e.label().contains("Tùy chỉnh"))continue;
    rightPanel(g,a,p,a.left+10+(n%a.cols)*a.cw,a.top+45+(n/a.cols)*24,false,wide);
    tested++;
   }
   if(tested!=2)throw new AssertionError("Missing Nhiệm vụ/Tùy chỉnh fixtures: "+tested);
   rightPanel(g,a,p,1,1,wide,false);
   a.cursor=0;
   rightPanel(g,a,p,1,1,false,wide);
  }
  System.out.println("ATLAS RIGHT PANEL PASS");
 }
 public static void main(String[] args)throws Exception{
  checkRightPanel();
  if(PactIndex.recipes.size()!=48)throw new AssertionError("recipes");
  for(int i=0;i<5;i++){
   PactWire.receive("%"+i+"1Thưởng");
   if(PactWire.palette!=i||!PactWire.rare||!PactWire.prize.equals("Thưởng"))throw new AssertionError("palette");
  }
  PactWire.reveal=0;
  PactWire.receive("@atlas11");if(PactWire.openTab!=11)throw new AssertionError("pet tab");
  if(new java.util.HashSet<>(java.util.List.of(PactGlyph.glyphs)).size()!=PactGlyph.glyphs.length)throw new AssertionError("glyphs");
  for(int w:new int[]{240,320,480,640})for(int h:new int[]{170,180,200,210,240,290}){
   var g=new HudCheck(w,h);
   Font font=new Font(){public int m_92895_(String s){return g.ctx.getFontMetrics().stringWidth(s);}};
   String[] f="850/1000|88|Thánh Kỵ Sĩ|Trọng Kích|0|Lướt Gió|3|Kiếm Khí|8|Hộ Vệ|12|Vạn Kiếm Quy|45|Hộ tống thương nhân 1/3 · 420s|Ma Vương Thành ◆3 52s|45|↑★Minh · Thánh Kỵ Sĩ|100|↗Nam · Viêm Đế|68|←Linh · Đại Thánh Sứ|82|↓Huy · Ảnh Vương|-12|→Sương · Thần Tiễn|95".split("[|]");
   PactWire.profile=new String[0];new PactOverlay(g,font).draw(f);if(g.count!=26)throw new AssertionError(g.count);
   g.ctx.setColor(new Color(68,86,101));g.ctx.fillRect(0,0,w,h);
   f[14]="⚠ P10/10 • 2s Thiên thạch";f[16]="⌛ 299s Nam";f[17]="0";f[18]="↗14m Linh";f[19]="-58";new PactOverlay(g,font).draw(f);
   ImageIO.write(g.image,"png",new File(args[0]+w+"-"+h+".png"));System.out.println("HUD "+w+" OK");
   PactWire.receive("!Hạng E • Kiếm sĩ Lv4\n337 Tinh sa • 50 xu\nGiá 10\nTốc độ\n\n-1\n\nThể lực\n\n\n\n337\n1\n10\n\nE\n5\n12");
   new PactOverlay(g,font).draw(f);
   var a=new PactAtlas(null);
   var pen=new PactOverlay(g,font);
   for(int i=0;i<PactIndex.tabs.length;i++){a.select(i);a.paint(pen,14,52);if(i!=23&&i!=24&&a.shownRows.isEmpty())throw new AssertionError(i);}
   a.select(38);PactWire.profile=java.util.Arrays.copyOf(PactWire.profile,24);PactWire.profile[23]="15,30,60,2,1,1,0,1,0";a.paint(pen,72,82);
   if(w==480&&h==290)ImageIO.write(g.image,"png",new File(args[0]+"-calendar.png"));
   PactWire.receive("!Kiếm sĩ Lv4 • HP 20/20 • MP 82\n337 Tinh sa • 85 ★ • 50 xu • Thư 2\nGiá 15 • 20s • Mảnh 3 • Tầng 7\nTốc độ II\n35s • Hầm 2/5 • 4 quái\n77\n42 20\nThể lực 100 • Nộ 20\nThư trống\nDẫn đầu • Nam\nKiếm\n337\n1");
   a.select(0);a.paint(pen,14,52);
   g.ctx.setColor(new Color(68,86,101));g.ctx.fillRect(0,0,w,h);
   f[14]="⚠ P10/10 • 2s Thiên thạch";f[16]="⌛ 299s Nam";f[17]="0";f[18]="↗14m Linh";f[19]="-58";new PactOverlay(g,font).draw(f);
   ImageIO.write(g.image,"png",new File(args[0]+"menu"+w+"-"+h+".png"));
   var tested=new java.util.HashSet<String>();
   for(var e:PactIndex.all)if(PactIndex.recipes.containsKey(e.cmd())||PactInspect.prizeType(e.cmd())>=0){
    a.select(e.tab());a.pick(e);
    if(!e.cmd().equals(a.pending))throw new AssertionError("confirmation "+e.cmd());
    a.paint(pen,5,5);tested.add(e.cmd());
   g.ctx.setColor(new Color(68,86,101));g.ctx.fillRect(0,0,w,h);
   f[14]="⚠ P10/10 • 2s Thiên thạch";f[16]="⌛ 299s Nam";f[17]="0";f[18]="↗14m Linh";f[19]="-58";new PactOverlay(g,font).draw(f);
    if(e.cmd().equals("hoi vbopen2")&&h==290)ImageIO.write(g.image,"png",new File(args[0]+"odds"+w+".png"));
    a.back();
   }
   int at=1700000000;at-=(at+25200)%21600;at+=7200;
   PactWire.profile=java.util.Arrays.copyOf(PactWire.profile,25);
   PactWire.profile[14]="Vé thường 2|Vé cao 6";
   PactWire.profile[24]=at+",0,0,0,0,0,0,";
   a.select(29);a.paint(pen,5,5);
   if(w==480&&h==290)ImageIO.write(g.image,"png",new File(args[0]+"-orbit.png"));
   for(var group:new java.util.ArrayList<>(a.shownRows))if(group.cmd().startsWith("@wheel")){
    a.pick(group);
    for(var e:new java.util.ArrayList<>(a.shownRows))if(e.cmd().startsWith("khue quay ")){
     a.pick(e);
     if(!e.cmd().equals(a.pending))throw new AssertionError("orbit confirmation");
     a.paint(pen,5,5);tested.add(e.cmd());a.back();
    }
    a.back();
   }
   if(tested.size()!=87)throw new AssertionError(tested);
   for(int j=-1;j<6;j++){
    PactWire.profile[24]=at+","+(at+3)+","+(j<0?5:0)+",4,"+(at+3)+","+Math.max(0,j)+",0,Kiếm B12";
    a.paint(pen,5,5);
    if(w==480&&h==290&&j==5)ImageIO.write(g.image,"png",new File(args[0]+"-reveal.png"));
   }
   a.select(31);
   a.pick(a.shownRows.get(0));a.value="20";a.submit();
   if(!a.pending.equals("khue mua 0 20")||PactStore.total(0,20)!=324)throw new AssertionError("cart");
   a.paint(pen,2,2);a.back();
   a.select(22);
   a.pick(a.shownRows.stream().filter(e->e.cmd().equals("trigger i2 set 51")).findFirst().orElseThrow());
   if(!a.quote.equals("42 20"))throw new AssertionError("quote");
   PactWire.profile[6]="42 25";a.submit();if(a.error.isEmpty())throw new AssertionError("price changed");
   PactWire.profile=java.util.Arrays.copyOf(PactWire.profile,23);PactWire.profile[18]="";PactWire.profile[22]="334";a.select(36);
   a.pick(a.shownRows.stream().filter(e->e.cmd().equals("khue tinh33 3")).findFirst().orElseThrow());
   PactWire.profile[22]="335";a.submit();if(a.error.isEmpty())throw new AssertionError("item changed");
   a.select(7);int seq=PactWire.request;
   PactWire.receive(seq+":7\nKho\nruong\tXem rương");
   PactWire.receive((seq-1)+":7\nCũ\nkho\tKho");a.update();
   if(a.live.size()!=1||!a.status.equals("Kho")||a.shownRows.stream().filter(e->e.cmd().equals("khue ruong")).count()!=1)throw new AssertionError("response");
   a.select(0);a.query="vi";a.filter();
   if(a.shownRows.stream().map(PactIndex.Entry::cmd).distinct().count()!=a.shownRows.size())throw new AssertionError("duplicate");
   a.query="trao bang";a.filter();if(a.shownRows.isEmpty())throw new AssertionError("search");
   a.pick(a.shownRows.get(0));a.value="Minh";a.submit();if(!a.pending.equals("khue bang trao Minh"))throw new AssertionError(a.pending);a.paint(pen,14,52);
   a.back();a.select(1);PactWire.book="1\nKiếm • 20 SP\nhoc 1\tKiếm khí\nhoc 6\tBăng\nhoc 11\tLửa";a.paint(pen,14,52);if(a.live.size()!=3)throw new AssertionError("book");
   a.select(17);if(!a.status.isEmpty())throw new AssertionError("stale");
   for(var e:PactIndex.all)if(e.cmd().endsWith(" #")&&!e.cmd().endsWith("# #")){
    if(PactIndex.resolve(e.cmd(),"1")==null||PactIndex.resolve(e.cmd(),"9999999999")!=null)throw new AssertionError(e.cmd());
   }
   for(var cmd:new String[]{"khue rut kho #","khue rut tui #","khue rut ruong #","khue rut thu #","khue bang gop #","khue menu #"})
    if(PactIndex.resolve(cmd,"0")!=null)throw new AssertionError(cmd);
   if(PactIndex.resolve("khue raid # #","99 9")!=null||PactIndex.resolve("khue bang gop #","501")!=null)throw new AssertionError("invalid");
   if(PactIndex.resolve("khue raid # #","1 4")==null||PactIndex.resolve("khue gui ?","/stop")!=null)throw new AssertionError("args");
  }
  PactLayout.arrange(640,340,4);PactLayout.move(0,350,301,640,340);PactLayout.arrange(480,240,4);
  if(PactLayout.bounds[0][0]!=190||PactLayout.bounds[0][1]!=201)throw new AssertionError("resize");
  System.out.println("HUD300 PASS");
 }
}
