package vn.isekai;

import java.util.*;
import net.minecraft.nbt.CompoundTag;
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
 static boolean anchor(int floor,int round,int waves,boolean boss){
  if(floor<=500||floor>2500)return true;
  int every=floor<=600?5:floor<=700?4:floor<=900?3:2;
  return round%every==0||(boss&&round==waves-1);
 }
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
   restoreStats(p,r,t);
   a.activeCheckpoints.add(id);
   // Only an explicitly credited checkpoint can restore participation.
   if(t.m_128451_("fought")==1)a.earlier.add(id);
   return;
  }
  var map=PactFrontier.map(r);
  if(!Long.toString(map.seed).equals(t.m_128461_("seed"))||map.kind!=t.m_128451_("kind"))return;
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
 static void migrate(ServerPlayer p,Room r){
  if(r.training)return;
  String k=PactAscent.key(r);
  boolean wave=k.equals(Pact.d(p).m_128461_("floor320"));
  boolean boss=k.equals(Pact.d(p).m_128461_("boss330"));
  if(!wave&&!boss)return;
  int round=PactAscent.saved(p,r),phase=PactEncounter.saved(p,r),time=value(p,r,"elapsed");
  var t=write(p,Isekai.id(p),r);
  t.m_128405_("round",round);t.m_128405_("phase",phase);t.m_128405_("elapsed",time);
  if(wave)Pact.d(p).m_128473_("floor320");
  if(boss)Pact.d(p).m_128473_("boss330");
 }
 static boolean timer(net.minecraft.nbt.CompoundTag t,Room r,int phase){
  var m=PactFrontier.map(r);
  boolean same=m.bossPhase==phase||!PactPantheon.applies(r.plan);
  int turn=same?m.turn:0,warning=same?Math.max(0,m.due-r.seconds):0;
  int resolved=same&&m.resolvedPhase==phase?phase:0;
  if(t.m_128451_("turn")==turn&&t.m_128451_("mode")==m.mode&&
     t.m_128451_("warning")==warning&&t.m_128451_("resolved")==resolved)return false;
  t.m_128405_("turn",turn);
  t.m_128405_("mode",m.mode);
  t.m_128405_("warning",warning);
  t.m_128405_("resolved",resolved);
  return true;
 }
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
 static void snapshot(CompoundTag t,Room r,Titan.Life life,int phase){
  if(life==null || life.phase!=phase || life.hp<=0)return;
  var run=PactAscent.runs.get(r);
  if(run==null)return;
  t.m_128359_("bossRun",run.ticket);
  t.m_128359_("bossParty",life.members.isEmpty()?roster(r):String.join(",",life.members.stream().map(UUID::toString).sorted().toList()));
  t.m_128405_("bossTeam",life.participants);
  t.m_128405_("bossPhase",phase);
  t.m_128356_("bossHP",life.hp);
  t.m_128356_("bossMax",life.max);
 }
 static long resumeHp(CompoundTag t,Titan.Life life){
  long old=t.m_128454_("bossMax"),hp=t.m_128454_("bossHP");
  if(old<=0 || hp<=0 || hp>old || t.m_128451_("bossPhase")!=life.phase)return life.ceiling();
  long floor=PactBossScale.ceiling(life.max,life.phase+1,life.phases);
  long value=old==life.max?hp:Math.round((double)hp/old*life.max);
  return Math.min(life.ceiling(),Math.max(floor+1,value));
 }
 static void clock(ServerPlayer ref,Room r,boolean flush){
  var a=PactAscent.runs.get(r);
  if(a==null||r.training||r.phase<=0||a.rest>0||(!flush&&r.seconds%5!=0))return;
  int elapsed=Math.min(1000000,Math.max(0,PactAscent.elapsed(r)-30));
  boolean dirty=false;
  for(var id:r.party)if(a.activeCheckpoints.contains(id)&&a.contributed(id)){
   var t=read(ref,id,r);
   int round=t.m_128451_("round");
   if(round<=0||round>r.phase)continue;
   if(r.plan.n<=500&&t.m_128451_("fought")!=1){
    t.m_128405_("fought",1);dirty=true;
   }
   if(rescueState(t,a.stats.get(id),ref.m_20194_().m_129921_()))dirty=true;
   var life=r.chief==null?null:Titan.alive.get(r.chief);
   if(life!=null && life.phase==t.m_128451_("phase") && life.hp!=t.m_128454_("bossHP")){
    snapshot(t,r,life,life.phase);dirty=true;
   }
   if(t.m_128451_("elapsed")>=elapsed)continue;
   t.m_128405_("elapsed",elapsed);dirty=true;
  }
  if(dirty)Pact.world(ref);
 }
 static void save(ServerPlayer ref,UUID id,Room r,int round,int phase){
  if(r.training)return;
  var old=read(ref,id,r);
  if(round<=old.m_128451_("round")&&phase<=Math.max(1,old.m_128451_("phase")))return;
  if(r.plan.n>500&&!old.m_128441_("round"))clear(ref,id,r);
  var t=write(ref,id,r);
  t.m_128405_("layoutVersion",TowerLayout.VERSION);
  t.m_128359_("layoutSeed",Long.toString(PactFrontier.map(r).seed));
  t.m_128405_("layoutFloor",r.plan.n);
  var run=PactAscent.runs.get(r);
  if(run!=null){
   run.activeCheckpoints.add(id);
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

    // track() observes the new phase before the old telegraph is cleared.
    timer(t,r,phase);
   }
  }
  t.m_128405_("round",Math.max(round,t.m_128451_("round")));
  t.m_128405_("phase",Math.max(phase,t.m_128451_("phase")));
  if(r.chief!=null)snapshot(t,r,Titan.alive.get(r.chief),phase);
  t.m_128405_("elapsed",Math.min(1000000,Math.max(0,PactAscent.elapsed(r)-30)));
 }
 static void clear(ServerPlayer ref,UUID id,Room r){
  Realm.child(Pact.world(ref),owner(id)).m_128473_(key(r));
 }
 static void markGuild(ServerPlayer ref,Iterable<UUID> party,String ticket,String guild){
  var root=Pact.world(ref);
  for(var uid:party){
   var t=root.m_128469_(owner(uid));
   if(ticket.equals(t.m_128461_("ticket"))&&guild.equals(t.m_128461_("guild113")))t.m_128473_("guild113");
  }
 }
 static void mail(ServerPlayer ref,UUID id,Room r,String ticket){
  var t=Realm.child(Pact.world(ref),owner(id));
  t.m_128405_("red",r.plan.red?1:0);
  t.m_128405_("risk",r.plan.risk?1:0);
  var map=PactFrontier.map(r);
  String guild=Pact.world(ref).m_128461_("g"+id);
  t.m_128359_("guild113",map.credited.contains(guild)?"":guild);
  t.m_128405_("season113",PactSaga.season());
  t.m_128359_("party113",String.join(",",r.party.stream().map(UUID::toString).toList()));
  t.m_128405_("special012",map.visited.contains(id)?map.kind:0);
  t.m_128359_("ticket",ticket);t.m_128359_("depth",r.plan.depth.toString());
 }
 static void claim(ServerPlayer p){
  var t=Pact.db(p).root.m_128469_(owner(Isekai.id(p)));
  String ticket=t.m_128461_("ticket");
  if(ticket.isEmpty())return;
  if(!ticket.equals(Pact.d(p).m_128461_("paid34"))){
   var st=new Stage(new java.math.BigInteger(t.m_128461_("depth")),t.m_128451_("red")==1,t.m_128451_("risk")==1);
   var book=Isekai.book(p);
   // A replay earns support rates and can never move a character past a missing floor.
   boolean next=book.next().equals(st.depth);
   int relic=Relics.load(p).top();
   int coins=(int)Math.floor(st.coins(Isekai.val(p,"race")==1)*(1.0+book.income()+Isekai.armor(p,3)*.02));
   if(relic>=2)coins+=coins/50;
   if(!next)coins=Math.max(1,coins/4);
   int xp=next?st.xp():st.xp()/4;
   Pact.d(p).m_128359_("paid34",ticket);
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
  }
  Pact.world(p);t.m_128473_("guild113");t.m_128473_("season113");t.m_128473_("party113");t.m_128473_("special012");t.m_128473_("ticket");t.m_128473_("depth");t.m_128473_("red");t.m_128473_("risk");
 }
}
