package vn.isekai;

import java.util.*;
import java.math.BigInteger;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import com.mojang.authlib.GameProfile;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.PlayerDataStorage;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class TowerIdentity0320ForgeCheck {
 static final UUID A=UUID.fromString("a3200000-0000-4000-8000-000000000001"), B=UUID.fromString("a3200000-0000-4000-8000-000000000002"), C=UUID.fromString("a3200000-0000-4000-8000-000000000003"), D=UUID.fromString("a3200000-0000-4000-8000-000000000004");
 static final UUID ID=UUID.fromString("a3200000-0000-4000-8000-000000000011"), OTHER=UUID.fromString("a3200000-0000-4000-8000-000000000012"), OFF=UUID.fromString("a3200000-0000-4000-8000-000000000013");
 static void req(boolean b,String m){if(!b)throw new AssertionError(m);}
 static void mark(String m){System.out.println("TOWER IDENTITY 0320 "+m);}
 static ServerPlayer p(MinecraftServer s,UUID id,String name){
  var p=new ServerPlayer(s,s.m_129783_(),new GameProfile(id,name)){
   @Override public void m_213846_(net.minecraft.network.chat.Component c){}
   @Override public void m_5661_(net.minecraft.network.chat.Component c,boolean overlay){}
   @Override public void m_9213_(Entity e){}
  };
  var wire=new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
   @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> p){}
   @Override public void m_243124_(net.minecraft.network.protocol.Packet<?> p,net.minecraft.network.PacketSendListener cb){}
  };p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(s,wire,p);p.m_143403_(GameType.SURVIVAL);return p;
 }
 static PlayerDataStorage storage(MinecraftServer s)throws Exception{
  var f=net.minecraft.server.players.PlayerList.class.getDeclaredField("f_11204_");f.setAccessible(true);return (PlayerDataStorage)f.get(s.m_6846_());
 }
 static void setScore(ServerPlayer p,String key,int n){var b=p.m_20194_().m_129896_();var obj=b.m_83477_("i2"+key);req(obj!=null,"objective "+key);b.m_83471_(Pact.name(p),obj).m_83402_(n);}
 static void fn(MinecraftServer s,ServerPlayer p,String f){s.m_129892_().m_230957_(s.m_129893_().m_81329_(p).m_81324_(),"function i2:"+f);}
 static CompoundTag ledger(ServerPlayer ref,UUID id){return Realm.child(Pact.world(ref),PactCheckpoint.owner(id));}
 static CompoundTag ticket(CompoundTag row,String t){
  if(t.equals(row.m_128461_("ticket")))return row;
  for(var n:row.m_128437_("queue0320",10))if(n instanceof CompoundTag c&&t.equals(c.m_128461_("ticket")))return c;
  return new CompoundTag();
 }
 static String earn(ServerPlayer ref,ServerPlayer b,ServerPlayer c,int floor,boolean checkpoint){
  var r=new Isekai.Room(191,new Stage(BigInteger.valueOf(floor),false,false),false);
  r.party.addAll(List.of(Isekai.id(ref),Isekai.id(b),Isekai.id(c)));
  r.phase=r.plan.waves-1;r.seconds=65;r.expected=r.dead=1;r.finishers=3;
  var run=new PactAscent.Run();run.hits.add(Isekai.id(b));run.hits.add(Isekai.id(c));run.victory=true;PactAscent.runs.put(r,run);
  for(var q:List.of(b,c)){
   UUID id=Isekai.id(q);var stats=new PactEncounter.Stats();stats.rescues=q==b?2:3;stats.given=11;run.stats.put(id,stats);
   PactReturn.away.put(id,new PactReturn.Seat(r,PactReturn.now()+300_000_000_000L,null,20,Pact.name(q),1,Integer.toString(floor),1,0));
   if(checkpoint){PactCheckpoint.save(ref,id,r,r.phase,1);req(PactCheckpoint.read(ref,id,r).m_128451_("round")==r.phase,"completed wave saved");}
  }
  r.phase=r.plan.waves;PactEncounter.mailVictory(ref,r);PactEncounter.mailVictory(ref,r);
  req(run.mailed,"eligible recipients acknowledged");
  for(var q:List.of(b,c)){
   var uid=Isekai.id(q);req(ticket(ledger(ref,uid),run.ticket).m_128441_("victory315"),"earned receipt retained "+uid);
   if(checkpoint)req(PactCheckpoint.read(ref,uid,r).m_128451_("round")==0,"ack before clear");
   PactReturn.away.remove(uid);
  }
  PactAscent.runs.remove(r);return run.ticket;
 }
 static void initialize(MinecraftServer s)throws Exception{
  var ref=p(s,A,"QA0320Ref");var b=p(s,B,"QA0320B");var c=p(s,C,"QA0320C");
  for(var q:List.of(b,c)){Isekai.book(q).save("floor",BigInteger.valueOf(504));Isekai.book(q).save("best",BigInteger.valueOf(504));Pact.set(q,"skyEpoch",2);Pact.world(q).m_128359_("g"+Isekai.id(q),"QA0320Guild");}
  var old=ledger(ref,B);old.m_128359_("ticket","old-quarantine");old.m_128359_("depth","500");old.m_128405_("state315",2);old.m_128359_("guild113","QA0320Guild");old.m_128365_("victory315",new CompoundTag());var prior=old.m_6426_();
  String t=earn(ref,b,c,505,true);
  req(old.m_128437_("queue0320",10).size()==1,"exact one queued after duplicate invocation");
  for(String k:prior.m_128431_())req(old.m_128423_(k).equals(prior.m_128423_(k)),"original quarantined payload unchanged "+k);
  var tb=ticket(old,t);req(tb.m_128469_("victory315").m_128451_("finishers")==3,"party context retained");
  PactCheckpoint.markGuild(ref,List.of(B,C),"not-this-ticket","QA0320Guild");
  req(tb.m_128461_("guild113").equals("QA0320Guild"),"wrong ticket cannot mark");
  var meta=Realm.child(Pact.world(ref),"qa0320");meta.m_128359_("ticket",t);meta.m_128365_("old",prior);meta.m_128365_("capture",tb.m_6426_());
  meta.m_128359_("coinB",Isekai.book(b).coin().toString());meta.m_128359_("coinC",Isekai.book(c).coin().toString());
  storage(s).m_78433_(b);storage(s).m_78433_(c);
  mark("QUEUE WRITE PASS");
  capacity(s,ref);mixedSquad(s);
 }
 static void capacity(MinecraftServer s,ServerPlayer ref){
  var blocked=p(s,D,"QA0320Blocked");var good=p(s,UUID.fromString("a3200000-0000-4000-8000-000000000005"),"QA0320Good");
  for(var q:List.of(blocked,good))Pact.world(q).m_128359_("g"+Isekai.id(q),"QA0320CapacityGuild");
  var row=ledger(ref,D);row.m_128359_("ticket","capacity-head");row.m_128405_("state315",2);
  var list=new ListTag();
  for(int i=0;i<64;i++){var tag=new CompoundTag();tag.m_128359_("ticket","capacity-"+i);tag.m_128405_("state315",2);list.add(tag);}
  row.m_128365_("queue0320",list);
  var r=new Isekai.Room(192,new Stage(BigInteger.valueOf(505),false,false),false);
  r.party.addAll(List.of(Isekai.id(ref),D,Isekai.id(good)));r.phase=r.plan.waves-1;r.seconds=65;r.expected=r.dead=1;r.finishers=3;
  var run=new PactAscent.Run();run.hits.add(D);run.hits.add(Isekai.id(good));run.victory=true;PactAscent.runs.put(r,run);
  for(var q:List.of(blocked,good)){var uid=Isekai.id(q);PactReturn.away.put(uid,new PactReturn.Seat(r,PactReturn.now()+300_000_000_000L,null,20,Pact.name(q),1,"505",1,0));PactCheckpoint.save(ref,uid,r,r.phase,1);}
  int wave=r.phase;r.phase=r.plan.waves;PactEncounter.mailVictory(ref,r);
  req(!run.mailed&&list.size()==64&&PactCheckpoint.read(ref,D,r).m_128451_("round")==wave,"full queue keeps blocked checkpoint and incomplete run");
  req(ticket(ledger(ref,Isekai.id(good)),run.ticket).m_128441_("victory315")&&PactCheckpoint.read(ref,Isekai.id(good),r).m_128451_("round")==0,"other recipient independently accepted and cleared");
  PactCheckpoint.markGuild(ref,List.of(D,Isekai.id(good)),run.ticket,"QA0320CapacityGuild");
  list.remove(0);PactReturn.away.remove(D);r.seconds=125;
  PactEncounter.mailVictory(ref,r);
  req(run.mailed&&list.size()==64&&PactCheckpoint.read(ref,D,r).m_128451_("round")==0,"retry exact pending ticket accepted before clear");
  req(ticket(row,run.ticket).m_128469_("victory315").m_128451_("seconds")==65,"blocked retry retains original earned time");
  req(ticket(row,run.ticket).m_128461_("guild113").isEmpty(),"same-ticket guild credit retained while blocked");
  req(ledger(ref,Isekai.id(good)).m_128437_("queue0320",10).isEmpty(),"previous ack not duplicated on partial retry");
  PactReturn.away.remove(Isekai.id(good));PactAscent.runs.remove(r);
  mark("QUEUE CAPACITY/PARTIAL/RETRY PASS");
 }
 static void mixedSquad(MinecraftServer s){
  var r=new Isekai.Room(193,new Stage(BigInteger.valueOf(25),false,false),false);
  r.phase=r.plan.waves;r.seconds=60;r.expected=r.dead=1;
  var run=new PactAscent.Run();run.victory=true;PactAscent.runs.put(r,run);
  var online=new ArrayList<ServerPlayer>();UUID offline=null;
  for(int i=0;i<5;i++){
   var q=p(s,UUID.nameUUIDFromBytes(("TOWER0320_SQUAD"+i).getBytes(java.nio.charset.StandardCharsets.UTF_8)),"QA0320Squad"+i);
   var uid=Isekai.id(q);r.party.add(uid);run.hits.add(uid);
   Isekai.book(q).save("floor",BigInteger.valueOf(i==0?24:25));Isekai.book(q).save("best",BigInteger.valueOf(i==0?24:25));
   if(i<4)online.add(q);else{offline=uid;PactReturn.away.put(uid,new PactReturn.Seat(r,PactReturn.now()+300_000_000_000L,null,20,Pact.name(q),1,"26",1,0));}
  }
  PactVictory.teamBonus(r,online);req(r.finishers==5&&r.bonus,"4 online + 1 eligible offline retains squad bonus");
  PactEncounter.mailVictory(online.get(0),r);
  var t=ticket(ledger(online.get(0),offline),run.ticket).m_128469_("victory315");
  req(r.finishers==5&&t.m_128451_("finishers")==5&&t.m_128471_("bonus")&&!t.m_128471_("first"),"mixed supporter gets exact squad context");
  PactReturn.away.remove(offline);PactAscent.runs.remove(r);
  mark("QUEUE 4+1 PASS");
 }
 static void redeem(MinecraftServer s)throws Exception{
  var ref=p(s,A,"QA0320Ref");var b=p(s,B,"QA0320B");var c=p(s,C,"QA0320C");
  req(storage(s).m_78435_(b)!=null&&storage(s).m_78435_(c)!=null,"saved players");
  var meta=Pact.world(ref).m_128469_("qa0320");var old=ledger(ref,B);String t=meta.m_128461_("ticket");
  req(ticket(old,t).equals(meta.m_128469_("capture")),"native restart exact victory context");
  var prior=meta.m_128469_("old");for(String k:prior.m_128431_())req(old.m_128423_(k).equals(prior.m_128423_(k)),"native restart old context");
  PactCheckpoint.claim(b);
  req(Isekai.book(b).depth().intValue()==505&&Isekai.book(b).coin().compareTo(new BigInteger(meta.m_128461_("coinB")))>0,"quarantine doesn't block new claim");
  req(Pact.group(b,true).m_128451_("stars010")==1,"first guild boss credited once");
  req(ticket(ledger(ref,C),t).m_128461_("guild113").isEmpty(),"exact ticket marked on second recipient");
  req(old.m_128461_("guild113").equals("QA0320Guild"),"quarantine guild payload intact");
  PactCheckpoint.claim(c);
  req(Isekai.book(c).depth().intValue()==505&&Isekai.book(c).coin().compareTo(new BigInteger(meta.m_128461_("coinC")))>0,"second recipient earned separately");
  req(Pact.group(c,true).m_128451_("stars010")==1,"same ticket guild not double credited");
  req(Pact.n(b,"rescues34")==2&&Pact.n(c,"rescues34")==3,"captured contribution counters exactly once");
  var cb=Isekai.book(b).coin();var cc=Isekai.book(c).coin();PactCheckpoint.claim(b);PactCheckpoint.claim(c);
  req(cb.equals(Isekai.book(b).coin())&&cc.equals(Isekai.book(c).coin()),"replay no duplicate");
  meta.m_128359_("coinB",cb.toString());meta.m_128359_("coinC",cc.toString());
  storage(s).m_78433_(b);storage(s).m_78433_(c);
  mark("QUEUE READ PASS");
 }
 static void seal(MinecraftServer s)throws Exception{
  var ref=p(s,A,"QA0320Ref");var b=p(s,B,"QA0320B");var c=p(s,C,"QA0320C");
  req(storage(s).m_78435_(b)!=null&&storage(s).m_78435_(c)!=null,"saved players");
  var meta=Pact.world(ref).m_128469_("qa0320");PactCheckpoint.claim(b);PactCheckpoint.claim(c);
  req(Isekai.book(b).coin().toString().equals(meta.m_128461_("coinB"))&&Isekai.book(c).coin().toString().equals(meta.m_128461_("coinC")),"disk replay blocked");
  req(Pact.n(b,"rescues34")==2&&Pact.n(c,"rescues34")==3&&Pact.group(b,true).m_128451_("stars010")==1,"disk counter/guild replay exact");
  req(ledger(ref,B).m_128451_("state315")==2&&ledger(ref,B).m_128461_("ticket").equals("old-quarantine"),"quarantine durable after valid queue paid");
  mark("QUEUE SEAL PASS");
 }
 static void login(ServerPlayer p){Pact.login6(new PlayerEvent.PlayerLoggedInEvent(p));}
 static void identity(MinecraftServer s)throws Exception{
  req(s.m_129797_(),"online-mode fixture");
  s.m_129892_().m_230957_(s.m_129893_(),"function i2:load");
  // Count actual published objective rows at runtime, not a text-only regex.
  try{
   Class<?> c=Class.forName("vn.isekai.PactLegacyIdentity");var field=c.getDeclaredField("KEYS");field.setAccessible(true);
   @SuppressWarnings("unchecked") var keys=(List<String>)field.get(null);var unique=new HashSet<>(keys);
   req(keys.size()==216&&unique.size()==216,"exact 216 allowlisted persistent objectives");
   var actualQueues=new HashSet<String>();for(var o:s.m_129896_().m_83466_())if(o.m_83320_().startsWith("i2q"))actualQueues.add(o.m_83320_().substring(2));
   req(actualQueues.size()==184&&actualQueues.stream().allMatch(unique::contains)&&unique.stream().filter(k->k.startsWith("q")).count()==184,"every actual paid queue exactly once");
   for(String key:keys){var obj=s.m_129896_().m_83477_("i2"+key);req(obj!=null&&obj.m_83321_().m_83620_().equals("dummy"),"actual dummy criterion "+key);}
   mark("IDENTITY ALLOWLIST 216/184 PASS");
  }catch(ClassNotFoundException ignored){} // Same regression probe compiles against the public RED jar.
  var old=p(s,ID,"QAFormer0320");var renamed=p(s,ID,"QARename0320");
  Isekai.book(old).save("floor",BigInteger.valueOf(86));Isekai.book(old).save("coin",BigInteger.valueOf(1234));
  setScore(old,"coin",321);setScore(old,"held",17);setScore(old,"rng",99);setScore(old,"kills",9);fn(s,old,"post/blade7_3");
  req(PactStore.buy(old,0,1)==1,"paid purchase");
  login(old);
  var expected=Map.of("coin",321,"held",17,"pending",2,"qshop0",1,"qblade7_3",1);
  var original=new HashMap<String,Integer>();for(var kv:expected.entrySet()){int value=PactStatus.personal(old,kv.getKey());req(value==kv.getValue(),"actual pre-move legacy value "+kv.getKey());original.put(kv.getKey(),value);}
  // Model the actual old-schema reciprocal mapping, without a new auth marker.
  Pact.world(old).m_128469_("legacyNameAuth0320").m_128473_(Pact.uuid(old));storage(s).m_78433_(old);
  req(storage(s).m_78435_(renamed)!=null,"same UUID playerdata");login(renamed);
  req(Isekai.book(renamed).depth().intValue()==86&&Isekai.book(renamed).coin().intValue()==1216,"modern wallet floor unchanged");
  for(var kv:original.entrySet()){
   req(PactStatus.personal(renamed,kv.getKey())==kv.getValue(),"legacy value migrated "+kv.getKey());
   req(PactStatus.personal(old,kv.getKey())==0,"old legacy value removed "+kv.getKey());
  }
  req(PactStatus.personal(old,"rng")==99&&PactStatus.personal(old,"kills")==9&&PactStatus.personal(renamed,"rng")==0,"transient/stat criteria untouched");
  login(renamed);req(PactStatus.personal(renamed,"coin")==321,"repeat login idempotent");storage(s).m_78433_(renamed);
  var collision=p(s,OTHER,"QAConflict0320");var dest=p(s,OTHER,"QAConflictNew");setScore(collision,"coin",61);setScore(collision,"qshop0",2);login(collision);setScore(dest,"coin",64);login(dest);
  req(PactStatus.personal(collision,"coin")==61&&PactStatus.personal(dest,"coin")==64&&PactStatus.personal(collision,"qshop0")==2&&PactStatus.personal(dest,"qshop0")==0,"whole move blocked on collision");
  var third=p(s,OTHER,"QAConflictThird");login(third);
  req(PactStatus.personal(collision,"coin")==61&&PactStatus.personal(dest,"coin")==64&&PactStatus.personal(third,"coin")==0,"unresolved destination cannot become a trusted source after another rename");
  var off=p(s,OFF,"QAOfflineOld");var offNew=p(s,OFF,"QAOfflineNew");setScore(off,"coin",72);login(off);
  s.m_129985_(false);try{req(!s.m_129797_(),"offline fixture");login(offNew);req(PactStatus.personal(off,"coin")==72&&PactStatus.personal(offNew,"coin")==0,"offline denied");}finally{s.m_129985_(true);}
  var shared=p(s,UUID.fromString("a3200000-0000-4000-8000-000000000014"),"QASharedOld");
  var intruder=p(s,UUID.fromString("a3200000-0000-4000-8000-000000000015"),"QASharedOld");
  var sharedNew=p(s,Isekai.id(shared),"QASharedNew");
  setScore(shared,"coin",92);login(shared);login(intruder);login(sharedNew);
  req(PactStatus.personal(shared,"coin")==92&&PactStatus.personal(sharedNew,"coin")==0,"distinct UUID reused name not merged");
  UUID aliasId=UUID.fromString("a3200000-0000-4000-8000-000000000016");var aliasOld=p(s,aliasId,"QAAlreadyOld");var aliasNow=p(s,aliasId,"QAAlreadyNew");
  setScore(aliasOld,"coin",44);var w=Pact.world(aliasNow);
  w.m_128359_("user"+aliasId,"QAAlreadyNew");w.m_128359_("idqaalreadynew",aliasId.toString());w.m_128359_("idqaalreadyold",aliasId.toString());
  login(aliasNow);
  req(PactStatus.personal(aliasOld,"coin")==44&&PactStatus.personal(aliasNow,"coin")==0&&w.m_128469_("legacyNameReview0320").m_128441_(aliasId.toString()),"already-renamed legacy alias reported, never guessed");
  mark("IDENTITY WRITE PASS");
 }
 @SubscribeEvent public static void started(ServerStartedEvent e){
  String mode=System.getenv("ISEKAI_TOWER0320");if(mode==null)mode=System.getenv("ISEKAI_TEST_RESTART");
  if(!List.of("write","read","seal").contains(mode==null?"":mode))return;
  try{var s=e.getServer();
   if(mode.equals("write")){
    Throwable fail=null;try{initialize(s);}catch(Throwable t){t.printStackTrace();fail=t;mark("QUEUE FAIL "+t);}
    try{identity(s);}catch(Throwable t){t.printStackTrace();fail=t;mark("IDENTITY FAIL "+t);}
    if(fail!=null)throw fail;
   }else if(mode.equals("read")){
    redeem(s);var r=p(s,ID,"QARename0320");req(storage(s).m_78435_(r)!=null,"identity disk player");login(r);
    // Full integrated Upgrade222 later starts and settles an auction; the
    // native TowerDeath.settle() may return the unmatched held 17 to coin
    // before the first stop. Assert conservation and exact queue rows,
    // not a pre-tick split that is valid only in the standalone probe.
    int coin=PactStatus.personal(r,"coin"),held=PactStatus.personal(r,"held");
    req((coin==321&&held==17||coin==338&&held==0)&&PactStatus.personal(r,"qshop0")==1&&PactStatus.personal(r,"qblade7_3")==1&&PactStatus.personal(r,"pending")==2,"identity native restart conservation and queue");
    var former=p(s,ID,"QAFormer0320");
    for(String key:List.of("coin","held","qshop0","qblade7_3","pending"))req(PactStatus.personal(former,key)==0,"old holder cleared after native restart "+key);
    req(PactStatus.personal(former,"rng")==99&&PactStatus.personal(former,"kills")==9,"excluded old rows stay unchanged after native restart");
    login(r);req(PactStatus.personal(r,"coin")==coin&&PactStatus.personal(r,"held")==held&&PactStatus.personal(r,"qshop0")==1&&PactStatus.personal(r,"qblade7_3")==1&&PactStatus.personal(r,"pending")==2,"identity native restart idempotence");
    mark("IDENTITY READ CONSERVATION coin="+coin+" held="+held);mark("IDENTITY READ PASS");
   }
   else if(mode.equals("seal"))seal(s);
   mark("PASS "+mode);
  }catch(Throwable t){t.printStackTrace();mark("FAIL "+mode+" "+t);}
 }
}
