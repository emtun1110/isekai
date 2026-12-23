package vn.isekai;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import vn.isekai.Isekai.Room;
import static vn.isekai.PactBossMotionPlan.*;

/** Server-only focus and locomotion, scoped to the current boss life. */
final class PactBossFocus {
 private final Map<UUID,Double> samples=new HashMap<>();
 // Keep test/room occupants weakly; departed, dead, veiled and out-of-room targets are filtered.
 private final Map<UUID,java.lang.ref.WeakReference<ServerPlayer>> occupants=new HashMap<>();
 private UUID selected;
 private long since,next;
 private int phase;
 private static final UUID WINDUP=UUID.fromString("b001d576-1461-466f-94d3-4293b5fcac28");
 private static final UUID CHASE_RANGE=UUID.fromString("b001d576-1461-466f-94d3-4293b5fcac29");
 private int braking,range,impulseTicks,stalled;
 private double impulseX,impulseZ,impulseY,lastX,lastZ,pathSpeed=.68,lastYaw=Double.NaN,holdYaw;
 private long nextPath,lastPath=Long.MIN_VALUE/2,nextStop,lastMotion=Long.MIN_VALUE;
 private boolean held,tracked;
 private Mode lastMode=Mode.SEARCH;
 static double impulseWeight(int frame){return Math.sin(Math.PI*Math.max(0,Math.min(6,frame))/6.0);}
 static boolean holding(Titan.Life life){return life.cast>=0||life.lock>0||life.stun>0;}
 static void softImpulse(Mob boss,double x,double y,double z){
  var life=Titan.alive.get(boss);
  if(life==null){boss.m_20334_(x,y,z);return;}
  if(holding(life))return;
  var state=life.focus;var offset=limit(x,z,.55);
  state.impulseX=offset.x();state.impulseY=Math.max(0,Math.min(.32,y));state.impulseZ=offset.z();state.impulseTicks=6;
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
 /** Full boss footprint, live blocks, loaded chunks and real arena wall. No manual relocation is used. */
 static AABB offsetBox(Mob boss,double x,double y,double z){
  var b=boss.m_20191_();double dx=x-boss.m_20185_(),dy=y-boss.m_20186_(),dz=z-boss.m_20189_();
  return new AABB(b.f_82288_+dx,b.f_82289_+dy,b.f_82290_+dz,b.f_82291_+dx,b.f_82292_+dy,b.f_82293_+dz);
 }
 static boolean safeAt(Room r,Mob boss,double x,double y,double z){
  var b=offsetBox(boss,x,y,z);var level=boss.m_9236_();
  if(b.f_82288_<r.x+PactTerrain.lo(r)||b.f_82291_>r.x+PactTerrain.hi(r)+1||
     b.f_82290_<PactTerrain.lo(r)||b.f_82293_>PactTerrain.hi(r)+1||b.f_82289_<78.9||b.f_82292_>90.5)return false;
  for(double px:new double[]{b.f_82288_,b.f_82291_})for(double pz:new double[]{b.f_82290_,b.f_82293_}){
   var pos=BlockPos.m_274561_(px,b.f_82289_,pz);
   if(!level.m_46749_(pos)||!level.m_6857_().m_61937_(pos))return false;
  }
  return !level.m_186434_(boss,b).iterator().hasNext();
 }
 static boolean safeSweep(Room r,Mob boss,double dx,double dz){
  return swept(boss.m_20185_(),boss.m_20189_(),dx,dz,
      (x,z)->safeAt(r,boss,x,boss.m_20186_(),z));
 }
 void advanceImpulse(Room r,Mob boss,Titan.Life life){
  if(impulseTicks<=0)return;
  if(holding(life)||!(boss.m_5448_() instanceof ServerPlayer target)||!valid(r,boss,target)){impulseTicks=0;return;}
  int frame=7-impulseTicks--;double w=impulseWeight(frame);
  var velocity=boss.m_20184_();var v=limit(velocity.f_82479_*.55+impulseX*.45*w,velocity.f_82481_*.55+impulseZ*.45*w,.55);
  double x=v.x(),z=v.z();
  if(!safeSweep(r,boss,x,z)){impulseTicks=0;return;}
  double y=frame==1&&boss.m_20096_()?Math.max(velocity.f_82480_,impulseY*.65):velocity.f_82480_;
  if(y>0&&!safeAt(r,boss,boss.m_20185_()+x,boss.m_20186_()+y,boss.m_20189_()+z))y=velocity.f_82480_;
  boss.m_20334_(x,y,z);
 }
 // Ease into the casting stance and back out over six server ticks. Combat timing and damage are unchanged.
 void motion(Mob boss,Titan.Life life){
  int goal=life.lock>0||life.stun>0?6:life.cast>=0?3:0;
  if(goal==braking)return;
  var speed=boss.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22279_);
  if(speed==null)return;
  braking+=Integer.signum(goal-braking);
  speed.m_22120_(WINDUP);
  if(braking>0)speed.m_22118_(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
   WINDUP,"ISEKAI windup",-.05*braking,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_TOTAL));
 }
 // Vanilla navigation owns actual displacement. Smooth the body turn and cap the head tracking rate;
 // freeze the already announced facing through the cast or stagger.
 void stance(Mob boss,Titan.Life life,long now){
  var p=profile(life.signature);
  if(!Double.isFinite(lastYaw))lastYaw=boss.m_146908_();
  if(holding(life)){
   if(!held){holdYaw=lastYaw;held=true;}
   if(now>=nextStop){boss.m_21573_().m_26573_();nextStop=now+5;}
   pathSpeed=ease(pathSpeed,.55,.035);
   boss.m_146922_((float)holdYaw);boss.m_5616_((float)holdYaw);boss.m_5618_((float)holdYaw);
   lastYaw=holdYaw;
  }else{
   if(held){held=false;nextPath=0;tracked=false;stalled=0;lastMode=Mode.SEARCH;}
   double desired=boss.m_146908_(),smoothed=turn(lastYaw,desired,p.turn());
   lastYaw=((smoothed%360+540)%360)-180;
   if(Math.abs(((desired-smoothed)%360+540)%360-180)>.01){
    boss.m_146922_((float)lastYaw);boss.m_5616_((float)lastYaw);
   }
  }
 }
 void pursue(Room r,Mob boss,Titan.Life life,ServerPlayer p,long now){
  if(holding(life)||p==null||!valid(r,boss,p))return;
  var profile=profile(life.signature);
  boss.m_21563_().m_24960_(p,(float)profile.turn(),10F);
  double tx=p.m_20185_()-boss.m_20185_(),tz=p.m_20189_()-boss.m_20189_(),distance=Math.hypot(tx,tz);
  long clock=now+life.signature*7L+life.phase*11L;
  Mode mode=mode(profile,false,true,distance,boss.m_142582_(p),stalled,clock);
  pathSpeed=ease(pathSpeed,pathSpeed(profile,mode),.035);
  var nav=boss.m_21573_();nav.m_26517_(pathSpeed);
  // Short tactical windows may change the route, but never replan more frequently than once per 8 ticks.
  if(now<nextPath&&(mode==lastMode||now-lastPath<8))return;
  if(now-lastPath<8)return;
  if(tracked&&distance>3){
   double movement=Math.hypot(boss.m_20185_()-lastX,boss.m_20189_()-lastZ);
   stalled=movement<.28?Math.min(4,stalled+1):0;
  }else stalled=0;
  tracked=true;lastX=boss.m_20185_();lastZ=boss.m_20189_();
  mode=mode(profile,false,true,distance,boss.m_142582_(p),stalled,clock);
  nextPath=now+profile.refresh();lastPath=now;lastMode=mode;
  if(mode==Mode.STRAFE||mode==Mode.RETREAT||mode==Mode.RECOVER){
   int direction=(Math.floorDiv(clock,profile.cycle())+life.signature)%2==0?1:-1;
   // Two path attempts at most: try a safe lateral route, otherwise native pursuit. No teleport fallback.
   for(int attempt=0;attempt<2;attempt++){
    int side=attempt==0?direction:-direction;
    var step=offset(profile,mode,tx,tz,attempt,side);
    if(mode==Mode.RETREAT&&attempt!=0)break;
    if(Math.hypot(step.x(),step.z())<.25||!safeSweep(r,boss,step.x(),step.z()))continue;
    if(nav.m_26519_(boss.m_20185_()+step.x(),boss.m_20186_(),boss.m_20189_()+step.z(),pathSpeed))return;
    break;
   }
  }
  // Native pathfinding can climb normal steps and go around opaque cover. Retain the existing melee goal.
  if(distance>2.1||!boss.m_142582_(p)||mode==Mode.RECOVER)nav.m_5624_(p,pathSpeed);
 }
 static boolean valid(Room r,Mob boss,ServerPlayer p) {
  var life=Titan.alive.get(boss);
  return p!=null&&life!=null&&life.members.contains(Isekai.id(p))&&p.m_284548_()==boss.m_9236_()&&!p.m_5833_()&&!p.m_7500_()
      &&PactAscent.inRoom(p,r)&&!PactShadowVeil.active(p)
      &&PactTerrain.inside(r,p.m_20185_()-r.x-.5,p.m_20186_(),p.m_20189_()-.5);
 }
 static void vanish(ServerPlayer p){
  for(Room r:PactAscent.runs.keySet()){
   if(!r.party.contains(Isekai.id(p))||!(r.chief instanceof Mob boss))continue;
   var life=Titan.alive.get(boss);
   if(life==null)continue;
   life.open.remove(Isekai.id(p));
   if(boss.m_5448_()==p||Isekai.id(p).equals(life.focus.selected)){
    boss.m_6710_(null);
    boss.m_21573_().m_26573_();
    life.focus.next=0;life.focus.impulseTicks=0;
    tick(r,boss,life);
   }
  }
 }
 static void tick(Room r,Mob boss,Titan.Life life){
  if(life.hp<=0||!boss.m_6084_())return;
  long now=boss.m_9236_().m_46467_();
  var state=life.focus;
  // Veil can synchronously invoke tick twice in one server tick. Re-evaluate target immediately,
  // but don't advance the movement envelope twice.
  if(state.lastMotion!=now){
   state.lastMotion=now;
   state.motion(boss,life);state.chaseRange(r,boss);state.stance(boss,life,now);state.advanceImpulse(r,boss,life);
  }
  ServerPlayer current=boss.m_5448_() instanceof ServerPlayer p?p:null;
  if(holding(life)&&valid(r,boss,current))return;
  if(state.phase==life.phase&&now<state.next&&valid(r,boss,current)&&Isekai.id(current).equals(state.selected)){
   state.pursue(r,boss,life,current,now);return;
  }
  if(current==null&&now<state.next&&state.selected==null)return;
  var candidates=new ArrayList<ServerPlayer>(5);
  for(UUID id:r.party){
   var player=boss.m_20194_().m_6846_().m_11259_(id);
   if(player==null&&state.occupants.containsKey(id))player=state.occupants.get(id).get();
   if(valid(r,boss,player))candidates.add(player);
  }
  state.choose(r,boss,life,candidates,now);
 }
 void choose(Room r,Mob boss,Titan.Life life,List<ServerPlayer> team,long now){
  if(holding(life)&&boss.m_5448_() instanceof ServerPlayer p&&valid(r,boss,p))return;
  var profile=profile(life.signature);
  ServerPlayer best=null;
  double high=-Double.MAX_VALUE;
  int count=0;
  for(ServerPlayer p:team)if(valid(r,boss,p))count++;
  boolean rotate=now-since>=profile.rotation()&&count>1;
  for(ServerPlayer p:team){
   if(!valid(r,boss,p))continue;
   UUID id=Isekai.id(p);
   occupants.put(id,new java.lang.ref.WeakReference<>(p));
   var stats=PactEncounter.stats(r,p);
   double activity=(double)stats.damage+2.0*stats.given+50.0*stats.rescues;
   double delta=Math.max(0,activity-samples.getOrDefault(id,0.0));
   samples.put(id,activity);
   boolean last=id.equals(selected);
   if(last&&rotate)continue;
   double score=profile.threat()*Math.min(8,Math.log1p(delta))+profile.proximity()*6/(1+Math.sqrt(boss.m_20280_(p))/8)
     +(boss.m_142582_(p)?2.5:0)+(last?2:0);
   if(last&&now-since<40)score+=20;
   // Stable tie break, then deliberately rotate after the per-family focus window.
   if(score>high||score==high&&best!=null&&id.compareTo(Isekai.id(best))<0){high=score;best=p;}
  }
  UUID id=best==null?null:Isekai.id(best);
  if(!Objects.equals(id,selected)){selected=id;since=now;stalled=0;tracked=false;impulseTicks=0;}
  phase=life.phase;next=now+(best==null?4:10);
  if(best!=boss.m_5448_()){
   boss.m_21573_().m_26573_();boss.m_6710_(best);nextPath=0;
  }
  if(best!=null&&!holding(life))pursue(r,boss,life,best,now);
 }
}
