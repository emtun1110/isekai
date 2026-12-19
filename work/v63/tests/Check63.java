package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import static vn.isekai.Pact.*;
import static vn.isekai.Star.*;
import static vn.isekai.Regression.check;

final class Check63 {
 static void test(ServerPlayer p){
  check(pairs.length==16&&mix.length==16&&PactFlow.bonus.length==18,"catalog");
  int permutations=0;
  for(int a=0;a<4;a++)for(int b=0;b<4;b++)for(int c=0;c<4;c++){
   var flow=new PactFlow.Chain();
   check(!flow.add(a,0)&&!flow.add(b,80),"early proc");
   if(flow.add(c,160)){check(a!=b&&b!=c&&a!=c&&flow.mask==0,"reset");permutations++;}
  }
  check(permutations==24,"permutations");
  var expired=new PactFlow.Chain();
  expired.add(0,1);expired.add(1,82);check(!expired.add(2,83),"timeout");
  for(int type=0;type<11;type++)for(int sign:new int[]{1,-1}){
   var zone=new PactBattle.Zone(type,2,-2,sign,sec+3);
   int danger=0;
   for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++)if(zone.inside(x,z))danger++;
   check(type==8?danger==0:danger>0&&danger<169,"zone "+type);
  }
  for(int type=0;type<11;type++)if(type!=8)for(int x=-7;x<=7;x++)for(int z=-7;z<=7;z++){
   var warning=new PactBattle.Zone(type,x,z,1,sec+3);
   int dots=0;
   for(int a=-6;a<=6;a+=2)for(int b=-6;b<=6;b+=2)if(warning.marker(a,b,true))dots++;
   check(dots>0,"missing warning "+type+" "+x+" "+z);
  }
  var original=p.m_20182_();
  for(int type=0;type<11;type++){
   if(type==8)continue;
   var room=new Run(0,type,0);room.start=sec-6;
   p.m_6034_(room.x+2.5,150,6.5);
   var raid=room.battle;
   raid.step(room,List.of(p),1f);
   var hazard=raid.zone;
   check(hazard!=null&&hazard.due()==sec+3,"notice");
   search:for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++)if(!hazard.inside(x,z)){
    p.m_6034_(room.x+.5+x,150,8.5+z);break search;
   }
   int savedTime=sec;
   try{
    sec+=3;raid.step(room,List.of(p),1f);
    check(raid.zone==null&&raid.stats(p).dodges==1,"resolve "+type);
    sec+=5;raid.step(room,List.of(p),.3f);
    check(raid.zone!=null,"enrage "+type);
    raid.report(room,List.of(p),true);
   }finally{sec=savedTime;}
  }
  p.m_6034_(original.f_82479_,original.f_82480_,original.f_82481_);
  var target=new Vec3(4,3,5);
  for(int i=0;i<18;i++)for(int k=0;k<4;k++)for(boolean fin:new boolean[]{true,false}){
   var art=new PactArt(p,i,k,fin,true,target);
   for(int frame=0;frame<=10;frame++)for(int j=0;j<8;j++){
    var v=art.path(frame*.1,j,8);
    check(Double.isFinite(v.f_82479_+v.f_82480_+v.f_82481_),"geometry");
   }
  }
  var saved=d(p).toString();
  PactFlow.link(p,0);PactFlow.link(p,1);
  check(PactFlow.status(p).contains("2/3"),"chain HUD");
  PactFlow.charge(p);action(p,"ngat");
  check(PactFlow.charging.isEmpty(),"interrupt");
  PactFlow.reset(id(p));check(d(p).toString().equals(saved),"persistent fields");
  set(p,"mana",94);PactFlow.support(p,List.of(p),13);check(n(p,"mana")==100,"mana cap");
  var run=new Run(0,0,0);
  runs.put(id(p),run);p.m_21153_(p.m_21233_()-2);PactFlow.heal(p,p,5);
  check(run.battle.stats(p).healed==2,"effective heal");
  runs.remove(id(p));
  System.out.println("COMBAT PASS 24 chains, 16 pairs, 10 hazards, 12672 points, cancel, mana, healing");
 }
}
