package vn.isekai;
import java.math.BigInteger;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.PacketSendListener;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.*;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.PlayerDataStorage;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Synthetic players and official bundled YSM fixture only, never private user models. */
@Mod.EventBusSubscriber(modid="isekai")
public final class NativeQueueProbe {
 static final List<ServerPlayer> actors=new ArrayList<>();
 static List<ServerPlayer> players;
 static Map<UUID,ServerPlayer> lookup;
 static int ticks,completed;
 static final Map<UUID,BigInteger> debitAfter=new HashMap<>();
 static boolean done;
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 @SuppressWarnings("unchecked") static void bind(MinecraftServer s)throws Exception{
  var f=PlayerList.class.getDeclaredField("f_11196_");f.setAccessible(true);
  var g=PlayerList.class.getDeclaredField("f_11197_");g.setAccessible(true);
  players=(List<ServerPlayer>)f.get(s.m_6846_());lookup=(Map<UUID,ServerPlayer>)g.get(s.m_6846_());
 }
 static ServerPlayer actor(MinecraftServer s,int i){
  var p=new ServerPlayer(s,s.m_129783_(),new GameProfile(new UUID(42,100+i),"QueueQA"+i)){
   @Override public void m_213846_(Component x){}
   @Override public void m_5661_(Component x,boolean overlay){}
  };
  p.f_8906_=new ServerGamePacketListenerImpl(s,new Connection(PacketFlow.SERVERBOUND){
   @Override public void m_129512_(Packet<?> p){}
   @Override public void m_243124_(Packet<?> p,PacketSendListener c){}
  },p);
  p.m_143403_(net.minecraft.world.level.GameType.SURVIVAL);
  players.add(p);lookup.put(p.m_20148_(),p);actors.add(p);
  return p;
 }
 static void init(ServerPlayer p){
  var wallet=PactGift3.wallet(p);new Journey(wallet).save("coin",BigInteger.valueOf(100000));PactGift3.save(p,wallet);
  need(PactCosmeticServer.ysm(p)&&(PactCosmeticServer.availableMask(p)&1L)==1L,"authorized fixture available");
  need("UNAVAILABLE".equals(PactCosmeticServer.equip(p,0)),"unowned cannot equip");
 }
 static PlayerDataStorage storage(MinecraftServer s)throws Exception{
  var f=PlayerList.class.getDeclaredField("f_11204_");f.setAccessible(true);return (PlayerDataStorage)f.get(s.m_6846_());
 }
 static void setup(MinecraftServer s)throws Exception{
  bind(s);
  for(int i=0;i<5;i++)init(actor(s,i));
  long now=System.nanoTime();
  for(int i=0;i<actors.size();i++){
   var p=actors.get(i);long nonce=1000+i;
   PactCosmeticNet.quotes.put(p.f_8906_,new PactCosmeticNet.Quote(0,nonce,now+15_000_000_000L));
   var req=new PactCosmeticNet.Request(2,0,i+1,nonce);
   need("PENDING".equals(PactCosmeticNet.submitPurchase(p,p.f_8906_,req,now)),"queued without BUSY");
   need("PENDING".equals(PactCosmeticNet.submitPurchase(p,p.f_8906_,req,now)),"duplicate pending idempotent");
   need(new Journey(PactGift3.wallet(p)).coin().equals(BigInteger.valueOf(100000)),"not debited on enqueue");
  }
  // An authorized request that leaves before execution must not charge.
  PactCosmeticNet.disconnected(actors.get(4));
  need(PactCosmeticNet.purchases.size()==4&&new Journey(PactGift3.wallet(actors.get(4))).coin().equals(BigInteger.valueOf(100000)),"four remain queued, canceled untouched");
 }
 static CompoundTag saved(MinecraftServer s,UUID id)throws Exception{
  var path=s.m_129843_(LevelResource.f_78182_).resolve("playerdata").resolve(id+".dat");
  return NbtIo.m_128937_(path.toFile()).m_128469_("ForgeData").m_128469_("PlayerPersisted").m_128469_("isekai");
 }
 static void observed(ServerPlayer p,BigInteger before,String result)throws Exception{
  if(!result.equals("PURCHASED"))throw new AssertionError("native purchase result "+result);
  BigInteger after=new Journey(PactGift3.wallet(p)).coin();
  need(before.subtract(after).equals(BigInteger.valueOf(50000))&&PactCosmeticServer.ownedMask(p)==1L,"exact debit in same server call");
  var disk=saved(p.m_20194_(),p.m_20148_());
  need(new Journey(disk).coin().equals(after)&&PactCosmeticReceiptStore.get(disk,0).stage()==PactCosmeticReceipt.Stage.GRANTED,"exact durable debit readback");
  need(debitAfter.putIfAbsent(p.m_20148_(),after)==null,"duplicate execution");
  System.out.println("NATIVE PURCHASE DEBUG synthetic debit="+before.subtract(after)+" durable grant");
 }
 static void inspect(MinecraftServer s)throws Exception{
  PactCosmeticNet.drain(s);
  int bought=0;boolean gap=false;
  for(int i=0;i<4;i++){
   var p=actors.get(i);var result=PactCosmeticNet.purchases.lookup(p.m_20148_(),0,1000+i);
   if("PENDING".equals(result)){gap=true;continue;}
   need(!gap&&"PURCHASED".equals(result),"FIFO result "+i+" "+result);
   need(debitAfter.containsKey(p.m_20148_())&&PactCosmeticServer.ownedMask(p)==1L,"observed exact purchase");
   var disk=saved(s,p.m_20148_());
   var receipt=PactCosmeticReceiptStore.get(disk,0);
   need(receipt!=null&&receipt.nonce()==1000+i&&receipt.stage()==PactCosmeticReceipt.Stage.GRANTED,"durable exact receipt");
   bought++;
  }
  if(bought!=completed){System.out.println("NATIVE PURCHASE QUEUE completed="+bought);completed=bought;}
  if(bought!=4)return;
  for(int i=0;i<4;i++){
   var p=actors.get(i);var req=new PactCosmeticNet.Request(2,0,90+i,1000+i);
   BigInteger before=new Journey(PactGift3.wallet(p)).coin();
   need("PURCHASED".equals(PactCosmeticNet.submitPurchase(p,p.f_8906_,req,System.nanoTime())),"replayed receipt");
   need(new Journey(PactGift3.wallet(p)).coin().equals(before),"no second debit");
   need("EQUIPPED".equals(PactCosmeticServer.equip(p,0)),"owned can wear");
   need("RESET".equals(PactCosmeticServer.reset(p)),"reset");
  }
  var cancelled=actors.get(4);
  need("CANCELLED".equals(PactCosmeticNet.purchases.lookup(cancelled.m_20148_(),0,1004))&&PactCosmeticReceiptStore.get(PactGift3.wallet(cancelled),0)==null&&PactCosmeticServer.ownedMask(cancelled)==0,"logout cancelled without charge");
  need("UNAVAILABLE".equals(PactCosmeticServer.equip(cancelled,0)),"cancelled and unowned denied");
  // Vanilla may grant unrelated passive RPG coins between ticks. Snapshot
  // each exact wallet at the final checkpoint, not a hard-coded initial balance.
  // The debit was measured synchronously above, before any other game tick.
  var checkpoint=new ArrayList<String>();
  for(var p:actors){PactCosmeticReceiptStore.flush(p);checkpoint.add(new Journey(PactGift3.wallet(p)).coin().toString());}
  // Simulate a crash after a verified debit and before issuing any YSM grant.
  // The next JVM must recover this receipt without another debit.
  var pendingPlayer=actor(s,5);init(pendingPlayer);
  var w=PactGift3.wallet(pendingPlayer).m_6426_();var entry=PactCosmeticServer.entry(pendingPlayer,PactCosmeticCatalog.models().get(0).code());
  need(PactCosmeticAuthority.purchase(new PactCosmeticServer.DetachedWallet(w),entry,true)==PactCosmeticAuthority.Result.PURCHASED,"fixture debit");
  PactCosmeticReceiptStore.put(w,PactCosmeticReceipt.pending(2000,0,entry));PactGift3.save(pendingPlayer,w);
  PactCosmeticReceiptStore.flush(pendingPlayer);
  checkpoint.add(new Journey(PactGift3.wallet(pendingPlayer)).coin().toString());
  java.nio.file.Files.write(java.nio.file.Path.of("purchase-receipt-qa.tsv"),checkpoint);
  need(PactCosmeticReceiptStore.pending(saved(s,pendingPlayer.m_20148_()))!=null,"persisted unfinished grant");
  done=true;System.out.println("NATIVE PURCHASE QUEUE PASS (four synthetic users, real YSM bundled fixture)");
  cleanup();
 }
 static void restart(MinecraftServer s)throws Exception{
  bind(s);
  var expected=java.nio.file.Files.readAllLines(java.nio.file.Path.of("purchase-receipt-qa.tsv"));
  need(expected.size()==6,"receipt checkpoint");
  for(int i=0;i<6;i++){
   var p=actor(s,i);
   need(storage(s).m_78435_(p)!=null,"real saved player loaded");
   var w=PactGift3.wallet(p);
   if(i<4){
    need("PURCHASED".equals(PactCosmeticServer.receiptResult(p,0,1000+i))&&new Journey(w).coin().equals(new BigInteger(expected.get(i))),"durable replay after restart");
    need("EQUIPPED".equals(PactCosmeticServer.equip(p,0)),"owned still wears");
   }else if(i==4){
    need(new Journey(w).coin().equals(new BigInteger(expected.get(i)))&&PactCosmeticServer.ownedMask(p)==0,"cancel preserved");
   }else{
    need(PactCosmeticReceiptStore.pending(w)!=null&&new Journey(w).coin().equals(new BigInteger(expected.get(i))),"pending loaded");
    PactCosmeticServer.reconcile(p);
    need("PURCHASED".equals(PactCosmeticServer.receiptResult(p,0,2000))&&new Journey(PactGift3.wallet(p)).coin().equals(new BigInteger(expected.get(i))),"pending reconciled without second charge");
    need(PactCosmeticReceiptStore.get(saved(s,p.m_20148_()),0).stage()==PactCosmeticReceipt.Stage.GRANTED,"reconciled save readback");
   }
  }
  done=true;cleanup();System.out.println("NATIVE PURCHASE RESTART PASS");
 }
 static void cleanup(){if(players!=null)players.removeAll(actors);if(lookup!=null)for(var p:actors)lookup.remove(p.m_20148_());}
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  String phase=System.getProperty("isekai.ultimatePurchaseQA","");
  if(e.phase!=TickEvent.Phase.END||done||!Set.of("write","read").contains(phase))return;
  ++ticks;
  try{
   if(ticks==100&&phase.equals("read"))restart(e.getServer());
   else if(ticks==100)setup(e.getServer());
   else if(ticks>100&&!actors.isEmpty())inspect(e.getServer());
   if(ticks>1000&&!done)throw new AssertionError("queue not drained");
  }catch(Throwable ex){done=true;System.out.println("NATIVE PURCHASE QUEUE FAIL");ex.printStackTrace();cleanup();}
 }
}
