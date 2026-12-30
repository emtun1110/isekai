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
 static String current="";
 static long first;
 static final java.util.concurrent.atomic.AtomicLong rx=new java.util.concurrent.atomic.AtomicLong(),tx=new java.util.concurrent.atomic.AtomicLong();
 @SubscribeEvent public static void login(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingIn e){
  first=System.nanoTime();
  e.getConnection().channel().pipeline().addFirst("counter",new io.netty.channel.ChannelDuplexHandler(){
   @Override public void channelRead(io.netty.channel.ChannelHandlerContext c,Object o)throws Exception{
    if(o instanceof io.netty.buffer.ByteBuf b)rx.addAndGet(b.readableBytes());super.channelRead(c,o);
   }
   @Override public void write(io.netty.channel.ChannelHandlerContext c,Object o,io.netty.channel.ChannelPromise p)throws Exception{
    if(o instanceof io.netty.buffer.ByteBuf b)tx.addAndGet(b.readableBytes());super.write(c,o,p);
   }
  });
 }
 static int warningShot,warningAt;
 static java.lang.reflect.Field warningField;
 static java.lang.reflect.Method warningGrid;
 static boolean warningVisible()throws Exception{
  if(warningField==null){warningField=PactBossFxClient.class.getDeclaredField("active");warningField.setAccessible(true);}
  for(Object value:((Map<?,?>)warningField.get(null)).values()){
   if(warningGrid==null){warningGrid=value.getClass().getDeclaredMethod("grid");warningGrid.setAccessible(true);}
   if(warningGrid.invoke(value)!=null)return true;
  }
  return false;
 }
 static int n,frames,pass;
 static long last;
 static final long[] times=new long[900];
 static final Path out=Path.of("samples");
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e)throws Exception{
  if(e.phase!=TickEvent.Phase.END)return;
  var mc=Minecraft.m_91087_();
  String scene=mc.f_91080_==null?"NONE":mc.f_91080_.getClass().getSimpleName();
  if(!scene.equals(current)){
   current=scene;System.out.println("OBS SCREEN "+scene);
   if(mc.f_91080_!=null&&mc.f_91074_==null){
    System.out.println("OBS LABEL "+mc.f_91080_.m_96636_().getString());
    for(var w:mc.f_91080_.m_6702_())if(w instanceof net.minecraft.client.gui.components.Button btn)
      System.out.println("OBS BUTTON "+btn.m_6035_().getString()+" "+btn.m_252754_()+" "+btn.m_252907_());
   }
  }
  if(mc.f_91073_==null||mc.f_91074_==null)return;
  if(++n%100==0)System.out.println("OBS SAMPLE "+n+" level="+mc.f_91073_.m_46472_().m_135782_()+" hp="+mc.f_91074_.m_21223_()+" profile="+PactWire.profile.length+" lines="+PactWire.lines.length+" rx="+rx+" tx="+tx+" seconds="+(System.nanoTime()-first)/1000000000+" heap="+(Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory())/1048576);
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
  if(pass==2&&mc.f_91080_ instanceof PactAtlas menu&&!menu.query.isEmpty())System.out.println("OBS OPEN ECHO "+menu.query.length());
  if(pass==2&&mc.f_91080_==null){pass=3;System.out.println("OBS CLOSED");}
  if(pass!=3||mc.f_91080_!=null){last=0;return;}
  if(Boolean.getBoolean("isekai.bossEvidence")&&warningShot<2&&n>=warningAt&&
     "isekai:tower".equals(mc.f_91073_.m_46472_().m_135782_().toString())&&warningVisible()){
   Files.createDirectories(out);
   try(var im=Screenshot.m_92279_(mc.m_91385_())){im.m_85066_(out.resolve("boss-warning-"+(++warningShot)+".png"));}
   warningAt=n+1200;System.out.println("OBS BOSS WARNING FRAME "+warningShot);
  }

  long now=System.nanoTime();if(last!=0)times[frames++]=now-last;last=now;
  if(frames==times.length){
   long total=0,worst=0;Arrays.sort(times);
   for(int i=0;i<900;i++){total+=times[i];if(i>=891)worst+=times[i];}
   System.out.println("OBS FPS="+900e9/total+" low1="+9e9/worst+" p95="+times[854]/1e6+" p99="+times[890]/1e6);
   frames=0;
  }
 }
}
