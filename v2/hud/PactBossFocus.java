package vn.isekai;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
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
 private int phase,recoveryPhase=Integer.MIN_VALUE;
 private static final UUID WINDUP=UUID.fromString("b001d576-1461-466f-94d3-4293b5fcac28");
 private static final UUID CHASE_RANGE=UUID.fromString("b001d576-1461-466f-94d3-4293b5fcac29");
 private int braking,range,impulseTicks,stalled;
 private double impulseX,impulseZ,impulseY,lastX,lastZ,pathSpeed=.68,lastYaw=Double.NaN,holdYaw;
 private long nextPath,lastPath=Long.MIN_VALUE/2,nextStop,lastMotion=Long.MIN_VALUE;
 private boolean held,tracked,wall;
 private PactBossRecovery.Spot escape;
 private long escapingUntil,nextEscape;
 private UUID escapeTarget;
 private int escapePhase;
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
 static boolean wallPressure(Room r,Mob boss){
  var b=boss.m_20191_();double lo=PactTerrain.lo(r),hi=PactTerrain.hi(r)+1;
  if(Math.min(Math.min(b.f_82288_-r.x-lo,r.x+hi-b.f_82291_),Math.min(b.f_82290_-lo,hi-b.f_82293_))<1.20)return true;
  // Interior obstacle pins are also relevant; require two blocked directions.
  int blocked=0;
  for(double[] d:new double[][]{{.75,0},{-.75,0},{0,.75},{0,-.75}})
   if(!safeAt(r,boss,boss.m_20185_()+d[0],boss.m_20186_(),boss.m_20189_()+d[1]))blocked++;
  return blocked>=2;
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
   if(held){held=false;nextPath=0;tracked=false;lastMode=Mode.SEARCH;}
   double desired=boss.m_146908_(),smoothed=turn(lastYaw,desired,p.turn());
   lastYaw=((smoothed%360+540)%360)-180;
   if(Math.abs(((desired-smoothed)%360+540)%360-180)>.01){
    boss.m_146922_((float)lastYaw);boss.m_5616_((float)lastYaw);
   }
  }
 }
 /** Safe magical relocation only after repeated failure of ordinary paths.
  * Check the entire volume, floor footprint, live creatures and line of sight.
  * There is no damage, target displacement or block change. */
 static boolean landing(Room r,Mob boss,ServerPlayer target,double x,double z){
  if(!safeAt(r,boss,x,80,z))return false;
  var box=offsetBox(boss,x,80,z);var level=boss.m_9236_();
  double lo=PactTerrain.lo(r),hi=PactTerrain.hi(r)+1;
  if(Math.min(Math.min(box.f_82288_-r.x-lo,r.x+hi-box.f_82291_),Math.min(box.f_82290_-lo,hi-box.f_82293_))<.9)return false;
  for(double xx:new double[]{box.f_82288_+.10,box.f_82291_-.10})for(double zz:new double[]{box.f_82290_+.10,box.f_82293_-.10}){
   var feet=new AABB(xx-.08,79.82,zz-.08,xx+.08,80.01,zz+.08);
   if(!level.m_186434_(boss,feet).iterator().hasNext())return false;
  }
  // Exclude any living actor, not just the selected target. A five-block
  // nominal offset cannot crowd another party member hidden behind them.
  if(!level.m_6443_(LivingEntity.class,box.m_82400_(1.5),e->e!=boss&&e.m_6084_()).isEmpty())return false;
  double d=Math.hypot(x-target.m_20185_(),z-target.m_20189_());
  if(d<4||d>9&&d>Math.hypot(boss.m_20185_()-target.m_20185_(),boss.m_20189_()-target.m_20189_())-3)return false;
  var eye=new Vec3(x,80+Math.min(2,boss.m_20206_()*.75),z);
  return target.m_284548_().m_45547_(new ClipContext(eye,target.m_146892_(),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,boss)).m_6662_()==HitResult.Type.MISS;
 }
 void warn(Room r,Mob boss,Titan.Life life,PactBossRecovery.Spot at,boolean done){
  for(UUID uid:r.party){
   var p=boss.m_20194_().m_6846_().m_11259_(uid);
   if(p==null&&occupants.containsKey(uid))p=occupants.get(uid).get();
   if(!valid(r,boss,p)||p.f_8906_==null)continue;
   Isekai.bar(p,done?"§6Boss đã đổi vị trí • cảnh giác":"§e⚠ Boss sắp thoát góc • giữ khoảng cách");
   // Distinct harmless destination ring, confined to the current room.
   for(int i=0;i<12;i++){
    double a=i*Math.PI/6;
    double radius=Math.max(.8,Math.min(2.5,(boss.m_20191_().f_82291_-boss.m_20191_().f_82288_)/2+.5));
    double x=at.x()+radius*Math.cos(a),z=at.z()+radius*Math.sin(a);
    if(PactTerrain.inside(r,x-r.x-.5,80,z-.5))PactSignals.particle(p,PactSignals.GOLD,x,80.25,z,1);
   }
  }
 }
 static boolean recoveryHeld(Room r,Titan.Life life){
  var cast=Combat.casts.get(r);
  return holding(life)||cast!=null&&cast.left>0
   ||PactPantheon.applies(r.plan)&&PactFrontier.map(r).due>0;
 }
 // Samples represent continuous active pursuit, never a previous cast, stun,
 // scripted warning or phase. Preserve the existing recovery cooldown.
 void noteRecoveryPause(boolean paused,int phase,long now){
  boolean phaseChanged=recoveryPhase!=phase;
  recoveryPhase=phase;
  if(!paused&&!phaseChanged)return;
  stalled=0;tracked=false;
  if(escape!=null){escape=null;nextEscape=Math.max(nextEscape,now+PactBossRecovery.RETRY);}
 }
 boolean recover(Room r,Mob boss,Titan.Life life,ServerPlayer target,long now,boolean paused){
  if(escape!=null){
   if(paused||!valid(r,boss,target)||!Objects.equals(escapeTarget,Isekai.id(target))||escapePhase!=life.phase){
    escape=null;nextEscape=now+PactBossRecovery.RETRY;return false;
   }
   if(now<escapingUntil){
    boss.m_21573_().m_26573_();life.wait=Math.max(2,life.wait);
    // Keep the warned point readable through the windup without moving it.
    if(escapingUntil-now==8)warn(r,boss,life,escape,false);
    return true;
   }
   var at=escape;escape=null;
   // Revalidate live geometry and players at the end of warning; never
   // change the announced landing point silently.
   if(!landing(r,boss,target,at.x(),at.z())){nextEscape=now+PactBossRecovery.RETRY;return false;}
   boss.m_21573_().m_26573_();boss.m_20334_(0,0,0);
   boss.m_6021_(at.x(),80,at.z());boss.f_19789_=0;
   warn(r,boss,life,at,true);
   nextEscape=now+PactBossRecovery.COOLDOWN;stalled=0;tracked=false;nextPath=0;impulseTicks=0;
   return true;
  }
  if(paused||!valid(r,boss,target)||!PactBossRecovery.due(stalled,now,nextEscape))return false;
  escape=PactBossRecovery.choose(boss.m_20185_(),boss.m_20189_(),target.m_20185_(),target.m_20189_(),(x,z)->landing(r,boss,target,x,z));
  if(escape==null){nextEscape=now+PactBossRecovery.RETRY;return false;}
  escapeTarget=Isekai.id(target);escapePhase=life.phase;escapingUntil=now+PactBossRecovery.WARN;
  boss.m_21573_().m_26573_();life.wait=Math.max(2,life.wait);warn(r,boss,life,escape,false);return true;
 }
 void pursue(Room r,Mob boss,Titan.Life life,ServerPlayer p,long now){
  boolean paused=recoveryHeld(r,life);
  noteRecoveryPause(paused,life.phase,now);
  if(holding(life)||p==null||!valid(r,boss,p))return;
  if(recover(r,boss,life,p,now,paused))return;
  var profile=profile(life.signature);
  boss.m_21563_().m_24960_(p,(float)profile.turn(),10F);
  double tx=p.m_20185_()-boss.m_20185_(),tz=p.m_20189_()-boss.m_20189_(),distance=Math.hypot(tx,tz);
  long clock=now+life.signature*7L+life.phase*11L;
  // The actor and target do not move during this synchronous navigation decision.
  boolean visible=boss.m_142582_(p);
  if(now-lastPath>=8)wall=wallPressure(r,boss);
  int intensity=intensity(life.hp,life.max);
  Mode mode=tactic(life.signature,intensity,false,true,distance,visible,stalled,wall,clock);
  pathSpeed=ease(pathSpeed,pathSpeed(profile,mode),.035);
  var nav=boss.m_21573_();nav.m_26517_(pathSpeed);
  // Short tactical windows may change the route, but never replan more frequently than once per 8 ticks.
  if(now<nextPath&&(mode==lastMode||now-lastPath<8))return;
  if(now-lastPath<8)return;
  if(!paused){
   if(tracked){
    double movement=Math.hypot(boss.m_20185_()-lastX,boss.m_20189_()-lastZ);
    stalled=PactBossRecovery.blocked(distance,visible,movement,wall)?Math.min(4,stalled+1):0;
   }
   tracked=true;lastX=boss.m_20185_();lastZ=boss.m_20189_();
  }
  mode=tactic(life.signature,intensity,false,true,distance,visible,stalled,wall,clock);
  nextPath=now+roomRefresh(profile,r.id);lastPath=now;lastMode=mode;
  if(mode==Mode.STRAFE||mode==Mode.RETREAT||mode==Mode.RECOVER){
   int direction=(Math.floorDiv(clock,profile.cycle())+life.signature)%2==0?1:-1;
   // Two path attempts at most: try a safe lateral route, otherwise native pursuit. No teleport fallback.
   for(int attempt=0;attempt<2;attempt++){
    int side=attempt==0?direction:-direction;
    var step=offset(profile,mode,tx,tz,attempt,side);
    if(mode==Mode.RETREAT&&attempt!=0)break;
    if(Math.hypot(step.x(),step.z())<.25||!safeSweep(r,boss,step.x(),step.z()))continue;
    if(nav.m_26519_(boss.m_20185_()+step.x(),boss.m_20186_(),boss.m_20189_()+step.z(),pathSpeed))return;
   }
  }
  // Native pathfinding can climb normal steps and go around opaque cover. Retain the existing melee goal.
  if(distance>2.1||!visible||mode==Mode.RECOVER)nav.m_5624_(p,pathSpeed);
 }
 static boolean valid(Room r,Mob boss,ServerPlayer p) {
  var life=Titan.alive.get(boss);
  return p!=null&&life!=null&&life.members.contains(Isekai.id(p))&&p.m_284548_()==boss.m_9236_()&&!p.m_5833_()&&!p.m_7500_()
      &&PactAscent.inRoom(p,r)&&!PactRescue.fallen(p)&&!PactShadowVeil.active(p)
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
   if(holding(life)||state.recoveryPhase!=life.phase)state.noteRecoveryPause(holding(life),life.phase,now);
   state.motion(boss,life);state.chaseRange(r,boss);state.stance(boss,life,now);state.advanceImpulse(r,boss,life);
  }
  ServerPlayer current=boss.m_5448_() instanceof ServerPlayer p?p:null;
  if(holding(life)&&valid(r,boss,current)){
   if(state.escape!=null){state.escape=null;state.nextEscape=now+PactBossRecovery.RETRY;}
   return;
  }
  if(state.phase==life.phase&&now<state.next&&valid(r,boss,current)&&Isekai.id(current).equals(state.selected)){
   state.pursue(r,boss,life,current,now);return;
  }
  if(current==null&&now<state.next&&state.selected==null)return;
  var candidates=new ArrayList<ServerPlayer>(5);
  for(UUID id:r.party){
   var player=boss.m_20194_().m_6846_().m_11259_(id);
   if(player==null&&state.occupants.containsKey(id))player=state.occupants.get(id).get();
   if(player!=null)candidates.add(player);
  }
  state.choose(r,boss,life,candidates,now);
 }
 void choose(Room r,Mob boss,Titan.Life life,List<ServerPlayer> team,long now){
  if(holding(life)&&boss.m_5448_() instanceof ServerPlayer p&&valid(r,boss,p))return;
  var profile=profile(life.signature);
  ServerPlayer best=null;
  double high=-Double.MAX_VALUE;
  // Build one local eligibility snapshot. Never reuse across ticks, death or veil.
  var eligible=new ArrayList<ServerPlayer>(team.size());
  for(ServerPlayer p:team)if(valid(r,boss,p))eligible.add(p);
  int count=eligible.size();
  boolean rotate=now-since>=profile.rotation()&&count>1
    &&(stalled<2||!wall);
  for(ServerPlayer p:eligible){
   UUID id=Isekai.id(p);
   var ref=occupants.get(id);if(ref==null||ref.get()!=p)occupants.put(id,new java.lang.ref.WeakReference<>(p));
   var stats=PactEncounter.stats(r,p);
   double activity=(double)stats.damage+2.0*stats.given+50.0*stats.rescues;
   double delta=Math.max(0,activity-samples.getOrDefault(id,0.0));
   samples.put(id,activity);
   boolean last=id.equals(selected);
   if(last&&rotate)continue;
   double score=profile.threat()*Math.min(8,Math.log1p(delta))+profile.proximity()*6/(1+Math.sqrt(boss.m_20280_(p))/8)
     +(boss.m_142582_(p)?(stalled>=3?12:2.5):0)+(last?2:0);
   if(last&&now-since<40&&stalled<3)score+=20;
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
