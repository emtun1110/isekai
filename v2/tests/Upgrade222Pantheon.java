package vn.isekai;

import java.util.*;
import net.minecraft.server.level.*;
import static vn.isekai.PactPantheon.*;

final class Upgrade222Pantheon {
 static void check(boolean ok,String what){if(!ok)throw new AssertionError("Pantheon "+what);}
 static void run(Isekai game,ServerLevel l,ServerPlayer p,java.util.function.IntFunction<ServerPlayer> ally){
  var id=Isekai.id(p);
  for(int f:new int[]{499,501,1001}){
   var stage0=new Stage(java.math.BigInteger.valueOf(f),false,false);
   var q=ally.apply(7000+f);var x=Isekai.id(q);
   var r0=new Isekai.Room(78,stage0,false);r0.party.add(x);
   var a0=new PactAscent.Run();a0.hits.add(x);PactAscent.runs.put(r0,a0);
   r0.phase=10;r0.seconds=119;
   PactAscent.save(q,r0);
   var r1=new Isekai.Room(79,stage0,false);r1.party.add(x);
   var a1=new PactAscent.Run();PactAscent.runs.put(r1,a1);
   int at=PactAscent.saved(q,r1);
   PactCheckpoint.restore(q,r1,a1,at);
   check(at==10&&a1.contributed(x),"restored credit "+f);
   PactFrontier.map(r1).size=2;r1.finishers=1;
   check(PactChallenge.group(PactFrontier.startingSize(r1)).equals("Đôi"),"group after disconnect");
   r1.phase=10;r1.seconds=33;a1.prior=PactCheckpoint.value(q,r1,"elapsed");
   PactCheckpoint.clock(q,r1,true);
   check(PactCheckpoint.value(q,r1,"elapsed")==92,"logout clock "+f);
   var replay=new PactAscent.Run();replay.restart=true;replay.hits.add(x);
   PactAscent.runs.put(r1,replay);r1.seconds=300;
   PactCheckpoint.clock(q,r1,false);PactCheckpoint.clock(q,r1,true);
   check(PactCheckpoint.value(q,r1,"elapsed")==92,"replay preserved previous clock "+f);
   if(f==499){
    var other=ally.apply(7949);
    var higher=PactCheckpoint.write(other,Isekai.id(other),r1);
    higher.m_128405_("round",11);higher.m_128405_("elapsed",500);
    check(PactAscent.resumeTime(List.of(q,other),r1,10)==92,"mixed rounds");
    higher.m_128405_("round",10);higher.m_128405_("phase",8);
    var legacy=PactCheckpoint.read(q,x,r1);
    legacy.m_128405_("phase",3);
    check(PactAscent.commonPhase(List.of(q,other),r1,10)==3&&PactAscent.resumeTime(List.of(q,other),r1,10)==92,"mixed boss phases");
    var history=new PactEncounter.Stats();history.given=32.25;history.rescues=2;history.falls=1;
    PactCheckpoint.rescueState(legacy,history,0);
    legacy.m_128473_("fought");
    var resumed=new PactAscent.Run();PactAscent.runs.put(r1,resumed);
    PactCheckpoint.restore(q,r1,resumed,10);
    PactCheckpoint.clock(q,r1,true);
    var loaded=PactEncounter.stats(r1,q);
    check(loaded.falls==1&&loaded.rescues==2&&loaded.given==32.25,"ordinary stats");
    check(!resumed.contributed(x)&&legacy.m_128451_("fought")==0,"no free credit");
    resumed.hits.add(x);PactCheckpoint.clock(q,r1,true);
    check(legacy.m_128451_("fought")==1,"legacy participation persisted");
   }
   PactAscent.runs.remove(r0);PactAscent.runs.remove(r1);
  }
  for(int floor:new int[]{499,501,999,1001}){
   var room=new Isekai.Room(89,new Stage(java.math.BigInteger.valueOf(floor),false,false),false);
   var state=new PactAscent.Run();
   var active=ally.apply(820+floor);var idle=ally.apply(8300+floor);
   var x=Isekai.id(active);var y=Isekai.id(idle);
   active.m_7678_(room.x+.5,80,.5,0,0);idle.m_7678_(room.x+.5,80,.5,0,0);
   room.party.add(x);room.party.add(y);
   room.phase=room.plan.waves;room.seconds=70;room.expected=room.dead=1;
   state.earlier.add(x);PactAscent.runs.put(room,state);
   var live=new ArrayList<>(List.of(active,idle));
   if(floor==501){
    live.remove(active);
    PactReturn.away.put(x,new PactReturn.Seat(room,PactReturn.now()+300000000000L,null,20));
   }
   boolean closed=PactRescue.step(l,room,live,game);
   check(!live.contains(idle),"idle "+floor);
   if(floor==501){
    check(closed&&state.mailed&&state.ticket.equals(Pact.world(p).m_128469_(PactCheckpoint.owner(x)).m_128461_("ticket")),"ordinary mail");
    PactReturn.away.remove(x);
   }else check(!closed&&live.contains(active),"early credit "+floor);
   PactAscent.runs.remove(room);
  }
  System.out.println("ORDINARY FILTER AND MAIL PASS");
  var team=new ArrayList<ServerPlayer>();team.add(p);
  Isekai.set(p,"inside",1);
  for(int encounter=0;encounter<405;encounter++){
   int f=encounter>=105?1005+5*(encounter-105):Math.min(1000,500+5*encounter);
   if(encounter==105)team.subList(1,team.size()).clear();
   if(encounter>100&&encounter<105)team.add(ally.apply(400+encounter));
   Stage stage=new Stage(java.math.BigInteger.valueOf(f),false,false);
   var r=new Isekai.Room(7,stage,false);
   for(var member:team){
    Isekai.set(member,"inside",1);
    r.party.add(Isekai.id(member));r.spire.runs.put(Isekai.id(member),new Atlas.Run(0));
   }
   game.rooms.put(r.id,r);
   var run=new PactAscent.Run();PactAscent.runs.put(r,run);
   try{
    if(f%100==0)check(new ArenaCache().prepare(l,r),"arena "+f);
    if(f==2500){
     p.m_7678_(r.x+.5,80,4.5,0,0);
     var seats=new ArrayList<ServerPlayer>(team);
     for(int i=1;i<5;i++){
      var seat=ally.apply(18000+i);
      seat.m_7678_(r.x+.5+2*i-5,80,4.5,0,0);
      seats.add(seat);
     }
     for(int second=1;second<30;second++)PactTerrain.warm(l,r,5);
     for(int tick=0;tick<120;tick++)PactTerrain.prepareTick();
     check(PactTerrain.prepared.get(r).rows().cardinality()==100,"all strips");
     PactTerrain.start(l,r,seats);
     for(var seat:seats)check(PactTerrain.inside(r,seat.m_20185_()-r.x-.5,seat.m_20186_(),seat.m_20189_()-.5),"big seats");
     System.out.println("PHASE2 100x100 FIVE SEATS PASS");
     check(PactTerrain.hi(r)==49&&Isekai.at(l,r,"execute unless block ~49 79 ~ air")>0&&Isekai.at(l,r,"execute unless block ~-51 81 ~ air")>0,"100x100");
    }
    r.phase=stage.waves-1;
    r.seconds=31;
    check(PactSky.wave(l,r)&&r.chief!=null,"spawn "+f);
    var life=Titan.alive.get(r.chief);
    check(life!=null&&life.phases==PactAscent.phases(stage),"life "+f);
    var m=PactFrontier.map(r);
    pulse(l,r,team);
    check(Isekai.at(l,r,"execute as "+selector(r)+" on vehicle if entity @s[tag=ik_chief]")>0,"mount "+f);
    check(Titan.name(r.chief).contains(name(f).split(" • ")[0]),"name "+f);
    if(f==500){
     Isekai.at(l,r,"kill "+selector(r));
     while(Math.floorMod(r.seconds+r.id,5)!=0)r.seconds++;
     pulse(l,r,team);
     check(Isekai.at(l,r,"execute as "+selector(r)+" on vehicle if entity @s[tag=ik_chief]")>0,"recover display");
    }
    if(f==1000){
     if(!(r.chief instanceof net.minecraft.world.entity.Mob boss))throw new AssertionError("boss mob");
     var focus=life.focus;
     focus.choose(r,boss,life,team,100);
     var first=boss.m_5448_();
     check(first!=null,"initial focus");
     focus.choose(r,boss,life,team,225);
     if(team.size()>1)check(first!=boss.m_5448_(),"rotation");
     var hidden=(ServerPlayer)boss.m_5448_();
     var oldPos=hidden.m_20182_();
     hidden.m_7678_(boss.m_20185_()+97, boss.m_20186_(), boss.m_20189_()+97,0,0);
     check(hidden.m_20280_(boss)>96*96,"outside legacy scan");
     life.cast=2;life.left=3;life.anchor(boss);
     int priorX=life.centerX,priorZ=life.centerZ;
     var speed=boss.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22279_);
     double normal=speed.m_22135_();
     for(int k=0;k<3;k++)focus.motion(boss,life);
     check(speed.m_22135_()<normal,"windup speed");
     long before=l.m_46467_();
     PactShadowVeil.start(hidden,5);
     check(before==l.m_46467_(),"veil delayed");
     System.out.println("PHASE1 VEIL tick="+before+" old="+Isekai.id(hidden)+" next="+
         (boss.m_5448_()==null?"none":Isekai.id(boss.m_5448_())));
     check(boss.m_5448_()!=hidden && (team.size()==1?boss.m_5448_()==null:team.contains(boss.m_5448_())),"same tick veil");
     check(life.centerX==priorX&&life.centerZ==priorZ,"fixed warning");
     for(var member:team)if(member!=hidden)PactShadowVeil.start(member,5);
     check(boss.m_5448_()==null,"all hidden");
     for(var member:team)PactShadowVeil.cancel(member);
     hidden.m_7678_(oldPos.f_82479_,oldPos.f_82480_,oldPos.f_82481_,0,0);
     life.cast=-1;life.left=0;
     for(int k=0;k<6;k++)focus.motion(boss,life);
     check(Math.abs(speed.m_22135_()-normal)<1e-6,"recover speed");
     check(life.max==PactBossScale.total(f,team.size(),100),"locked team");
     System.out.println("PHASE1 FOCUS PASS team="+team.size());
     check(ORIGIN[19].equals("Phán Quyết"),"judgment");
     for(int phase=1;phase<=20;phase++){
      check(life.phase==phase,"natural progression "+phase);
      while(life.lock>0){life.lock--;r.seconds++;}
      pulse(l,r,team);
      check(m.due==r.seconds+5,"opening "+phase);
      check(m.visual==1+formFor(f,phase,20),"Origin form "+phase);
      check(Isekai.at(l,r,"execute if entity "+selector(r).replace("limit=1","limit=1,nbt={item:{tag:{CustomModelData:"+model(f,m.visual-1)+"}}}") )>0,"Origin model "+phase);
      if(phase==16){
       for(int tick=0;tick<5;tick++){r.seconds++;pulse(l,r,List.of());}
       life.take(Integer.MAX_VALUE);
       check(life.phase==phase&&m.resolvedPhase!=phase,"unbroken barrier");
       for(int tick=0;tick<20&&m.due==0;tick++){r.seconds++;pulse(l,r,team);}
       check(m.due==r.seconds+5,"barrier retry");
      }
      int deadline=m.due;
      int x=m.mode==13?6:m.mode==1||m.mode==4||m.mode==6?8:0;
      int z=m.mode==13?4:m.mode==7?8:0;
      if(m.mode==13){x=6;z=4;}
      for(var member:team)member.m_7678_(r.x+x+.5,80,z+.5,0,0);
      for(;r.seconds<deadline;){
       life.take(Integer.MAX_VALUE);
       check(life.phase==phase&&life.hp>0,"burst skipped "+phase);
       if(phase==6&&deadline-r.seconds==5){
        if(team.size()==2){
         var q=team.get(1);
         q.m_21153_(q.m_21233_());
         PactEvolution.assist(p,q,r,1);
         check(!run.contributed(id),"overheal");
         q.m_21153_(6);PactAscent.history.remove(q);
         PactEvolution.assist(p,q,r,1);
         check(run.contributed(id)&&PactEncounter.stats(r,p).given==1,"assist");
        }
        run.hits.add(id);
        PactEncounter.track(r,team);
        check(PactCheckpoint.value(p,r,"warning")==5,"initial warning");
       }
       if(phase==6&&deadline-r.seconds==2){
        PactEncounter.track(r,team);
        if(team.size()==2){
         var away=Isekai.id(team.get(1));
         run.hits.add(away);
         PactReturn.away.put(away,new PactReturn.Seat(r,PactReturn.now()+300_000_000_000L,null,20));
         try{
          PactEncounter.track(r,List.of(p));
          var copy=PactCheckpoint.read(p,away,r);
          check(copy.m_128451_("warning")==2&&PactReturn.phase(r,away)==6,"offline start");
          copy.m_128405_("warning",5);
          PactEncounter.track(r,List.of(p));
          check(copy.m_128451_("warning")==2,"offline refresh");
          PactCheckpoint.clear(p,away,r);
         }finally{PactReturn.away.remove(away);}
        }
        var t=PactCheckpoint.read(p,id,r);
        if(team.size()==1){
         PactCheckpoint.clock(p,r,true);
         int prev=t.m_128451_("elapsed");
         r.seconds+=90; PactCheckpoint.clock(p,r,true);
         check(t.m_128451_("elapsed")==prev+90,"same phase elapsed");
         r.seconds-=90;PactEncounter.track(r,team);
        }
        if(team.size()==1){
         var stats=PactEncounter.stats(r,p);
         stats.rescues=1;stats.falls=1;stats.ready=p.m_20194_().m_129921_()+300;
         PactEncounter.syncTimer(r,team);
         check(t.m_128451_("rescues")==1&&t.m_128451_("falls")==1&&t.m_128451_("cooldown")==300,"same phase rescue");
         stats.ready=0;PactEncounter.syncTimer(r,team);
         check(t.m_128451_("cooldown")==0,"rescue cooldown");
        }
        m.due=0;
        PactEncounter.restoreTimer(r,t,phase);
        check(m.due==deadline,"remaining time");
        PactCheckpoint.save(p,id,r,stage.waves-1,phase+1);
        check(PactCheckpoint.value(p,r,"warning")==0,"old phase warning");
        PactCheckpoint.clear(p,id,r);
       }
       r.seconds++;pulse(l,r,team);
      }
      check(m.resolvedPhase==phase&&life.open.keySet().containsAll(r.party),"resolve "+phase);
      life.take(Integer.MAX_VALUE);
     }
     check(life.hp==0,"Origin final hit");
     System.out.println("ORIGIN 20 BURST CHECKPOINT PASS team="+team.size());
    }else if(f%100==0){
     for(int phase=1;phase<=life.phases;phase++){
      life.phase=phase;life.lock=life.stun=0;life.hp=life.ceiling();life.cast=-1;
      r.seconds++;pulse(l,r,team);
      check(m.visual==1+formFor(f,phase,life.phases),"transform");
      check(Isekai.at(l,r,"execute if entity "+selector(r).replace("limit=1","limit=1,nbt={item:{tag:{CustomModelData:"+model(f,m.visual-1)+"}}}") )>0,"model "+f+" P"+phase);
      check(DEBUFF[element(f,phase)].equals(wards.get(r.chief)),"ward");
      r.seconds+=25;pulse(l,r,team);
      check(m.due==r.seconds+5,"warning "+phase);
      var deadline=m.due;
      int x=m.mode==1||m.mode==4||m.mode==6?8:0,z=m.mode==7?8:0;
      p.m_7678_(r.x+x+.5,80,z+.5,0,0);
      life.open.clear();r.seconds=deadline-1;pulse(l,r,team);
      check(life.open.isEmpty(),"early hit");
      r.seconds++;pulse(l,r,team);
      check(life.open.containsKey(id)&&m.due==0,"counter "+phase);
      life.open.clear();pulse(l,r,team);check(life.open.isEmpty(),"double hit");
      if(phase==life.phases){
       r.seconds+=25;life.cast=-1;pulse(l,r,team);
       check(m.mode==8+family(f)%6&&m.due==r.seconds+5,"signature "+f);
      }
     }
    }
    life.hp=0;pulse(l,r,team);
    check(Isekai.at(l,r,"execute if entity "+selector(r))==0,"orphan");
    if(f==1000&&team.size()==2){
     var away=Isekai.id(team.get(1));
     PactReturn.away.put(away,new PactReturn.Seat(r,PactReturn.now()+300_000_000_000L,null,20));
     try{
      run.hits.remove(id);
      r.dead=r.expected=1;
      Isekai.set(p,"inside",0); // leave without teleporting the probe
      check(PactRescue.step(l,r,new ArrayList<>(List.of(p)),game)&&run.victory,"offline finish");
      var mail=Pact.world(p).m_128469_(PactCheckpoint.owner(away));
      check(run.ticket.equals(mail.m_128461_("ticket")),"offline victory");
      mail.m_128473_("ticket");PactEncounter.mailVictory(p,r);
      check(mail.m_128461_("ticket").isEmpty(),"mail twice");
     }finally{PactReturn.away.remove(away);}
    }
    defeat(p,stage);
    var balance=Isekai.book(p).coin();
    defeat(p,stage);
    check(balance.equals(Isekai.book(p).coin()),"duplicate coin "+f);
    if(f%500==0)check(Pact.n(p,"chapterPaid"+f)==1,"chapter award "+f);
   }finally{
    if(f==2500)check(Isekai.at(l,r,"summon armor_stand ~48 82 ~ {Tags:[\"ik_guard\",\"qa_edge\"]}")>0,"edge summon");
    Isekai.clean(l,r);
    if(f==2500){
     check(Isekai.at(l,r,"execute if entity @e[tag=qa_edge]")==0,"outer cleanup");
     for(int i=0;i<60;i++)PactTerrain.sweep();
     check(Isekai.at(l,r,"execute if block ~49 79 ~ air")>0,"outer floor cleared");
     System.out.println("PHASE2 PANTHEON 401 BOSSES 125 CHAPTER PHASES EDGE CLEANUP PASS");
    }
    game.rooms.remove(r.id);PactAscent.runs.remove(r);
   }
  }
  Isekai.set(p,"inside",0);
  check(PactFeature.run(p,946).contains("400/400"),"book");
  var inv=p.m_150109_();
  for(int i=0;i<36;i++)inv.m_6836_(i,new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft","stone"))));
  check(PactFeature.run(p,947).contains("Túi đầy")&&Pact.n(p,"blade020_500")==0,"full");
  for(int i=0;i<36;i++)inv.m_6836_(i,net.minecraft.world.item.ItemStack.f_41583_);
  for(int i=0;i<21;i++)check(PactFeature.run(p,947).contains("Đã nhận kiếm"),"relic "+i);
  check(PactFeature.run(p,947).contains("Không có kiếm"),"duplicate");
  check(PactFeature.run(p,948).contains("Xưởng"),"workshop");
  var blade=inv.m_8020_(20);
  var first=inv.m_8020_(0);
  inv.m_6836_(0,blade);inv.m_6836_(20,first);
  check(p.m_21205_()==blade,"held");
  int before=Pact.n(p,"chapterEssence4");
  check(PactFeature.run(p,949).contains("Đã rèn"),"forge");
  check(PactFeature.run(p,949).contains("đã rèn")&&Pact.n(p,"chapterEssence4")==before-5,"one debit");
  for(int c=1;c<=4;c++)check(PactChapters.equipped(p,c),"fusion "+c);
  for(int op=950;op<=952;op++){
   check(PactFeature.run(p,op).contains("Đã đeo"),"wear "+op);
   PactSignals.wear(p,80);
  }
  check(PactFeature.run(p,953).contains("Đã ẩn")&&Pact.n(p,"chapterWear")==0,"hide");
  System.out.println("WORKSHOP FUSION WINGS AURA PASS");
  System.out.println("SKY PANTHEON FORGE PASS");
 }
}
