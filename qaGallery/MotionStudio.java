package vn.isekai;

import java.nio.file.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Physical-PC QA capture only; never packaged in normal client/server JAR. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class MotionStudio extends Screen {
 static final Path out=Path.of("motion-out");
 static final boolean enabled=Files.isRegularFile(Path.of("ISEKAI-MOTION-QA"));
 static volatile int slot=-2,ack=-2;
 static int ticks;
 static Object session;
 static final Set<Integer> accepted=new HashSet<>();
 static final Set<String> distinctClips=new HashSet<>();
 static java.lang.reflect.Method renderer;
 final int index,id;
 final List<BufferedImage> frames=new ArrayList<>();
 int scale,adjustments,draws;
 boolean calibrated;
 long next=System.nanoTime()+4_000_000_000L;
 MotionStudio(int i){
  super(net.minecraft.network.chat.Component.m_237113_("Motion QA"));index=i;
  id=PactCosmeticCatalog.models().get(i).image();scale=id==1?96:(id==36||id==39||id==58?20:32);
 }
 public boolean m_7043_(){return false;}
 static void status(String msg){
  System.out.println("Motion QA "+msg);
  try{Files.createDirectories(out);Files.writeString(out.resolve("progress.txt"),msg+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception ignored){}
 }
 static void resume(){
  for(var m:PactCosmeticCatalog.models()){
   int id=m.image();Path f=out.resolve(id+".igm");
   try{
    if(!Files.isRegularFile(f,LinkOption.NOFOLLOW_LINKS)||Files.size(f)>MotionClip.MAX_CLIP)continue;
    byte[] data=Files.readAllBytes(f);MotionClip.unpack(data);
    String hash=HexFormat.of().formatHex(MotionClip.digest(data));
    if(distinctClips.add(hash)){accepted.add(id);status(id+" resumed");}
   }catch(Exception ignored){}
  }
 }
 @SubscribeEvent public static void server(TickEvent.PlayerTickEvent e){
  if(!enabled||e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p)||slot!=ack||slot>=58)return;
  var server=p.m_20194_();
  if(!(server instanceof net.minecraft.client.server.IntegratedServer)||server.m_6846_().m_11314_().size()!=1||!server.m_6846_().m_11314_().contains(p))return;
  var root=server.m_129843_(net.minecraft.world.level.storage.LevelResource.f_78182_).toAbsolutePath().normalize();
  if(!root.equals(Path.of("saves","ISEKAI-Motion-QA").toAbsolutePath().normalize()))return;
  if(session!=null&&session!=server){status("Stopped: world changed. Restart the QA client.");slot=58;return;}
  if(session==null){session=server;resume();status("World recognized; waiting for authorized models. Keep game focused.");}
  if(++ticks%40!=0)return;
  if(slot==-2){
   if(ticks<400)return;
   if(Long.bitCount(PactCosmeticServer.availableMask(p))!=58){status("Waiting for 58 authorized models and locked YSM config");return;}
   slot=-1;ack=-1;return;
  }
  if(slot==57){status("Review motion: "+accepted.size()+"/58 accepted");slot=58;return;}
  int i=slot+1,id=PactCosmeticCatalog.models().get(i).image();
  if(accepted.contains(id)){slot=i;ack=i;return;}
  var wallet=PactGift3.wallet(p).m_6426_();
  new Journey(wallet).save("coin",java.math.BigInteger.valueOf(30000000));PactGift3.save(p,wallet);
  String result=PactCosmeticServer.buy(p,i);
  if(!result.equals("OWNED")&&!result.equals("PURCHASED")){status("Stopped: buy "+id+" "+result);slot=58;return;}
  if(!"EQUIPPED".equals(PactCosmeticServer.equip(p,i))){status("Stopped: equip failed "+id);slot=58;return;}
  slot=i;
 }
 @SubscribeEvent public static void client(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.m_91087_();
  if(enabled&&slot!=ack&&slot>=0&&slot<58&&mc.f_91074_!=null&&mc.f_91080_==null&&mc.m_91092_()!=null)mc.m_91152_(new MotionStudio(slot));
 }
 static BufferedImage square(Minecraft mc)throws Exception{
  Files.createDirectories(out);
  Path temp=Files.createTempFile(out,"capture",".png");
  try(var im=Screenshot.m_92279_(mc.m_91385_())){
   im.m_85066_(temp);var raw=ImageIO.read(temp.toFile());
   int n=Math.min(raw.getWidth(),raw.getHeight()),x=(raw.getWidth()-n)/2,y=(raw.getHeight()-n)/2;
   if(n<512)throw new java.io.IOException("Game resolution needs at least 512 pixels");
   int side=Math.min(n,768);
   var square=new BufferedImage(side,side,BufferedImage.TYPE_INT_RGB);var draw=square.createGraphics();
   draw.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
   draw.drawImage(raw,0,0,side,side,x,y,x+n,y+n,null);draw.dispose();return square;
  }finally{Files.deleteIfExists(temp);}
 }
 void retry(int newScale,String why)throws Exception{
  if(++adjustments>5||newScale==scale)throw new java.io.IOException(why);
  scale=newScale;frames.clear();calibrated=false;draws=0;next=System.nanoTime()+1_000_000_000L;
 }
 void advance(Minecraft mc){ack=index;mc.m_91152_(null);}
 public void m_88315_(GuiGraphics g,int mx,int my,float partial){
  var mc=Minecraft.m_91087_();
  try{
   int w=f_96543_,h=f_96544_,side=Math.min(w,h),size=Math.max(1,side*scale/100);
   g.m_280509_(0,0,w,h,0xff101d31);
   if(renderer==null){
    for(var m:InventoryScreen.class.getDeclaredMethods())if(java.lang.reflect.Modifier.isStatic(m.getModifiers())&&m.getParameterCount()==7&&m.getParameterTypes()[0]==GuiGraphics.class&&m.getParameterTypes()[4]==float.class){m.setAccessible(true);renderer=m;break;}
    if(renderer==null)throw new IllegalStateException("Inventory renderer unavailable");
   }
   renderer.invoke(null,g,w/2,h/2+size,size,0f,0f,mc.f_91074_);
   long now=System.nanoTime();if(++draws<15||now<next)return;
   var shot=square(mc);MotionClip.Bounds box;
   try{box=MotionClip.bounds(shot);}catch(java.io.IOException clip){
    retry(Math.max(8,scale*3/4),clip.getMessage());return;
   }
   if(!calibrated){
    double fill=box.max()/(double)box.side();
    if(fill>0.84){retry(Math.max(8,(int)Math.floor(scale*0.74/fill)),"large frame");return;}
    if(fill<0.54&&scale<120){
     int bigger=Math.min(120,(int)Math.ceil(scale*0.72/fill));
     if(bigger>scale){retry(bigger,"small frame");return;}
    }
    calibrated=true;
   }
   frames.add(shot);next=now+MotionClip.FRAME_MS*1_000_000L;
   if(frames.size()<MotionClip.FRAMES)return;
   byte[] data=MotionClip.pack(MotionClip.normalize(frames));
   String hash=HexFormat.of().formatHex(MotionClip.digest(data));
   if(!distinctClips.add(hash))throw new java.io.IOException("duplicate motion clip");
   Set<String> distinct=new HashSet<>();for(var f:MotionClip.unpack(data))distinct.add(HexFormat.of().formatHex(MotionClip.digest(f)));
   Path target=out.resolve(id+".igm");if(Files.exists(target))throw new java.io.IOException("existing file not overwritten");
   Path temp=Files.createTempFile(out,"clip",".tmp");
   try{Files.write(temp,data);Files.move(temp,target);}finally{Files.deleteIfExists(temp);}
   accepted.add(id);status(id+" captured "+data.length+" bytes distinctFrames="+distinct.size()+"/"+MotionClip.FRAMES);
   frames.clear();advance(mc);
  }catch(Exception ex){frames.clear();status(id+" rejected "+ex);advance(mc);}
 }
}
