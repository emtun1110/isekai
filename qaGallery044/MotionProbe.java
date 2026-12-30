package vn.isekai;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** Test-only subscriber. Not included in the deliverable. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class MotionProbe{
 static boolean played,released,fallback;
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END||GalleryClient.current==null)return;
  if(!played&&GalleryMotionClient.find(58)!=null){played=true;System.out.println("MOTION PROBE PLAY 58");}
  if(played&&!released&&GalleryMotionClient.connection==null&&GalleryMotionClient.textures.isEmpty()){released=true;System.out.println("MOTION PROBE RELEASE");}
  if(released&&!fallback&&GalleryClient.find(1)!=null){GalleryMotionClient.find(1);if(GalleryMotionClient.finished&&GalleryMotionClient.id==1&&GalleryMotionClient.textures.isEmpty()){fallback=true;System.out.println("MOTION PROBE FALLBACK 1");}}
 }
}
