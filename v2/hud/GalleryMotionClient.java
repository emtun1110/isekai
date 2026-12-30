package vn.isekai;

import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.Connection;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;

/** A single selected preview: network/cache/decode off render thread; bounded texture uploads. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class GalleryMotionClient {
 static final Path DIR=Path.of("isekai-motion-cache");
 static final ExecutorService io=new ThreadPoolExecutor(1,1,0L,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<Runnable>(2),r->{Thread t=new Thread(r,"ISEKAI motion");t.setDaemon(true);return t;},new ThreadPoolExecutor.DiscardOldestPolicy());
 static final List<ResourceLocation> textures=new ArrayList<>();
 static final ArrayDeque<int[]> pending=new ArrayDeque<>();
 static Connection connection;
 static int id,seq,attempts,received,uploadTick;
 static long seen,requestAt,deadline,playStart;
 static boolean requested,finished;
 static byte[] cached,incoming,expectedHash;
 static Path path(int key){return DIR.resolve(key+".igm");}
 static void free(){
  for(var loc:textures)Minecraft.m_91087_().m_91097_().m_118513_(loc);
  textures.clear();pending.clear();cached=null;incoming=null;expectedHash=null;received=0;requested=false;finished=false;attempts=0;deadline=0;playStart=0;
 }
 static void clear(boolean cancel){
  if(cancel&&connection!=null&&connection.m_129536_()&&requested&&GalleryMotion.channel!=null&&GalleryMotion.channel.isRemotePresent(connection))
   GalleryMotion.channel.sendToServer(new GalleryMotion.Request(0,++seq,new byte[32]));
  free();connection=null;id=0;
 }
 @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){clear(false);}
 static boolean matches(Connection c,int key,int serial){return c==connection&&key==id&&serial==seq&&c!=null&&c.m_129536_();}
 static ResourceLocation find(int key){
  var c=GalleryClient.current;
  if(c==null||GalleryMotion.channel==null||!GalleryMotion.channel.isRemotePresent(c))return null;
  long now=System.nanoTime();
  if(connection!=c||id!=key){
   clear(false);connection=c;id=key;seq++;requestAt=now+300_000_000L;
  }
  seen=now;
  if(textures.size()!=MotionClip.FRAMES)return null;
  int f=(int)(((now-playStart)/(MotionClip.FRAME_MS*1_000_000L))%MotionClip.FRAMES);
  return textures.get(Math.max(0,f));
 }
 static void ask(){
  requested=true;attempts++;deadline=System.nanoTime()+30_000_000_000L;
  int key=id,serial=seq;var conn=connection;
  io.execute(()->{
   byte[] bytes=null,hash=new byte[32];
   try{
    var file=path(key);
    if(Files.isDirectory(DIR,LinkOption.NOFOLLOW_LINKS)&&Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)&&Files.size(file)<=MotionClip.MAX_CLIP){
     bytes=Files.readAllBytes(file);MotionClip.unpack(bytes);hash=MotionClip.digest(bytes);
    }
   }catch(Exception ignored){bytes=null;hash=new byte[32];}
   var data=bytes;var known=hash;
   Minecraft.m_91087_().execute(()->{if(matches(conn,key,serial)&&!finished){cached=data;GalleryMotion.channel.sendToServer(new GalleryMotion.Request(key,serial,known));}});
  });
 }
 static void header(Connection c,GalleryMotion.Header h){
  if(!matches(c,h.id(),h.seq())||!requested||finished||incoming!=null)return;
  if(h.length()==0){cached=null;finished=true;deadline=0;return;}
  if(h.length()==-1){
   if(cached==null){requested=false;seq++;requestAt=System.nanoTime()+500_000_000L;return;}
   byte[] data=cached;cached=null;decode(c,h.id(),h.seq(),data,h.hash(),true);return;
  }
  if(h.length()<1||h.length()>MotionClip.MAX_CLIP)return;
  incoming=new byte[h.length()];expectedHash=h.hash();cached=null;received=0;
 }
 static void piece(Connection c,GalleryMotion.Piece p){
  if(!matches(c,p.id(),p.seq())||!requested||finished||incoming==null||p.offset()!=received||p.data().length>incoming.length-received)return;
  System.arraycopy(p.data(),0,incoming,received,p.data().length);received+=p.data().length;
  if(received==incoming.length){
   var bytes=incoming;var hash=expectedHash;incoming=null;expectedHash=null;
   decode(c,p.id(),p.seq(),bytes,hash,false);
  }
 }
 static void decode(Connection c,int key,int serial,byte[] data,byte[] hash,boolean fromCache){
  deadline=System.nanoTime()+30_000_000_000L;
  io.execute(()->{
   try{
    if(!Arrays.equals(MotionClip.digest(data),hash))throw new java.io.IOException("hash");
    var images=new ArrayList<int[]>(MotionClip.FRAMES);
    for(var f:MotionClip.unpack(data))images.add(MotionClip.pixels(f));
    if(!fromCache)try{
     Files.createDirectories(DIR);
     if(Files.isDirectory(DIR,LinkOption.NOFOLLOW_LINKS)){
      Path tmp=Files.createTempFile(DIR,"clip",".tmp");
      try{Files.write(tmp,data);Files.move(tmp,path(key),StandardCopyOption.REPLACE_EXISTING);}
      finally{Files.deleteIfExists(tmp);}
     }
    }catch(Exception ignored){}
    Minecraft.m_91087_().execute(()->{
     if(matches(c,key,serial)&&!finished){pending.clear();pending.addAll(images);finished=true;deadline=0;System.out.println("ISEKAI motion "+(fromCache?"cached":"downloaded")+" id="+key+" bytes="+data.length);}
    });
   }catch(Exception bad){
    Minecraft.m_91087_().execute(()->{
     if(matches(c,key,serial)&&!finished){finished=true;deadline=0;System.out.println("ISEKAI motion invalid id="+key);}
    });
   }
  });
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END||connection==null)return;
  long now=System.nanoTime();
  if(connection!=GalleryClient.current||!connection.m_129536_()||now-seen>2_000_000_000L){clear(true);return;}
  if(!requested&&!finished&&now>=requestAt)ask();
  if(deadline!=0&&now>=deadline&&!finished){
   incoming=null;expectedHash=null;received=0;cached=null;deadline=0;
   if(attempts<2){requested=false;seq++;requestAt=now+500_000_000L;}else finished=true;
  }
  if(++uploadTick%2!=0)return;
  var data=pending.poll();if(data==null)return;
  int size=MotionClip.SIDE;var im=new NativeImage(size,size,false);
  try{
   for(int y=0;y<size;y++)for(int x=0;x<size;x++)im.m_84988_(x,y,data[y*size+x]);
   textures.add(Minecraft.m_91087_().m_91097_().m_118490_("isekai_motion",new DynamicTexture(im)));
  }catch(Exception ex){im.close();free();finished=true;return;}
  if(textures.size()==MotionClip.FRAMES){playStart=now;System.out.println("ISEKAI motion playing id="+id+" frames="+textures.size());}
 }
}
