package vn.isekai;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import java.util.*;
import java.nio.file.*;
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public class Observe {
 static int n,frames,pass;
 static long last;
 static final long[] times=new long[900];
 static final Path out=Path.of("samples");
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e)throws Exception{
  if(e.phase!=TickEvent.Phase.END)return;
  var mc=Minecraft.m_91087_();
  if(mc.f_91073_==null||mc.f_91074_==null)return;
  if(++n%100==0)System.out.println("OBS SAMPLE "+n+" level="+mc.f_91073_.m_46472_().m_135782_()+" hp="+mc.f_91074_.m_21223_()+" profile="+PactWire.profile.length+" lines="+PactWire.lines.length+" heap="+(Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory())/1048576);
  if(n>100&&mc.f_91080_==null&&pass==0){pass=1;System.out.println("OBS READY");}
 }
 @SubscribeEvent public static void render(TickEvent.RenderTickEvent e)throws Exception{
  if(e.phase!=TickEvent.Phase.END||pass==0)return;
  var mc=Minecraft.m_91087_();
  if(mc.f_91073_==null||mc.f_91074_==null)return;
  if(pass==1&&mc.f_91080_ instanceof PactAtlas a&&a.tab==0&&PactWire.profile.length>=5){
   Files.createDirectories(out);
   try(var im=Screenshot.m_92279_(mc.m_91385_())){im.m_85066_(out.resolve("home.png"));}
   pass=2;System.out.println("OBS HOME");
  }
  if(pass==2&&mc.f_91080_==null){pass=3;System.out.println("OBS CLOSED");}
  if(pass!=3||mc.f_91080_!=null){last=0;return;}
  long now=System.nanoTime();if(last!=0)times[frames++]=now-last;last=now;
  if(frames==times.length){
   long total=0,worst=0;Arrays.sort(times);
   for(int i=0;i<900;i++){total+=times[i];if(i>=891)worst+=times[i];}
   System.out.println("OBS FPS="+900e9/total+" low1="+9e9/worst+" p95="+times[854]/1e6+" p99="+times[890]/1e6);
   frames=0;
  }
 }
}
