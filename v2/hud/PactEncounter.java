package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Isekai.Room;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactEncounter {
 static final class Stats {
  int falls,rescues,ready;
  long damage;
  double healed,given,taken;
 }
 static Stats stats(Room r,ServerPlayer p){
  return PactAscent.runs.computeIfAbsent(r,k->new PactAscent.Run()).stats.computeIfAbsent(Isekai.id(p),k->new Stats());
 }
 static Room room(ServerPlayer p){
  UUID id=Isekai.id(p);
  for(Room r:PactAscent.runs.keySet())if(r.party.contains(id))return r;
  return null;
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void heal(LivingHealEvent e){
  if(e.getEntity() instanceof ServerPlayer p){
   Room r=room(p);
   if(r!=null&&r.plan.bossWave(r.phase))stats(r,p).healed+=Math.max(0,Math.min(p.m_21233_()-p.m_21223_(),e.getAmount()));
  }
 }
 static int checkpoint(int phase,int phases){
  if(phases==10)return 1+(phase-1)/2*2;
  if(phases>=20)return 1+(phase-1)/5*5;
  int interval=phases>=13?2:phases>=9?3:2;
  return phases==3?Math.min(2,phase):1+(phase-1)/interval*interval;
 }
 // Fresh rooms always start the boss round at full HP/phase one.
 // Live reconnects do not create a new Titan.Life and are untouched.
 static int saved(ServerPlayer p,Room r){return 1;}
 static void restore(Room r){}
 static void restoreTimer(Room r,net.minecraft.nbt.CompoundTag t,int phase){
  var map=PactFrontier.map(r);map.turn=map.due=map.resolvedPhase=0;map.last=r.seconds;
 }
 static void apply(Titan.Life life,int phase,Room r){}
 static void track(Room r,List<ServerPlayer> players){trackPhase(r,players);}
 static void trackPhase(Room r,List<ServerPlayer> players){
  var a=PactAscent.runs.computeIfAbsent(r,k->new PactAscent.Run());
  var life=r.chief==null?null:Titan.alive.get(r.chief);
  if(life!=null&&!r.training&&a.bossStart==0)a.bossStart=r.seconds;
 }
 static void syncTimer(Room r,List<ServerPlayer> players){}
 static String hud(Room r){
  var life=r.chief==null?null:Titan.alive.get(r.chief);
  if(life==null)return "";
  return (life.cast>=0&&life.left<=3?"⚠ ":"")+"P"+life.phase+"/"+life.phases+" • "+(life.cast>=0?life.left+"s "+Titan.MOVE[life.cast]:PactChapters.label(r.plan.n,life.phase)+" • "+Math.max(0,Titan.limit(r)-r.seconds)+"s")+" • "+life.hp+"/"+life.max;
 }
 static void finish(Room r,List<ServerPlayer> team,boolean won){
  var a=PactAscent.runs.get(r);
  if(a==null||a.finished||r.training||!r.plan.bossWave(r.phase))return;
  a.finished=true;a.victory=won;
  for(var q:team){
   var s=stats(r,q);
   String line=Pact.name(q)+" • ST "+s.damage+" • DPS "+Math.round((double)s.damage/Math.max(1,r.seconds-a.bossStart+1))+" • Chịu "+Math.round(s.taken)+" • Hồi cho đội "+Math.round(s.given)+" • Hồi nhận "+Math.round(s.healed)+" • Cứu "+s.rescues+" • Gục "+s.falls;
   for(var p:team)Isekai.say(p,line);
  }
 }
 static void record(net.minecraft.nbt.CompoundTag board,ServerPlayer p,String key,int score){
  if(score<=board.m_128451_(key))return;
  board.m_128405_(key,score);board.m_128359_(key+"name",Pact.name(p));
 }
 static void commit(ServerPlayer q,Room r){
  var a=PactAscent.runs.get(r);
  UUID id=Isekai.id(q);
  if(a==null||!r.rewarded.contains(id)||!a.paid.add(id))return;
  if(r.training){PactChallenge.win(q,r,a);return;}
  if(a.contributed(id)&&(!r.plan.boss||a.victory))PactFrontier.win(q,r);
  PactCheckpoint.migrate(q,r);
  PactCheckpoint.clear(q,id,r);
  if(!r.plan.bossWave(r.phase)||!a.victory)return;
  if(a.contributed(id)){
   PactAwake.loot(q,r.plan);
   PactPantheon.defeat(q,r.plan);
   var s=stats(r,q);
   earnedRecords(q,r,PactFrontier.startingSize(r),s.falls,s.rescues,s.given);
   try{PactCollection.victory(q,r,PactFrontier.startingSize(r),s.falls,s.rescues,s.given);}catch(RuntimeException ex){com.mojang.logging.LogUtils.getLogger().warn("Unable to record optional boss achievement",ex);}
  }
  mailVictory(q,r);
 }
 static void earnedRecords(ServerPlayer q,Room r,int size,int falls,int rescues,double given){
   String group=PactChallenge.group(size);
   int duration=Math.max(1,PactAscent.elapsed(r)-30);
   String key="best34/"+group+"/"+PactAscent.key(r);
   int best=Pact.n(q,key);
   if(best==0||duration<best)Pact.set(q,key,duration);
   if(falls==0)Pact.inc(q,"clean34"+group,1);
   Pact.inc(q,"rescues34",rescues);
   var board=Realm.child(Pact.world(q),"records34/"+group);
   record(board,q,"Cứu",rescues);
   record(board,q,"Hồi",(int)Math.round(given));
   record(board,q,"Sạch",Pact.n(q,"clean34"+group));
   Isekai.say(q,"§6"+group+" • "+duration+"s • Tốt nhất "+Pact.n(q,key)+"s • Không gục "+Pact.n(q,"clean34"+group)+" • Cứu "+Pact.n(q,"rescues34"));
 }
 static void mailVictory(ServerPlayer q,Room r){
  var a=PactAscent.runs.get(r);
  if(a!=null&&a.victory&&!r.training&&!a.mailed){
   for(var other:r.party)if(a.contributed(other)&&PactReturn.eligible(r,other)&&!a.mailedRecipients.contains(other)){
    a.mailTargets.add(other);
    try{a.pendingVictory.computeIfAbsent(other,id->PactCheckpoint.capture(q,id,r,a.ticket));}
    catch(RuntimeException failure){
     if(a.mailBlocked.add(other))com.mojang.logging.LogUtils.getLogger().error("ISEKAI victory receipt capture failed; retaining checkpoint owner="+other+" ticket="+a.ticket+" floor="+r.plan.depth,failure);
    }
   }
   var it=a.pendingVictory.entrySet().iterator();
   while(it.hasNext()){
    var entry=it.next();var other=entry.getKey();
    var result=PactCheckpoint.enqueue(q,other,r,entry.getValue());
    if(result==PactCheckpoint.MailResult.BLOCKED){
     if(a.mailBlocked.add(other))com.mojang.logging.LogUtils.getLogger().error("ISEKAI victory receipt queue full or invalid; retaining checkpoint owner={} ticket={} floor={}",other,a.ticket,r.plan.depth);
     continue;
    }
    a.mailedRecipients.add(other);
    PactCheckpoint.clear(q,other,r);
    it.remove();
   }
   a.mailed=a.mailedRecipients.containsAll(a.mailTargets);
  }
 }
}
