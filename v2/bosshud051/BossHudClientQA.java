package vn.isekai;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class BossHudClientQA {
 static final Path out=Path.of("tower0330-menu-shots");
 static String last=""; static int frames;
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 static void fail(Throwable t){t.printStackTrace();try{Files.createDirectories(out);Files.writeString(out.resolve("FAILED.txt"),t.toString());}catch(Exception ignored){}last="failed";}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!Boolean.getBoolean("isekai.bosshud051.client"))return;
  var mc=Minecraft.m_91087_();if(mc.f_91074_==null||mc.f_91073_==null)return;
  var d=PactBossHudClient.current();
  if(d!=null&&mc.f_91073_.m_6815_(d.entityId()) instanceof LivingEntity target)mc.f_91076_=target;
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void render(RenderGuiEvent.Post e){
  if(!Boolean.getBoolean("isekai.bosshud051.client")||last.equals("failed"))return;
  var mc=Minecraft.m_91087_();if(mc.f_91074_==null||mc.f_91073_==null||mc.f_91080_!=null||!Files.isRegularFile(Path.of("tower0330-menu-client.txt")))return;
  try{
   String stage=Files.readString(Path.of("tower0330-menu-client.txt")).strip();
   if(stage.equals(last)||stage.equals("wait"))return;
   var d=PactBossHudClient.current();
   if(stage.equals("clear")){if(d!=null)return;need(last.equals("classic-compact"),"clear after live HUD");if(Royal.wire().length>=16&&!Royal.wire()[14].isBlank())return;}
   else{
    String source=stage.startsWith("classic")?"update":stage;var path=Path.of("bosshud-"+source+".txt");if(!Files.isRegularFile(path))return;
    var expected=PactBossHudData.decode(Files.readString(path));
    if(!expected.equals(d)||!(mc.f_91073_.m_6815_(d.entityId()) instanceof LivingEntity boss))return;
    need(d.equals(PactBossHudClient.target(boss))&&PactBossHudClient.target(mc.f_91074_)==null,"correct target identity");
    need(boss.m_21233_()<d.max()&&d.armor()==(source.equals("seed")?19:27),"actual server data not client proxy");
    if(stage.startsWith("classic")&&(HudLink.current==null||HudLink.current.max()!=990||HudLink.current.hp()!=495))return;
    Royal.put("theme",stage.startsWith("classic")?5:0);ClientHud.mode=stage.equals("classic-compact")?1:0;
    if(++frames<12)return;need(!Royal.fail,"modern renderer did not fall back after linkage/runtime error");
    Files.createDirectories(out);
    try(var img=Screenshot.m_92279_(mc.m_91385_())){img.m_85066_(out.resolve(stage+".png"));}
    need(Files.size(out.resolve(stage+".png"))>1024,"native screenshot");
   }
   Files.createDirectories(out);Files.writeString(out.resolve(stage+".ok"),"PASS "+d);
   System.out.println("BOSS HUD CLIENT "+stage+" PASS "+d);last=stage;frames=0;
  }catch(Throwable t){fail(t);}
 }
}
