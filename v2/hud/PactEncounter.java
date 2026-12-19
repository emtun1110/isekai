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
  double damage,healed;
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
  int interval=phases>=9?3:2;
  return phases<5?1:1+(phase-1)/interval*interval;
 }
 static int saved(ServerPlayer p,Room r){
  int at=Pact.n(p,"phase330");
  return PactAscent.key(r).equals(Pact.d(p).m_128461_("boss330"))&&at>=1&&at<=PactAscent.phases(r.plan)?at:1;
 }
 static void restore(Room r){
  if(r.training||r.chief==null||!r.plan.bossWave(r.phase)||r.party.isEmpty())return;
  var life=Titan.alive.get(r.chief);
  if(life==null)return;
  int phase=life.phases;
  for(var id:r.party){
   var p=r.chief.m_20194_().m_6846_().m_11259_(id);
   phase=Math.min(phase,p==null?1:saved(p,r));
  }
  apply(life,phase,r);
 }
 static void apply(Titan.Life life,int phase,Room r){
  if(phase>1&&phase<=life.phases&&life.phase==1){
   life.phase=phase;life.hp=life.ceiling();life.lock=2;
   r.chief.m_21153_(Titan.proxy(r.chief,life));
  }
 }
 static void track(Room r,List<ServerPlayer> players){
  var a=PactAscent.runs.computeIfAbsent(r,k->new PactAscent.Run());
  var life=r.chief==null?null:Titan.alive.get(r.chief);
  if(life==null||r.training)return;
  int at=checkpoint(life.phase,life.phases);
  for(var p:players)if(a.hits.contains(Isekai.id(p))&&at>saved(p,r)){
   Pact.d(p).m_128359_("boss330",PactAscent.key(r));
   Pact.set(p,"phase330",at);
   Isekai.say(p,"§aĐã lưu pha "+at+" • Khi vào lại lấy mốc thấp nhất đội");
  }
 }
 static String hud(Room r){
  var life=r.chief==null?null:Titan.alive.get(r.chief);
  if(life==null)return "";
  return "P"+life.phase+"/"+life.phases+" • "+(life.cast>=0?life.left+"s "+Titan.MOVE[life.cast]:"Còn "+Math.max(0,Titan.limit(r)-r.seconds)+"s");
 }
 static void finish(Room r,List<ServerPlayer> team,boolean won){
  var a=PactAscent.runs.get(r);
  if(a==null||a.finished||r.training||!r.plan.bossWave(r.phase))return;
  a.finished=true;
  for(var q:team){
   var s=stats(r,q);
   String line=Pact.name(q)+" • ST "+Math.round(s.damage)+" • Hồi nhận "+Math.round(s.healed)+" • Cứu "+s.rescues+" • Gục "+s.falls;
   for(var p:team)Isekai.say(p,line);
   if(won&&a.hits.contains(Isekai.id(q))){
    if(saved(q,r)>1)Pact.set(q,"phase330",0);
    PactAwake.loot(q,r);
   }
  }
 }
}
