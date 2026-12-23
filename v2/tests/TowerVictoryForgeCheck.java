package vn.isekai;
import java.util.*;
import java.math.BigInteger;
import java.time.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public final class TowerVictoryForgeCheck{
 static void req(boolean b,String m){if(!b)throw new AssertionError(m);}
 static ServerPlayer player(MinecraftServer s,ServerLevel l,String name){
  var p=new ServerPlayer(s,l,new GameProfile(UUID.randomUUID(),name)){
   @Override public void m_213846_(Component c){}
   @Override public void m_5661_(Component c,boolean b){}
   @Override public void m_9213_(net.minecraft.world.entity.Entity e){}
   @Override public void m_8999_(ServerLevel d,double x,double y,double z,float yaw,float pitch){}
  };
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(s,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
    @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
  },p);
  p.m_150109_().f_35977_=8;return p;
 }
 static void offline(MinecraftServer server) throws Exception{
  var tower=Isekai.tower(server);var game=(Isekai)ModList.get().getModContainerById("isekai").orElseThrow().getMod();
  for(int floor:new int[]{24,25,35,100,105,505}){
   var a=player(server,tower,"ParcelOnline"+floor);var b=player(server,tower,"ParcelOffline"+floor);
   for(var p:List.of(a,b)){Isekai.book(p).save("floor",BigInteger.valueOf(floor-1));Isekai.book(p).save("best",BigInteger.valueOf(floor-1));Isekai.book(p).select(0);Isekai.set(p,"inside",1);}
   var rr=new Isekai.Room(90+floor%3,new Stage(BigInteger.valueOf(floor),true,false),false);
   var run=new PactAscent.Run();rr.phase=rr.plan.waves;rr.expected=rr.dead=1;rr.seconds=60;rr.finishers=2;
   rr.party.add(Isekai.id(a));rr.party.add(Isekai.id(b));run.hits.addAll(rr.party);PactAscent.runs.put(rr,run);game.rooms.put(rr.id,rr);
   rr.spire.enter(rr,a);rr.spire.enter(rr,b);if(rr.plan.boss)Routes.raids.put(rr,new Routes.Raid(rr));
   var id=Isekai.id(b);
   PactReturn.logout(rr,id,new PlayerEvent.PlayerLoggedOutEvent(b));
   req(PactReturn.eligible(rr,id)&&run.contributed(id),"eligible and contributed");
   var team=new ArrayList<ServerPlayer>();team.add(a);
   PactRescue.step(tower,rr,team,game);
   req(run.victory,"cleared room victory");
   // Execute the actual legacy win entry for connected member, which calls Journey.record and PactEncounter.commit.
   int onlineBefore=Isekai.book(a).progress();int offlineBefore=Isekai.book(b).progress();
   game.win(a,rr);
   var receipt=Pact.world(a).m_128469_(PactCheckpoint.owner(id));req(receipt.m_128461_("ticket").equals(run.ticket),"offline victory receipt issued");
   var copy=receipt.m_6426_();
   int earned=Parcel.list(receipt.m_128469_("victory315").m_128469_("loot")).size();
   var offlineCoins=Isekai.book(b).coin();PactCheckpoint.claim(b);var credited=Isekai.book(b).coin();PactCheckpoint.claim(b);
   Realm.child(Pact.world(b),PactCheckpoint.owner(id)).m_128391_(copy);PactCheckpoint.claim(b);
   req(credited.compareTo(offlineCoins)>0&&credited.equals(Isekai.book(b).coin())&&Isekai.book(b).depth().equals(BigInteger.valueOf(floor)),"offline progress reward once");
   int onlineAfter=Isekai.book(a).progress(),offlineAfter=Isekai.book(b).progress();
   System.out.printf(Locale.ROOT,"DEEP OFFLINE RED CONTRACT floor=%d online_progress=%d->%d offline_progress=%d->%d both_depth=%s/%s offline_reward=%s%n",floor,onlineBefore,onlineAfter,offlineBefore,offlineAfter,Isekai.book(a).depth(),Isekai.book(b).depth(),credited.subtract(offlineCoins));
   System.out.printf(Locale.ROOT,"DEEP OFFLINE RED SECRET floor=%d onlineSecret=%d offlineSecret=%d stageRed=%s onlineStarlight=%s offlineStarlight=%s%n",floor,Isekai.val(a,"secret"),Isekai.val(b,"secret"),rr.plan.red,Isekai.book(a).read("starlight"),Isekai.book(b).read("starlight"));
   req(onlineAfter==offlineAfter,"same core contract progress "+floor);
   req(Isekai.val(a,"secret")==Isekai.val(b,"secret"),"same hidden job unlock "+floor);
   req(Isekai.book(a).read("starlight").equals(Isekai.book(b).read("starlight")),"same starlight "+floor);
   req(Isekai.book(a).coin().equals(Isekai.book(b).coin()),"same coin "+floor);
   req(Isekai.val(a,"dsDust")==Isekai.val(b,"dsDust"),"same dust "+floor);
   req(Parcel.list(Isekai.data(b)).size()==earned,"earned parcel roll preserved "+floor);
   req(rr.plan.boss?earned>=1&&earned<=2:earned==0,"valid parcel count "+floor);
   int family=Boss13.family(rr.plan.depth);
   System.out.printf(Locale.ROOT,"DEEP OFFLINE PARCEL REAL floor=%d onlineParcels=%d offlineParcels=%d onlineDawnDust=%d offlineDawnDust=%d onlineTrophy=%d offlineTrophy=%d onlineCoin=%s offlineCoin=%s%n",floor,Parcel.list(Isekai.data(a)).size(),Parcel.list(Isekai.data(b)).size(),Isekai.val(a,"dsDust"),Isekai.val(b,"dsDust"),Pact.n(a,"trophy33_"+family),Pact.n(b,"trophy33_"+family),Isekai.book(a).coin(),Isekai.book(b).coin());
   req(Pact.n(a,"trophy33_"+family)==Pact.n(b,"trophy33_"+family),"same trophy");
   PactReturn.away.remove(id);PactAscent.runs.remove(rr);game.rooms.remove(rr.id);game.retreat.remove(Isekai.id(a));game.retreat.remove(id);
  }
  System.out.println("DEEP OFFLINE CONTRACT FIXTURE DONE");
 }

 static void edges(MinecraftServer server){
  var tower=Isekai.tower(server);
  var p=player(server,tower,"TowerReceiptEdges");
  var id=Isekai.id(p);
  Isekai.book(p).save("floor",BigInteger.valueOf(24));Isekai.book(p).save("best",BigInteger.valueOf(24));
  Isekai.set(p,"inside",1);
  var r=new Isekai.Room(91,new Stage(BigInteger.valueOf(25),true,false),false);
  r.party.add(id);r.phase=r.plan.waves;r.seconds=60;r.finishers=1;
  var run=new PactAscent.Run();run.victory=true;PactAscent.runs.put(r,run);
  PactReturn.logout(r,id,new PlayerEvent.PlayerLoggedOutEvent(p));
  PactEncounter.mailVictory(p,r);
  var receipt=Realm.child(Pact.world(p),PactCheckpoint.owner(id));
  req(receipt.m_128461_("ticket").isEmpty(),"no mail without contribution");
  var rift=new Rift.Run();rift.soloStart=true;rift.bells.put(id,2);Rift.runs.put(r,rift);
  Beacon.save(p);
  String oldPaid="legacy-"+UUID.randomUUID();Pact.d(p).m_128359_("paid34",oldPaid);
  run.mailed=false;run.hits.add(id);PactEncounter.mailVictory(p,r);
  req(!receipt.m_128461_("ticket").isEmpty(),"mail after earned contribution");
  var context=receipt.m_128469_("victory315");
  req(context.m_128471_("rift")&&context.m_128471_("soloStart")&&context.m_128451_("bells")==2&&context.m_128451_("path")==0,"rift bells without path persisted");
  int today=(int)LocalDate.now(PactVictory.VN).toEpochDay();
  context.m_128405_("day",today-40);
  Guild.open(p);
  var day=Isekai.data(p).m_128469_("agenda0").m_6426_();
  var week=Isekai.data(p).m_128469_("agenda1").m_6426_();
  var month=Isekai.data(p).m_128469_("agenda2").m_6426_();
  Season.state(p);var sky=Isekai.data(p).m_128469_("skyWeek").m_6426_();
  PactCheckpoint.claim(p);
  req(Isekai.book(p).depth().intValue()==25,"old day still grants core floor");
  req(Beacon.save(p).m_128451_("signalsN")==1,"rift bell payout without path");
  req(Realm.child(Pact.d(p),"paidVictory315").m_128471_(oldPaid),"previous legacy paid34 ledger retained");
  var oldBefore=Isekai.book(p).coin();receipt.m_128359_("ticket",oldPaid);receipt.m_128359_("depth","25");PactCheckpoint.claim(p);
  req(Isekai.book(p).coin().equals(oldBefore)&&receipt.m_128461_("ticket").isEmpty(),"legacy replay protected after new receipt");
  req(Isekai.data(p).m_128469_("agenda0").equals(day)&&Isekai.data(p).m_128469_("agenda1").equals(week)&&Isekai.data(p).m_128469_("agenda2").equals(month),"no contamination newer quest periods");
  req(Isekai.data(p).m_128469_("skyWeek").equals(sky),"no reset newer week");
  var support=new Isekai.Room(92,new Stage(BigInteger.valueOf(25),true,false),false);
  support.party.add(id);support.phase=support.plan.waves;support.seconds=60;support.finishers=1;
  var supportRun=new PactAscent.Run();supportRun.victory=true;supportRun.hits.add(id);PactAscent.runs.put(support,supportRun);
  PactReturn.logout(support,id,new PlayerEvent.PlayerLoggedOutEvent(p));
  PactEncounter.mailVictory(p,support);int parcels=Parcel.list(Isekai.data(p)).size();
  var before=Isekai.book(p).coin();PactCheckpoint.claim(p);
  req(Isekai.book(p).depth().intValue()==25&&Parcel.list(Isekai.data(p)).size()==parcels&&Isekai.book(p).coin().compareTo(before)>0,"support payout no first parcel");
  var train=new Isekai.Room(93,new Stage(BigInteger.valueOf(25),true,false),true);
  train.party.add(id);train.phase=train.plan.waves;train.seconds=60;
  var trainRun=new PactAscent.Run();trainRun.victory=true;trainRun.hits.add(id);PactAscent.runs.put(train,trainRun);
  PactReturn.logout(train,id,new PlayerEvent.PlayerLoggedOutEvent(p));PactEncounter.mailVictory(p,train);
  req(receipt.m_128461_("ticket").isEmpty(),"training no offline mail");
  // Malformed receipt is retained instead of dropping it silently or granting an unknown schema.
  receipt.m_128359_("ticket",UUID.randomUUID().toString());receipt.m_128359_("depth","26");
  receipt.m_128365_("victory315",new net.minecraft.nbt.CompoundTag());before=Isekai.book(p).coin();
  PactCheckpoint.claim(p);PactCheckpoint.claim(p);
  req(receipt.m_128451_("state315")==2&&!receipt.m_128461_("ticket").isEmpty()&&Isekai.book(p).coin().equals(before),"malformed receipt quarantined");
  Rift.runs.remove(r);PactReturn.away.remove(id);PactAscent.runs.remove(r);PactAscent.runs.remove(support);PactAscent.runs.remove(train);
  Pact.world(p).m_128473_(PactCheckpoint.owner(id));
  System.out.println("TOWER315 EDGE PASS");
 }
 static void mixedSquad(MinecraftServer server){
  var tower=Isekai.tower(server);var r=new Isekai.Room(94,new Stage(BigInteger.valueOf(25),true,false),false);
  r.phase=r.plan.waves;r.seconds=60;var run=new PactAscent.Run();run.victory=true;PactAscent.runs.put(r,run);
  var online=new ArrayList<ServerPlayer>();
  for(int i=0;i<5;i++){
   var p=player(server,tower,"SquadEdge"+i);var id=Isekai.id(p);
   // Only the first online member is progressing; the disconnected player is supporting.
   Isekai.book(p).save("floor",BigInteger.valueOf(i==0?24:25));Isekai.book(p).save("best",BigInteger.valueOf(i==0?24:25));Isekai.set(p,"inside",1);
   r.party.add(id);run.hits.add(id);
   if(i<4)online.add(p);else PactReturn.logout(r,id,new PlayerEvent.PlayerLoggedOutEvent(p));
  }
  PactVictory.teamBonus(r,online);
  req(r.finishers==5&&r.bonus&&PactVictory.bonus(false,r),"4 online + 1 offline support preserves qualifying squad bonus");
  var away=r.party.stream().filter(id->PactReturn.eligible(r,id)).findFirst().orElseThrow();
  PactEncounter.mailVictory(online.get(0),r);
  var receipt=Realm.child(Pact.world(online.get(0)),PactCheckpoint.owner(away));
  var ctx=receipt.m_128469_("victory315");
  req(ctx.m_128451_("finishers")==5&&ctx.m_128471_("bonus")&&!ctx.m_128471_("first"),"offline supporter receives squad context but not first clear");
  Pact.world(online.get(0)).m_128473_(PactCheckpoint.owner(away));PactReturn.away.remove(away);PactAscent.runs.remove(r);
  System.out.println("TOWER315 MIXED SQUAD PASS");
 }
 static void endless(){
  for(boolean risk:new boolean[]{false,true})for(boolean red:new boolean[]{false,true})for(int n=1;n<=5;n++){
   long prior=0;int phases=0;
   for(String depth:new String[]{"2495","2500","2505","3000","10000","100000","100000000","999999999999999999999999999995"}){
    var stage=new Stage(new BigInteger(depth),red,risk);
    Titan.Life life=new Titan.Life(stage,n);
    req(life.max>=prior&&life.phases>=phases,"nondecreasing "+depth+"/"+n);
    req(life.max>0&&life.max<=12_540_000_000L&&life.phases<=48,"bounded scale");
    long total=0;
    for(int phase=1;phase<=life.phases;phase++){
      life.lock=0;
      total+=life.take(Long.MAX_VALUE/2);
    }
    req(life.hp==0&&total==life.max,"phase conservation "+depth);
    req(Titan.bonus(life.base,3)>0,"counter bounded");
    prior=life.max;phases=life.phases;
    System.out.println("TOWER315_SCALE "+depth+" party="+n+" red="+red+" risk="+risk+" max="+life.max+" phases="+life.phases);
   }
  }
 }
 @SubscribeEvent public static void run(ServerStartedEvent e){
  try{offline(e.getServer());edges(e.getServer());mixedSquad(e.getServer());endless();System.out.println("TOWER315 PASS");}
  catch(Throwable t){t.printStackTrace();throw new RuntimeException(t);}
 }
}
