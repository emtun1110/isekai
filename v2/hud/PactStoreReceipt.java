package vn.isekai;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import static vn.isekai.PactStatus.*;

/**
 * Paid store orders use a recovery receipt in the same player NBT as the
 * wallet and quota. The mail scoreboard is a second persistence domain.
 * A per-player commit marker lives in the same scoreboard snapshot as the
 * two mail counters. Never assume a write succeeded or blindly refund.
 */
final class PactStoreReceipt {
 static final String KEY="isekaiStoreReceiptV1";
 static final String WAIT="Đơn đã ghi nhận hoặc đang đối soát. Không mua lại; xem biên nhận.";
 record Order(String token,int marker,int id,int qty,int cost,int oldItem,int oldPending,String holder,long time,boolean done){
  Order {
   if(token==null||!token.matches("[0-9a-f]{32}")||marker<=0||time<=0||cost<=0||PactStore.total(id,qty)!=cost||
       oldItem<0||oldPending<0||oldItem>10000||oldPending>10000||holder==null||!holder.matches("[A-Za-z0-9_]{1,16}"))
    throw new IllegalArgumentException("invalid store receipt");
  }
  Order complete(){return new Order(token,marker,id,qty,cost,oldItem,oldPending,holder,time,true);}
  String result(){return "Mã "+token.substring(0,12)+" • "+PactCollection.shopTime(time)+" • "+PactStore.goods[id].label()+" • "+qty+" gói • −"+cost+" xu • "+(PactStore.goods[id].ticket()?"Đã cộng vé":"Đã gửi thư");}
 }
 static String token(){return UUID.randomUUID().toString().replace("-","");}
 static Order get(ServerPlayer p){
  var w=PactGift3.wallet(p);
  if(!w.m_128441_(KEY))return null;
  if(!w.m_128425_(KEY,10))throw new IllegalArgumentException("store receipt type");
  var t=w.m_128469_(KEY);
  if(!t.m_128425_("token",8)||!t.m_128425_("holder",8))throw new IllegalArgumentException("store receipt fields");
  for(String n:List.of("marker","id","qty","cost","item","pending"))if(!t.m_128425_(n,3))throw new IllegalArgumentException("store receipt number");
  if(!t.m_128425_("done",1)||!t.m_128425_("time",4))throw new IllegalArgumentException("store receipt stage");
  return new Order(t.m_128461_("token"),t.m_128451_("marker"),t.m_128451_("id"),t.m_128451_("qty"),t.m_128451_("cost"),t.m_128451_("item"),t.m_128451_("pending"),t.m_128461_("holder"),t.m_128454_("time"),t.m_128471_("done"));
 }
 static void put(ServerPlayer p,Order order){
  var w=PactGift3.wallet(p);var t=new CompoundTag();
  t.m_128359_("token",order.token);t.m_128359_("holder",order.holder);t.m_128356_("time",order.time);
  t.m_128405_("marker",order.marker);t.m_128405_("id",order.id);t.m_128405_("qty",order.qty);t.m_128405_("cost",order.cost);
  t.m_128405_("item",order.oldItem);t.m_128405_("pending",order.oldPending);t.m_128379_("done",order.done);
  // Pin the previous UUID marker before debiting a new order. Preserve
  // that evidence across failed final writes, never invent it for old saves.
  var prev=w.m_128469_(KEY);
  if(order.token.equals(prev.m_128461_("token"))){
   if(prev.m_128425_("baseMarker",3)&&markerName(p).equals(prev.m_128461_("buyer"))){
    t.m_128405_("baseMarker",prev.m_128451_("baseMarker"));t.m_128359_("buyer",markerName(p));
   }
  }else if(!order.done){
   t.m_128405_("baseMarker",marker(p));t.m_128359_("buyer",markerName(p));
  }
  w.m_128365_(KEY,t);
 }
 static String markerName(ServerPlayer p){return "#shop"+p.m_20148_().toString().replace("-","");}
 static int diskMarker(ServerPlayer p)throws IOException{
  Path path=p.m_20194_().m_129843_(LevelResource.f_78182_).resolve("data").resolve("scoreboard.dat");
  var data=NbtIo.m_128937_(path.toFile()).m_128469_("data");
  if(!data.m_128425_("PlayerScores",9))throw new IOException("scoreboard snapshot unavailable");
  int marker=0;
  for(var row:data.m_128437_("PlayerScores",10)){
   var t=(CompoundTag)row;
   if(t.m_128461_("Name").equals(markerName(p))&&t.m_128461_("Objective").equals("i2dirty"))marker=t.m_128451_("Score");
  }
  return marker;
 }
 static int marker(ServerPlayer p){return score(p,markerName(p),"dirty");}
 static int nextMarker(ServerPlayer p){int value;do{value=java.util.concurrent.ThreadLocalRandom.current().nextInt(1,Integer.MAX_VALUE);}while(value==marker(p));return value;}
 static boolean canDeliver(boolean bound,int current,int base,boolean sameName,int count,int total,int oldCount,int oldTotal,int qty){
  if(qty<1||qty>10000||count<0||total<0||count>10000-qty||total>10000-qty)return false;
  return bound?current==base:sameName&&count==oldCount&&total==oldTotal;
 }
 static boolean finish(ServerPlayer p,Order order)throws IOException{
  if(order.done)return true;
  // Save the paid state before any mail is created.
  PactCosmeticReceiptStore.flush(p);
  if(!PactStore.goods[order.id].ticket()){
   var receipt=PactGift3.wallet(p).m_128469_(KEY);
   boolean bound=receipt.m_128425_("baseMarker",3)&&markerName(p).equals(receipt.m_128461_("buyer"))&&order.token.equals(receipt.m_128461_("token"));
   if(receipt.m_128441_("buyer")&&!bound)throw new IOException("buyer identity mismatch");
   String key="qshop"+order.id;
   var b=p.m_20194_().m_129896_();
   var item=b.m_83477_("i2"+key);var pending=b.m_83477_("i2pending");var dirty=b.m_83477_("i2dirty");
   if(item==null||pending==null||dirty==null)throw new IOException("mail scoreboard missing");
   int current=marker(p);
   // Marker is updated atomically with both counters in the scoreboard snapshot.
   // A changed mailbox can be rebased only while the UUID marker proves no grant.
   if(current!=order.marker){
    String recipient=Pact.name(p);
    int count=personal(p,key),total=personal(p,"pending");
    if(!recipient.matches("[A-Za-z0-9_]{1,16}")||!canDeliver(bound,current,receipt.m_128451_("baseMarker"),
      recipient.equals(order.holder),count,total,order.oldItem,order.oldPending,order.qty))
     throw new IOException("mail state uncertain or full");
    b.m_83471_(recipient,item).m_83402_(count+order.qty);
    b.m_83471_(recipient,pending).m_83402_(total+order.qty);
    b.m_83471_("#world",dirty).m_83402_(1);
    b.m_83471_(markerName(p),dirty).m_83402_(order.marker);
   }
   p.m_20194_().m_129783_().m_8895_().m_78151_();
   Path path=p.m_20194_().m_129843_(LevelResource.f_78182_).resolve("data").resolve("scoreboard.dat");
   try(var f=java.nio.channels.FileChannel.open(path,StandardOpenOption.WRITE)){f.force(true);}
   if(diskMarker(p)!=order.marker)throw new IOException("mail commit marker not durable");
  }
  PactCollection.shopReceipt(p,order.id,order.qty,order.cost,order.token,order.time);
  put(p,order.complete());
  try{PactCosmeticReceiptStore.flush(p);}catch(IOException e){put(p,order);throw e;}
  return true;
 }
 static boolean settle(ServerPlayer p,Order order){
  try{return finish(p,order);}catch(IOException|RuntimeException ex){
   com.mojang.logging.LogUtils.getLogger().warn("Store order requires reconciliation: "+order.token,ex);
   return false;
  }
 }
}
