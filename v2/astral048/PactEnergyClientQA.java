package vn.isekai;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class PactEnergyClientQA {
 static final Path OUT=Path.of("energy-shots");
 static int phase,frames,ticks,artTick,artFrames;
 static final int[][] SCENES={{0,0},{1,0},{2,4},{3,4},{4,4},{7,4},{8,4},{9,4},{10,4},{11,4},{16,3},{19,4},{31,4}};
 static int[] rendered=new int[SCENES.length];
 static boolean enabled(){return Boolean.getBoolean("isekai.energy.client")&&phase<3;}
 static boolean values(){
  var mp=Royal.mpEnergy();var mana=Royal.characterEnergy();
  return mp.known()&&mana.known()&&mp.current()==31&&mana.current()==37&&
      PactEnergyWire.named(PactWire.profile,"MP").current()==31&&PactEnergyWire.named(PactWire.profile,"Mana").current()==37;
 }
 static void shot(String id)throws Exception{
  Files.createDirectories(OUT);var path=OUT.resolve(id+".png");
  try(var image=Screenshot.m_92279_(Minecraft.m_91087_().m_91385_())){image.m_85066_(path);}
  if(Files.size(path)<1024)throw new AssertionError("real screenshot missing "+id);
 }
 @SubscribeEvent public static void rendered(RenderGuiEvent.Post e){
  if(enabled()&&phase==0&&values()&&Royal.on())frames++;
  if(enabled()&&phase==2&&PactCareerMeshRenderer.lastFaces>0)artFrames++;
 }
 @SubscribeEvent public static void profileRendered(ScreenEvent.Render.Post e){
  if(enabled()&&phase==1&&e.getScreen() instanceof PactAtlas a&&a.tab==8&&Desk.home(a)&&values())frames++;
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!enabled())return;
  var mc=Minecraft.m_91087_();
  if(mc.f_91074_==null||mc.f_91073_==null||HudLink.current==null)return;
  try{
   if(++ticks>1000)throw new AssertionError("real two-pool HUD timed out phase="+phase+" Mana="+Royal.mana()+" MP="+Royal.mp());
   if(phase==0&&ticks>=300&&frames>=4&&mc.f_91080_==null&&values()){
    shot("dual-energy-hud");PactAtlas.open(mc,8);frames=0;phase=1;
   }else if(phase==1&&frames>=4&&values()){
    shot("dual-energy-character");
    if(mc.f_91062_.m_92895_("Mana")>PactAurora.ENERGY_CELL||mc.f_91062_.m_92895_("MP nghề")>PactAurora.ENERGY_CELL)throw new AssertionError("resource labels clipped");
    mc.m_91152_(null);
    if(!CelestialFxSettings.write(CelestialFxSettings.get().preset(0).withMotion(2)))throw new AssertionError("cannot set isolated test effects");
    PulseOptions.state[6]=3;PulseOptions.state[5]=2;
    phase=2; ticks=0; artTick=0; artFrames=0;
   }else if(phase==2){
    if(mc.f_91080_!=null)return;
    final int sample=artTick/40,step=artTick%40;artTick++;
    if(sample>=SCENES.length){
     Files.writeString(OUT.resolve("PASS.txt"),"Mana="+Royal.mana()+" MP="+Royal.mp()+" native render sample frames "+java.util.Arrays.toString(rendered));
     phase=3;System.out.println("ENERGY REAL CLIENT PASS Mana="+Royal.mana()+" MP="+Royal.mp());
     System.out.println("ASTRAL REAL RENDER PASS samples="+SCENES.length+" "+java.util.Arrays.toString(rendered));return;
    }
    if(step==0){
     artFrames=0;var pos=mc.f_91074_.m_20182_();var look=mc.f_91074_.m_20154_();
     double dx=look.f_82479_,dz=look.f_82481_,len=Math.hypot(dx,dz);if(len<.01){dx=1;dz=0;}else{dx/=len;dz/=len;}
     var q=SCENES[sample];
     // A synthetic confirmed scene via the same real client packet handler, on a disposable world.
     // No combat or server state change; this is a genuine render smoke test, not a gameplay cast.
     PactCareerVisualClient.accept(q[0]+"|"+q[1]+"|"+(pos.f_82479_+dx*2)+"|"+(pos.f_82480_+.1)+"|"+(pos.f_82481_+dz*2)+"|"+dx+"|"+dz+"|5|32|"+(2*dx)+",0,"+(2*dz));
    }
    if(step==17)shot("astral-"+SCENES[sample][0]+"-"+SCENES[sample][1]);
    if(step==38){rendered[sample]=artFrames;if(artFrames<1)throw new AssertionError("no actual mesh submission "+sample);}
   }
  }catch(Throwable t){t.printStackTrace();phase=3;try{Files.createDirectories(OUT);Files.writeString(OUT.resolve("FAIL.txt"),t.toString());}catch(Exception ignored){}}
 }
}
