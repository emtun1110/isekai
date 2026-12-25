package vn.isekai;
import java.util.*;

final class SmartDesk{
 int x=10,y=10,h=168,w=228,kind=2,perPage,pages,page;
 final net.minecraft.client.gui.GuiGraphics gui=new net.minecraft.client.gui.GuiGraphics();
 final StubSurface surface=new StubSurface();
 static String awaiting="";
 long opened=1000;
 static final List<Row> reply=new ArrayList<>();
 record Row(String label,String id,int icon){}
 final List<String> zones=new ArrayList<>(),labels=new ArrayList<>();
 void box(int a,int b,int w,int h,int c){
  if(w<0||h<0||a<x||b<y||a+w>x+this.w||b+h>y+this.h)throw new AssertionError("bounds "+a+" "+b+" "+w+" "+h);
 }
 void button(String cmd,String label,int x,int y,int w,int h,int c,int icon,boolean active){box(x,y,w,h,c);zones.add(cmd);}
 void label(String s,int a,int b,int w,int c){box(a,b,w,9,c);labels.add(s);}
 void line(String s,int a,int b,int w){label(s,a,b,w,0);}
 static class StubSurface{net.minecraft.client.gui.Font font(){return new net.minecraft.client.gui.Font();}}
}
class SmartLog{static long ms=1000;static long now(){return ms;}}
class PactWheel{static void chestAccent(SmartDesk d,int t,int x,int y){d.box(x-28,y-9,56,18,0);}}
class Cards{static void row(SmartDesk d,String id,String s,int x,int y,int w,int h,int c,int icon,boolean active){d.button(id,s,x,y,w,h,c,icon,active);}}
class SkyIcons{static void draw(net.minecraft.client.gui.GuiGraphics g,int i,int x,int y,int s){}}
class PactLegacyCrates{
 static String count(String s){var m=java.util.regex.Pattern.compile("(\\d+)$").matcher(s);return m.find()?m.group(1):"";}
 static void icon(SmartDesk d,boolean box,int i,int cx,int cy,int size){d.box(cx-size/2,cy-size/2,size,size,0);}
}
class Lantern {static boolean hot(SmartDesk d,int x,int y,int w,int h){return false;}}
class DeskGuide {static int fallback;static void results(SmartDesk d){fallback++;}}
class PactMayDao {
 static final int jade=1,gold=2,white=3,dim=4,ink=5,line=6,soft=7,hoverFill=8;
 static void help(SmartDesk d,String title,String desc){d.labels.add(title);d.labels.add(desc);}
 static void frame(SmartDesk d,int x,int y,int w,int h,int c){d.box(x,y,w,h,c);}
}
class Squad {record Row(String name,int percent,boolean ready){} record View(List<Row> rows,int target){}}
class HudLink {record Frame(Squad.View group,int phase,String floor){} static Frame current;}
class JournalScreen {int page;HudLink.Frame state;}
public class MayaViewsCheck {
 static SmartDesk.Row row(String label,String id){return new SmartDesk.Row(label,id,0);}
 static void must(boolean b,String why){if(!b)throw new AssertionError(why);}
 public static void main(String[] args){
  for(int w:new int[]{228,308,396})for(int h:new int[]{150,168,212,288}){
   var d=new SmartDesk();d.w=w;d.h=h;
   SmartDesk.awaiting="vbboxes";SmartDesk.reply.clear();
   for(int i=0;i<8;i++)SmartDesk.reply.add(row("Quà "+i+" • "+(i==0?100:0)+" / "+(i==1?100:0)+" / "+(i==2?100:0)+" %",""));
   SmartDesk.reply.addAll(List.of(row("Gỗ 0","vbopen0"),row("Bạc 2","vbopen1"),row("Sao 1","vbopen2"),row("Kho quà","vbbag")));
   PactMayaViews.results(d);
   must(d.zones.contains("~crate1")&&!d.zones.contains("vbopen0")&&d.zones.contains("vbbag")&&d.labels.containsAll(List.of("Gỗ • 0","Bạc • 2","Sao • 1")),"empty type, data tabs and all counts");
   must(PactMayaViews.localClick(d,"~crate1")&&d.zones.isEmpty(),"tab selection changes only local state");
   PactMayaViews.results(d);
   must(d.zones.contains("vbopen1")&&!d.zones.contains("vbopen2"),"only selected type can open");
   must(!PactMayaViews.localClick(d,"vbopen1"),"real open must go to server");
   SmartDesk.awaiting="vbopen2";SmartDesk.reply.clear();d.zones.clear();d.labels.clear();
   String crateToken="vbok"+"a".repeat(32);
   SmartDesk.reply.addAll(List.of(row("Mở 1 Rương sao",""),row("Xác nhận trong 30 giây • Ví 23540 xu",""),row("Xác nhận",crateToken),row("Hủy","vbboxes")));
   PactMayaViews.results(d);
   must(d.zones.containsAll(List.of(crateToken,"vbboxes"))&&d.labels.contains("Xác nhận trong 30 giây • Ví 23540 xu"),"truthful confirmed chest prompt");
   SmartLog.ms=31000;d.zones.clear();d.labels.clear();PactMayaViews.results(d);
   must(!d.zones.contains(crateToken)&&d.labels.contains("Hết hạn"),"expired quote not clickable");
   SmartLog.ms=1000;
   SmartDesk.awaiting=crateToken;SmartDesk.reply.clear();d.zones.clear();d.labels.clear();
   SmartDesk.reply.addAll(List.of(row("Rương sao • Thẻ trang bị bậc 8",""),row("Rương","vbboxes"),row("Dùng thẻ","vbcards"),row("Kho","vbbag")));
   PactMayaViews.results(d);must(d.labels.contains("Thẻ trang bị bậc VIII")&&!d.zones.contains(crateToken),"real reward and no replay action");
   SmartDesk.awaiting="vbb7_5";SmartDesk.reply.clear();d.zones.clear();d.labels.clear();
   var token="vbok"+"a".repeat(32);
   SmartDesk.reply.addAll(List.of(row("Mua 5 lô • Bánh mì ×60 • 25 xu",""),row("Xác nhận trong 30 giây • Ví 42 xu",""),row("Xác nhận",token),row("Hủy","vbi7")));
   PactMayaViews.results(d);
   must(d.zones.containsAll(List.of(token,"vbi7"))&&d.labels.contains("Số dư dự kiến: 17 xu"),"quote uses authoritative values and actions");
   SmartDesk.awaiting="vbdailyb7_5";SmartDesk.reply.clear();d.zones.clear();d.labels.clear();
   SmartDesk.reply.addAll(List.of(row("Mua Bánh mì ×60 • 25 xu",""),row("Xác nhận trong 30 giây • Ví 42 xu",""),row("Xác nhận",token),row("Hủy","vbdailyi7")));
   PactMayaViews.results(d);
   must(d.zones.containsAll(List.of(token,"vbdailyi7")),"modern daily quote keeps token/action");
   SmartDesk.awaiting="scmap";SmartDesk.reply.clear();d.zones.clear();
   SmartDesk.reply.addAll(List.of(row("Tầng kế tiếp 39 • Đợt thường",""),row("Sân A • Phòng rộng",""),row("Bí cảnh","zxrift"),row("Thế giới","zhome"),row("Cửa hàng","shop")));
   PactMayaViews.results(d);
   must(d.zones.containsAll(List.of("zxrift","zhome","shop","!home"))&&!d.zones.contains("nhanh"),"read-only floor preview preserves links");
   SmartDesk.awaiting="farm";int fallback=DeskGuide.fallback;PactMayaViews.results(d);
   must(DeskGuide.fallback==fallback+1,"other detailed routes must still work");
  }
  var d=new SmartDesk();
  SmartDesk.awaiting="vbopen2";SmartDesk.reply.clear();SmartDesk.reply.add(row("Xác nhận","vbok"+"a".repeat(32)));
  PactMayaViews.results(d);
  must(d.zones.equals(List.of("vbboxes")),"invalid/incomplete quote only offers back");
  HudLink.current=new HudLink.Frame(new Squad.View(List.of(new Squad.Row("Minh",100,true),new Squad.Row("Lan",99,false)),2),0,"39");
  must(PactMayaViews.teamHelp(d)&&d.labels.contains("SẴN SÀNG 1/2")&&d.labels.contains("Đang chờ Lan"),"show actual team wait state");
  System.out.println("MAY DAO VIEWS PASS");
 }
}
