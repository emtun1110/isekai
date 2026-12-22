package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class PactShadowMark {
 private static final Map<ServerPlayer,Chain> active=new WeakHashMap<>();
 private static final int HIT_INTERVAL=11;
 private static final class Chain {
  final Mob target;final int rank,marked,page;final ServerLevel level;final Isekai.Room room;final int phase;
  int blink=-1,next=-1,attempts,landed;float bonus;
  Chain(ServerPlayer p,Mob target,int rank,int now){
   this.target=target;this.rank=rank;marked=now;page=Pact.n(p,"page");level=p.m_284548_();room=PactEncounter.room(p);phase=room==null?0:room.phase;
  }
 }
 static int effectTicks(ServerPlayer p){
  var c=active.get(p);if(c==null)return 0;
  return c.next<0?Math.max(0,300-(Star.tick-c.marked)):Math.max(1,c.next-Star.tick+(5-c.attempts)*HIT_INTERVAL);
 }
 static boolean pending(ServerPlayer p){return active.containsKey(p);}
 static boolean cancel(ServerPlayer p){var c=active.get(p);if(c==null)return false;finish(p,c,0);return true;}
 private static void finish(ServerPlayer p,Chain c,int reduction){
  if(active.remove(p,c)){PactShadowFxServer.stop(p,PactShadowFxPlan.MARK);PactJobCombat.shadowCooldownStart(p,3,PactShadowCatalog.stats(3,c.rank).cooldown()*20*(100-reduction)/100);}
 }
 static int cooldownPercent(boolean markOnly,int landed,boolean killed){
  return markOnly?50:landed>=3?30:killed?20:0;
 }
 static double aim(Vec3 origin,Vec3 direction,AABB b){
  double[] o={origin.f_82479_,origin.f_82480_,origin.f_82481_};
  double[] d={direction.f_82479_,direction.f_82480_,direction.f_82481_};
  double[] lo={b.f_82288_,b.f_82289_,b.f_82290_},hi={b.f_82291_,b.f_82292_,b.f_82293_};
  double at=0,end=10;
  for(int i=0;i<3;i++){
   if(Math.abs(d[i])<1e-8){if(o[i]<lo[i]||o[i]>hi[i])return Double.POSITIVE_INFINITY;continue;}
   double x=(lo[i]-o[i])/d[i],y=(hi[i]-o[i])/d[i];at=Math.max(at,Math.min(x,y));end=Math.min(end,Math.max(x,y));
   if(at>end)return Double.POSITIVE_INFINITY;
  }
  return at;
 }
 static Mob target(ServerPlayer p,int range){
  var direction=p.m_20154_();var eye=p.m_20299_(1f);Mob best=null;double dist=Double.POSITIVE_INFINITY;
  for(var m:p.m_284548_().m_6443_(Mob.class,p.m_20191_().m_82400_(range),e->PactShadowDash.eligible(p,e)&&p.m_142582_(e))){
   double t=aim(eye,direction,m.m_20191_());if(t<=range&&t<dist){dist=t;best=m;}
  }
  return best;
 }
 private static boolean valid(ServerPlayer p,Chain c){
  return Pact.n(p,"page")==c.page&&p.m_284548_()==c.level&&PactEncounter.room(p)==c.room&&(c.room==null||c.room.phase==c.phase)&&
   PactShadowDash.eligible(p,c.target)&&p.m_20280_(c.target)<=225&&p.m_142582_(c.target);
 }
 private static Vec3 behind(ServerPlayer p,Mob m){
  var look=m.m_20154_();double len=Math.hypot(look.f_82479_,look.f_82481_);
  if(len<.001)return null;
  var start=p.m_20182_();
  for(double space:new double[]{1.35,1.65,2}){
   var end=new Vec3(m.m_20185_()-look.f_82479_*space/len,m.m_20186_(),m.m_20189_()-look.f_82481_*space/len);
   if(start.m_82554_(end)>225||PactShadowDash.intersects(PactShadowDash.box(p,end),m.m_20191_()))continue;
   var feet=PactShadowDash.box(p,new Vec3(end.f_82479_,end.f_82480_-.15,end.f_82481_));
   if(!p.m_284548_().m_186434_(p,feet).iterator().hasNext())continue;
   var delta=new Vec3(end.f_82479_-start.f_82479_,end.f_82480_-start.f_82480_,end.f_82481_-start.f_82481_);
   int steps=Math.max(1,(int)Math.ceil(Math.sqrt(start.m_82554_(end))/PactShadowDash.STEP));
   boolean clear=true;
   for(int i=1;i<=steps;i++)if(!PactShadowDash.safe(p,PactShadowDash.box(p,PactShadowDash.point(start,delta,i/(double)steps)))){
    clear=false;break;
   }
   if(clear)return end;
  }
  return null;
 }
 static boolean press(ServerPlayer p,int rank,boolean veiled){
  var c=active.get(p);int now=Star.tick;
  if(veiled||rank<1||rank>PactShadowCatalog.MAX){if(c!=null)cancel(p);return false;}
  if(c==null){
   if(PactJobCombat.shadowCooldownTicks(p,3)>0||Pact.n(p,"mana")<PactShadowCatalog.stats(3,rank).mana())return false;
   var m=target(p,10);if(m==null)return false;
   Pact.inc(p,"mana",-PactShadowCatalog.stats(3,rank).mana());active.put(p,new Chain(p,m,rank,now));
   PactShadowFxServer.play(p,PactShadowFxPlan.MARK,m.m_20182_(),m.m_20182_(),m.m_19879_(),300,0);
   Isekai.bar(p,"Đã đánh dấu • bấm lại sau 1 giây");return true;
  }
  tick(p);if(active.get(p)!=c)return false;
  if(c.next>=0)return false;
  if(c.blink<0){
   if(now-c.marked<20)return false;
   var aimed=target(p,10);if(aimed!=null&&aimed!=c.target){cancel(p);return false;}
   Vec3 spot=behind(p,c.target);if(spot==null){cancel(p);return false;}
   PactShadowFxServer.play(p,PactShadowFxPlan.BLINK,p.m_20182_(),spot,-1,12,0);PactShadowDash.go(p,spot);
   c.blink=now;Isekai.bar(p,"Đã áp sát • bấm lại sau 0,5 giây");return true;
  }
  if(now-c.blink<10)return false;
  var aimed=target(p,10);if(aimed!=null&&aimed!=c.target){cancel(p);return false;}
  c.next=now;Isekai.bar(p,"Liên kích • mục tiêu đã đánh dấu");return true;
 }
 static void tick(ServerPlayer p){
  var c=active.get(p);if(c==null)return;int now=Star.tick;
  if(!PactJobCombat.canCast(p)||!valid(p,c)){cancel(p);return;}
  if(c.next<0){
   if(now-c.marked>=300)finish(p,c,cooldownPercent(c.blink<0,0,false));
   return;
  }
  if(now<c.next)return;
  boolean bonus=c.attempts==5;
  float damage=bonus?c.bonus*.25f:PactShadowCatalog.stats(3,c.rank).power()/5f;
  float before=c.target.m_21223_();
  Pact.strike(p,c.target,damage);
  float dealt=Math.max(0,before-c.target.m_21223_());
  if(!bonus){
   c.attempts++;
   if(dealt>0){c.landed++;c.bonus+=damage;}
  }
  PactShadowFxServer.play(p,bonus?PactShadowFxPlan.IMPACT:PactShadowFxPlan.COMBO,c.target.m_20182_(),c.target.m_20182_(),c.target.m_19879_(),12,c.attempts);
  boolean killed=!c.target.m_6084_()&&dealt>0;
  if(killed||bonus||c.attempts==5&&c.landed<3){finish(p,c,cooldownPercent(false,c.landed,killed));return;}
  c.next=now+HIT_INTERVAL;
 }
}
