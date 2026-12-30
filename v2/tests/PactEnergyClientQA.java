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
 static int phase,frames,ticks;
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
    Files.writeString(OUT.resolve("PASS.txt"),"Mana="+Royal.mana()+" MP="+Royal.mp());phase=3;
    System.out.println("ENERGY REAL CLIENT PASS Mana="+Royal.mana()+" MP="+Royal.mp());
   }
  }catch(Throwable t){t.printStackTrace();phase=3;try{Files.createDirectories(OUT);Files.writeString(OUT.resolve("FAIL.txt"),t.toString());}catch(Exception ignored){}}
 }
}
