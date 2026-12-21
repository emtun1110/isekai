package vn.isekai;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

// A depth-tested amber outline on the top edge of the exact block. Xaero supplies the ! glyph.
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class PactPingAccent {
 @SubscribeEvent public static void render(RenderLevelStageEvent event){
  if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES||!PactWire.mapPings.active())return;
  var game=Minecraft.m_91087_();
  if(game.f_91073_==null||game.m_91403_()==null)return;
  var camera=event.getCamera().m_90583_();
  var level=(Level)(Object)game.f_91073_;
  var mark=PactWire.mapPings.accent(level.m_46472_().m_135782_().toString(),System.nanoTime(),
      camera.f_82479_,camera.f_82480_,camera.f_82481_);
  if(mark==null)return;
  var type=RenderType.m_110504_();
  var buffers=game.m_91269_().m_110104_();
  double x=mark.x()-camera.f_82479_, y=mark.y()-camera.f_82480_, z=mark.z()-camera.f_82481_;
  // Offset from the block face to avoid depth flicker; the narrow vertical sliver is intentional.
  LevelRenderer.m_109608_(event.getPoseStack(),buffers.m_6299_(type),
      x-.009,y+1.012,z-.009,x+1.009,y+1.017,z+1.009,1.0f,.73f,.20f,.94f);
  buffers.m_109912_(type);
 }
}
