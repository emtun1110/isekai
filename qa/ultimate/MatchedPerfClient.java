package vn.isekai;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Same instrument for released baseline and candidate; actual frames, not a simulated FPS model. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class MatchedPerfClient {
 static final AtomicLong rx=new AtomicLong(),tx=new AtomicLong();
 static long ready,last,start,gc0,gcc0,allocation0,rx0,tx0,heapPeak,menuWall;
 static int samples;static boolean done;
 static final List<Long> frames=new ArrayList<>();
 static final java.lang.management.ThreadMXBean bean=java.lang.management.ManagementFactory.getThreadMXBean();
 static long gc(boolean count){return java.lang.management.ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(g->Math.max(0,count?g.getCollectionCount():g.getCollectionTime())).sum();}
 static long allocated(){
  if(bean instanceof com.sun.management.ThreadMXBean b&&b.isThreadAllocatedMemorySupported()){
   if(!b.isThreadAllocatedMemoryEnabled())b.setThreadAllocatedMemoryEnabled(true);
   return b.getThreadAllocatedBytes(Thread.currentThread().getId());
  }return -1;
 }
 @SubscribeEvent public static void login(ClientPlayerNetworkEvent.LoggingIn e){
  e.getConnection().channel().pipeline().addFirst("matchedPerfCounter",new io.netty.channel.ChannelDuplexHandler(){
   @Override public void channelRead(io.netty.channel.ChannelHandlerContext c,Object o)throws Exception{
    if(o instanceof io.netty.buffer.ByteBuf b)rx.addAndGet(b.readableBytes());super.channelRead(c,o);}
   @Override public void write(io.netty.channel.ChannelHandlerContext c,Object o,io.netty.channel.ChannelPromise p)throws Exception{
    if(o instanceof io.netty.buffer.ByteBuf b)tx.addAndGet(b.readableBytes());super.write(c,o,p);}
  });
 }
 @SubscribeEvent public static void render(TickEvent.RenderTickEvent e){
  if(e.phase!=TickEvent.Phase.END||done)return;
  String scene=System.getProperty("isekai.matchedScene","");if(scene.isBlank())return;
  var mc=Minecraft.m_91087_();
  if(mc.f_91073_==null||mc.f_91074_==null)return;
  String dimension=mc.f_91073_.m_46472_().m_135782_().toString();
  String expect=scene.equals("island")?"isekai:maydao":scene.equals("menu")?"minecraft:overworld":"isekai:tower";
  if(!expect.equals(dimension)){if(ready!=0)throw new AssertionError("benchmark dimension changed");return;}
  long now=System.nanoTime();
  if(ready==0){
   if(mc.f_91080_!=null)return;
   ready=now;System.out.println("MATCHED READY "+scene+" GPU="+org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_RENDERER));
  }
  if(now-ready<300_000_000_000L)return;
  if(start==0){
   start=last=now;gc0=gc(false);gcc0=gc(true);allocation0=allocated();rx0=rx.get();tx0=tx.get();
   System.out.println("MATCHED MEASURE_BEGIN 300s warmup complete");return;
  }
  long frame=now-last;frames.add(frame);last=now;
  var rt=Runtime.getRuntime();heapPeak=Math.max(heapPeak,rt.totalMemory()-rt.freeMemory());
  if(mc.f_91080_ instanceof PactAtlas){samples++;menuWall+=frame;}
  if(now-start<600_000_000_000L)return;
  long elapsed=now-start,slow=0;Collections.sort(frames);int n=frames.size(),tail=Math.max(1,(n+99)/100);
  for(int i=n-tail;i<n;i++)slow+=frames.get(i);
  if(n<600||scene.equals("menu")&&(menuWall<elapsed/4||menuWall>elapsed*3/4))throw new AssertionError("missing active scene "+n+" menu="+samples);
  long a=allocated();
  System.out.println("MATCHED RESULT "+scene+" frames="+n+" seconds="+elapsed/1e9+" fps="+n*1e9/elapsed+
   " low1="+tail*1e9/slow+" p95="+frames.get((int)Math.ceil(n*.95)-1)/1e6+" p99="+frames.get((int)Math.ceil(n*.99)-1)/1e6+
   " heapPeakMiB="+heapPeak/1048576+" gcMs="+(gc(false)-gc0)+" gcCount="+(gc(true)-gcc0)+
   " renderThreadAllocatedBytes="+(a<0||allocation0<0?-1:a-allocation0)+" rx="+(rx.get()-rx0)+" tx="+(tx.get()-tx0)+" menuFrames="+samples+" menuSeconds="+menuWall/1e9);
  done=true;
 }
}
