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
  var p=new ServerPlayer(s,s.m_129783_(),new GameProfile(new UUID(42,100+i),i==4&&renamed?"ReturnQA4":"QueueQA"+i)){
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
 static void gearCompare(){
  var iron=new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft","iron_sword")));
  var diamond=new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft","diamond_sword")));
  iron.m_41784_().m_128356_(PactGearAffixes.SEED,11);
  diamond.m_41784_().m_128356_(PactGearAffixes.SEED,22);
  PactGearAffixes.ensure(iron);PactGearAffixes.ensure(diamond);
  var old=iron.m_41777_();var next=diamond.m_41777_();
  var held=new PactAppraisalShop.View(0,iron,0,0,"Đang cầm trên tay","");
  var selected=new PactAppraisalShop.View(1,diamond,1,0,"","");
  var rows=List.of(held,selected);var lines=PactGearCompare.compare(rows,selected);
  need(lines.get(0).contains("Tay chính")&&lines.stream().anyMatch(x->x.contains("Gốc Minecraft")&&x.contains("Sát thương"))&&lines.stream().anyMatch(x->x.startsWith("Rèn / sao"))&&lines.stream().anyMatch(x->x.startsWith("Khảm / phụ tố"))&&lines.stream().anyMatch(x->x.startsWith("Bộ Thánh vật")),"same ordered comparison categories");
  need(net.minecraft.world.item.ItemStack.m_41728_(iron,old)&&net.minecraft.world.item.ItemStack.m_41728_(diamond,next),"comparison is non-mutating");
  need(PactGearCompare.sameSnapshot(rows,rows,1),"same snapshot");
  var changed=diamond.m_41777_();changed.m_41784_().m_128405_("ik33L",3);
  need(!PactGearCompare.sameSnapshot(rows,List.of(held,new PactAppraisalShop.View(1,changed,1,0,"","")),1),"changed selected gear invalidates");
  need(!PactGearCompare.sameSnapshot(rows,List.of(new PactAppraisalShop.View(0,changed,0,0,"Đang cầm trên tay",""),selected),1),"changed equipped gear invalidates");
  System.out.println("NATIVE COMPARE PASS");
 }
 static void otherReceipts()throws Exception{
  var p=actors.get(2);var inv=p.m_150109_();
  inv.m_6836_(5,new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft","iron_ingot")),12));
  var before=Isekai.book(p).coin();
  need(PactAppraisal.action(p,"appraisal open 8101")==1,"appraisal native open");
  var f=PactAppraisalShop.frame(p);need(PactAppraisal.action(p,"appraisal pick "+f.session()+" "+f.revision()+" 5 0")==1,"appraisal native select");
  f=PactAppraisalShop.frame(p);int coins=f.coins();String sale="appraisal sell "+f.session()+" "+f.revision()+" "+f.quote();
  need(coins>0&&PactAppraisal.action(p,sale)==1&&inv.m_8020_(5).m_41619_()&&Isekai.book(p).coin().equals(before.add(BigInteger.valueOf(coins))),"appraisal exact durable credit");
  var receipt=PactActionReceipt.get(p,PactActionReceipt.APPRAISAL);
  need(receipt.stage()==PactActionReceipt.Stage.DONE&&receipt.cost()==coins&&receipt.amount()==12,"appraisal exact receipt");
  need(PactAppraisal.action(p,sale)==0&&Isekai.book(p).coin().equals(before.add(BigInteger.valueOf(coins))),"appraisal replay");
  PactAppraisalShop.close(p);
  p=actors.get(3);before=Isekai.book(p).coin();int total=Realm.get(Shop14.bag(p),"total"),now=Star.now(),cost=PactOrbit.payment(2,1);
  var offer=PactStore.offer(p);
  need(PactOrbit.quoted(p,2,1,-1,now,offer.token(),cost)==1&&Isekai.book(p).coin().equals(before.subtract(BigInteger.valueOf(cost))),"wheel exact paid");
  need(PactOrbit.quoted(p,2,1,-1,now,offer.token(),cost)==1&&Isekai.book(p).coin().equals(before.subtract(BigInteger.valueOf(cost))),"wheel pending replay");
  PactOrbit.tick(p,now+6);
  receipt=PactActionReceipt.get(p,PactActionReceipt.ORBIT);
  need(receipt.stage()==PactActionReceipt.Stage.DONE&&Realm.get(Shop14.bag(p),"total")==total+1&&Realm.get(Shop14.bag(p),"orbitN")==0,"wheel result exactly once");
  var after=Isekai.book(p).coin();PactOrbit.tick(p,now+7);
  need(PactOrbit.quoted(p,2,1,-1,now+8,offer.token(),cost)==1&&Isekai.book(p).coin().equals(after)&&Realm.get(Shop14.bag(p),"total")==total+1,"complete replay no second spin");
  p=actors.get(4);Shop14.add(Shop14.bag(p),Luck.key[1],2);
  need(PactOrbit.start(p,4,1,-1,now)==1&&PactActionReceipt.get(p,PactActionReceipt.ORBIT).stage()==PactActionReceipt.Stage.PAID,"paid gear spin not settled");
  System.out.println("NATIVE APPRAISAL ORBIT WRITE PASS");
 }
 static void otherRead(ServerPlayer p,int index)throws Exception{
  if(index==2){
   var r=PactActionReceipt.get(p,PactActionReceipt.APPRAISAL);
   need(r!=null&&r.stage()==PactActionReceipt.Stage.DONE&&p.m_150109_().m_8020_(5).m_41619_(),"appraisal receipt and inventory restart");
   need(PactAppraisal.action(p,"appraisal open 8102")==1&&PactAppraisalShop.frame(p).message().contains(r.token().substring(0,12)),"reopen shows exact receipt");
   PactAppraisalShop.close(p);
  }
  if(index==3){
   var r=PactActionReceipt.get(p,PactActionReceipt.ORBIT);var coin=Isekai.book(p).coin();int total=Realm.get(Shop14.bag(p),"total");
   need(r!=null&&r.stage()==PactActionReceipt.Stage.DONE&&PactOrbit.quoted(p,r.kind(),r.amount(),-1,Star.now(),r.token(),r.cost())==1&&Isekai.book(p).coin().equals(coin)&&Realm.get(Shop14.bag(p),"total")==total,"wheel completed restart replay");
  }
  if(index==4){
   var r=PactActionReceipt.get(p,PactActionReceipt.ORBIT);var coin=Isekai.book(p).coin();int total=Realm.get(Shop14.bag(p),"total");
   need(r!=null&&r.stage()==PactActionReceipt.Stage.PAID&&Realm.get(Shop14.bag(p),"orbitN")==1,"wheel pending restart");
   PactOrbit.tick(p,Star.now()+10);
   need(PactActionReceipt.get(p,PactActionReceipt.ORBIT).stage()==PactActionReceipt.Stage.DONE&&Realm.get(Shop14.bag(p),"total")==total+1&&Isekai.book(p).coin().equals(coin),"paid gear spin recovered, no second debit");
   PactOrbit.tick(p,Star.now()+20);need(Realm.get(Shop14.bag(p),"total")==total+1,"restored wheel exactly once");
  }
 }
 static void storeWrite()throws Exception{
  var p=actors.get(0);var wallet=PactGift3.wallet(p);
  BigInteger before=new Journey(wallet).coin();
  int item=PactStatus.personal(p,"qshop0"),pending=PactStatus.personal(p,"pending"),cost=PactStore.total(0,2);
  var offer=PactStore.offer(p);
  need(PactStore.quoted(p,0,2,offer.token(),cost+1)==0&&new Journey(wallet).coin().equals(before),"wrong total denied");
  need(PactStore.quoted(p,0,2,offer.token(),cost)==1,"native mail order");
  var receipt=PactStoreReceipt.get(p);
  need(receipt.done()&&PactStoreReceipt.diskMarker(p)==receipt.marker()&&new Journey(wallet).coin().equals(before.subtract(BigInteger.valueOf(cost))),"exact durable mail debit");
  need(PactStatus.personal(p,"qshop0")==item+2&&PactStatus.personal(p,"pending")==pending+2,"single mail enqueue");
  need(PactStore.quoted(p,0,2,offer.token(),cost)==1&&PactStatus.personal(p,"qshop0")==item+2&&new Journey(wallet).coin().equals(before.subtract(BigInteger.valueOf(cost))),"mail replay no second change");
  p=actors.get(1);wallet=PactGift3.wallet(p);before=new Journey(wallet).coin();int tickets=Realm.get(Shop14.bag(p),Luck.key[0]);
  offer=PactStore.offer(p);cost=PactStore.total(20,1);
  need(PactStore.quoted(p,20,1,offer.token(),cost)==1&&Realm.get(Shop14.bag(p),Luck.key[0])==tickets+1&&PactStoreReceipt.get(p).done(),"one durable ticket");
  need(PactStore.quoted(p,20,1,offer.token(),cost)==1&&Realm.get(Shop14.bag(p),Luck.key[0])==tickets+1&&new Journey(wallet).coin().equals(before.subtract(BigInteger.valueOf(cost))),"ticket replay no double debit");
  var next=PactStore.offer(p);
  need(!next.token().equals(offer.token()),"fresh quote only after use");
  // Persist a paid, undelivered mail order; recover in a different JVM.
  p=actors.get(4);cost=PactStore.total(0,1);
  var order=new PactStoreReceipt.Order(PactStoreReceipt.token(),PactStoreReceipt.nextMarker(p),0,1,cost,
   PactStatus.personal(p,"qshop0"),PactStatus.personal(p,"pending"),Pact.name(p),System.currentTimeMillis(),false);
  need(Shop14.pay(p,cost),"fixture pending debit");PactStoreReceipt.put(p,order);PactCosmeticReceiptStore.flush(p);
  need(!PactStoreReceipt.get(p).done(),"unfinished paid order");
  System.out.println("NATIVE STORE WRITE PASS");
 }
 static void storeRead(ServerPlayer p,int index)throws Exception{
  if(index!=0&&index!=1&&index!=4)return;
  var order=PactStoreReceipt.get(p);need(order!=null,"store receipt loaded");
  var before=new Journey(PactGift3.wallet(p)).coin();
  if(index==4){
   need(!order.done(),"pending mail after restart");
   if(renamed){
   var board=p.m_20194_().m_129896_();
   var holder=Pact.name(p);
   need(!holder.equals(order.holder()),"fixture must reopen with a different name");
   board.m_83471_(holder,board.m_83477_("i2qshop0")).m_83402_(order.oldItem()+2);
   board.m_83471_(holder,board.m_83477_("i2pending")).m_83402_(order.oldPending()+3);
   }
  }
  else need(order.done(),"completed store receipt after restart");
  need(PactStore.quoted(p,order.id(),order.qty(),order.token(),order.cost())==1&&new Journey(PactGift3.wallet(p)).coin().equals(before),"durable restored replay");
  if(index==4){
   need(PactStoreReceipt.get(p).done()&&PactStoreReceipt.diskMarker(p)==order.marker()&&PactStatus.personal(p,"qshop0")==order.oldItem()+(renamed?3:1)&&PactStatus.personal(p,"pending")==order.oldPending()+(renamed?4:1),"pending order recovered exactly");
   need(PactStore.quoted(p,order.id(),order.qty(),order.token(),order.cost())==1&&PactStatus.personal(p,"qshop0")==order.oldItem()+(renamed?3:1)&&PactStatus.personal(p,"pending")==order.oldPending()+(renamed?4:1),"recovered order replay");
  }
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
  gearCompare();storeWrite();otherReceipts();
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
 static boolean renamed;
 static void restart(MinecraftServer s)throws Exception{
  renamed=Boolean.getBoolean("isekai.qa.mailRename");
  bind(s);
  var expected=java.nio.file.Files.readAllLines(java.nio.file.Path.of("purchase-receipt-qa.tsv"));
  need(expected.size()==6,"receipt checkpoint");
  for(int i=0;i<6;i++){
   var p=actor(s,i);
   need(storage(s).m_78435_(p)!=null,"real saved player loaded");
   var w=PactGift3.wallet(p);
   storeRead(p,i);otherRead(p,i);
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
  done=true;cleanup();System.out.println("NATIVE STORE RESTART PASS");System.out.println("NATIVE APPRAISAL ORBIT RESTART PASS");System.out.println("NATIVE PURCHASE RESTART PASS");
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
