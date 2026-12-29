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
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class GalleryClient {
 static final Path DIR=Path.of("isekai-preview-cache");
 static final Map<Integer,ResourceLocation> textures=new HashMap<>();
 static final Queue<GallerySync.Photo> queue=new ArrayDeque<>();
 static final ExecutorService io=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"ISEKAI portraits");t.setDaemon(true);return t;});
 static Connection current;
 static byte[] manifest;
 static long remaining;
 static boolean requested;
 static int total;
 static boolean valid(byte[] hash,int i,byte[] rgb){return rgb.length==GallerySync.SIZE&&Arrays.equals(GallerySync.digest(rgb),0,32,hash,i*32,i*32+32);}
 static Path path(int slot){return DIR.resolve(slot+".rgb");}
 static void clear(){
  current=null;manifest=null;remaining=0;requested=false;total=0;queue.clear();
  for(var loc:textures.values())Minecraft.m_91087_().m_91097_().m_118513_(loc);
  textures.clear();
 }
 @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){clear();}
 static void offer(Connection conn,byte[] hashes){
  if(current==conn)return;
  clear();current=conn;manifest=hashes;
  io.execute(()->{
   long missing=0;var cached=new ArrayList<GallerySync.Photo>();
   for(int i=0;i<GallerySync.COUNT;i++){
    if(Arrays.equals(hashes,i*32,i*32+32,new byte[32],0,32))continue;
    try{
     var f=path(i);
     if(Files.isDirectory(DIR,LinkOption.NOFOLLOW_LINKS)&&Files.isRegularFile(f,LinkOption.NOFOLLOW_LINKS)&&Files.size(f)==GallerySync.SIZE){
      var rgb=Files.readAllBytes(f);
      if(valid(hashes,i,rgb)){cached.add(new GallerySync.Photo(i,rgb));continue;}
     }
    }catch(Exception ignored){}
    missing|=1L<<i;
   }
   long mask=missing;
   Minecraft.m_91087_().execute(()->{
    if(conn!=current||!conn.m_129536_())return;
    remaining=mask;requested=true;total=cached.size()+Long.bitCount(mask);queue.addAll(cached);
    GallerySync.channel.sendToServer(new GallerySync.Want(mask));
    System.out.println("ISEKAI portraits cached="+cached.size()+" request="+Long.bitCount(mask));
   });
  });
 }
 static void accept(Connection c,int i,byte[] rgb){
  if(c!=current||!requested||i<0||i>=GallerySync.COUNT||(remaining&(1L<<i))==0||!valid(manifest,i,rgb))return;
  remaining&=~(1L<<i);queue.add(new GallerySync.Photo(i,rgb));
  io.execute(()->{
   try{
    Files.createDirectories(DIR);if(!Files.isDirectory(DIR,LinkOption.NOFOLLOW_LINKS))return;
    Path tmp=Files.createTempFile(DIR,"img",".tmp");
    try{Files.write(tmp,rgb);Files.move(tmp,path(i),StandardCopyOption.REPLACE_EXISTING);}
    finally{Files.deleteIfExists(tmp);}
   }catch(Exception ignored){}
  });
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END||current==null)return;
  if(!current.m_129536_()){clear();return;}
  var item=queue.poll();if(item==null)return;
  int id=PactCosmeticCatalog.models().get(item.slot()).image();
  var im=new NativeImage(256,256,false);var data=item.rgb();int n=0;
  for(int y=0;y<256;y++)for(int x=0;x<256;x++){
   int r=data[n++]&255,g=data[n++]&255,b=data[n++]&255;
   im.m_84988_(x,y,0xff000000|(b<<16)|(g<<8)|r);
  }
  textures.put(id,Minecraft.m_91087_().m_91097_().m_118490_("isekai_gallery",new DynamicTexture(im)));
  if(textures.size()==total)System.out.println("ISEKAI portraits loaded="+total);
 }
 static boolean loading(int id){
  if(manifest==null)return false;
  var models=PactCosmeticCatalog.models();
  for(int i=0;i<models.size();i++)if(models.get(i).image()==id)
   return !Arrays.equals(manifest,i*32,i*32+32,new byte[32],0,32);
  return false;
 }
 static ResourceLocation find(int id){return textures.get(id);}
}