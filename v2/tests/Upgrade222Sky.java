package vn.isekai;

import java.util.*;
import java.math.BigInteger;
import net.minecraft.server.level.*;
import vn.isekai.PactRegions.Kind;

final class Upgrade222Sky {
 static void check(boolean ok,String name){if(!ok)throw new AssertionError("sky "+name);}
 static void run(ServerLevel level,ServerPlayer p,ServerPlayer idle,java.util.function.Consumer<Boolean> shift){
  var id=Isekai.id(p);
  for(int floor=501;floor<=1000;floor=floor==991?1000:floor+10){
   var r=new Isekai.Room(7,new Stage(BigInteger.valueOf(floor),false,false),false);
   var a=new PactAscent.Run();
   PactAscent.runs.put(r,a);
   for(var q:List.of(p,idle)){
    r.party.add(Isekai.id(q));
    r.spire.runs.put(Isekai.id(q),new Atlas.Run(0));
    Isekai.set(q,"inside",1);
    q.m_7678_(r.x+.5,80,.5,0,0);
   }
   check(new ArenaCache().prepare(level,r),"arena");
   PactSummit.expand(level,r);
   check(Isekai.at(level,r,"execute if block ~-6 79 ~3 red_concrete")>0,"pad "+floor);
   check(Isekai.at(level,r,"execute if block ~ 79 ~ "+PactRegions.zone(floor).stone())>0,"floor "+floor);
   check(PactSky.wave(level,r),"wave");
   check(PactSky.actors(level,r,"ik_sky").size()==1,"native "+floor);
   check(PactSky.actors(level,r,"ik_sky").get(0).m_7755_().getString().contains(PactRegions.zone(floor).enemy()),"name "+floor);
   check(PactSky.actors(level,r,"ik_foe").size()==r.expected,"count");
   check(PactSky.actors(level,r,"ik_echo").size()==(PactSky.has(r,2)?1:0),"echo");
   Isekai.clean(level,r);
   if(floor==501){
    a.earlier.add(id);
    var team=List.of(p,idle);
    for(int i=2;i<r.plan.waves;i++){
     Kind k=PactRegions.round(floor,i,r.plan.waves);
     if(k==Kind.BATTLE)continue;
     r.phase=i-1;
     check(PactSky.wave(level,r)&&r.phase==i&&a.sky.kind==k,"schedule "+k);
     if(PactSky.peace(k))check(PactSky.actors(level,r,"ik_foe").isEmpty(),"quiet "+k);
     if(k==Kind.TRADE)check(PactSky.actors(level,r,"ik_sky_shop").size()==1,"merchant");
     if(k==Kind.HUNT||k==Kind.MINI)check(PactSky.actors(level,r,"ik_elite").size()==1,"elite "+k);
     if(!PactSky.peace(k)){
      Isekai.clean(level,r);r.dead=r.expected;
     }
     boolean block=true;
     for(int t=1;t<=22&&block;t++){
      int j=k==Kind.PUZZLE?PactSky.puzzle(floor,a.sky.progress):k==Kind.TRADE?0:a.sky.target(r);
      p.m_7678_(r.x+.5+6*(j-1),80,3.5,0,0);
      shift.accept(k==Kind.CLAIM||t%2==1);
      r.seconds++;
      block=PactSky.tick(level,r,a,team);
      if(k==Kind.SURVIVE&&t<16||k==Kind.CLAIM&&t<6)check(block,"early "+k);
     }
     check(!block&&a.sky.done&&r.dead==r.expected,"completed "+k);
     check(!a.contributed(Isekai.id(idle)),"idle credit "+k);
     if(k==Kind.TREASURE)check(a.sky.perks.get(id)==PactSky.TOKEN,"token");
     if(k==Kind.TRADE){
      check(a.sky.perks.get(id)==PactSky.POWER&&!a.sky.choose(id,2),"double spend");
      check(PactSky.actors(level,r,"ik_sky_shop").isEmpty(),"shop cleanup");
      PactCheckpoint.save(p,id,r,r.phase,1);
      var copy=new PactAscent.Run();
      PactCheckpoint.restore(p,r,copy,r.phase);
      check(copy.sky.perks.get(id)==PactSky.POWER&&copy.contributed(id),"restore perk");
      PactCheckpoint.clear(p,id,r);
     }
    }
   }
   Isekai.clean(level,r);PactAscent.runs.remove(r);
  }
  System.out.println("SKY REGIONS FORGE PASS");
 }
}
