package vn.isekai;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class BossSkinNativeClient{
 static int frames,debug;
 @SubscribeEvent public static void frame(RenderGuiEvent.Post e)throws Exception{
  if(!Boolean.getBoolean("isekai.bossmodel051.client"))return;
  if(debug++%150==0)System.out.println("BOSS SKIN 051 CLIENT CHECK tracks="+PactBossSkinClient.active.size()+" floor="+PactBossSkinClient.lastFloor+" faces="+PactBossSkinClient.lastFaces+" tower="+PactBossSkinClient.tower());
  if(PactBossSkinClient.lastFaces<500||PactBossSkinClient.lastFloor!=125)return;
  if(++frames!=100)return;
  var mc=Minecraft.m_91087_();if(PactBossSkinClient.track(mc.f_91074_)!=null)throw new AssertionError("player never receives boss model");try(var im=Screenshot.m_92279_(mc.m_91385_())){im.m_85066_(Path.of("boss-skin-real-native.png"));}
  if(Files.size(Path.of("boss-skin-real-native.png"))<1024)throw new AssertionError("screenshot");
  System.out.println("BOSS SKIN 051 NATIVE RENDER PASS faces="+PactBossSkinClient.lastFaces);
 }
}
