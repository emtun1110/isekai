package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** Ephemeral state only: cannot live across professions, presets, rooms, worlds, logout or death. */
final class PactCareerRuntime {
 private static final Map<ServerPlayer,Context> contexts=new WeakHashMap<>();
 record Damage(Mob mob,float total){}
 private static final class Burst{
  final int start,range;
  final PactCareerBurstPlan.Plan plan;
  final List<Damage> targets;
  int next=1;
  Burst(int tick,int range,PactCareerBurstPlan.Plan plan,List<Damage> targets){
   start=tick;this.range=range;this.plan=plan;this.targets=List.copyOf(targets);
  }
 }
 private record Charge(int tick,Vec3 origin){}
 private static final class Context{
  final int kit,page,phase;
  final ServerLevel world;
  final Isekai.Room room;
  PactCareerSignature.Progress progress=PactCareerSignature.Progress.EMPTY;
  final int[] active=new int[5];
  Burst burst;
  Charge charge;
  Context(ServerPlayer p,int kit){
   this.kit=kit;page=Pact.n(p,"page");world=p.m_284548_();room=PactEncounter.room(p);phase=room==null?0:room.phase;
  }
  boolean valid(ServerPlayer p){
   var k=PactJobCombat.kit(p);
   return k!=null&&k.id()==kit&&Pact.n(p,"page")==page&&p.m_284548_()==world&&PactEncounter.room(p)==room
    &&(room==null||room.phase==phase)&&PactJobCombat.canCast(p);
  }
 }
 private static Context state(ServerPlayer p){
  var k=PactJobCombat.kit(p);if(k==null||k.id()==26)return null;
  var c=contexts.get(p);
  if(c==null||!c.valid(p)){c=new Context(p,k.id());contexts.put(p,c);}
  return c;
 }
 static boolean has(ServerPlayer p){return contexts.containsKey(p);}
 static boolean bursting(ServerPlayer p){var c=contexts.get(p);return c!=null&&c.valid(p)&&c.burst!=null;}
 static void clear(ServerPlayer p){contexts.remove(p);}
 static void armCharge(ServerPlayer p){
  var c=state(p);if(c!=null)c.charge=new Charge(Star.tick,p.m_20182_());
 }
 static boolean cancelCharge(ServerPlayer p){
  var c=contexts.get(p);if(c==null||c.charge==null)return false;
  c.charge=null;return true;
 }
 static boolean acceptRelease(ServerPlayer p){
  var c=contexts.get(p);if(c==null||c.charge==null)return false;
  var q=c.charge;c.charge=null;
  int age=Star.tick-q.tick;
  return c.valid(p)&&age>=19&&age<=80&&p.m_20182_().m_82554_(q.origin)<=4;
 }
 static boolean ready(ServerPlayer p,int slot,int target){
  var c=state(p);if(c==null)return false;
  var d=PactCareerSignature.design(c.kit);
  if(d.sameTarget()&&target>=0&&c.progress.target()>=0&&target!=c.progress.target())return false;
  return PactCareerSignature.ready(d,c.progress,slot,Star.tick);
 }
 static String complete(ServerPlayer p,int slot,boolean success,int flags,int target,boolean spent){
  var c=state(p);if(c==null)return "";
  var d=PactCareerSignature.design(c.kit);
  // A ready charge on a different target must not be consumed accidentally.
  if(d.spend(slot)&&!spent)return d.name()+" "+PactCareerSignature.current(c.progress,Star.tick).charges()+"/"+d.cap();
  c.progress=PactCareerSignature.after(d,c.progress,slot,Star.tick,success,flags,target);
  return spent&&success?"§d"+d.name()+" • BỘC PHÁT":d.name()+" "+c.progress.charges()+"/"+d.cap();
 }
 static int effectTicks(ServerPlayer p,int slot){
  var c=contexts.get(p);return c==null||slot<0||slot>=5||!c.valid(p)?0:Math.max(0,c.active[slot]-Star.tick);
 }
 static void effect(ServerPlayer p,int slot,int seconds){
  var c=state(p);if(c!=null&&slot>=0&&slot<5)c.active[slot]=Math.max(c.active[slot],Star.tick+Math.min(30,Math.max(0,seconds))*20);
 }
 static float firstFraction(int kit){return PactCareerBurstPlan.forKit(kit).hits().get(0).percent()/100f;}
 static void burst(ServerPlayer p,int range,List<Damage> damage){
  var c=state(p);if(c==null||damage.isEmpty()||c.burst!=null)return;
  var plan=PactCareerBurstPlan.forKit(c.kit);
  c.burst=new Burst(Star.tick,range,plan,damage);
  effect(p,4,(plan.duration()+19)/20);
 }
 static void tick(ServerPlayer p){
  var c=contexts.get(p);if(c==null)return;
  if(!c.valid(p)){
   if(c.charge!=null){PactJobCombat.cancelCareerCharge(p);PactFlow.charging.remove(Star.id(p));}
   clear(p);return;
  }
  if(c.charge!=null&&(Star.tick-c.charge.tick>80||p.m_20182_().m_82554_(c.charge.origin)>4)){
   PactJobCombat.cancelCareerCharge(p);PactFlow.charging.remove(Star.id(p));Isekai.bar(p,"Đã ngắt tụ lực.");
  }
  c.progress=PactCareerSignature.current(c.progress,Star.tick);
  var b=c.burst;
  if(b!=null){
   var hit=b.plan.hits().get(b.next);
   if(Star.tick-b.start>=hit.tick()){
    for(var d:b.targets)if(PactShadowDash.eligible(p,d.mob)&&p.m_142582_(d.mob)&&p.m_20280_(d.mob)<=b.range*b.range)
     Pact.strike(p,d.mob,d.total*hit.percent()/100f);
    if(++b.next==b.plan.hits().size())c.burst=null;
   }
  }
  if(c.charge==null&&c.burst==null&&c.progress.charges()==0&&Arrays.stream(c.active).allMatch(x->x<=Star.tick))clear(p);
 }
 /** Short, collision-checked mobility; unlike Ảnh Bộ it is a single quick step. */
 static boolean dash(ServerPlayer p,int kit,int rank){
  double length=PactCareerCatalog.dashDistance(kit,rank);
  Vec3 origin=p.m_20182_(),dir=p.m_20154_();
  double len=Math.hypot(dir.f_82479_,dir.f_82481_);if(len<1e-5)return false;
  Vec3 direction=new Vec3(dir.f_82479_/len,0,dir.f_82481_/len);
  Vec3 end=origin;
  for(int i=1;i<=Math.ceil(length/.15);i++){
   double t=Math.min(length,i*.15);
   Vec3 pos=PactShadowDash.point(origin,direction,t);
   var box=PactShadowDash.box(p,pos);
   if(!PactShadowDash.safe(p,box))break;
   if(!p.m_284548_().m_6443_(Mob.class,box,m->PactShadowDash.eligible(p,m)&&PactShadowDash.intersects(box,m.m_20191_())).isEmpty())break;
   end=pos;
  }
  if(end.m_82554_(origin)<=.0001)return false;
  p.m_5997_(0,0,0);PactShadowDash.go(p,end);return true;
 }
}
