package vn.isekai;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.*;

/** Optional on-demand channel; the proven static gallery protocol is unchanged. */
@Mod.EventBusSubscriber(modid="isekai")
public final class GalleryMotion {
 static final Path DIR=Path.of("config","isekai-motion");
 static final long MAX_TOTAL=128L*1024*1024;
 static final Map<Integer,Clip> clips=new HashMap<>();
 static final Map<UUID,Transfer> active=new HashMap<>();
 static SimpleChannel channel;
 record Clip(byte[] data,byte[] hash){}
 record Request(int id,int seq,byte[] have){}
 record Header(int id,int seq,int length,byte[] hash){}
 record Piece(int id,int seq,int offset,byte[] data){}
 static class Transfer{
  int age,last=-100,seq=-1,id,offset;
  Clip clip;
 }
 static byte[] read(FriendlyByteBuf b,int length){
  if(length<0||b.readableBytes()!=length)throw new IllegalArgumentException("motion length");
  byte[] bytes=new byte[length];b.readBytes(bytes);return bytes;
 }
 @Mod.EventBusSubscriber(modid="isekai",bus=Mod.EventBusSubscriber.Bus.MOD)
 public static class Setup{
  @SubscribeEvent public static synchronized void init(net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent e){
   if(channel!=null)return;
   channel=NetworkRegistry.newSimpleChannel(new ResourceLocation("isekai","gallery_motion_v1"),()->"1",s->true,s->true);
   channel.registerMessage(0,Request.class,(m,b)->{b.writeInt(m.id);b.writeInt(m.seq);b.writeBytes(m.have);},b->new Request(b.readInt(),b.readInt(),read(b,32)),(m,c)->{
    var ctx=c.get();var p=ctx.getSender();ctx.enqueueWork(()->{if(p!=null&&ctx.getNetworkManager().m_129536_())request(p,m);});ctx.setPacketHandled(true);
   },Optional.of(NetworkDirection.PLAY_TO_SERVER));
   channel.registerMessage(1,Header.class,(m,b)->{b.writeInt(m.id);b.writeInt(m.seq);b.writeInt(m.length);b.writeBytes(m.hash);},b->new Header(b.readInt(),b.readInt(),b.readInt(),read(b,32)),(m,c)->{
    var ctx=c.get();var conn=ctx.getNetworkManager();ctx.enqueueWork(()->{if(conn.m_129536_())GalleryMotionClient.header(conn,m);});ctx.setPacketHandled(true);
   },Optional.of(NetworkDirection.PLAY_TO_CLIENT));
   channel.registerMessage(2,Piece.class,(m,b)->{b.writeInt(m.id);b.writeInt(m.seq);b.writeInt(m.offset);b.writeBytes(m.data);},b->{
    int id=b.readInt(),seq=b.readInt(),off=b.readInt(),len=b.readableBytes();
    if(len<1||len>MotionClip.CHUNK)throw new IllegalArgumentException("motion chunk");
    return new Piece(id,seq,off,read(b,len));
   },(m,c)->{
    var ctx=c.get();var conn=ctx.getNetworkManager();ctx.enqueueWork(()->{if(conn.m_129536_())GalleryMotionClient.piece(conn,m);});ctx.setPacketHandled(true);
   },Optional.of(NetworkDirection.PLAY_TO_CLIENT));
  }
 }
 @SubscribeEvent public static void start(ServerStartingEvent e){
  clips.clear();active.clear();if(!Files.isDirectory(DIR,LinkOption.NOFOLLOW_LINKS))return;
  long total=0;
  for(var model:PactCosmeticCatalog.models()){
   int id=model.image();Path f=DIR.resolve(id+".igm");
   if(!Files.isRegularFile(f,LinkOption.NOFOLLOW_LINKS))continue;
   try{
    long size=Files.size(f);
    if(size<=0||size>MotionClip.MAX_CLIP||total+size>MAX_TOTAL)throw new IOException("motion budget");
    byte[] bytes=Files.readAllBytes(f);MotionClip.unpack(bytes);
    clips.put(id,new Clip(bytes,MotionClip.digest(bytes)));total+=bytes.length;
   }catch(Exception bad){System.out.println("ISEKAI motion rejected id="+id);}
  }
  System.out.println("ISEKAI motion ready="+clips.size()+" bytes="+total);
 }
 @SubscribeEvent public static void stop(ServerStoppedEvent e){active.clear();clips.clear();}
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)active.remove(Isekai.id(p));}
 static void request(ServerPlayer p,Request m){
  if(m.seq<0||!channel.isRemotePresent(p.f_8906_.f_9742_))return;
  var t=active.computeIfAbsent(Isekai.id(p),key->new Transfer());
  if(m.seq<t.seq||t.age-t.last<5)return;
  t.last=t.age;t.seq=m.seq;t.id=m.id;t.offset=0;t.clip=null;
  if(m.id==0)return; // cancel when closed, optional old peers remain static
  var source=clips.get(m.id);
  if(source==null){channel.send(PacketDistributor.PLAYER.with(()->p),new Header(m.id,m.seq,0,new byte[32]));return;}
  boolean cached=Arrays.equals(source.hash,m.have);
  channel.send(PacketDistributor.PLAYER.with(()->p),new Header(m.id,m.seq,cached?-1:source.data.length,source.hash));
  if(!cached)t.clip=source;
 }
 @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p))return;
  var t=active.get(Isekai.id(p));if(t==null)return;
  t.age++;
  if(t.clip==null||t.age%4!=0)return;
  int end=Math.min(t.clip.data.length,t.offset+MotionClip.CHUNK);
  var part=Arrays.copyOfRange(t.clip.data,t.offset,end);
  channel.send(PacketDistributor.PLAYER.with(()->p),new Piece(t.id,t.seq,t.offset,part));
  t.offset=end;if(end==t.clip.data.length)t.clip=null;
 }
}
