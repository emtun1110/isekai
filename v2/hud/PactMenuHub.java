package vn.isekai;

import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Opens the unchanged Mây Đào screen from Atlas and preserves its return path. */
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
 static boolean key(SmartDesk desk,int key){return Finder.key(desk,key)||(key==256&&back(desk));}
 static void click(SmartDesk desk,String action){if(PactMayaViews.localClick(desk,action))return;if(!action.equals("!close")||!back(desk))Lantern.click(desk,action);}
 static void chip(SmartDesk desk,int x,int y,int w,int h,String command,String label,int color,boolean active){
  if(command.equals("~yes")&&!PactMayDao.soloBlock(desk).isEmpty()){
   PactMayaViews.button(desk,"","Chưa thể vào",desk.x+x,desk.y+y,w,h,PactMayDao.dim);return;
  }
  Lantern.chip(desk,x,y,w,h,command,command.equals("!close")&&parents.containsKey(desk)?"‹ Về Sổ":label,color,active);
 }
}
