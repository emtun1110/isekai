package vn.isekai;

import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Keeps legacy server-backed content in the Atlas navigation shell, without altering commands. */
final class PactMenuHub {
 static final String ENTRY="@41";
 static final int TAB=41;
 private static final WeakHashMap<SmartDesk,PactAtlas> parents=new WeakHashMap<>();
 static boolean open(PactAtlas parent){
  var mc=Minecraft.m_91087_();
  if(mc.f_91074_==null||HudLink.current==null)return false;
  var desk=new SmartDesk(0);parents.put(desk,parent);mc.m_91152_(desk);return true;
 }
 static boolean journal(PactAtlas parent,String action){
  var mc=Minecraft.m_91087_();
  if(mc.f_91074_==null||HudLink.current==null||mc.m_91403_()==null||!SmartDesk.valid(action)||SmartDesk.DIRECT.contains(action))return false;
  SmartDesk.journal(action);
  if(mc.f_91080_ instanceof SmartDesk child)parents.put(child,parent);
  return true;
 }
 static void show(Minecraft mc,Screen screen){
  if(mc.f_91080_ instanceof SmartDesk old&&screen instanceof SmartDesk next){
   var parent=parents.get(old);if(parent!=null)parents.put(next,parent);
  }
  mc.m_91152_(screen);
 }
 static boolean back(SmartDesk desk){
  var parent=parents.remove(desk);if(parent==null)return false;
  Minecraft.m_91087_().m_91152_(parent);parent.refresh();return true;
 }
 static int section(SmartDesk d){
  String a=d.kind==2?SmartDesk.awaiting:"";
  if(a.startsWith("vb")||a.equals("vqmm")||a.equals("night"))return 29;
  if(a.equals("scmap")||a.equals("thap"))return 20;
  if(a.equals("trangbi")||a.equals("vongthuong"))return 16;
  if(a.equals("nv")||a.equals("hd"))return 3;
  if(a.equals("shop")||a.equals("farm"))return 30;
  if(a.equals("qua"))return 21;
  if(d.kind==1||d.kind==3)return 24;
  if(d.kind==0){int tab=Lantern.state(d).tab;if(tab>=8&&tab<=10)return 30;if(tab==5)return 18;}
  var p=parents.get(d);return p==null?0:p.tab;
 }
 static void navigate(SmartDesk d,int tab){
  var parent=parents.remove(d);
  if(parent!=null){Minecraft.m_91087_().m_91152_(parent);parent.switchTab(tab);parent.refresh();}
  else PactAtlas.open(Minecraft.m_91087_(),tab);
 }
 static void leave(SmartDesk d){if(!back(d))navigate(d,section(d));}
 static boolean key(SmartDesk desk,int key){return Finder.key(desk,key)||(key==256&&back(desk));}
 static boolean attached(SmartDesk desk){return parents.containsKey(desk);}
 static void click(SmartDesk desk,String action){
  var parent=parents.get(desk);
  if(parent!=null&&parent.tab==TAB&&java.util.Set.of("~solo","!team","scmap","thap").contains(action)){
   navigate(desk,20);return;
  }
  if(action.equals("~atlasBack")){leave(desk);return;}
  if(action.startsWith("~atlasRail")){try{int tab=Integer.parseInt(action.substring(10));for(int valid:PactMenuShell.NAV)if(valid==tab){navigate(desk,tab);break;}}catch(NumberFormatException ignored){}return;}
  if(action.startsWith("vbok")&&(!PactMayaData.canConfirm(SmartDesk.reply.stream().map(r->new PactMayaData.Action(r.label(),r.id())).toList(),action,desk.opened,SmartLog.now())||desk.kind!=2)){
   desk.zones.clear();return;
  }
  if(PactMayaViews.localClick(desk,action))return;if(!action.equals("!close")||!back(desk))Lantern.click(desk,action);}
 static void chip(SmartDesk desk,int x,int y,int w,int h,String command,String label,int color,boolean active){
  if(command.equals("~yes")&&!PactMayDao.soloBlock(desk).isEmpty()){
   PactMayaViews.button(desk,"","Chưa thể vào",desk.x+x,desk.y+y,w,h,PactMayDao.dim);return;
  }
  Lantern.chip(desk,x,y,w,h,command,command.equals("!close")&&parents.containsKey(desk)?"‹ Về Sổ":label,color,active);
 }
}
