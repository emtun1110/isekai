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
 private int braking,range,impulseTicks;
 private double impulseX,impulseZ,impulseY,lastX,lastZ;
 private long nextPath;
 private static final UUID CHASE_RANGE=UUID.fromString("b001d576-1461-466f-94d3-4293b5fcac29");
 static double impulseWeight(int frame){return Math.sin(Math.PI*Math.max(0,Math.min(6,frame))/6.0);}
 static void softImpulse(Mob boss,double x,double y,double z){
  var life=Titan.alive.get(boss);
  if(life==null){boss.m_20334_(x,y,z);return;}
  if(life.cast>=0||life.lock>0||life.stun>0)return;
  var state=life.focus;
  state.impulseX=x;state.impulseY=y;state.impulseZ=z;state.impulseTicks=6;
 }
 void chaseRange(Room r,Mob boss){
  int desired=Math.min(160,Math.max(36,(PactTerrain.hi(r)-PactTerrain.lo(r)+1)*2));
  if(desired==range)return;
  var attr=boss.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22277_);
  if(attr==null)return;
  range=desired;attr.m_22120_(CHASE_RANGE);
  double bonus=Math.max(0,desired-attr.m_22135_());
  if(bonus>0)attr.m_22118_(new net.minecraft.world.entity.ai.attributes.AttributeModifier(CHASE_RANGE,"ISEKAI room pursuit",bonus,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
 }
 void advanceImpulse(Room r,Mob boss,Titan.Life life){
  if(impulseTicks<=0)return;
  if(life.cast>=0||life.lock>0||life.stun>0||boss.m_5448_()==null){impulseTicks=0;return;}
  int frame=7-impulseTicks--;double w=impulseWeight(frame);
  var velocity=boss.m_20184_();
  double x=velocity.f_82479_*.55+impulseX*.45*w,z=velocity.f_82481_*.55+impulseZ*.45*w;
  if(!PactTerrain.inside(r,boss.m_20185_()+x-r.x-.5,boss.m_20186_(),boss.m_20189_()+z-.5)){impulseTicks=0;return;}
  double y=frame==1&&boss.m_20096_()?Math.max(velocity.f_82480_,impulseY*.65):velocity.f_82480_;
  boss.m_20334_(x,y,z);
 }
 void pursue(Room r,Mob boss,Titan.Life life,ServerPlayer p,long now){
  if(life.cast>=0||life.lock>0||life.stun>0||p==null||!valid(r,boss,p)||now<nextPath)return;
  double movement=Math.hypot(boss.m_20185_()-lastX,boss.m_20189_()-lastZ);
  lastX=boss.m_20185_();lastZ=boss.m_20189_();nextPath=now+20;
  if(boss.m_20280_(p)>16&&movement<.7)boss.m_21573_().m_5624_(p,1.04);
 }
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
 static boolean valid(Room r,Mob boss,ServerPlayer p) {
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
  state.motion(boss,life);state.chaseRange(r,boss);state.advanceImpulse(r,boss,life);
  ServerPlayer current=boss.m_5448_() instanceof ServerPlayer p?p:null;
  if((life.cast>=0||life.lock>0||life.stun>0)&&valid(r,boss,current)){
   boss.m_21563_().m_24960_(current,15F,12F);return;
  }
  if(state.phase==life.phase && now<state.next && valid(r,boss,current)
     && Isekai.id(current).equals(state.selected)){
   boss.m_21563_().m_24960_(current,15F,12F);state.pursue(r,boss,life,current,now);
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
   if(best==null)boss.m_21573_().m_26573_();
   boss.m_6710_(best);nextPath=0;
  }
  // Vanilla look controls interpolate rather than snapping the body toward a new target.
  if(best!=null){boss.m_21563_().m_24960_(best,15F,12F);pursue(r,boss,life,best,now);}
 }
}
