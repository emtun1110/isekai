package vn.isekai;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.fml.common.Mod;
import static vn.isekai.PactOverlay.*;

/** Atlas chrome shared by all server-backed screens. Legacy content remains the
 * authoritative renderer and action dispatcher; the rails only navigate. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class PactMenuShell {
 static final int RAIL=92,CONTEXT=142;
 static final int[] NAV={0,8,3,1,16,2,19,20,21,29,30,11,22,23,24,18};
 record Layout(int x,int y,int w,int h,int rail,int context){}
 static Layout deskLayout(int sw,int sh,int kind){
  return deskLayout(sw,sh,kind,true);
 }
 static Layout deskLayout(int sw,int sh,int kind,boolean showRail){
  int rail=showRail&&sw>=480&&sh>=220?RAIL:0,context=showRail&&sw>=630&&sh>=220?CONTEXT:0;
  int w=Math.min(sw-12-rail-context,kind==0?396:390);
  int h=Math.max(1,Math.min(sh-10,kind==0?211:288));
  return new Layout((sw-w-rail-context)/2+rail,(sh-h)/2,w,h,rail,context);
 }
 record Compact(double cx,double cy,double scale){
  double x(double x){return cx+(x-cx)/scale;}
  double y(double y){return cy+(y-cy)/scale;}
 }
 private static final java.util.Map<Screen,Compact> transforms=new java.util.IdentityHashMap<>();
 static Compact compact(Screen screen,int w,int h){
  int vw,vh;
  if(screen instanceof SmartDesk d){
   if(d.kind!=0||Studio.drafts.containsKey(d))return null;vw=396;vh=211;
  }else if(screen instanceof JournalScreen){vw=272;vh=216;}
  else if(screen instanceof SpiritScreen){vw=306;vh=214;}
  else return null;
  double factor=Math.min(1,Math.min((w-8.0)/vw,(h-8.0)/vh));
  return factor<1&&factor>0?new Compact(w/2.0,h/2.0,factor):null;
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void compactStart(ScreenEvent.Render.Pre event){
  var g=event.getGuiGraphics();var screen=event.getScreen();
  var c=compact(screen,g.m_280182_(),g.m_280206_());if(c==null)return;
  var pose=g.m_280168_();pose.m_85836_();
  pose.m_85837_(c.cx,c.cy,0);pose.m_85841_((float)c.scale,(float)c.scale,1);pose.m_85837_(-c.cx,-c.cy,0);
  transforms.put(screen,c);
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void compactEnd(ScreenEvent.Render.Post event){
  if(transforms.remove(event.getScreen())!=null)event.getGuiGraphics().m_280168_().m_85849_();
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void compactClick(ScreenEvent.MouseButtonPressed.Pre event){
  var mc=Minecraft.m_91087_();var screen=event.getScreen();
  var c=compact(screen,mc.m_91268_().m_85445_(),mc.m_91268_().m_85446_());
  if(c==null)return;
  event.setCanceled(true);
  screen.m_6375_(c.x(event.getMouseX()),c.y(event.getMouseY()),event.getButton());
 }
 static String title(String action,String original){
  if(action==null)return original;
  if(action.equals("vbboxes"))return "RƯƠNG VẠN BẢO";
  if(action.equals("vbbag"))return "KHO QUÀ VẠN BẢO";
  if(action.equals("vbcards"))return "THẺ VẠN BẢO";
  if(action.equals("vbchance"))return "TỶ LỆ VẠN BẢO";
  if(action.matches("vbh[0-9]+"))return "NHẬT KÝ VẠN BẢO";
  if(action.equals("scmap"))return "THÁP • XEM TRƯỚC";
  if(action.equals("farm"))return "BÁN NÔNG SẢN";
  if(action.equals("trangbi"))return "TRANG BỊ";
  if(action.equals("vongthuong"))return "VÒNG THƯỞNG";
  if(action.matches("vbopen[0-2]"))return "XÁC NHẬN MỞ RƯƠNG";
  if(action.startsWith("vbok"))return "KẾT QUẢ GIAO DỊCH";
  if(PactMayaData.expectedQuote(action))return "XÁC NHẬN GIAO DỊCH";
  return original;
 }
 static void desk(GuiGraphics g,SmartDesk d,int sw,int sh){
  var l=deskLayout(sw,sh,d.kind);
  // Advanced legacy transactions retain native content dimensions; collapse
  // the duplicated context sidebar, keeping navigation and exact hit regions.
  if(PactMenuHub.attached(d)&&l.context>0)l=new Layout((sw-l.w-l.rail)/2+l.rail,l.y,l.w,l.h,l.rail,0);
  // HUD drag editor uses full canvas; leave that dedicated interaction intact.
  if(d.kind==0&&Studio.drafts.containsKey(d))l=deskLayout(sw,sh,d.kind, false);
  var compact=transforms.get(d);
  if(compact!=null){
   l=new Layout((sw-396)/2,(sh-211)/2,396,211,0,0);
   d.mouseX=(int)Math.round(compact.x(d.mouseX));d.mouseY=(int)Math.round(compact.y(d.mouseY));
  }
  d.x=l.x;d.y=l.y;d.w=l.w;d.h=l.h;
  var p=new PactOverlay(g,Minecraft.m_91087_().f_91062_);
  p.rect(0,0,sw,sh,0x900b1020);
  int selected=PactMenuHub.section(d);
  if(PactMenuHub.attached(d))PactAtlas.frame(p,l.x-l.rail,l.y,l.w+l.rail,l.h,PactAtlas.ink);
  if(l.rail>0){
   rail(p,l.x-l.rail,l.y,l.h,selected);
   int step=(l.h-28)/NAV.length;
   for(int i=0;i<NAV.length;i++)
    d.zones.add(new SmartDesk.Hot(l.x-l.rail+4,l.y+24+i*step,l.rail-11,step-1,"~atlasRail"+NAV[i]));
  }
  if(l.context>0)context(p,l.x+l.w+3,l.y,l.context-3,l.h,selected);
 }
 static void rail(PactOverlay p,int x,int y,int h,int selected){
  PactAtlas.frame(p,x,y,RAIL-3,h,PactAtlas.ink);
  p.label(PactAtlas.versionTitle(),x+10,y+8,RAIL-14,gold);
  int step=(h-28)/NAV.length;
  for(int i=0;i<NAV.length;i++){
   int a=NAV[i],yy=y+24+i*step;boolean active=a==selected;
   p.rect(x+4,yy,RAIL-11,step-1,active?PactAtlas.glow:0xff162437);
   p.rect(x+4,yy,2,step-1,active?ice:PactAtlas.edge);
   PactGlyph.drawThin(p,a,x+8,yy+(step-9)/2,active?gold:ice);
   PactAtlas.smallLabel(p,PactIndex.tabs[a],x+23,yy+(step-9)/2,RAIL-32,active?gold:paper);
  }
 }
 static void context(PactOverlay p,int x,int y,int w,int h,int section){
  PactAtlas.frame(p,x,y,w,h,PactAtlas.ink);
  p.label("THÔNG TIN",x+8,y+8,w-16,gold);
  p.rect(x+8,y+22,w-16,1,PactAtlas.edge);
  p.label(PactIndex.tabs[section],x+8,y+30,w-16,ice);
  p.label("Dữ liệu máy chủ",x+8,y+48,w-16,paper);
  p.label("Bấm để xem thêm.",x+8,y+62,w-16,paper);
  p.label("Thao tác xác nhận",x+8,y+h-47,w-16,ice);
  p.label("không tự thực hiện.",x+8,y+h-32,w-16,paper);
 }
 // Journal pages hold unique old mission/port progression actions; retain their
 // widgets but keep the same modern Atlas navigation. No synthetic command.
 static int journalSection(int page){return page==2?2:page==3||page==6||page>=11?3:page>=8?20:page==1?17:0;}
 static boolean journalFits(int w,int h){return w>=480&&h>=220;}
 @SubscribeEvent public static void journalRender(ScreenEvent.Render.Post event){
  var screen=event.getScreen();
  if(!(screen instanceof JournalScreen)&&!(screen instanceof SpiritScreen))return;
  var g=event.getGuiGraphics();int w=g.m_280182_(),h=g.m_280206_();
  if(!journalFits(w,h))return;
  boolean spirit=screen instanceof SpiritScreen;
  if(spirit&&w<510)return;
  int half=spirit?153:136,y=spirit?h/2-107:h/2-92,high=spirit?214:200;
  int section=spirit?11:journalSection(((JournalScreen)screen).page);
  var p=new PactOverlay(g,Minecraft.m_91087_().f_91062_);
  rail(p,w/2-half-RAIL-3,y,high,section);
  if(w>=630)context(p,w/2+half+3,y,CONTEXT-3,high,section);
 }
 @SubscribeEvent public static void journalClick(ScreenEvent.MouseButtonPressed.Pre event){
  var screen=event.getScreen();
  if(event.getButton()!=0||(!(screen instanceof JournalScreen)&&!(screen instanceof SpiritScreen)))return;
  var mc=Minecraft.m_91087_();int w=mc.m_91268_().m_85445_(),h=mc.m_91268_().m_85446_();
  if(!journalFits(w,h))return;
  boolean spirit=screen instanceof SpiritScreen;
  if(spirit&&w<510)return;
  int x=w/2-(spirit?153:136)-RAIL-3,y=h/2-(spirit?107:92),step=((spirit?214:200)-28)/NAV.length;
  double mx=event.getMouseX(),my=event.getMouseY();
  if(mx<x+4||mx>=x+RAIL-7||my<y+24)return;
  int i=(int)((my-y-24)/step);
  if(i<0||i>=NAV.length||my-y-24-i*step>=step-1)return;
  event.setCanceled(true);PactAtlas.open(mc,NAV[i]);
 }
}
