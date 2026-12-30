package vn.isekai;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import static vn.isekai.PactNpcRoutine.*;

final class PactNpcActors {
 static final String DIM="isekai:maydao";
 // Weak keys are the actual resident entities: reloading a save never reuses
 // another world's movement or visitor.
 private static final Map<Entity,Motion> motions=new WeakHashMap<>();
 private static final Set<Entity> fixed=Collections.newSetFromMap(new WeakHashMap<>());
 private record Anchor(Point point,long checked){}
 private static final Map<Entity,Anchor> anchors=new WeakHashMap<>();
 static String name(int id,boolean vale){
  return CloudCast.NAME[id]+" · "+(vale?PactEstate.JOB[id]:CloudCast.ROLE[id]);
 }
 static void clear(){motions.clear();fixed.clear();anchors.clear();}
 static Point pos(Entity e){return new Point(e.m_20185_(),e.m_20189_());}
 static float modelYaw(float yaw){return wrap(yaw+180);}
 static Motion motion(Entity e){return motions.computeIfAbsent(e,ignored->new Motion());}
 static void greet(Entity e,ServerPlayer p){
  if(p.m_9236_()==e.m_9236_()&&Isekai.dim(p.m_284548_()).equals(DIM))
   motion(e).greet(pos(p),p.m_284548_().m_46467_());
 }
 static boolean canStand(ServerLevel level,Point p,double margin){
  for(double x:new double[]{-margin,margin})for(double z:new double[]{-margin,margin}){
   int a=(int)Math.floor(p.x()+x),b=(int)Math.floor(p.z()+z);
   if(!level.m_46749_(new BlockPos(a,286,b))||!Retreat.safe(level,a,286,b))return false;
  }
  return true;
 }
 static Point safeTask(ServerLevel level,Point home,Point target,double margin){
  for(int i=1;i<=8;i++){
   var between=new Point(home.x()+target.x()*i/8,home.z()+target.z()*i/8);
   if(!canStand(level,between,margin))return home;
  }
  return home.plus(target);
 }
 static void legacyPulse(ServerPlayer p,long now){
  if(now%4!=0||!MoonFair.live(p))return;
  VillageHours.receive(p,now);
  for(int id=0;id<CloudCast.POS.length;id++){
   var home=new Point(CloudCast.POS[id][0]+.5,CloudCast.POS[id][1]+.5);
   if(home.distance(pos(p))<=16)legacyTick(p,id,now,home);
  }
 }
 static void legacyTick(ServerPlayer p,int id,long now,Point home){
  if(VillageHours.stamp[id]==now&&now!=0)return;
  var level=p.m_284548_();
  var anchor=new BlockPos(CloudCast.POS[id][0],286,CloudCast.POS[id][1]);
  if(!level.m_46749_(anchor))return;
  var box=new AABB(home.x()-4,284,home.z()-4,home.x()+4,291,home.z()+4);
  Entity hit=null,model=null,plate=null;
  final String title=name(id,false);
  var idTag="md_id"+id;var modelTag="md_vis"+id;var plateTag="md_name"+id;
  for(var e:level.m_6443_(Entity.class,box,e->e.m_19880_().contains(idTag)||e.m_19880_().contains(modelTag)||e.m_19880_().contains(plateTag))){
   var tags=e.m_19880_();
   if(tags.contains(idTag)&&tags.contains("md_cast")){
    // Name all existing hit targets, including copies retained by older saves.
    // Do not replace or despawn any of them to carry out the name change.
    if(e.m_7770_()==null||!title.equals(e.m_7770_().getString()))e.m_6593_(Component.m_237113_(title));
    if(hit==null)hit=e;
   }else if(tags.contains(modelTag)&&model==null)model=e;
   else if(tags.contains(plateTag)&&plate==null)plate=e;
  }
  if(hit==null||model==null)return;
  String selector="execute positioned "+home.x()+" 286 "+home.z()+" run data merge entity @e[type=minecraft:item_display,tag="+modelTag+",distance=..5,limit=1] ";
  if(!fixed.contains(model)){
   // Preserve the same entity, model, pose/item tag and nameplate on existing saves.
   // Name the exact tracked display directly. The billboard update alone uses
   // display NBT; a command selector must not be responsible for the name.
   model.m_6593_(Component.m_237113_(title));
   if(Isekai.cmd(p,selector+"{billboard:\"fixed\"}")>0)fixed.add(model);
  }
  long previous=VillageHours.stamp[id];
  VillageHours.stamp[id]=now;
  if(previous==0||previous>now||now-previous>40){
   VillageHours.skin[id]=0;
   if(VillageHours.hold[id]>now+160)VillageHours.hold[id]=0;
   if(Neighbors.until[id]>now+36)Neighbors.until[id]=0;
   Neighbors.last[id]=0;
  }
  var prior=pos(hit);
  int period=VillageHours.period(p);
  var offset=PactNpcRoutine.task(id,false,now,period);
  var goal=safeTask(level,home,offset,.25);
  // Scripted resident-to-resident letters and rest still have their own pause.
  if(now<Neighbors.until[id]||VillageHours.hold[id]-now>100)goal=prior;
  var frame=motion(hit).update(prior,goal,hit.m_146908_(),now,.16,33,point->canStand(level,point,.25));
  var next=frame.point();
  boolean moving=prior.distance(next)>.001;
  if(moving||Math.abs(wrap(frame.yaw()-hit.m_146908_()))>.1||pos(model).distance(next)>.001
     ||Math.abs(wrap(model.m_146908_()-modelYaw(frame.yaw())))>.1||(plate!=null&&pos(plate).distance(next)>.001)){
   double y=hit.m_20186_();
   hit.m_7678_(next.x(),y,next.z(),frame.yaw(),0);
   model.m_7678_(next.x(),y+.875,next.z(),modelYaw(frame.yaw()),0);
   if(plate!=null)plate.m_6034_(next.x(),y+2.18,next.z());
  }
  VillageHours.step[id]=Math.max(0,Math.min(8,(int)Math.round(4*((next.x()-home.x())*VillageHours.X[id]+(next.z()-home.z())*VillageHours.Z[id]))));
  if(now<VillageHours.bell[id]&&VillageHours.bell[id]-now<=60&&now>=Neighbors.until[id]){
   Neighbors.react(p,id,now);
   VillageHours.bell[id]=0;
  }
  if(now<Neighbors.until[id])return;
  boolean atJob=period!=3&&next.distance(home)>.30;
  int skin=moving?602041+(int)(now/8%2)*10:period==3?602071:atJob?602061:602001;
  if(skin!=VillageHours.skin[id]||now-Neighbors.last[id]>=80||Neighbors.posed[id]){
   VillageHours.skin[id]=skin;
   Neighbors.pose(p,id,false,(int)(now/24%2));
   Neighbors.last[id]=now;
   if(skin==602061)
    Isekai.cmd(p,"particle minecraft:"+Neighbors.fx[id]+" "+next.x()+" 287 "+next.z()+" .16 .12 .16 .01 3 normal @a[distance=..14,tag=!ik_light13]");
  }
 }
 static final double VIEW_RADIUS=24;
 static Point preferred(int id){
  var a=PactEstate.NPC[id];return new Point(a[0]+.5,a[1]+PactVale.Z+.5);
 }
 static Point anchor(ServerLevel l,int id){
  var base=preferred(id);
  for(int radius=0;radius<=2;radius++)for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++){
   if(Math.max(Math.abs(x),Math.abs(z))!=radius)continue;
   var q=base.plus(new Point(x,z));if(canStand(l,q,.31))return q;
  }
  return null; // Never summon into a blocked resident position.
 }
 static Point home(Entity actor,ServerLevel l,int id){
  if(actor==null||!actor.m_6084_()||actor.m_9236_()!=l)return anchor(l,id);
  long now=l.m_46467_();var known=anchors.get(actor);
  if(known!=null&&now>=known.checked&&now-known.checked<20)return known.point;
  var point=anchor(l,id);anchors.put(actor,new Anchor(point,now));return point;
 }
 static boolean nearby(ServerLevel l,double x,double z,Iterable<ServerPlayer> visitors,double radius){
  for(var p:visitors)if(p.m_284548_()==l&&p.m_6084_()&&
      Math.abs(p.m_20186_()-286)<10&&Math.hypot(p.m_20185_()-x,p.m_20189_()-z)<=radius)return true;
  return false;
 }
 static String board(ServerPlayer p,int id){
  var base=preferred(id);int period=VillageHours.phase(p.m_284548_().m_46468_());
  var actor=PactEstate.actors.get("n"+id);
  String place;
  if(actor!=null&&actor.m_6084_()&&actor.m_9236_()==p.m_284548_())
   place="X "+(int)Math.floor(actor.m_20185_())+" Z "+(int)Math.floor(actor.m_20189_());
  else if(PactEstate.here(p)){
   var spot=anchor(p.m_284548_(),id);
   place=spot==null?"Quầy đang bị chặn/chưa tải • ghé bảng chợ":"X "+(int)Math.floor(spot.x())+" Z "+(int)Math.floor(spot.z())+" • tới gần để gặp";
  }else place="Tân làng X "+(int)Math.floor(base.x())+" Z "+(int)Math.floor(base.z());
  return VillageHours.PERIOD[period]+" • "+VillageHours.DAY[id][period]+" • "+place;
 }
 static void tickVale(){
  for(int id=0;id<=PactEstate.NPC.length;id++){
   boolean caravan=id==PactEstate.NPC.length;
   Mob actor=PactEstate.actors.get(caravan?"caravan":"n"+id);
   if(actor==null||!actor.m_6084_()||!(actor.m_9236_() instanceof ServerLevel l)||!Isekai.dim(l).equals(DIM))continue;
   if(!nearby(l,actor.m_20185_(),actor.m_20189_(),l.m_7654_().m_6846_().m_11314_(),VIEW_RADIUS+3))continue;
   long now=l.m_46467_();int period=VillageHours.phase(l.m_46468_());
   var home=caravan?new Point(PactIsles.x(5)+6.5,PactIsles.Z-3.5):home(actor,l,id);
   if(home==null)continue;
   var target=caravan?PactNpcRoutine.caravan(now,period):PactNpcRoutine.task(id,true,now,period);
   // Recheck the current destination and the very next step against the live world.
   var before=pos(actor);
   Point goal=home.plus(target);
   if(!canStand(l,goal,.31))goal=home;
   var frame=motion(actor).update(before,goal,actor.m_146908_(),now,.075,12,point->canStand(l,point,.31));
   var next=frame.point();
   if(before.distance(next)>.001)actor.m_6034_(next.x(),actor.m_20186_(),next.z());
   actor.m_146922_(frame.yaw());actor.m_5616_(frame.yaw());actor.m_5618_(frame.yaw());
   actor.m_146926_(frame.greeting()?0:period==3?20:period==0?0:12);
  }
 }
}
