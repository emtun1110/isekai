package vn.isekai;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** QA-only: open exact shop from Atlas route even without a world; no commands. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class CosmeticPreviewNativeQA {
 static int stage,ticks,revealTier=1,stableUnexpected; static Class<?> lastScreen; static boolean midShot; static long lastVideo=-100;
 static final Path OUT=Path.of("cosmetic-native-evidence");
 static void need(boolean b,String m){if(!b)throw new AssertionError(m);}
 static void shot(String n)throws Exception{Files.createDirectories(OUT);try(var im=Screenshot.m_92279_(Minecraft.m_91087_().m_91385_())){im.m_85066_(OUT.resolve(n+".png"));}}
 static void fail(Throwable ex){ex.printStackTrace();try{Files.createDirectories(OUT);Files.writeString(OUT.resolve("FAILED.txt"),ex.toString());}catch(Exception ignored){}stage=99;}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!Boolean.getBoolean("isekai.cosmeticpreview.qa")||stage==99)return;
  var mc=Minecraft.m_91087_();
  try{
   if(stage==0){
    if(mc.f_91080_ instanceof TitleScreen){if(++ticks>60){System.out.println("COSMETIC QA title ready");PactAtlas.open(mc,30);stage=1;}}
    else if(mc.f_91080_!=null){
      Class<?> screen=mc.f_91080_.getClass();if(lastScreen!=screen){lastScreen=screen;stableUnexpected=0;System.out.println("COSMETIC QA waiting screen: "+screen.getName());}
      if(++stableUnexpected>=600){shot("unexpected-startup-screen");throw new AssertionError("Title screen not reached: "+screen.getName());}
    }
   }
   else if(stage==2&&mc.f_91080_ instanceof PactAtlas a){
    var entry=PactIndex.all.stream().filter(x->x.tab()==30&&x.cmd().equals(PactCosmeticCatalog.ENTRY)).findFirst().orElseThrow();a.pick(entry);
    need(mc.f_91080_ instanceof PactCosmeticScreen,"menu route");stage=3;
   }else if(stage==4&&mc.f_91080_ instanceof PactCosmeticScreen s){
    need(s.rows().size()==9,"tier VII");
    need(mc.m_91098_().m_213713_(new net.minecraft.resources.ResourceLocation("isekai","textures/gui/cosmetics/58.png")).isPresent()==Boolean.getBoolean("isekai.cosmeticpreview.privateAssets"),"optional portrait pack condition");s.m_6375_(s.ox+25*s.scale,s.oy+70*s.scale,0);need(s.tier==8&&s.rows().size()==3,"tier VIII");stage=5;
   }else if(stage==6&&mc.f_91080_ instanceof PactCosmeticScreen s){
    s.m_6375_(s.ox+170*s.scale,s.oy+52*s.scale,0);
    for(char ch:"mash".toCharArray())s.m_5534_(ch,0);
    need(s.rows().size()==1&&s.selected.code().equals("F08"),"search");stage=7;
   }else if(stage==8&&mc.f_91080_ instanceof PactCosmeticScreen s){
    s.m_6375_(s.ox+60*s.scale,s.oy+316*s.scale,0);need(s.allTiers&&s.rows().size()==58,"all filter");
    s.m_6375_(s.ox+347*s.scale,s.oy+54*s.scale,0);need(s.sortName,"sort");
    s.m_6375_(s.ox+385*s.scale,s.oy+328*s.scale,0);need(s.page==1,"page");
    s.m_6375_(s.ox+24*s.scale,s.oy+70*s.scale,0);need(s.tier==8&&!s.allTiers,"restore VIII");
    s.m_6375_(s.ox+520*s.scale,s.oy+175*s.scale,0);need(s.zoom,"zoom");stage=9;
   }else if(stage==10&&mc.f_91080_ instanceof PactCosmeticScreen s){
    s.m_7933_(256,0,0);need(!s.zoom,"escape closes zoom");stage=11;
   }else if(stage==11&&mc.f_91080_ instanceof PactCosmeticScreen s){
    s.m_6375_(s.ox+25*s.scale,s.oy+(70+(8-revealTier)*30)*s.scale,0);
    need(s.tier==revealTier,"tier selected");need(!s.selected.saleEnabled(),"real sale remains locked");
    s.m_6375_(s.ox+520*s.scale,s.oy+320*s.scale,0);need(s.revealing(),"preview starts");
    s.m_7933_(256,0,0);need(s.revealing(),"escape cannot skip");
    s.m_6375_(s.ox+310*s.scale,s.oy+330*s.scale,0);need(s.revealing(),"early close blocked");
    int oldPage=s.page;s.m_6050_(0,0,-1);need(s.page==oldPage,"modal scroll blocked");
    midShot=false;lastVideo=-100;stage=12;
   }else if(stage==13&&mc.f_91080_ instanceof PactCosmeticScreen s){
    need(PactCosmeticReveal.ready(s.selected.tier(),s.revealElapsed()),"timing complete");
    s.m_6375_(s.ox+310*s.scale,s.oy+330*s.scale,0);need(!s.revealing(),"finish closes");
    if(++revealTier<=8)stage=11;
    else{
      int i=s.index();long bit=1L<<i;
      s.waiting=123;s.waitingIndex=i;
      PactCosmeticScreen.receive(new PactCosmeticNet.State(122,i,bit,0,"QUOTE",44));need(!s.confirmPurchase,"stale quote ignored");
      PactCosmeticScreen.receive(new PactCosmeticNet.State(123,i,bit,0,"QUOTE",44));need(s.confirmPurchase,"authorized server quote shown");stage=14;
     }
   }else if(stage==15&&mc.f_91080_ instanceof PactCosmeticScreen s){
    s.m_6375_(s.ox+220*s.scale,s.oy+242*s.scale,0);need(!s.confirmPurchase,"cancel confirmation");int i=s.index();long bit=1L<<i;
    s.waiting=124;s.waitingIndex=i;PactCosmeticScreen.receive(new PactCosmeticNet.State(124,i,bit,0,"INSUFFICIENT",0));need(!s.revealing(),"failure cannot reveal");
    s.waiting=125;s.waitingIndex=i;PactCosmeticScreen.receive(new PactCosmeticNet.State(125,i,bit,bit,"PURCHASED",0));need(s.revealing()&&s.revealActual,"authoritative reply drives reveal");stage=16;
   }else if(stage==17&&mc.f_91080_ instanceof PactCosmeticScreen s){
    if(!PactCosmeticReveal.ready(s.selected.tier(),s.revealElapsed()))return;
    s.m_6375_(s.ox+310*s.scale,s.oy+330*s.scale,0);need(!s.revealing(),"finish");
    s.m_6375_(s.ox+545*s.scale,s.oy+18*s.scale,0);need(mc.f_91080_ instanceof PactAtlas,"back");
    Files.writeString(OUT.resolve("PASS.txt"),"Native route, filter, zoom, eight preview effects, confirmation and synthetic success/failure receipt UI, no paid transaction or native YSM runtime. PASS");stage=99;

   }
  }catch(Throwable ex){fail(ex);}
 }
 @SubscribeEvent public static void render(ScreenEvent.Render.Post e){
  if(!Boolean.getBoolean("isekai.cosmeticpreview.qa")||stage==99)return;
  try{
   if(stage==1&&e.getScreen() instanceof PactAtlas){shot("atlas-shop");stage=2;}
   else if(stage==3&&e.getScreen() instanceof PactCosmeticScreen){shot("tier-vii");stage=4;}
   else if(stage==5&&e.getScreen() instanceof PactCosmeticScreen){shot("tier-viii");stage=6;}
   else if(stage==7&&e.getScreen() instanceof PactCosmeticScreen){shot("search-mash");stage=8;}
   else if(stage==9&&e.getScreen() instanceof PactCosmeticScreen){shot("zoom");stage=10;}
   else if(stage==14&&e.getScreen() instanceof PactCosmeticScreen){shot("quote-confirm-synthetic");stage=15;}
   else if(stage==16&&e.getScreen() instanceof PactCosmeticScreen){shot("authoritative-receipt-synthetic");stage=17;}
   else if(stage==12&&e.getScreen() instanceof PactCosmeticScreen s){
    long elapsed=s.revealElapsed();
    double q=PactCosmeticReveal.progress(s.selected.tier(),elapsed);
    if(revealTier==8&&elapsed-lastVideo>=100){shot(String.format("motion-%05d",elapsed));lastVideo=elapsed;}
    if(q>=.65&&!midShot){shot("reveal-"+revealTier+"-mid");midShot=true;}
    if(q>=1){shot("reveal-"+revealTier+"-complete");stage=13;}
   }
  }catch(Throwable ex){fail(ex);}
 }
}
