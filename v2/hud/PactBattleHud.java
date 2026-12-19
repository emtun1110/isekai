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
 static final int NAVY=0xff15162e, BRASS=0xffbb905b, TOP=0xff333154, GOLD=0xffffd998;
 static boolean foodFits(int width,int height){return width>=312&&height>=200;}
 static boolean food(Minecraft mc,GuiGraphics g){return ClientHud.visible(mc)&&foodFits(g.m_280182_(),g.m_280206_());}
 static int foodX(int width,boolean right){return right?width-131:7;}
 static int foodY(int height){return height-69;}
 static void rectangle(GuiGraphics g,int x,int y,int w,int h,int c){g.m_280509_(x,y,x+w,y+h,c);}
 static void plate(GuiGraphics g,net.minecraft.client.gui.Font font,int x,int y,int food,int armor){
  food=Math.min(20,Math.max(0,food));
  rectangle(g,x,y,124,20,BRASS);
  rectangle(g,x+1,y+1,122,18,NAVY);
  g.m_280056_(font,"Đói "+food+"/20",x+6,y+3,GOLD,false);
  g.m_280056_(font,"Giáp "+Math.max(0,armor),x+69,y+3,0xffcad8ef,false);
  for(int i=0;i<10;i++){
   int xx=x+7+i*11;
   rectangle(g,xx,y+13,8,4,TOP);
   int n=Math.max(0,Math.min(2,food-i*2));
   if(n>0)rectangle(g,xx,y+13,4*n,4,food<=6?0xfff88375:GOLD);
  }
 }
 @SubscribeEvent public static void skipVanillaFood(RenderGuiOverlayEvent.Pre e){
  if(e.getOverlay().id().toString().equals("minecraft:food_level")&&food(Minecraft.m_91087_(),e.getGuiGraphics()))e.setCanceled(true);
 }
 @SubscribeEvent public static void drawFood(RenderGuiEvent.Post e){
  var mc=Minecraft.m_91087_();var g=e.getGuiGraphics();
  if(food(mc,g))plate(g,mc.f_91062_,foodX(g.m_280182_(),ClientHud.right),foodY(g.m_280206_()),
     mc.f_91074_.m_36324_().m_38702_(),mc.f_91074_.m_21230_());
 }
 static boolean bossActive(HudLink.Frame frame){return frame!=null&&frame.max()>0&&frame.hp()>0;}
 static boolean[] targetLayers(){
  var off=Painter.off();
  if(!bossActive(HudLink.current)||off[0])return off;
  var safe=off.clone();safe[0]=true;return safe;
 }
 static void classicCard(SmartPanel p,int y,int h,int accent){
  if(h<4)return;
  p.box(0,y,182,h,BRASS);
  p.box(1,y+1,180,h-2,NAVY);
  p.box(1,y+3,179,1,TOP);
  p.box(1,y+4,2,Math.max(1,h-8),accent);
 }
}
