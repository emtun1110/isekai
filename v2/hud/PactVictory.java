package vn.isekai;

import java.math.BigInteger;
import java.time.*;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import vn.isekai.Isekai.Room;

/** Durable, earned victory context, replayed through the same payout as an online clear. */
final class PactVictory {
 record Claim(ServerPlayer player,Room room,CompoundTag tag){}
 static final ThreadLocal<Claim> active=new ThreadLocal<>();
 static final ZoneId VN=ZoneOffset.ofHours(7);
 static void leave(Isekai game,ServerPlayer p){if(active.get()==null)game.leave(p);}
 static boolean advance(Journey j,BigInteger depth){
  var c=active.get();
  return (c==null||c.tag.m_128471_("first"))&&j.advance(depth);
 }
 static boolean valid(ServerPlayer p){return active.get()!=null&&active.get().player==p||Guild.valid(p);}
 static LocalDate date(ZoneId zone){
  var c=active.get();return c==null?LocalDate.now(zone):LocalDate.ofEpochDay(c.tag.m_128451_("day"));
 }
 static int elapsed(Room r,int normal){
  var c=active.get();return c!=null&&c.room==r?c.tag.m_128451_("elapsed"):normal;
 }
 static int season(int normal){
  var c=active.get();return c==null?normal:c.tag.m_128451_("sagaSeason");
 }
 static float health(ServerPlayer p){
  var c=active.get();return c!=null&&c.player==p?(float)(c.tag.m_128459_("health")*p.m_21233_()):p.m_21223_();
 }
 static int finishers(int online,Room r){
  if(r.training)return online;
  var run=PactAscent.runs.get(r);
  if(run==null)return online;
  int offline=(int)r.party.stream().filter(id->run.contributed(id)&&PactReturn.eligible(r,id)).count();
  return Math.min(5,online+offline);
 }
 static boolean bonus(boolean ordinary,Room r){
  if(ordinary||r.training||r.finishers!=5)return ordinary;
  if(r.bonus)return true;
  var run=PactAscent.runs.get(r);
  return run!=null&&r.party.stream().anyMatch(id->{
   var seat=PactReturn.away.get(id);
   return run.contributed(id)&&PactReturn.eligible(r,id)&&seat!=null&&seat.next().equals(r.plan.depth.toString());
  });
 }
 static void teamBonus(Room r,List<ServerPlayer> team){
  if(r.training)return;
  var run=PactAscent.runs.get(r);
  if(run==null)return;
  int online=(int)team.stream().filter(p->run.contributed(Isekai.id(p))).count();
  r.finishers=finishers(online,r);
  r.bonus=bonus(r.finishers==5&&team.stream().anyMatch(p->run.contributed(Isekai.id(p))&&Isekai.book(p).next().equals(r.plan.depth)),r);
 }
 static void parcels(CompoundTag dest,Stage stage){
  var c=active.get();
  if(c==null||!c.tag.m_128441_("loot")){Stage.award(dest,stage);return;}
  var loot=c.tag.m_128469_("loot");
  var list=Parcel.list(dest);
  for(var entry:Parcel.list(loot))list.add(entry.m_6426_());
  dest.m_128365_(Parcel.KEY,list);dest.m_128405_(TowerKit.BAG,loot.m_128451_(TowerKit.BAG));
 }
 // Don't attribute an earned old event to already advanced daily/weekly/monthly pages.
 static boolean task(Agenda.Page page,int type,int amount,String value){
  var c=active.get();
  if(c!=null){
   int[] dates=Agenda.dates(LocalDate.ofEpochDay(c.tag.m_128451_("day")));
   if(page.date>dates[page.p])return false;
   if(page.p<2&&Isekai.data(c.player).m_128469_("agenda1").m_128451_("date")>dates[1])return false;
  }
  return page.hit(type,amount,value);
 }
 static CompoundTag week(CompoundTag root,int week){
  var old=root.m_128469_("skyWeek");
  if(active.get()!=null&&old.m_128451_("w")>week){
   // Historical weekly state was already replaced: don't unlock new-period or duplicate weekly bonuses.
   var temp=new CompoundTag();temp.m_128405_("azRisk",1);temp.m_128405_("azOath",1);return temp;
  }
  return Season.progress(root,week);
 }
 static void villageTask(ServerPlayer p,int task){
  if(active.get()==null||Isekai.val(p,"v7fest")<=Village.wk()){Village.task(p,task);return;}
  // Retain the non-periodic village stories without rewinding the festival.
  for(int i=0;i<3;i++){
   int step=Isekai.val(p,"v7tale"+i);
   if(step>=0&&step<3&&Village.STEP[i][step]==task&&Isekai.val(p,"v7need"+i)<Village.NEED[i][step])Realm.add(p,"v7need"+i,1);
  }
 }
 static boolean treasure(Room r,UUID id){
  var run=PactAscent.runs.get(r);
  return run!=null&&TowerSpecialReward.eligible(r.training,run.contributed(id),run.sky.earnedTreasure(id),true);
 }
 static void specialReward(ServerPlayer p,Room r){
  if(treasure(r,Isekai.id(p)))specialReward(p,r.plan);
 }
 private static void specialReward(ServerPlayer p,Stage stage){
  PactTreasure.earned(p,TowerSpecialReward.source(stage.depth),TowerSpecialReward.key(stage.n));
 }
 static boolean validContext(CompoundTag t,Stage stage){
  int day=t.m_128451_("day");
  if(t.m_128451_("schema")!=1||day<=0||day>LocalDate.now(VN).toEpochDay()||t.m_128451_("finishers")<0||t.m_128451_("finishers")>5||t.m_128451_("size")<1||t.m_128451_("size")>5||!Double.isFinite(t.m_128459_("health")))return false;
  if(t.m_128441_("atlas")&&!Atlas.valid(t.m_128451_("atlas")))return false;
  if(t.m_128451_("side")<0||t.m_128451_("side")>=Myth.SIDE.length)return false;
  if(t.m_128441_("loot")){
   int count=Parcel.list(t.m_128469_("loot")).size();if(!stage.boss||count<1||count>2)return false;
  }
  for(String id:t.m_128469_("guilds").m_128431_())try{UUID.fromString(id);}catch(IllegalArgumentException bad){return false;}
  return true;
 }
 static void routes(ServerPlayer p,Room r){
  var c=active.get();
  if(c==null){Routes.finish(p,r);return;}
  var t=c.tag;
  if(!t.m_128441_("routeSeason"))return;
  // A previous-season raid that finishes in the current season still earns
  // current base leaderboard points, but not the expired seasonal objective.
  // Only reconstructing a raid (see payout) proves the earned season is live.
  int earned=t.m_128451_("routeEarnedSeason");
  var realm=Realm.of(p);
  boolean live=Routes.raids.containsKey(r)&&Realm.get(realm.root.m_128469_("rank"),"season")<=earned;
  if(live&&t.m_128451_("routeSeason")==earned){
   Routes.finish(p,r);return;
  }
  // The leaderboard may have rolled over. Pay historical personal prizes
  // from captured eligibility/score without resetting today's shared board.
  var j=Isekai.book(p);
  if(!r.plan.boss||!j.depth().equals(r.plan.depth)||j.read("v7highest").compareTo(r.plan.depth)>=0)return;
  j.save("v7highest",r.plan.depth);
  int n=10+Math.min(10,r.plan.n/50)+(r.plan.risk?4:0),dust=0;
  if(t.m_128451_("routeSeason")==earned&&Routes.meets(Math.floorMod(earned,4),new int[]{t.m_128451_("rp0"),t.m_128451_("rp1")},t.m_128451_("routeTime"),(float)t.m_128459_("health"))){n+=5;dust+=2;}
  if(r.plan.late&&r.plan.risk&&r.plan.local%25==0){n+=10;dust+=5;Routes.unlock(p,9);}
  if(t.m_128471_("paired")&&t.m_128451_("routeSuccess")>=2&&t.m_128471_("linked")&&r.finishers>=2){n+=6;dust+=4;Routes.unlock(p,8);}
  int prior=t.m_128451_("routePrior"),after=Constellation.addCap(prior,n);
  if(live){
   var solo=Realm.child(Routes.board(realm),"solo");
   String uid=Realm.uid(p);
   prior=Realm.get(solo.m_128469_(uid),"score");
   Routes.post(solo,uid,Realm.name(p),n);
   after=Realm.get(solo.m_128469_(uid),"score");
   realm.m_77762_();
  }
  for(int threshold:new int[]{50,150,350,700})if(prior<threshold&&after>=threshold){
   Constellation.grant(p,1);dust+=5;if(threshold==50)Routes.unlock(p,7);if(threshold==700)Routes.unlock(p,12);
  }
  Dawn.give(p,dust);
  Dawn.record(p,live?"Mùa • "+after+" điểm • +"+dust+" mảnh":"Mùa đã qua • +"+dust+" mảnh");
  if(live)Isekai.bar(p,"§b"+Routes.badge(p)+" • Mùa +"+n+" điểm • +"+dust+" mảnh");
 }
 static CompoundTag capture(ServerPlayer ref,UUID id,Room r){
  CompoundTag t=new CompoundTag();
  var seat=PactReturn.away.get(id);
  t.m_128405_("schema",1);
  t.m_128405_("day",(int)LocalDate.now(VN).toEpochDay());
  t.m_128405_("sagaSeason",PactSaga.season());
  t.m_128379_("first",seat==null||seat.next().isEmpty()||seat.next().equals(r.plan.depth.toString()));
  t.m_128347_("health",seat==null?1:seat.ratio());
  t.m_128379_("specialTreasure330",t.m_128471_("first")&&treasure(r,id));
  if(r.plan.boss&&t.m_128471_("first")&&seat!=null&&!seat.next().isEmpty()){
   var loot=new CompoundTag();loot.m_128405_(TowerKit.BAG,seat.bag());
   Stage.award(loot,r.plan);t.m_128365_("loot",loot);
  }
  t.m_128405_("seconds",r.seconds);
  t.m_128405_("elapsed",PactAscent.elapsed(r));
  t.m_128405_("phase",r.phase);
  t.m_128405_("finishers",r.finishers);
  t.m_128405_("size",PactFrontier.startingSize(r));
  t.m_128379_("bonus",r.bonus);
  t.m_128379_("solo",r.solo);
  t.m_128379_("attuned",r.eclipse.attuned.contains(id));
  var atlas=r.spire.runs.get(id);
  if(atlas!=null){
   t.m_128405_("atlas",atlas.map);t.m_128405_("hits",atlas.hits);t.m_128379_("cast",atlas.cast);
   t.m_128405_("bossTime",r.spire.bossTime);t.m_128379_("broken",r.spire.everBroken);
  }
  var raid=Routes.raids.get(r);
  if(raid!=null&&raid.start.contains(id)){
   t.m_128405_("routeSeason",raid.season);
   int earnedSeason=Routes.season();t.m_128405_("routeEarnedSeason",earnedSeason);
   var board=Realm.of(ref).root.m_128469_("rank");
   int prior=Realm.get(board,"season")==earnedSeason?Realm.get(board.m_128469_("solo").m_128469_(id.toString()),"score"):0;
   t.m_128405_("routePrior",prior);t.m_128405_("routeTime",raid.seconds);
   t.m_128405_("routeSuccess",raid.success);t.m_128379_("paired",raid.paired);
   t.m_128379_("linked",raid.linked.contains(id));
   int[] points=raid.stats.getOrDefault(id,new int[2]);t.m_128405_("rp0",points[0]);t.m_128405_("rp1",points[1]);
  }
  var rift=Rift.runs.get(r);
  if(rift!=null){
   t.m_128379_("rift",true);t.m_128379_("soloStart",rift.soloStart);
   t.m_128405_("path",rift.paths.getOrDefault(id,0));t.m_128405_("stamps",rift.stamps.getOrDefault(id,0));
   t.m_128405_("safe",rift.safeCount.getOrDefault(id,0));t.m_128405_("bells",rift.bells.getOrDefault(id,0));
  }
  var cast=Combat.casts.get(r);
  if(cast!=null){
   t.m_128379_("success",cast.success.contains(id));t.m_128379_("wayDone",cast.wayDone.contains(id));
   t.m_128405_("dodges",cast.dodges.getOrDefault(id,0));t.m_128405_("side",cast.side);
   t.m_128405_("route",cast.route.getOrDefault(id,0));
   var guilds=new CompoundTag();cast.guilds.forEach((u,g)->guilds.m_128359_(u.toString(),g));t.m_128365_("guilds",guilds);
  }
  var a=PactAscent.runs.get(r);var stats=a==null?null:a.stats.get(id);
  if(stats!=null){t.m_128405_("falls",stats.falls);t.m_128405_("rescues",stats.rescues);t.m_128347_("given",stats.given);}
  return t;
 }
 static boolean payout(ServerPlayer p,Stage stage,CompoundTag receipt,CompoundTag t){
  UUID id=Isekai.id(p);
  var game=(Isekai)net.minecraftforge.fml.ModList.get().getModContainerById("isekai").orElseThrow().getMod();
  Room r=new Room(0,stage,false);
  r.party.add(id);r.finishers=t.m_128451_("finishers");r.seconds=t.m_128451_("seconds");
  r.phase=t.m_128451_("phase");r.solo=t.m_128471_("solo");r.bonus=t.m_128471_("bonus");
  if(t.m_128471_("attuned"))r.eclipse.attuned.add(id);
  if(t.m_128441_("atlas")){
   var a=new Atlas.Run(t.m_128451_("atlas"));a.hits=t.m_128451_("hits");a.cast=t.m_128471_("cast");
   r.spire.runs.put(id,a);r.spire.bossTime=t.m_128451_("bossTime");r.spire.everBroken=t.m_128471_("broken");
  }
  // Do not rewind the shared seasonal leaderboard for an old receipt.
  if(t.m_128441_("routeSeason")&&Routes.season()==t.m_128451_("routeEarnedSeason")){
   var raid=new Routes.Raid(r);raid.seconds=t.m_128451_("routeTime");raid.success=t.m_128451_("routeSuccess");
   raid.paired=t.m_128471_("paired");raid.scored=true;if(t.m_128471_("linked"))raid.linked.add(id);
   raid.stats.put(id,new int[]{t.m_128451_("rp0"),t.m_128451_("rp1")});Routes.raids.put(r,raid);
  }
  if(t.m_128471_("rift")||t.m_128451_("path")>0){
   var run=new Rift.Run();run.soloStart=t.m_128471_("soloStart");if(t.m_128451_("path")>0)run.paths.put(id,t.m_128451_("path"));run.stamps.put(id,t.m_128451_("stamps"));
   run.safeCount.put(id,t.m_128451_("safe"));run.bells.put(id,t.m_128451_("bells"));Rift.runs.put(r,run);
  }
  var cast=new Combat.Cast();cast.side=t.m_128451_("side");
  if(t.m_128471_("success"))cast.success.add(id);if(t.m_128471_("wayDone"))cast.wayDone.add(id);
  cast.dodges.put(id,t.m_128451_("dodges"));cast.route.put(id,t.m_128451_("route"));
  var guilds=t.m_128469_("guilds");
  for(String u:guilds.m_128431_())cast.guilds.put(UUID.fromString(u),guilds.m_128461_(u));
  Combat.casts.put(r,cast);
  boolean next=t.m_128471_("first")&&Isekai.book(p).next().equals(stage.depth);
  active.set(new Claim(p,r,t));
  try{
   game.win(p,r);
   boolean earned=PactFrontier.award(p,stage,t.m_128451_("size")>1,receipt.m_128451_("special012"));
   if(earned&&next&&t.m_128471_("specialTreasure330"))specialReward(p,stage);
   if(stage.boss){
    PactAwake.loot(p,stage);PactPantheon.defeat(p,stage);
    PactEncounter.earnedRecords(p,r,t.m_128451_("size"),t.m_128451_("falls"),t.m_128451_("rescues"),t.m_128459_("given"));
   }
   return earned&&next;
  }finally{
   active.remove();Routes.raids.remove(r);Rift.runs.remove(r);Rift.paid.remove(r);Combat.casts.remove(r);
  }
 }
}
