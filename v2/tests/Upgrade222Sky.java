package vn.isekai;

import java.util.*;
import java.math.BigInteger;
import net.minecraft.server.level.*;
import vn.isekai.PactRegions.Kind;

final class Upgrade222Sky {
 static void check(boolean ok,String name){if(!ok)throw new AssertionError("sky "+name);}
 static void run(ServerLevel level,ServerPlayer p,ServerPlayer idle,java.util.function.Consumer<Boolean> shift,java.util.function.IntFunction<ServerPlayer> make){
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
   check(Isekai.at(level,r,"execute if block ~ 79 ~ "+TowerDirector.zone(r.plan.depth).stone())>0,"floor "+floor);
   check(PactSky.wave(level,r),"wave");
   if(r.spire.elite==0)check(PactSky.actors(level,r,"ik_sky").size()==1,"native "+floor);
   if(r.spire.elite==0)check(PactSky.actors(level,r,"ik_sky").get(0).m_7755_().getString().contains(PactRegions.zone(floor).enemy()),"name "+floor);
   check(PactSky.actors(level,r,"ik_foe").size()==r.expected,"count");
   check(PactSky.actors(level,r,"ik_echo").size()==(PactSky.has(r,2)?1:0),"echo");
   Isekai.clean(level,r);
   Isekai.clean(level,r);PactAscent.runs.remove(r);
  }
  // All director variants use the real wave wrapper and the real tick path, with
  // one active participant and the other seats idle; no force award/receive.
  var covered=new HashSet<String>();
  for(int size=1;size<=5;size++){
   var team=new ArrayList<ServerPlayer>();team.add(p);
   for(int i=1;i<size;i++)team.add(make.apply(300+i));
   var scheduled=new LinkedHashMap<String,int[]>();
   for(int f=2501;f<2700;f++){
    var st=new Stage(BigInteger.valueOf(f),false,false);
    for(int w=2;w<st.waves;w++){
     var o=TowerDirector.preview(st.depth,w,st.waves,st.boss,false).objective();
     scheduled.putIfAbsent(o.name(),new int[]{f,w});
    }
   }
   check(scheduled.size()>=24,"variant coverage "+scheduled.size());
   // First roster tests every variant. Other roster sizes include all families.
   var selected=new HashSet<TowerDirector.Family>();
   for(var e:scheduled.entrySet()){
    int floor=e.getValue()[0],w=e.getValue()[1];
    var r=new Isekai.Room(7,new Stage(BigInteger.valueOf(floor),false,false),false);
    var o=TowerDirector.preview(r.plan.depth,w,r.plan.waves,r.plan.boss,false).objective();
    if(size>1&&!selected.add(o.family()))continue;
    var a=new PactAscent.Run();PactAscent.runs.put(r,a);a.earlier.add(id);
    for(var q:team){
     r.party.add(Isekai.id(q));r.spire.runs.put(Isekai.id(q),new Atlas.Run(0));
     Isekai.set(q,"inside",1);q.m_7678_(r.x+.5+12,80,12.5,0,0);
    }
    if(size>1){var away=Isekai.id(team.get(1));PactReturn.away.put(away,new PactReturn.Seat(r,PactReturn.now()+300_000_000_000L,null,20));
     try{check(PactAscent.count(r)==size-1,"offline scaling");}finally{PactReturn.away.remove(away);}
     check(PactAscent.count(r)==size,"rejoin scaling");}
    r.phase=w-1;
    check(PactSky.wave(level,r)&&r.phase==w&&a.sky.kind==PactRegions.kind(o),"real schedule "+o.name());
    if(PactSky.peace(a.sky.kind))check(PactSky.actors(level,r,"ik_foe").isEmpty(),"peace spawns");
    else {check(PactSky.actors(level,r,"ik_foe").size()==r.expected,"group expected");
     if(a.sky.kind==Kind.HUNT||a.sky.kind==Kind.MINI)check(PactSky.actors(level,r,"ik_elite").size()==1,"elite");
     if(size==1&&o.family()==TowerDirector.Family.PROTECT){
      var point=TowerObjectiveRules.point(o,0,a.sky.seed(r));
      var foes=PactSky.actors(level,r,"ik_foe");
      check(foes.size()>=1,"real enemies threaten core");
      for(var mob:foes)mob.m_6021_(r.x+.5+point.x(),80,.5+point.z());
      p.m_7678_(r.x+12,80,12,0,0);shift.accept(false);
      for(int t=0;t<15;t++){r.seconds++;check(PactSky.tick(level,r,a,team)==false,"active combat pressure");}
      check(a.sky.coreIntegrity==0,"real enemy pressure destroys core");
     }
     Isekai.clean(level,r);r.dead=r.expected;}
    if(a.sky.kind==Kind.TRADE)a.sky.perks.put(id,PactSky.TOKEN);
    var sky=a.sky;
    if(sky.kind==Kind.DEFEND||sky.kind==Kind.CLAIM||sky.kind==Kind.PUZZLE||sky.kind==Kind.BREACH){
     shift.accept(true);
     for(int t=0;t<3;t++){r.seconds++;check(PactSky.tick(level,r,a,team),"held Shift bypass");}
     check(sky.progress==0&&a.hits.isEmpty(),"held Shift credit");
    }
    for(int t=1;t<=64&&!sky.done;t++){
     double x=0,z=0;boolean down=(t%2)==0;
     if(TowerObjectiveRules.spatial(o)&&sky.progress<o.target()){
      var pt=TowerObjectiveRules.point(o,sky.progress,sky.seed(r));x=pt.x();z=pt.z();
      if(TowerObjectiveRules.needsHold(o))down=t>1;
     }else if(sky.kind==Kind.PUZZLE&&sky.progress<4){
      int step=sky.progress; x=6*(PactSky.puzzle(r,step)-1);z=3;
      switch(PactSky.mission(r)){
       case PATROL->{int n=(floor+step)%4;x=new int[]{6,0,-6,0}[n];z=new int[]{0,6,0,-6}[n];}
       case LIGHTS->x=6*(step-1);
       case RELAY->{if(step%2==1){x=0;z=0;}}
       case CHARGE->down=t%4!=1;
       default->{}
      }
     }else if(sky.kind==Kind.TREASURE||sky.kind==Kind.TRADE||sky.kind==Kind.REST){
      x=6*((sky.kind==Kind.TRADE?0:sky.target(r))-1);z=3;
     }
     p.m_7678_(r.x+.5+x,80,z+.5,0,0);shift.accept(down);r.seconds++;PactSky.tick(level,r,a,team);
    }
    check(sky.done&&r.dead==r.expected,"completed "+o.name()+" roster "+size);
    check(a.hits.stream().allMatch(id::equals),"idle credit");
    if(o.family()==TowerDirector.Family.RUNE){
     check(sky.progress==4,"rune completed "+o.name());
     r.phase=w-1;a.hits.clear();check(PactSky.wave(level,r),"retry");
     r.seconds+=59;p.m_7678_(r.x+12,80,12,0,0);check(PactSky.tick(level,r,a,team),"early skip");
     r.seconds++;check(!PactSky.tick(level,r,a,team)&&a.hits.isEmpty()&&r.dead==r.expected,"timeout");
    }
    if(sky.kind==Kind.TREASURE){
     check((sky.perks.get(id)&PactSky.TOKEN)!=0&&sky.earnedTreasure(id),"treasure token and earned claim");
     check(PactFrontier.rewardKind(r,id)==2,"first-clear treasure kind");
    }
    if(o.family()==TowerDirector.Family.PROTECT)check(sky.coreIntegrity>=40,"real repair and objective finish");
    if(sky.kind==Kind.TRADE){check(sky.perks.get(id)==PactSky.POWER&&!sky.choose(id,2),"double spend");
     check(PactSky.actors(level,r,"ik_sky_shop").isEmpty(),"shop cleanup");
     PactCheckpoint.save(p,id,r,r.phase,1);var copy=new PactAscent.Run();PactCheckpoint.restore(p,r,copy,r.phase);
     check(copy.sky.perks.get(id)==PactSky.POWER&&copy.contributed(id),"restore perk");PactCheckpoint.clear(p,id,r);}
    var saved=sky.snapshot();var fresh=new PactSky();fresh.restoreSnapshot(saved);check(fresh.snapshot().equals(saved),"snapshot state");
    covered.add(o.name());Isekai.clean(level,r);PactAscent.runs.remove(r);
   }
  }
  check(covered.size()>=24,"real objectives "+covered.size());
  System.out.println("TOWER DIRECTOR FORGE VARIANTS="+covered.size());
  System.out.println("SKY PARTY 1-5 PASS");
  System.out.println("SKY REGIONS FORGE PASS");
 }
}
