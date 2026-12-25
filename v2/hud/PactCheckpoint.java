package vn.isekai;

import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import vn.isekai.Isekai.Room;

// The world owns the record, including while its owner is disconnected.
final class PactCheckpoint {
 static String key(Room r){return PactAscent.key(r)+(r.solo?"/solo":"/team");}
 static String owner(UUID id){return "ascent34/"+id;}
 static int minute(){return (int)(System.currentTimeMillis()/60000L);}
 static boolean expired(int stamp,int now){return stamp>0&&now-stamp>=72*60;}
 static CompoundTag read(ServerPlayer p,UUID id,Room r){
  var t=Pact.db(p).root.m_128469_(owner(id)).m_128469_(key(r));
  if(r.plan.n>500&&expired(t.m_128451_("minute"),minute()))return new CompoundTag();
  return t;
 }
 static CompoundTag write(ServerPlayer p,UUID id,Room r){
  return Realm.child(Realm.child(Pact.world(p),owner(id)),key(r));
 }
 // Save every completed wave. Boss phases are not durable checkpoints.
 static boolean anchor(int floor,int round,int waves,boolean boss){return round>0&&round<waves;}
 static String expires(ServerPlayer p,Room r){
  int stamp=read(p,Isekai.id(p),r).m_128451_("minute");
  if(r.plan.n<=500||stamp<=0)return "";
  int mins=Math.max(0,stamp+4320-minute());
  return " • Còn "+mins/60+" giờ "+mins%60+" phút";
 }
 static void restore(ServerPlayer p,Room r,PactAscent.Run a,int round){
  if(r.training)return;
  UUID id=Isekai.id(p);
  var t=read(p,id,r);
  if(t.m_128451_("round")!=round)return;
  if(r.plan.n<=500){
   if(t.m_128471_("specialTreasure330"))a.sky.restoreTreasure(id);
   restoreStats(p,r,t);
   a.activeCheckpoints.add(id);
   // Only an explicitly credited checkpoint can restore participation.
   if(t.m_128451_("fought")==1)a.earlier.add(id);
   return;
  }
  var map=PactFrontier.map(r);
  if(!Long.toString(map.seed).equals(t.m_128461_("seed"))||map.kind!=t.m_128451_("kind"))return;
  if(t.m_128471_("specialTreasure330"))a.sky.restoreTreasure(id);
  a.activeCheckpoints.add(id);
  int gift=t.m_128451_("gift");
  if(gift>=1&&gift<=3){
   a.blessing.dealt.add(id);
   if(gift!=PactRest.HEAL)a.blessing.active.put(id,gift);
  }
  a.sky.restore(id,t.m_128451_("skyPerk"));
  if(t.m_128451_("visited")==1)map.visited.add(id);
  if(t.m_128451_("fought")==1)a.earlier.add(id);
  restoreStats(p,r,t);
 }
 static void restoreStats(ServerPlayer p,Room r,CompoundTag t){
  var stats=PactEncounter.stats(r,p);
  stats.given=Math.max(0,t.m_128459_("given"));
  stats.healed=Math.max(0,t.m_128459_("healed"));
  stats.taken=Math.max(0,t.m_128459_("taken"));
  stats.damage=Math.max(0,t.m_128454_("damage"));
  stats.falls=Math.max(0,t.m_128451_("falls"));
  stats.rescues=Math.max(0,t.m_128451_("rescues"));
  stats.ready=p.m_20194_().m_129921_()+Math.min(400,Math.max(0,t.m_128451_("cooldown")));
 }
 static int value(ServerPlayer p,Room r,String field){
  if(r.training)return 0;
  var t=read(p,Isekai.id(p),r);
  if(t.m_128441_("round"))return t.m_128451_(field);
  boolean boss=field.equals("phase");
  return PactAscent.key(r).equals(Pact.d(p).m_128461_(boss?"boss330":"floor320"))?
    Pact.n(p,field+(boss?"330":"320")):0;
 }
 // Old records may contain a partially fought boss or wave. Keep only the
 // completed-wave number; old elapsed values include an unfinished attempt.
 static void clearAttempt(CompoundTag t){
  for(String k:new String[]{"bossRun","bossParty","bossTeam","bossPhase","bossHP","bossMax","turn","mode","warning","resolved"})
   t.m_128473_(k);
  t.m_128405_("phase",1);
 }
 static void migrate(ServerPlayer p,Room r){
  if(r.training)return;
  String k=PactAscent.key(r);
  boolean wave=k.equals(Pact.d(p).m_128461_("floor320"));
  boolean boss=k.equals(Pact.d(p).m_128461_("boss330"));
  var old=read(p,Isekai.id(p),r);
  if(!wave&&!boss&&!old.m_128441_("round"))return;
  int round=PactAscent.saved(p,r);
  if(round>0||old.m_128441_("round")){
   var t=write(p,Isekai.id(p),r);
   t.m_128405_("round",round);
   if(!t.m_128471_("retryV2"))t.m_128405_("elapsed",0);
   clearAttempt(t);t.m_128379_("retryV2",true);
  }
  if(wave)Pact.d(p).m_128473_("floor320");
  if(boss)Pact.d(p).m_128473_("boss330");
 }
 static boolean timer(CompoundTag t,Room r,int phase){return false;}
 static boolean rescueState(CompoundTag t,PactEncounter.Stats s,int now){
  if(s==null)return false;
  int cooldown=Math.max(0,s.ready-now);
  boolean changed=t.m_128459_("given")!=s.given||t.m_128459_("healed")!=s.healed||
   t.m_128454_("damage")!=s.damage||t.m_128459_("taken")!=s.taken;
  if(changed){
   t.m_128347_("given",s.given);t.m_128347_("healed",s.healed);
   t.m_128356_("damage",s.damage);t.m_128347_("taken",s.taken);
  }
  if(!changed&&t.m_128451_("falls")==s.falls&&t.m_128451_("rescues")==s.rescues&&t.m_128451_("cooldown")==cooldown)return false;
  t.m_128405_("falls",s.falls);
  t.m_128405_("rescues",s.rescues);
  t.m_128405_("cooldown",cooldown);
  return true;
 }
 static String roster(Room r){
  return String.join(",",r.party.stream().map(UUID::toString).sorted().toList());
 }
 // Kept for old probe API. Persisting HP is deliberately forbidden.
 static void snapshot(CompoundTag t,Room r,Titan.Life life,int phase){clearAttempt(t);}
 static long resumeHp(CompoundTag t,Titan.Life life){return life.max;}
 static void clock(ServerPlayer ref,Room r,boolean flush){
  // The live Room object holds partial progress during an ordinary reconnect.
  // Never write the failed/in-progress wave to the durable checkpoint.
 }
 static void save(ServerPlayer ref,UUID id,Room r,int round,int phase){
  if(r.training)return;
  var old=read(ref,id,r);
  if(round<=old.m_128451_("round")||round<=0||round>=r.plan.waves)return;
  if(r.plan.n>500&&!old.m_128441_("round"))clear(ref,id,r);
  var t=write(ref,id,r);
  t.m_128405_("layoutVersion",TowerLayout.VERSION);
  t.m_128359_("layoutSeed",Long.toString(PactFrontier.map(r).seed));
  t.m_128405_("layoutFloor",r.plan.n);
  var run=PactAscent.runs.get(r);
  if(run!=null){
   run.activeCheckpoints.add(id);
   if(run.sky.earnedTreasure(id))t.m_128379_("specialTreasure330",true);
   rescueState(t,run.stats.get(id),ref.m_20194_().m_129921_());
  }
  if(r.plan.n<=500&&run!=null&&run.contributed(id))t.m_128405_("fought",1);
  if(r.plan.n>500){
   t.m_128405_("minute",minute());
   var a=PactAscent.runs.get(r);
   var m=PactFrontier.map(r);
   t.m_128359_("seed",Long.toString(m.seed));
   t.m_128405_("kind",m.kind);
   t.m_128405_("visited",m.visited.contains(id)?1:0);
   if(a!=null){
    t.m_128405_("gift",a.blessing.current(id));
    t.m_128405_("skyPerk",a.sky.perks.getOrDefault(id,0));
    t.m_128405_("fought",a.contributed(id)?1:0);
    t.m_128359_("fighters",String.join(",",r.party.stream().filter(a::contributed).map(UUID::toString).toList()));


   }
  }
  t.m_128405_("round",Math.max(round,t.m_128451_("round")));
  clearAttempt(t);t.m_128379_("retryV2",true);
  t.m_128405_("elapsed",Math.min(1000000,Math.max(0,PactAscent.elapsed(r)-30)));
 }
 static void clear(ServerPlayer ref,UUID id,Room r){
  Realm.child(Pact.world(ref),owner(id)).m_128473_(key(r));
 }
 // Retain the original single receipt exactly where it was stored in 0.3.19.
 // Additional earned tickets are FIFO, including quarantined entries, never overwritten.
 static final String QUEUE="queue0320";
 static final int MAX_QUEUE=64;
 // One reserved slot for the already-admitted run. A player with an occupied
 // reserve cannot begin another ascent until the receipt has been settled.
 static final String RESERVE="reserve0330";
 static boolean admit(ServerPlayer p){
  if(p==null)return false;
  var t=Pact.db(p).root.m_128469_(owner(Isekai.id(p)));
  if(!t.m_128441_(RESERVE))return true;
  Isekai.say(p,"§eThư thắng tầng chưa xử lý • Nhận thư hoặc liên hệ quản trị viên trước khi vào tầng mới.");
  return false;
 }
 enum MailResult {ACCEPTED,ALREADY,BLOCKED}
 static final String[] RECEIPT_FIELDS={"state315","victory315","guild113","season113","party113","special012","ticket","depth","red","risk"};
 static ListTag queue(CompoundTag owner){
  if(!owner.m_128441_(QUEUE))return new ListTag();
  var raw=owner.m_128423_(QUEUE);
  if(!(raw instanceof ListTag q)||(!q.isEmpty()&&!(q.get(0) instanceof CompoundTag)))return null;
  return q;
 }
 static CompoundTag find(CompoundTag owner,String ticket){
  if(ticket.isEmpty())return null;
  if(ticket.equals(owner.m_128461_("ticket")))return owner;
  var reserve=owner.m_128469_(RESERVE);
  if(ticket.equals(reserve.m_128461_("ticket")))return reserve;
  var q=queue(owner);
  if(q!=null)for(var entry:q)if(entry instanceof CompoundTag t&&ticket.equals(t.m_128461_("ticket")))return t;
  return null;
 }
 static void markGuild(ServerPlayer ref,Iterable<UUID> party,String ticket,String guild){
  var root=Pact.world(ref);
  for(var uid:party){
   var t=find(root.m_128469_(owner(uid)),ticket);
   if(t!=null&&guild.equals(t.m_128461_("guild113")))t.m_128473_("guild113");
  }
  // A claim can finish while another recipient of the same live run was
  // blocked by capacity. Mark that exact pending context as well, never a
  // different ticket or older quarantined receipt.
  for(var run:PactAscent.runs.entrySet())if(ticket.equals(run.getValue().ticket)){
   PactFrontier.map(run.getKey()).credited.add(guild);
   for(var t:run.getValue().pendingVictory.values())if(guild.equals(t.m_128461_("guild113")))t.m_128473_("guild113");
  }
 }
 static CompoundTag capture(ServerPlayer ref,UUID id,Room r,String ticket){
  var t=new CompoundTag();
  t.m_128365_("victory315",PactVictory.capture(ref,id,r));
  t.m_128405_("red",r.plan.red?1:0);
  t.m_128405_("risk",r.plan.risk?1:0);
  var map=PactFrontier.map(r);
  String guild=Pact.world(ref).m_128461_("g"+id);
  t.m_128359_("guild113",map.credited.contains(guild)?"":guild);
  t.m_128405_("season113",PactSaga.season());
  t.m_128359_("party113",String.join(",",r.party.stream().map(UUID::toString).toList()));
  t.m_128405_("special012",PactFrontier.rewardKind(r,id));
  t.m_128359_("ticket",ticket);t.m_128359_("depth",r.plan.depth.toString());
  return t;
 }
 static MailResult mail(ServerPlayer ref,UUID id,Room r,String ticket){
  if(find(Pact.db(ref).root.m_128469_(owner(id)),ticket)!=null)return MailResult.ALREADY;
  return enqueue(ref,id,r,capture(ref,id,r,ticket));
 }
 static MailResult enqueue(ServerPlayer ref,UUID id,Room r,CompoundTag receipt){
  var t=Realm.child(Pact.world(ref),owner(id));
  String ticket=receipt.m_128461_("ticket");
  if(ticket.isEmpty())return MailResult.BLOCKED;
  if(find(t,ticket)!=null)return MailResult.ALREADY;
  var q=queue(t);
  // An online teammate may have credited this guild while an initially blocked
  // receipt was awaiting queue capacity. Preserve all other earned context.
  var copy=receipt.m_6426_();
  if(PactFrontier.map(r).credited.contains(copy.m_128461_("guild113")))copy.m_128473_("guild113");
  if(q==null||q.size()>=MAX_QUEUE){
   if(t.m_128441_(RESERVE))return MailResult.BLOCKED;
   t.m_128365_(RESERVE,copy);
   return MailResult.ACCEPTED;
  }
  if(q.isEmpty()&&Arrays.stream(RECEIPT_FIELDS).noneMatch(t::m_128441_)){
   for(String k:copy.m_128431_())t.m_128365_(k,copy.m_128423_(k));
  }else{
   q.add(copy);t.m_128365_(QUEUE,q);
  }
  return MailResult.ACCEPTED;
 }
 static void receiptError(ServerPlayer p,CompoundTag t,RuntimeException failure){
  if(t.m_128451_("state315")!=2){
   t.m_128405_("state315",2);Pact.world(p);
   var logger=com.mojang.logging.LogUtils.getLogger();
   if(failure==null)logger.error("ISEKAI victory receipt retained for investigation: owner={} ticket={}",Isekai.id(p),t.m_128461_("ticket"));
   else logger.error("ISEKAI victory receipt retained for investigation: owner="+Isekai.id(p)+" ticket="+t.m_128461_("ticket"),failure);
  }
 }
 static void claim(ServerPlayer p){
  var t=Pact.db(p).root.m_128469_(owner(Isekai.id(p)));
  boolean unresolved=!t.m_128461_("ticket").isEmpty()&&!claimReceipt(p,t);
  // Orphaned legacy receipt fields without a ticket are also retained for review.
  if(t.m_128461_("ticket").isEmpty()&&Arrays.stream(RECEIPT_FIELDS).anyMatch(t::m_128441_)){
   receiptError(p,t,null);unresolved=true;
  }
  var q=queue(t);
  if(q==null){
   com.mojang.logging.LogUtils.getLogger().error("ISEKAI malformed victory queue owner={}",Isekai.id(p));
   Isekai.say(p,"§cThư thắng tầng cần kiểm tra • Hãy liên hệ quản trị viên.");
   return;
  }
  // A quarantined head never blocks a later independent earned receipt.
  for(int i=0;i<q.size();){
   if(claimReceipt(p,(CompoundTag)q.get(i)))q.remove(i);else{unresolved=true;i++;}
  }
  if(q.isEmpty())t.m_128473_(QUEUE);
  // Old quarantined receipts remain untouched. As soon as one queue slot is
  // free, settle the reserved earned receipt through the exact same ledger.
  if(t.m_128441_(RESERVE)){
   if(q.size()<MAX_QUEUE&&t.m_128425_(RESERVE,10)&&claimReceipt(p,t.m_128469_(RESERVE)))t.m_128473_(RESERVE);
   else unresolved=true;
  }
  if(unresolved)Isekai.say(p,"§cThư thắng tầng cần kiểm tra • Không tự trả trùng. Hãy liên hệ quản trị viên.");
 }
 static boolean claimReceipt(ServerPlayer p,CompoundTag t){
  String ticket=t.m_128461_("ticket");
  if(ticket.isEmpty()){receiptError(p,t,null);return false;}
  var history=Realm.child(Pact.d(p),"paidVictory315");
  String previous=Pact.d(p).m_128461_("paid34");
  if(!previous.isEmpty())history.m_128379_(previous,true);
  if(!ticket.equals(Pact.d(p).m_128461_("paid34"))&&!history.m_128471_(ticket)){
   var context=t.m_128469_("victory315");
   // A malformed or interrupted new receipt is quarantined, never discarded or blindly paid again.
   Stage st;
   try{st=new Stage(new java.math.BigInteger(t.m_128461_("depth")),t.m_128451_("red")==1,t.m_128451_("risk")==1);}
   catch(RuntimeException bad){receiptError(p,t,bad);return false;}
   if(t.m_128451_("state315")!=0){receiptError(p,t,null);return false;}
   if(t.m_128441_("victory315")){
    if(!PactVictory.validContext(context,st)){receiptError(p,t,null);return false;}
    t.m_128405_("state315",1);Pact.world(p);
    try{
    boolean earned=PactVictory.payout(p,st,t,context);
    String guild=t.m_128461_("guild113");
    if(earned&&st.boss&&!guild.isEmpty()&&guild.equals(Pact.team(p,true))&&t.m_128451_("season113")==PactSaga.season()){
     PactSaga.guild(p);markGuild(p,t.m_128461_("party113").isEmpty()?java.util.List.of():java.util.Arrays.stream(t.m_128461_("party113").split(",")).map(UUID::fromString).toList(),ticket,guild);
    }
    history.m_128379_(ticket,true);Pact.d(p).m_128359_("paid34",ticket);
    Isekai.say(p,"§bĐội đã thắng khi bạn mất kết nối • Đã nhận thưởng tầng.");
    }catch(RuntimeException failure){receiptError(p,t,failure);return false;}
   }else{
   t.m_128405_("state315",1);Pact.world(p);
   try{
   var book=Isekai.book(p);
   // A replay earns support rates and can never move a character past a missing floor.
   boolean next=book.next().equals(st.depth);
   int relic=Relics.load(p).top();
   int coins=(int)Math.floor(st.coins(Isekai.val(p,"race")==1)*(1.0+book.income()+Isekai.armor(p,3)*.02));
   if(relic>=2)coins+=coins/50;
   if(!next)coins=Math.max(1,coins/4);
   int xp=next?st.xp():st.xp()/4;
   if(next){book.advance(st.depth);Isekai.set(p,"gate",0);}
   book.add("coin",coins);
   book.add("starlight",next?st.light()+(relic>=5?2:0):2);
   // Outstanding 0.1.x victories belong to the archived ladder, even above T1000.
   boolean legacy=st.n>500&&Pact.d(p).m_128451_("skyEpoch")==0;
   boolean earned;
   if(legacy){
    earned=next;
    if(next){
     int kind=t.m_128451_("special012");
     Pact.inc(p,"shards010",3+(kind==1?2:kind==2?4:0));
     if(kind==3)Pact.inc(p,"trader010",1);
     Pact.d(p).m_128359_("frontierPartyBest",st.depth.toString());
     Pact.d(p).m_128359_("frontierBest",st.depth.toString());
     PactFrontier.record(Realm.child(Pact.world(p),"frontierParty"),new PactFrontier.Score(Pact.uuid(p),Pact.name(p),st.depth));
    }
   }else earned=PactFrontier.award(p,st,true,t.m_128451_("special012"));
   String guild=t.m_128461_("guild113");
   if(earned&&next&&st.boss&&!guild.isEmpty()&&guild.equals(Pact.team(p,true))&&t.m_128451_("season113")==PactSaga.season()){
    PactSaga.guild(p);
    markGuild(p,t.m_128461_("party113").isEmpty()?java.util.List.of():java.util.Arrays.stream(t.m_128461_("party113").split(",")).map(UUID::fromString).toList(),ticket,guild);
   }
   if(st.boss)PactAwake.loot(p,st);
   if(!legacy)PactPantheon.defeat(p,st);
   Isekai.xp(p,xp);
   Isekai.say(p,"§a"+(next?"Vượt tầng ":"Hỗ trợ tầng ")+st.depth+" • +"+coins+" xu • +"+xp+" EXP");
   Isekai.say(p,"§bĐội đã thắng khi bạn mất kết nối • Đã nhận thưởng tầng.");
   Pact.d(p).m_128359_("paid34",ticket);
   }catch(RuntimeException failure){receiptError(p,t,failure);return false;}
   }
  }
  history.m_128379_(ticket,true);
  Pact.world(p);for(String k:RECEIPT_FIELDS)t.m_128473_(k);
  return true;
 }
}
