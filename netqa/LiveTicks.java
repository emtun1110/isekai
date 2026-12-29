package vn.isekai;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;
@Mod.EventBusSubscriber(modid="isekai")
public final class LiveTicks{
 static long[] rolling,window=new long[1200];
 static int n;static java.lang.reflect.Field players;
 static long start,gc;
 static long pauses(){return java.lang.management.ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(g->Math.max(0,g.getCollectionTime())).sum();}
 @SubscribeEvent public static void end(TickEvent.ServerTickEvent tick)throws Exception{
  if(tick.phase!=TickEvent.Phase.END)return;
  var s=tick.getServer();
  if(players==null){players=net.minecraft.server.players.PlayerList.class.getDeclaredField("f_11196_");players.setAccessible(true);}
  if(((List<?>)players.get(s.m_6846_())).size()!=Integer.getInteger("check.players",2)){n=0;return;}
  if(rolling==null)for(var f:MinecraftServer.class.getDeclaredFields()){
   if(f.getType()!=long[].class)continue;f.setAccessible(true);long[] v=(long[])f.get(s);
   if(v!=null&&v.length==100)rolling=v;
  }
  if(++n==100){gc=pauses();start=System.nanoTime();}
  if(n>100&&n%100==0&&rolling!=null)System.arraycopy(rolling,0,window,n-200,100);
  if(n==1300){
   long now=System.nanoTime();Arrays.sort(window);
   var rt=Runtime.getRuntime();
   System.out.println("OBS TPS="+1200e9/(now-start)+" p95="+window[1139]/1e6+" p99="+window[1187]/1e6+" gc="+(pauses()-gc)+" heap="+(rt.totalMemory()-rt.freeMemory())/1048576);
   n=100;start=now;gc=pauses();
  }
 }
}
