package vn.isekai;

import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import static vn.isekai.Pact.*;
import static vn.isekai.Star.*;
import static vn.isekai.Regression.check;

final class Check64 {
 static void test(ServerPlayer p,ServerPlayer q){
  for(int date=100;date<465;date++){
   int[] a=PactJourney.draw(id(p),date);
   check(Arrays.equals(a,PactJourney.draw(id(p),date))&&a[0]!=a[1]&&a[0]<3&&a[1]<3&&a[2]>=3&&a[2]<6,"daily draw");
  }
  check(PactJourney.day(61199)==0&&PactJourney.day(61200)==1,"midnight");
  set(p,"ticket",362);set(p,"mission",8);set(p,"progress",3);set(p,"due",now()+3600);
  PactJourney.daily(p);int stars=get(p,"star");
  for(int i=0;i<3;i++){
   int k=n(p,"task64_"+i);
   for(int j=0;j<=PactJourney.amounts[k];j++)PactJourney.recordTask(p,k);
  }
  check(get(p,"star")==stars+8&&n(p,"life64_6")==3,"daily reward");
  check(n(p,"mission")==8&&n(p,"ticket")==362&&n(p,"progress")==3,"contract");
  set(p,"day64",PactJourney.day(now())-1);PactJourney.daily(p);
  check(n(p,"count64_0")==0&&n(p,"count64_1")==0&&n(p,"count64_2")==0,"rollover");
  clearQuest(p);stars=get(p,"star");
  PactJourney.count(p,0,50);PactJourney.badge(p,0);PactJourney.select(p,1);
  check(get(p,"star")==stars+2&&PactJourney.title(p).equals("Thợ săn"),"one-time badge");
  var w=new CompoundTag();
  for(int j=0;j<3;j++){
   int start=1000+j*1800;
   PactJourney.start(w,start,2);
   int kind=PactJourney.kind(w),goal=w.m_128451_("goal64");
   check(!PactJourney.point(w,"A",(kind+1)%3,start)&&w.m_128451_("score64")==0,"wrong activity");
   for(int k=0;k<goal;k++)check(PactJourney.point(w,k%2==0?"A":"B",kind,start+10)==(k==goal-1),"event goal");
   check(!PactJourney.point(w,"B",kind,start+12)&&w.m_128451_("award64_A")==j+1&&w.m_128451_("award64_B")==j+1,"shared award");
  }
  PactJourney.start(w,6500,1);check(!PactJourney.point(w,"A",PactJourney.kind(w),7100),"event timeout");
  world(p).m_128405_("award64_"+uuid(p),1);stars=get(p,"star");
  PactJourney.collect(p);PactJourney.collect(p);check(get(p,"star")==stars+4,"offline reward");
  social(p,"tao",null,false,"");PactSearch.post(p,2);PactSearch.apply(q,p);
  check(PactSearch.requests.containsKey(id(q))&&team(q,false).isEmpty(),"pending request");
  PactSearch.approve(p,q);check(team(q,false).isEmpty(),"invite consent");
  social(q,"nhan",null,false,"");check(key(p).equals(key(q)),"recruit join");
  var expired=new PactSearch.Ad(key(p),0,now());check(!PactSearch.eligible(p,expired),"listing expiry");
  PactSearch.clear(id(p));social(q,"roi",null,false,"");social(p,"roi",null,false,"");
  social(p,"tao",null,true,"Demo64");var guild=group(p,true);
  guild.m_128405_("site",16);guild.m_128405_("fund",80);
  for(int i=0;i<6;i++)PactHall.contribute(p,3);
  check(PactHall.tier(guild)==1&&guild.m_128451_("renown64")==20&&guild.m_128451_("fund")==80,"guild cap");
  for(int i=0;i<=3;i++){
   guild.m_128405_("renown64",PactHall.price[i]);
   var b=new PactPark(p,16,p.m_284548_());b.design(guild);
   for(int j=0;j<4;j++){
    var pos=PactPark.at(16,PactHall.dx[j],1,PactHall.dz[j]);
    check(PactHall.block[j].equals(b.plan.get(pos))==(i>=j),"hall unlock");
    check(PactHall.station(16,pos.m_123341_(),pos.m_123342_(),pos.m_123343_())==j,"station");
   }
  }
  set(p,"mode64",2);set(p,"mana",30);put(p,"step",2);put(p,"bond",17);
  check(!PactHall.trigger(p,false),"absent spirit");
  var pet=Menagerie.pets.get(0).m_20615_(p.m_284548_());
  pet.m_6034_(p.m_20185_(),p.m_20186_(),p.m_20189_());Menagerie.followers.put(id(p),pet);
  try{
   check(PactHall.trigger(p,false)&&n(p,"mana")==48&&!PactHall.trigger(p,true),"spirit cooldown");
   check(get(p,"bond")==17&&get(p,"step")==2,"bond");
   set(p,"mode64",1);set(p,"petReady64",0);p.m_21153_(4);
   check(PactHall.trigger(p,false)&&p.m_21223_()==9,"guardian");
  }finally{Menagerie.followers.remove(id(p));pet.m_146870_();}
  Map<Integer,Link> links=new HashMap<>();
  PactJourney.menu(p,links);PactHall.petMenu(p,links);PactHall.menu(p,links);PactSearch.menu(p,links,-1);
  for(var a:links.keySet())check(a>=0&&a<54,"menu bounds");
  new Panel(6,p.m_150109_(),links);
  System.out.println("COMMUNITY PASS daily, contract, achievements, events, offline award, party consent, island, spirit, menus");
 }
}
