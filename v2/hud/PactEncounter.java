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
 static int saved(ServerPlayer p,Room r){
  int at=PactCheckpoint.value(p,r,"phase");
  return at>=1&&at<=PactAscent.phases(r.plan)?at:1;
 }
 static void restore(Room r){
  if(r.training||r.chief==null||!r.plan.bossWave(r.phase)||r.party.isEmpty())return;
  var run=PactAscent.runs.get(r);
  if(run!=null&&run.restart)return;
  var life=Titan.alive.get(r.chief);
  if(life==null)return;
  int phase=life.phases;
  for(var id:r.party){
   var p=r.chief.m_20194_().m_6846_().m_11259_(id);
   phase=Math.min(phase,p==null?PactReturn.phase(r,id):saved(p,r));
  }
  apply(life,phase,r);
  // Only restore partial HP from a common attempt. Mixed and legacy groups keep the lowest phase.
  String attempt=null;
  long remaining=0;
  for(var id:r.party){
   var p=r.chief.m_20194_().m_6846_().m_11259_(id);
   if(p==null){remaining=0;break;}
   var t=PactCheckpoint.read(p,id,r);
   String key=t.m_128461_("bossRun");
   if(key.isEmpty() || attempt!=null&&!attempt.equals(key) ||
      !PactCheckpoint.roster(r).equals(t.m_128461_("bossParty")) ||
      t.m_128451_("bossTeam")!=life.participants || t.m_128451_("phase")!=phase){
    remaining=0;break;
   }
   attempt=key;
   remaining=Math.max(remaining,PactCheckpoint.resumeHp(t,life));
  }
  if(remaining>0){life.hp=remaining;r.chief.m_21153_(Titan.proxy(r.chief,life));}
  if(r.plan.n>500){
   for(var id:r.party){
    var p=r.chief.m_20194_().m_6846_().m_11259_(id);
    if(p==null||saved(p,r)!=phase)continue;
    var t=PactCheckpoint.read(p,id,r);
    restoreTimer(r,t,phase);
    break;
   }
  }
 }
 static void restoreTimer(Room r,net.minecraft.nbt.CompoundTag t,int phase){
    var map=PactFrontier.map(r);
    map.turn=Math.max(0,t.m_128451_("turn"));
    map.mode=Math.floorMod(t.m_128451_("mode"),PactPantheon.SAFE.length);
    map.last=r.seconds;
    int left=Math.min(5,Math.max(0,t.m_128451_("warning")));
    map.due=left==0?0:r.seconds+left;
    map.resolvedPhase=t.m_128451_("resolved")==phase?phase:0;
    if(left==0&&r.plan.n==1000&&map.resolvedPhase==0)map.turn=0;
 }
 static void apply(Titan.Life life,int phase,Room r){
  if(phase>1&&phase<=life.phases&&life.phase==1){
   life.phase=phase;life.hp=life.ceiling();life.lock=2;
   r.chief.m_21153_(Titan.proxy(r.chief,life));
  }
 }
 static void track(Room r,List<ServerPlayer> players){
  trackPhase(r,players);
  syncTimer(r,players);
  if(!players.isEmpty())PactCheckpoint.clock(players.get(0),r,false);
 }
 static void trackPhase(Room r,List<ServerPlayer> players){
  var a=PactAscent.runs.computeIfAbsent(r,k->new PactAscent.Run());
  var life=r.chief==null?null:Titan.alive.get(r.chief);
  if(life==null||r.training)return;
  if(a.bossStart==0)a.bossStart=r.seconds;
  int at=checkpoint(life.phase,life.phases);
  if(at>1&&!players.isEmpty())for(var id:r.party)
   if(a.contributed(id)&&PactReturn.waiting(r,id)){
    PactCheckpoint.save(players.get(0),id,r,r.plan.waves-1,at);
    PactReturn.checkpoint(r,id,at);
   }
  for(var p:players)if(a.contributed(Isekai.id(p))&&at>saved(p,r)){
   PactCheckpoint.migrate(p,r);
   PactCheckpoint.save(p,Isekai.id(p),r,r.plan.waves-1,at);
   Isekai.say(p,"§aĐã lưu pha "+at+" • Khi vào lại lấy mốc thấp nhất đội");
  }
 }
 static void syncTimer(Room r,List<ServerPlayer> players){
  if(r.training||r.plan.n<=500||players.isEmpty()||r.chief==null)return;
  var life=Titan.alive.get(r.chief);
  var a=PactAscent.runs.get(r);
  if(life==null||a==null)return;
  int at=checkpoint(life.phase,life.phases);
  var ref=players.get(0);
  // Checkpoints live in the world even while a member is reconnecting.
  for(var id:r.party)if(a.activeCheckpoints.contains(id)&&a.contributed(id)){
   var t=PactCheckpoint.read(ref,id,r);
   if(t.m_128451_("phase")!=at)continue;
   boolean changed=PactCheckpoint.rescueState(t,a.stats.get(id),ref.m_20194_().m_129921_());
   if(at==life.phase&&PactCheckpoint.timer(t,r,life.phase))changed=true;
   if(changed)Pact.world(ref);
  }
 }
 static String hud(Room r){
  var life=r.chief==null?null:Titan.alive.get(r.chief);
  if(life==null)return "";
  return (life.cast>=0&&life.left<=3?"⚠ ":"")+"P"+life.phase+"/"+life.phases+" • "+(life.cast>=0?life.left+"s "+Titan.MOVE[life.cast]:(life.phases==20?PactPantheon.ORIGIN[life.phase-1]:PactAscent.PHASE[life.phase])+" • "+Math.max(0,Titan.limit(r)-r.seconds)+"s")+" • "+life.hp+"/"+life.max;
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
   String group=PactChallenge.group(PactFrontier.startingSize(r));
   int duration=Math.max(1,PactAscent.elapsed(r)-30);
   String key="best34/"+group+"/"+PactAscent.key(r);
   int best=Pact.n(q,key);
   if(best==0||duration<best)Pact.set(q,key,duration);
   if(s.falls==0)Pact.inc(q,"clean34"+group,1);
   Pact.inc(q,"rescues34",s.rescues);
   var board=Realm.child(Pact.world(q),"records34/"+group);
   record(board,q,"Cứu",s.rescues);
   record(board,q,"Hồi",(int)Math.round(s.given));
   record(board,q,"Sạch",Pact.n(q,"clean34"+group));
   Isekai.say(q,"§6"+group+" • "+duration+"s • Tốt nhất "+Pact.n(q,key)+"s • Không gục "+Pact.n(q,"clean34"+group)+" • Cứu "+Pact.n(q,"rescues34"));
  }
  mailVictory(q,r);
 }
 static void mailVictory(ServerPlayer q,Room r){
  var a=PactAscent.runs.get(r);
  if(a!=null&&a.victory&&!r.training&&!a.mailed){
   a.mailed=true;
   for(var other:r.party)if(a.contributed(other)&&PactReturn.eligible(r,other)){
    PactCheckpoint.mail(q,other,r,a.ticket);
    PactCheckpoint.clear(q,other,r);

   }
  }
 }
}
