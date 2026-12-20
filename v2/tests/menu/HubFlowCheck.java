package vn.isekai;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
class PactAtlas extends Screen {int refreshed;void refresh(){refreshed++;}}
class SmartDesk extends Screen {
 static final java.util.Set<String> DIRECT=java.util.Set.of("nhanh");
 int x,y;final int kind;SmartDesk(int n){kind=n;}
 static boolean valid(String s){return s.matches("[a-z0-9]+");}
 static void journal(String cmd){Minecraft.m_91087_().m_91152_(new SmartDesk(2));}
}
class HudLink {static Object current=new Object();}
class PactMayDao {static String block="";static int dim=0;static String soloBlock(SmartDesk d){return block;}}
class PactMayaViews {static void button(SmartDesk d,String cmd,String label,int x,int y,int w,int h,int c){Lantern.last="Disabled:"+label;}static boolean localClick(SmartDesk desk,String action){return false;}}
class Finder {static boolean key(SmartDesk desk,int key){return key==257;}}
class Lantern {
 static String last;
 static void click(SmartDesk desk,String command){last=command;}
 static void chip(SmartDesk desk,int x,int y,int w,int h,String command,String label,int color,boolean active){last=command+":"+label;}
}
public class HubFlowCheck {
 static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
 public static void main(String[] args){
  var mc=Minecraft.m_91087_();var parent=new PactAtlas();mc.m_91152_(parent);
  var frame=HudLink.current;HudLink.current=null;
  check(!PactMenuHub.open(parent)&&mc.f_91080_==parent,"Disconnected Mây Đào must keep Atlas open");
  HudLink.current=frame;
  check(PactMenuHub.open(parent)&&mc.f_91080_ instanceof SmartDesk,"Open legacy desk entry");
  var desk=(SmartDesk)mc.f_91080_;
  check(desk.kind==0,"Open home tab");
  PactMenuHub.chip(desk,0,0,51,23,"!close","Đóng",0,false);
  check(Lantern.last.equals("!close:‹ Về Sổ"),"Back button");
  PactMenuHub.chip(desk,0,0,75,20,"~yes","Vào ngay",0,true);
  check(Lantern.last.equals("~yes:Vào ngay"),"Eligible player keeps Solo confirmation");
  PactMayDao.block="Đang chờ đội";
  PactMenuHub.chip(desk,0,0,75,20,"~yes","Vào ngay",0,true);
  check(Lantern.last.equals("Disabled:Chưa thể vào"),"Blocked Solo has no active button");
  PactMayDao.block="";
  for(String a:new String[]{"~solo","!team","scmap","~8","nv","qua","vbdaily","~hudsave","farm","vbi20","~mktprice","~7"}){
   PactMenuHub.click(desk,a);check(a.equals(Lantern.last),"Preserve route "+a);
  }
  check(PactMenuHub.key(desk,257)&&mc.f_91080_==desk,"Finder handles keys first");
  var reply=new SmartDesk(2);PactMenuHub.show(mc,reply);
  check(PactMenuHub.key(reply,256)&&mc.f_91080_==parent&&parent.refreshed==1,"Esc returns after nested screen");
  check(PactMenuHub.open(parent),"Reopen");
  PactMenuHub.click((SmartDesk)mc.f_91080_,"!close");
  check(mc.f_91080_==parent&&parent.refreshed==2,"Close returns to same parent");
  var standalone=new SmartDesk(0);mc.m_91152_(standalone);
  check(!PactMenuHub.key(standalone,256),"Standalone Escape unchanged");
  PactMenuHub.click(standalone,"!close");check("!close".equals(Lantern.last),"Standalone close unchanged");
  mc.m_91152_(parent);
  check(!PactMenuHub.journal(parent,"nhanh"),"Combat entry stays on its original route");
  check(PactMenuHub.journal(parent,"scmap")&&mc.f_91080_ instanceof SmartDesk,"Open a detail screen");
  check(PactMenuHub.key((SmartDesk)mc.f_91080_,256)&&mc.f_91080_==parent,"Detail returns to Atlas");
  System.out.println("MAY DAO HUB FLOW PASS");
 }
}
