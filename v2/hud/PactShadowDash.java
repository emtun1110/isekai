package vn.isekai;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class PactShadowDash {
 static final double STEP=PactShadowDashPlan.STEP;
 private static final Map<ServerPlayer,Run> runs=new WeakHashMap<>();
 private static final class Run{
  final int rank,page,phase,floor;
  final boolean veiled,second;
  final ServerLevel level;
  final Isekai.Room room;
  final Vec3 start,forward;
  final PactShadowDashPlan plan;
  Vec3 last;Mob target;
  int animation;
  Run(ServerPlayer p,int rank,boolean veiled,boolean second,Vec3 forward,int floor){
   this.rank=rank;this.veiled=veiled;this.second=second;this.forward=forward;this.floor=floor;
   level=p.m_284548_();room=PactEncounter.room(p);phase=room==null?0:room.phase;page=Pact.n(p,"page");
   last=start=p.m_20182_();plan=new PactShadowDashPlan(PactShadowCatalog.dash(rank)+(floor>=500?1:0));
  }
 }
 static boolean pending(ServerPlayer p){return runs.containsKey(p);}
 static int effectTicks(ServerPlayer p){var r=runs.get(p);return r==null?0:r.plan.remaining();}
 static void cancel(ServerPlayer p){var r=runs.get(p);if(r!=null){r.plan.interrupt();finish(p,r);}}


 static boolean eligible(ServerPlayer p,Mob m){
  if(!(m instanceof net.minecraft.world.entity.monster.Enemy)||!m.m_6084_()||m.m_9236_()!=p.m_284548_()||m.m_19880_().contains("ally6"))return false;
  var room=PactEncounter.room(p);
  return room==null?m.m_19880_().stream().noneMatch(t->t.startsWith("ik_room_")):
   m.m_19880_().contains("ik_room_"+room.id);
 }
 static AABB box(ServerPlayer p,Vec3 at){
  var b=p.m_20191_();double dx=at.f_82479_-p.m_20185_(),dy=at.f_82480_-p.m_20186_(),dz=at.f_82481_-p.m_20189_();
  return new AABB(b.f_82288_+dx,b.f_82289_+dy,b.f_82290_+dz,b.f_82291_+dx,b.f_82292_+dy,b.f_82293_+dz);
 }
 static boolean safe(ServerPlayer p,AABB b){
  var l=p.m_284548_();var room=PactEncounter.room(p);
  if(room!=null&&(b.f_82288_<room.x+PactTerrain.lo(room)||b.f_82291_>room.x+PactTerrain.hi(room)+1||b.f_82289_<78.9||
      b.f_82292_>90.5||b.f_82290_<PactTerrain.lo(room)||b.f_82293_>PactTerrain.hi(room)+1))return false;
  for(double x:new double[]{b.f_82288_,b.f_82291_})for(double z:new double[]{b.f_82290_,b.f_82293_}){
   var q=BlockPos.m_274561_(x,b.f_82289_,z);
   if(!l.m_46749_(q)||!l.m_6857_().m_61937_(q))return false;
  }
  // Use block collisions only; hostiles are resolved by the swept body afterwards.
  return !l.m_186434_(p,b).iterator().hasNext();
 }
 static Vec3 point(Vec3 start,Vec3 shift,double t){
  return new Vec3(start.f_82479_+shift.f_82479_*t,start.f_82480_+shift.f_82480_*t,start.f_82481_+shift.f_82481_*t);
 }
 static boolean intersects(AABB a,AABB b){
  return a.f_82288_<b.f_82291_&&a.f_82291_>b.f_82288_&&a.f_82289_<b.f_82292_&&a.f_82292_>b.f_82289_
   &&a.f_82290_<b.f_82293_&&a.f_82293_>b.f_82290_;
 }
 static void go(ServerPlayer p,Vec3 x){p.m_8999_(p.m_284548_(),x.f_82479_,x.f_82480_,x.f_82481_,p.m_146908_(),p.m_146909_());}
 static void particle(ServerPlayer p,Vec3 x,boolean silver,int count){
  Isekai.cmd(p,String.format(Locale.ROOT,"particle minecraft:dust %s 0.85 %.3f %.3f %.3f 0.26 0.31 0.26 0 %d normal",
   silver?"0.83 0.88 0.97":"0.53 0.20 0.81",x.f_82479_,x.f_82480_+.8,x.f_82481_,count));
 }
 static boolean start(ServerPlayer p,int rank,boolean veiled,boolean second){
  if(rank<1||rank>PactShadowCatalog.MAX||pending(p))return false;
  var v=p.m_20154_();double len=Math.hypot(v.f_82479_,v.f_82481_);
  if(len<.001||!safe(p,p.m_20191_()))return false;
  var forward=new Vec3(v.f_82479_/len,0,v.f_82481_/len);
  runs.put(p,new Run(p,rank,veiled,second,forward,PactEvolution.floor(p)));
  PactEvolution.dashStart(p,second);
  if(!veiled)PactShadowFxServer.play(p,PactShadowFxPlan.DASH,p.m_20182_(),p.m_20182_(),p.m_19879_(),30,0);
  return true;
 }
 private static boolean valid(ServerPlayer p,Run r){
  return PactJobCombat.shadow(p)&&PactJobCombat.canCast(p)&&PactJobCombat.shadowWeapon(p)
   &&PactJobCombat.active(p,2)&&PactJobCombat.rank(p,2)==r.rank&&Pact.n(p,"page")==r.page
   &&p.m_284548_()==r.level&&PactEncounter.room(p)==r.room&&(r.room==null||r.room.phase==r.phase)
   &&p.m_20182_().m_82554_(r.last)<.5625;
 }
 static void tick(ServerPlayer p){
  var r=runs.get(p);if(r==null)return;
  if(!valid(p,r)){cancel(p);return;}
  var nearby=r.level.m_6443_(Mob.class,p.m_20191_().m_82400_(2),m->eligible(p,m));
  nearby.sort(Comparator.comparingDouble(p::m_20280_));
  var result=r.plan.advance(distance->{
   var b=box(p,point(r.start,r.forward,distance));
   if(!safe(p,b))return PactShadowDashPlan.Contact.BLOCKED;
   for(var m:nearby)if(intersects(b,m.m_20191_())){r.target=m;return PactShadowDashPlan.Contact.HOSTILE;}
   return PactShadowDashPlan.Contact.CLEAR;
  });
  var end=point(r.start,r.forward,result.distance());
  if(!safe(p,box(p,end))){r.target=null;r.plan.interrupt();finish(p,r);return;}
  if(p.m_20182_().m_82554_(end)>.000001){
   // Small server-authoritative corrections, never a teleport over an unchecked segment.
   p.m_5997_(0,0,0);
   go(p,end);r.last=end;
  }
  // The client follows the caster only for a visible dash; no trail packets during stealth.
  if(result.end()!=PactShadowDashPlan.End.RUNNING)finish(p,r);
 }
 private static void finish(ServerPlayer p,Run r){
  if(!runs.remove(p,r))return;
  var result=r.plan.result();
  var stats=PactShadowCatalog.stats(2,r.rank);
  int ticks=PactShadowDashPlan.cooldown(stats.cooldown()*20,result.end());
  // A repeat still costs its own mana, and cannot reduce a currently running deadline.
  PactJobCombat.shadowCooldownStartAtLeast(p,2,ticks);
  boolean concealed=r.veiled||PactShadowVeil.active(p);
  if(!r.veiled)PactShadowFxServer.stop(p,PactShadowFxPlan.DASH);
  if(result.end()==PactShadowDashPlan.End.HIT&&!concealed&&r.target!=null&&eligible(p,r.target)){
   var target=r.target;var center=target.m_20182_();
   var extra=r.level.m_6443_(Mob.class,target.m_20191_().m_82400_(2),
    m->m!=target&&eligible(p,m)&&m.m_20182_().m_82554_(center)<=4&&target.m_142582_(m));
   extra.sort(Comparator.comparingDouble(m->m.m_20182_().m_82554_(center)));
   float damage=stats.power()*(r.floor>=800?1.15f:1f);
   Pact.combat(p);Pact.strike(p,target,damage);
   for(var m:extra.stream().limit(3).toList()){damage*=.65f;Pact.strike(p,m,damage);}
   PactShadowFxServer.play(p,PactShadowFxPlan.IMPACT,center,center,target.m_19879_(),12,0);
  }
  if(result.end()!=PactShadowDashPlan.End.INTERRUPTED&&PactJobCombat.shadow(p)&&PactJobCombat.canCast(p)){
   PactEvolution.dashFinish(p,r.second);
   if(!r.second&&!concealed)PactEvolution.paid(p,2);
  }else PactEvolution.dashFinish(p,true);
 }
}
