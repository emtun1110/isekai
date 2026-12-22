package vn.isekai;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class PactShadowDash {
 private static final double[] RANGE={3,3.5,4,4.5,6};
 private static final int[] POWER={10,15,20,25,30};
 static final double STEP=.10;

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
  if(room!=null&&(b.f_82288_<room.x+PactTerrain.lo(room)||b.f_82291_>room.x+PactTerrain.hi(room)+1||b.f_82289_<79.5||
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
 static int cast(ServerPlayer p,int rank,boolean veiled){
  if(rank<1||rank>RANGE.length)return -1;
  int floor=PactEvolution.floor(p);
  double range=RANGE[rank-1]+(floor>=500?1:0);
  var start=p.m_20182_();var v=p.m_20154_();double len=Math.hypot(v.f_82479_,v.f_82481_);
  if(len<.001)return -1;
  var forward=new Vec3(v.f_82479_/len,0,v.f_82481_/len);
  var mobs=p.m_284548_().m_6443_(Mob.class,p.m_20191_().m_82400_(range+1),m->eligible(p,m));
  mobs.sort(Comparator.comparingDouble(p::m_20280_));
  var hits=new LinkedHashSet<Mob>();Vec3 end=start;
  int steps=(int)Math.ceil(range/STEP);
  for(int i=1;i<=steps;i++){
   var candidate=point(start,forward,range*i/steps);var box=box(p,candidate);
   if(!safe(p,box))break;
   end=candidate;
   for(var m:mobs)if(hits.size()<4&&intersects(box,m.m_20191_()))hits.add(m);
  }
  if(end==start)return -1;
  go(p,end);
  if(!veiled){
   if(floor>=600)for(int i=0;i<4;i++)particle(p,point(start,forward,Math.sqrt(start.m_82554_(end))*i/4),false,12);
   float damage=POWER[rank-1]*(floor>=800?1.15f:1f);
   for(var m:hits){Pact.strike(p,m,damage);damage*=.65f;}
   particle(p,start,false,4);particle(p,end,true,5);
  }
  return hits.isEmpty()?0:1;
 }
}
