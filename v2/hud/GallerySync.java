package vn.isekai;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.security.MessageDigest;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.*;
@Mod.EventBusSubscriber(modid="isekai")
public final class GallerySync {
 static final int COUNT=58,SIZE=256*256*3;
 static final byte[][] rows=new byte[COUNT][];
 static final Map<UUID,Transfer> active=new HashMap<>();
 static byte[] manifest;
 static SimpleChannel channel;
 record Offer(byte[] hashes){}
 record Want(long mask){}
 record Photo(int slot,byte[] rgb){}
 static class Transfer{
  long mask,age;
  boolean asked;
  int selected=-1;
  void prefer(int slot){selected=slot>=0&&slot<COUNT?slot:-1;}
  int pop(){
   if(mask==0)throw new IllegalStateException("empty transfer");
   int slot=selected>=0&&(mask&(1L<<selected))!=0?selected:Long.numberOfTrailingZeros(mask);
   selected=-1;
   mask&=~(1L<<slot);
   return slot;
  }
  // One request per connected player. No wall-clock/login TTL: a slow
  // client can take much longer than 60 seconds to finish its cache lookup.
  boolean request(long wanted){if(asked||age<60)return false;asked=true;mask=wanted&((1L<<COUNT)-1);return true;}
  boolean done(){return asked&&mask==0;}
 }
 // A validated motion request already identifies the viewed portrait. Keep protocol v1.
 static void prioritize(UUID viewer,int image){
  Transfer transfer=active.get(viewer);
  if(transfer==null)return;
  transfer.prefer(-1);
  if(image<=0)return;
  var entries=PactCosmeticCatalog.models();
  for(int i=0;i<entries.size();i++)if(entries.get(i).image()==image){transfer.prefer(i);return;}
 }
 static byte[] digest(byte[] data){
  try{return MessageDigest.getInstance("SHA-256").digest(data);}catch(Exception e){throw new IllegalStateException(e);}
 }
 static byte[] read(net.minecraft.network.FriendlyByteBuf b,int len){
  if(b.readableBytes()!=len)throw new IllegalArgumentException("portrait length");
  byte[] data=new byte[len];b.readBytes(data);return data;
 }
 @Mod.EventBusSubscriber(modid="isekai",bus=Mod.EventBusSubscriber.Bus.MOD)
 public static class Setup{
  @SubscribeEvent public static synchronized void init(net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event){
   if(channel!=null)return;
   channel=NetworkRegistry.newSimpleChannel(new ResourceLocation("isekai","gallery_v1"),()->"1",s->true,s->true);
   channel.registerMessage(0,Offer.class,(m,b)->b.writeBytes(m.hashes),b->new Offer(read(b,32*COUNT)),(m,c)->{
    var ctx=c.get();var conn=ctx.getNetworkManager();
    ctx.enqueueWork(()->{if(conn.m_129536_())GalleryClient.offer(conn,m.hashes);});ctx.setPacketHandled(true);
   },Optional.of(NetworkDirection.PLAY_TO_CLIENT));
   channel.registerMessage(1,Want.class,(m,b)->b.writeLong(m.mask),b->new Want(b.readLong()),(m,c)->{
    var ctx=c.get();var p=ctx.getSender();
    ctx.enqueueWork(()->{if(p!=null&&ctx.getNetworkManager().m_129536_()){
     var t=active.get(Isekai.id(p));if(t!=null&&t.request(m.mask))System.out.println("ISEKAI portrait request slots="+Long.bitCount(t.mask)+" waitTicks="+t.age);
    }});ctx.setPacketHandled(true);
   },Optional.of(NetworkDirection.PLAY_TO_SERVER));
   channel.registerMessage(2,Photo.class,(m,b)->{b.writeByte(m.slot);b.writeBytes(m.rgb);},b->new Photo(b.readUnsignedByte(),read(b,SIZE)),(m,c)->{
    var ctx=c.get();var conn=ctx.getNetworkManager();
    ctx.enqueueWork(()->{if(conn.m_129536_())GalleryClient.accept(conn,m.slot,m.rgb);});ctx.setPacketHandled(true);
   },Optional.of(NetworkDirection.PLAY_TO_CLIENT));
   GalleryMotion.init();
   System.out.println("ISEKAI gallery channels registered: static + motion");
  }
 }
 static final GalleryPacer pacer=new GalleryPacer();
 @SubscribeEvent public static void advance(TickEvent.ServerTickEvent event){
  if(event.phase==TickEvent.Phase.START)pacer.advance();
 }
 static void clear(){pacer.clear();active.clear();manifest=null;Arrays.fill(rows,null);}
 @SubscribeEvent public static void stop(ServerStoppedEvent e){clear();}
 @SubscribeEvent public static void start(ServerStartingEvent e){
  clear();Path dir=Path.of("config","isekai-previews");
  if(!Files.isDirectory(dir,LinkOption.NOFOLLOW_LINKS))return;
  byte[] hashes=new byte[32*COUNT];int found=0;
  for(int i=0;i<COUNT;i++){
   int id=PactCosmeticCatalog.models().get(i).image();
   Path path=dir.resolve(id+".png");
   if(!Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS))continue;
   try{
    if(Files.size(path)>524288)throw new IOException();
    byte[] f=Files.readAllBytes(path);var b=java.nio.ByteBuffer.wrap(f);
    if(b.getLong()!=0x89504e470d0a1a0aL||b.getInt()!=13||b.getInt()!=0x49484452||b.getInt()!=256||b.getInt()!=256)throw new IOException();
    var image=javax.imageio.ImageIO.read(new ByteArrayInputStream(f));
    if(image==null||image.getWidth()!=256||image.getHeight()!=256)throw new IOException();
    byte[] data=new byte[SIZE];int pos=0;
    for(int y=0;y<256;y++)for(int x=0;x<256;x++){
     int col=image.getRGB(x,y);data[pos++]=(byte)(col>>16);data[pos++]=(byte)(col>>8);data[pos++]=(byte)col;
    }
    System.arraycopy(digest(data),0,hashes,32*i,32);rows[i]=data;found++;
   }catch(Exception bad){System.out.println("ISEKAI invalid portrait "+id);}
  }
  if(found>0)manifest=hashes;
  System.out.println("ISEKAI portraits ready "+found);
 }
 @SubscribeEvent public static void leave(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p){active.remove(Isekai.id(p));pacer.leave(Isekai.id(p));}}
 @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){
  if(manifest!=null&&e.getEntity() instanceof ServerPlayer p&&channel.isRemotePresent(p.f_8906_.f_9742_))active.put(Isekai.id(p),new Transfer());
 }
 @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p)||active.isEmpty())return;
  var t=active.get(Isekai.id(p));if(t==null)return;
  if(++t.age==60)channel.send(PacketDistributor.PLAYER.with(()->p),new Offer(manifest));
  if(t.done()){active.remove(Isekai.id(p));System.out.println("ISEKAI portrait transfer complete");return;}
  if(t.mask!=0&&pacer.due(Isekai.id(p),false)){
   int slot=t.pop();
   if(rows[slot]!=null)channel.send(PacketDistributor.PLAYER.with(()->p),new Photo(slot,rows[slot]));
  }
 }
}