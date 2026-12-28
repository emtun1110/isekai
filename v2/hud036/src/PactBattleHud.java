package vn.isekai;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class PactBattleHud {
 static long chatUntil;static int recent;
 @SubscribeEvent public static void onChat33(net.minecraftforge.client.event.ClientChatReceivedEvent event){
 if(event instanceof net.minecraftforge.client.event.ClientChatReceivedEvent.System system&&system.isOverlay())return;
 long now=System.nanoTime();recent=Math.min(8,(now<chatUntil?recent:0)+1+event.getMessage().getString().length()/56);chatUntil=now+10_000_000_000L;}
 static final int NAVY=0xff15162e, BRASS=0xffbb905b, TOP=0xff333154, GOLD=0xffffd998;
 static boolean foodFits(int width,int height){return width>=312&&height>=200;}
 static boolean food(Minecraft mc,GuiGraphics g){return PactFood.live.enabled()&&ClientHud.visible(mc)&&foodFits(g.m_280182_(),g.m_280206_());}
 static void rectangle(GuiGraphics g,int x,int y,int w,int h,int c){g.m_280509_(x,y,x+w,y+h,c);}
 static void plate(GuiGraphics g,net.minecraft.client.gui.Font font,int x,int y,int food,int armor){
  food=Math.min(20,Math.max(0,food));
  rectangle(g,x,y,124,20,BRASS);
  rectangle(g,x+1,y+1,122,18,NAVY);
  g.m_280056_(font,"Đói "+food+"/20",x+6,y+3,GOLD,false);
  g.m_280056_(font,"Giáp "+Math.max(0,armor),x+69,y+3,0xffcad8ef,false);
  for(int i=0;i<10;i++){
   int xx=x+6+i*5;
   rectangle(g,xx,y+13,4,4,TOP);
   int n=Math.max(0,Math.min(2,food-i*2));
   if(n>0)rectangle(g,xx,y+13,2*n,4,food<=6?0xfff88375:GOLD);
   rectangle(g,xx+63,y+13,4,4,TOP);
   int shield=Math.max(0,Math.min(2,armor-i*2));
   if(shield>0)rectangle(g,xx+63,y+13,2*shield,4,0xff91d9ff);
  }
 }
 @SubscribeEvent public static void skipVanillaFood(RenderGuiOverlayEvent.Pre e){
  var mc=Minecraft.m_91087_();String id=e.getOverlay().id().toString();
  if(PactFood.unified&&ClientHud.visible(mc)){
   if(id.equals("minecraft:food_level")||id.equals("minecraft:armor_level"))e.setCanceled(true);
  }else if(id.equals("minecraft:food_level")&&food(mc,e.getGuiGraphics()))e.setCanceled(true);
 }
 @SubscribeEvent public static void drawFood(RenderGuiEvent.Post e){
  if(Royal.on())return;
  var mc=Minecraft.m_91087_();var g=e.getGuiGraphics();
  var v=PactFood.live;
  if(PactFood.unified||!food(mc,g))return;
  long at=PactFood.screen(g.m_280182_(),g.m_280206_());
  PactFood.draw(g,mc.f_91062_,v,(int)(at>>32),(int)at,
     mc.f_91074_.m_36324_().m_38702_(),mc.f_91074_.m_21230_());
 }
 @SubscribeEvent public static void dragFood(net.minecraftforge.client.event.ScreenEvent.MouseDragged.Pre e){
  if(e.getMouseButton()==0&&e.getScreen() instanceof SmartDesk d){
   var s=Studio.drafts.get(d);
   if(s!=null&&d.gui!=null)PactHudEditor.dragFood(s,d,(int)e.getMouseX(),(int)e.getMouseY());
  }
 }
 @SubscribeEvent public static void releaseFood(net.minecraftforge.client.event.ScreenEvent.MouseButtonReleased.Pre e){
  if(e.getScreen() instanceof SmartDesk d){
   var s=Studio.drafts.get(d);
   if(s!=null)PactHudEditor.stopFood(s);
  }
 }
 static boolean bossActive(HudLink.Frame frame){return frame!=null&&frame.max()>0&&frame.hp()>0;}
 static boolean[] targetLayers(){
  var off=Painter.off();
  if(!bossActive(HudLink.current)||off[0])return off;
  var safe=off.clone();safe[0]=true;return safe;
 }
 static void classicCard(SmartPanel p,int y,int h,int accent){
  if(h<4)return;
  if(PactFood.unified){PactAurora.frame(p,y,h,accent);return;}
  p.box(0,y,182,h,BRASS);
  p.box(1,y+1,180,h-2,NAVY);
  p.box(1,y+3,179,1,TOP);
  p.box(1,y+4,2,Math.max(1,h-8),accent);
 }
}
