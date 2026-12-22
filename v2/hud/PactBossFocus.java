package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import vn.isekai.Isekai.Room;

/** Server-only focus state, scoped to the current boss life. */
final class PactBossFocus {
 private final Map<UUID,Double> samples=new HashMap<>();
 // Remember the actual room occupants between room updates, without retaining disconnected players.
 private final Map<UUID,java.lang.ref.WeakReference<ServerPlayer>> occupants=new HashMap<>();
 private UUID selected;
 private long since,next;
 private int phase;
 private static final UUID WINDUP=UUID.fromString("b001d576-1461-466f-94d3-4293b5fcac28");
 private int braking;
 // Ease into the casting stance and back out over six server ticks. Do not alter attack damage.
 void motion(Mob boss,Titan.Life life){
  int goal=life.lock>0 || life.stun>0 ? 6 : life.cast>=0 ? 3 : 0;
  if(goal==braking)return;
  var speed=boss.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22279_);
  if(speed==null)return;
  braking+=Integer.signum(goal-braking);
  speed.m_22120_(WINDUP);
  if(braking>0)speed.m_22118_(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
   WINDUP,"ISEKAI windup",-.05*braking,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_TOTAL));
 }
 private static boolean valid(Room r,Mob boss,ServerPlayer p) {
  var life=Titan.alive.get(boss);
  return p!=null && life!=null && life.members.contains(Isekai.id(p)) && p.m_284548_()==boss.m_9236_() && !p.m_5833_() && !p.m_7500_()
      && PactAscent.inRoom(p,r) && !PactShadowVeil.active(p);
 }
 static void vanish(ServerPlayer p){
  for(Room r:PactAscent.runs.keySet()){
   if(!r.party.contains(Isekai.id(p)) || !(r.chief instanceof Mob boss))continue;
   var life=Titan.alive.get(boss);
   if(life==null)continue;
   life.open.remove(Isekai.id(p));
   if(boss.m_5448_()==p || Isekai.id(p).equals(life.focus.selected)){
    boss.m_6710_(null);
    boss.m_21573_().m_26573_();
    life.focus.next=0;
    tick(r,boss,life);
   }
  }
 }
 static void tick(Room r,Mob boss,Titan.Life life){
  if(life.hp<=0 || !boss.m_6084_())return;
  long now=boss.m_9236_().m_46467_();
  var state=life.focus;
  state.motion(boss,life);
  ServerPlayer current=boss.m_5448_() instanceof ServerPlayer p?p:null;
  if(state.phase==life.phase && now<state.next && valid(r,boss,current)
     && Isekai.id(current).equals(state.selected)){
   boss.m_21563_().m_24960_(current,15F,12F);
   return;
  }
  if(current==null && now<state.next && state.selected==null)return;
  var candidates=new ArrayList<ServerPlayer>(5);
  for(UUID id:r.party){
   var player=boss.m_20194_().m_6846_().m_11259_(id);
   if(player==null && state.occupants.containsKey(id))player=state.occupants.get(id).get();
   if(valid(r,boss,player))candidates.add(player);
  }
  state.choose(r,boss,life,candidates,now);
 }
 void choose(Room r,Mob boss,Titan.Life life,List<ServerPlayer> team,long now){
  ServerPlayer best=null;
  double high=-Double.MAX_VALUE;
  int count=0;
  for(ServerPlayer p:team)if(valid(r,boss,p))count++;
  boolean rotate=now-since>=120 && count>1;
  for(ServerPlayer p:team){
   if(!valid(r,boss,p))continue;
   UUID id=Isekai.id(p);
   occupants.put(id,new java.lang.ref.WeakReference<>(p));
   var stats=PactEncounter.stats(r,p);
   double activity=stats.damage+stats.given*2+stats.rescues*50;
   double delta=Math.max(0,activity-samples.getOrDefault(id,0.0));
   samples.put(id,activity);
   boolean last=id.equals(selected);
   if(last && rotate)continue;
   double score=Math.min(8,Math.log1p(delta))+6/(1+Math.sqrt(boss.m_20280_(p))/8)
     +(boss.m_142582_(p)?2:0)+(last?2:0);
   if(last && now-since<40)score+=20;
   if(score>high){high=score;best=p;}
  }
  UUID id=best==null?null:Isekai.id(best);
  if(!Objects.equals(id,selected)){selected=id;since=now;}
  phase=life.phase;
  next=now+(best==null?4:10);
  if(best!=boss.m_5448_()){
   boss.m_21573_().m_26573_();
   boss.m_6710_(best);
  }
  // Vanilla look controls interpolate rather than snapping the body toward a new target.
  if(best!=null)boss.m_21563_().m_24960_(best,15F,12F);
 }
}
