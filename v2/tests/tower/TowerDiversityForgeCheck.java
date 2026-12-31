package vn.isekai;

import com.mojang.authlib.GameProfile;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class TowerDiversityForgeCheck {
 static final class Player extends ServerPlayer {
   int strikes, effects;
   String bar="";
   Player(MinecraftServer server,ServerLevel level,String name){super(server,level,new GameProfile(UUID.randomUUID(),name));}
   @Override public void m_213846_(Component msg){}
   @Override public void m_5661_(Component msg,boolean action){bar=msg.getString();}
   @Override protected void m_142540_(MobEffectInstance effect,Entity source){effects++;}
   @Override protected void m_141973_(MobEffectInstance effect,boolean update,Entity source){effects++;}
   @Override public boolean m_6469_(DamageSource source,float amount){strikes++;return true;}
 }
 static void check(boolean v,String why){if(!v)throw new AssertionError(why);}
 static void pos(Player p,Isekai.Room room,double x,double z){p.m_7678_(room.x+.5+x,80,.5+z,0,0);}
 static List<LivingEntity> foes(ServerLevel level,Isekai.Room room){
   return level.m_6443_(LivingEntity.class,new AABB(room.x-15,79,-15,room.x+16,90,16),
     e->e.m_6084_()&&e.m_19880_().contains("ik_foe")&&e.m_19880_().contains("ik_room_"+room.id));
 }
 static void setup(ServerLevel level,Isekai game,Isekai.Room room,List<ServerPlayer> players,boolean boss){
   for(var p:players){room.party.add(Isekai.id(p));Isekai.set(p,"inside",1);}
   game.rooms.put(room.id,room);
   PactAscent.runs.computeIfAbsent(room,k->new PactAscent.Run()).count=players.size();
   check(new ArenaCache().prepare(level,room),"arena construction");
   if(boss){
     for(var p:players)pos((Player)p,room,0,6);
     PactTerrain.start(level,room,players);
     int edge=PactTerrain.hi(room)+1;
     check(PactTerrain.plans.containsKey(room)&&Isekai.at(level,room,"execute unless block ~"+edge+" 81 ~ air")>0,"new arena wall");
   }
   if(boss)room.phase=room.plan.waves-1;
   check(Isekai.wave(level,room),"actual Isekai.wave spawn");
   check(room.expected==room.plan.groupSize(players.size(),room.phase)&&foes(level,room).size()==room.expected,"no extra slots");
 }
 static void cleanup(ServerLevel level,Isekai game,Isekai.Room room){
   Isekai.clean(level,room);game.rooms.remove(room.id);
 }
 // Probe jar only. Run in the disposable QA world, never in a player's save.
 private static int ticks=-1;
 private static long start,build,begin,terrain;
 private static final long[] costs=new long[400];
 private static final List<Isekai.Room> arenas=new ArrayList<>();
 private static final List<List<ServerPlayer>> parties=new ArrayList<>();
 @SubscribeEvent public static void load(net.minecraftforge.event.TickEvent.ServerTickEvent event){
  if(ticks<0)return;
  if(event.phase==net.minecraftforge.event.TickEvent.Phase.START){begin=System.nanoTime();return;}
  try{
   var server=event.getServer();var level=Isekai.tower(server);
   if(++ticks<40)return;
   if(ticks==40){
    long before=System.nanoTime();
    for(int id=1;id<=4;id++){
     var r=new Isekai.Room(id,new Stage(BigInteger.valueOf(460+id*5),false,false),false);
     var team=new ArrayList<ServerPlayer>();
     for(int j=0;j<5;j++){
      var p=new Player(server,level,"Load"+id+"_"+j);pos(p,r,j-2,6);
      team.add(p);r.party.add(Isekai.id(p));Isekai.set(p,"inside",1);
     }
     var a=new PactAscent.Run();a.count=5;PactAscent.runs.put(r,a);
     Isekai.at(level,r,"forceload add ~-25 ~-25 ~25 ~25");
     check(new ArenaCache().prepare(level,r),"load preparation");
     long buildStart=System.nanoTime();
     for(int second=1;second<30;second++)PactTerrain.warm(level,r,5);
     for(int tick=0;tick<120;tick++)PactTerrain.prepareTick();
     PactTerrain.start(level,r,team);
     terrain+=System.nanoTime()-buildStart;
     System.out.println("LOAD GEOMETRY room="+id+" width="+PactTerrain.plans.get(r).size);
     r.seconds=30;check(Isekai.wave(level,r),"load wave");
     arenas.add(r);parties.add(team);
    }
    build=System.nanoTime()-before;
    return;
   }
   // Exclude catch-up ticks caused by creating the test world in one tick.
   if(ticks<160)return;
   if(ticks==160){
    start=System.nanoTime();
    return;
   }
   int elapsed=ticks-160;
   if(elapsed%20==0)for(int j=0;j<arenas.size();j++){
    var r=arenas.get(j);r.seconds++;
    var team=parties.get(j);
    PactTerrain.recover(level,r,team);
    if(elapsed%40==0)PactTerrain.shift(level,r,elapsed/40,team);
   }
   costs[elapsed-1]=System.nanoTime()-begin;
   if(elapsed==costs.length){
    long duration=System.nanoTime()-start;
    java.util.Arrays.sort(costs);
    int count=0;
    for(var r:arenas){
     count+=PactSky.actors(level,r,"ik_foe").size();
     Isekai.clean(level,r);Isekai.at(level,r,"forceload remove ~-25 ~-25 ~25 ~25");
    }
    check(count>=4,"missing benchmark enemies "+count);
    System.out.printf(java.util.Locale.ROOT,"ARENA LOAD PASS rooms=4 simulatedSeats=20 livingFoes=%d setupMs=%.1f terrainMs=%.1f ticks=400 TPS=%.2f p95Ms=%.2f maxMs=%.2f%n",
       count,build/1e6,terrain/1e6,Math.min(20,400e9/duration),costs[379]/1e6,costs[399]/1e6);
    ticks=-1;
   }
  }catch(Throwable t){ticks=-1;System.out.println("TOWER DIVERSITY FORGE FAIL");t.printStackTrace();}
 }
 @SubscribeEvent public static void run(ServerStartedEvent event){
   try{
     var server=event.getServer();
     var level=Isekai.tower(server);
     var game=(Isekai)ModList.get().getModContainerById("isekai").orElseThrow().getMod();
     var solo=new Player(server,level,"TowerDraftSolo");
     var other=new Player(server,level,"TowerDraftAway");
     var small=new Isekai.Room(7,new Stage(BigInteger.TWO,false,false),false);
     var seats=new ArrayList<ServerPlayer>();
     for(int i=-2;i<=2;i++){
       var member=new Player(server,level,"Small"+(i+2));
       pos(member,small,i*2,0);
       seats.add(member);
     }
     check(new ArenaCache().prepare(level,small),"compact lobby");
     PactTerrain.start(level,small,seats);
     check(PactTerrain.plans.get(small).size==15,"15x15");
     for(var member:seats)small.party.add(Isekai.id(member));
     check(Isekai.wave(level,small)&&foes(level,small).size()==small.expected,"compact wave");
     for(var mob:foes(level,small))check(Math.abs(mob.m_20185_()-small.x-.5)<7&&Math.abs(mob.m_20189_()-.5)<7,"inside compact hall");
     cleanup(level,game,small);
     System.out.println("PHASE2 15x15 FIVE SEATS PASS");
     var early=new Isekai.Room(7,new Stage(BigInteger.valueOf(5),false,false),false);
     setup(level,game,early,List.of(solo),true);
     check(early.chief!=null&&!early.chief.m_19880_().contains(PactTowerVariety.MARK),"protected early boss unchanged");
     cleanup(level,game,early);
     var regular=new Isekai.Room(7,new Stage(BigInteger.valueOf(36),false,false),false);
     setup(level,game,regular,List.of(solo),false);
     var firstMarked=foes(level,regular).stream().filter(e->e.m_19880_().contains(PactTowerVariety.MARK)).toList();
     check(firstMarked.size()==(regular.spire.elite>0?1:0)&&firstMarked.stream().allMatch(e->e.m_19880_().contains("ik_elite")),"first wave now permits only designated elite profile");
     var prior=foes(level,regular);
     for(var e:prior)e.m_146870_();
     check(Isekai.wave(level,regular),"ordinary second wave");
     check(Isekai.at(level,regular,"execute if entity @e[tag=ik_mask_7,type=minecraft:item_display,limit=1]")>0,"elite mask mounted");
     // Wave 2 always has a real elite; floor36 also qualifies for a common
     // profile by its parity. Only the elite can own the one cast/mask slot.
     check(TowerProfiles.pick(regular.plan.depth,regular.phase,false,false,1)!=null&&regular.spire.elite>0,"overlapping elite/common eligibility");
     var secondMarked=foes(level,regular).stream().filter(e->e.m_19880_().contains(PactTowerVariety.MARK)).toList();
     check(secondMarked.size()==1&&secondMarked.get(0).m_19880_().contains("ik_elite")&&PactTowerVariety.profile(regular,false,false,1)==null,"elite owns sole cast slot, no misleading common mask");
     Isekai.set(other,"inside",1);pos(solo,regular,0,0);pos(other,regular,0,0);
     solo.bar="";other.bar="";
     var phaseTwoElite=PactTowerVariety.profile(regular,false,true,0);
     for(int i=0;i<=4;i++){regular.seconds=30+i;PactTowerVariety.tick(level,regular,List.of(solo,other));}
     check(phaseTwoElite!=null&&solo.bar.contains(phaseTwoElite.name())&&!other.bar.contains(phaseTwoElite.name()),
       "phase-two elite actual scoped cast: profile="+phaseTwoElite+" solo="+solo.bar+" other="+other.bar+" quiet="+PactSky.quiet(regular));
     System.out.println("TOWER ELITE CASTER PRIORITY PASS floor="+regular.plan.depth+" wave="+regular.phase+" profile="+phaseTwoElite.name());
     cleanup(level,game,regular);

     // First and second rounds are legitimately elite. Find a nonboss floor
     // with a third ordinary wave and an effect-bearing common profile, then
     // enter all three waves through Isekai.wave (never force elite=0).
     Isekai.Room commonRoom=null;
     for(int floor=301;floor<500;floor+=2){
       var depth=BigInteger.valueOf(floor);var plan=new Stage(depth,false,false);
       var pick=TowerProfiles.pick(depth,3,false,false,1);
       if(plan.boss||plan.waves<3||pick==null||pick.hit()==TowerProfiles.Hit.STRIKE||pick.hit()==TowerProfiles.Hit.HASTE||pick.hit()==TowerProfiles.Hit.FORTIFY)continue;
       var candidate=new Isekai.Room(7,plan,false);
       if(PactSky.active(candidate)&&PactSky.round(candidate,3)!=PactRegions.Kind.BATTLE)continue;
       commonRoom=candidate;break;
     }
     check(commonRoom!=null,"real ordinary third wave candidate");
     final var ordinary=commonRoom;
     setup(level,game,ordinary,List.of(solo),false);
     for(int wave=2;wave<=3;wave++){
       for(var foe:foes(level,ordinary))foe.m_146870_();
       check(Isekai.wave(level,ordinary),"actual ordinary-candidate wave "+wave);
     }
     check(ordinary.phase==3&&ordinary.spire.elite==0,"natural non-elite round");
     var common=PactTowerVariety.profile(ordinary,false,false,1);
     var commonMarked=foes(level,ordinary).stream().filter(e->e.m_19880_().contains(PactTowerVariety.MARK)).toList();
     check(common!=null&&commonMarked.size()==1&&!commonMarked.get(0).m_19880_().contains("ik_elite"),"exactly one common profile");
     check(Isekai.at(level,ordinary,"execute if entity @e[tag=ik_mask_7,type=minecraft:item_display,limit=1]")>0,"common mask mounted");
     pos(solo,ordinary,0,0);pos(other,ordinary,0,0);solo.bar="";other.bar="";
     int soloEffects=solo.effects,outsideEffects=other.effects;
     boolean commonCue=false,commonPlaced=false;
     for(int i=0;i<=7;i++){
       ordinary.seconds=30+i;PactTowerVariety.tick(level,ordinary,List.of(solo,other));
       if(solo.bar.contains(common.name())){
         commonCue=true;
         for(int x=-10;x<=10&&!commonPlaced;x++)for(int z=-10;z<=10&&!commonPlaced;z++)
           if(TowerProfiles.danger(common,x,z,0,0,1,1)){pos(solo,ordinary,x,z);pos(other,ordinary,x,z);commonPlaced=true;}
       }
     }
     check(commonCue&&commonPlaced&&solo.effects>soloEffects&&other.effects==outsideEffects&&!other.bar.contains(common.name()),"ordinary warning and scoped fallback-safe hit: cue="+commonCue+" placed="+commonPlaced+" solo="+solo.bar+" other="+other.bar+" effects="+soloEffects+"->"+solo.effects+"/"+outsideEffects+"->"+other.effects);
     pos(solo,ordinary,14.3,0);
     check(PactTowerVariety.participant(level,ordinary,solo),"edge floor is in arena");
     pos(solo,ordinary,15.3,0);
     check(!PactTowerVariety.participant(level,ordinary,solo),"beyond arena excluded");
     System.out.println("TOWER COMMON CASTER PASS floor="+ordinary.plan.depth+" wave="+ordinary.phase+" profile="+common.name());
     cleanup(level,game,ordinary);
     var elite=new Isekai.Room(7,new Stage(BigInteger.valueOf(80),false,false),false);
     setup(level,game,elite,List.of(solo),false);
     var eliteFoe=foes(level,elite).stream().filter(e->e.m_19880_().contains(PactTowerVariety.MARK)).findFirst().orElseThrow();
     check(eliteFoe.m_19880_().contains("ik_elite"),"elite canonical identity and reward tag");
     pos(solo,elite,0,0);pos(other,elite,0,0);
     Isekai.set(other,"inside",1); // a real player in another party, standing in this arena
     check(PactTowerVariety.participant(level,elite,solo)&&!PactTowerVariety.participant(level,elite,other),"inside and roster guards");
     PactRescue.down.put(Isekai.id(solo),new PactRescue.Down(elite,solo));
     check(!PactTowerVariety.participant(level,elite,solo),"downed allies excluded");
     PactRescue.down.remove(Isekai.id(solo));
     for(int i=0;i<=4;i++){elite.seconds=30+i;PactTowerVariety.tick(level,elite,List.of(solo,other));}
     var eliteProfile=PactTowerVariety.profile(elite,false,true,0);
     check(solo.bar.contains(eliteProfile.name())&&!other.bar.contains(eliteProfile.name()),"elite scoped cue: "+solo.bar+" / "+other.bar);
     eliteFoe.m_146870_();solo.bar="";
     for(int i=5;i<=8;i++){elite.seconds=30+i;PactTowerVariety.tick(level,elite,List.of(solo,other));}
     check(!solo.bar.contains(eliteProfile.name())&&!other.bar.contains(eliteProfile.name()),"killed caster cancels queued ability");
     cleanup(level,game,elite);
     var profiles=new HashSet<TowerProfiles.Profile>();
     for(int floor=105;profiles.size()<8&&floor<505;floor+=10){
       var selected=TowerProfiles.pick(BigInteger.valueOf(floor),2,true,false,0);
       if(selected==null||PactMutants.bossSpecies(BigInteger.valueOf(floor))!=null||!profiles.add(selected))continue;
       int size=profiles.size()%2==1?1:5;
       var members=new ArrayList<ServerPlayer>(); members.add(solo);
       for(int i=1;i<size;i++)members.add(new Player(server,level,"TowerHelper"+i));
       var boss=new Isekai.Room(7,new Stage(BigInteger.valueOf(floor),false,false),false);
       setup(level,game,boss,members,true);
       check(boss.chief!=null&&boss.chief.m_19880_().contains(PactTowerVariety.MARK),"new boss actual runtime spawn "+floor);
       check(Titan.name(boss.chief).contains(selected.name()),"new boss runtime name "+floor);
       check(Titan.max(boss.chief)==Titan.total(boss.plan,size)&&Titan.hp(boss.chief)==Titan.max(boss.chief),"original Titan scaling "+floor);
       for(var p:members)pos((Player)p,boss,0,0);
       pos(other,boss,0,0);
       solo.bar="";other.bar="";
       int oldEffects=other.effects, oldHits=other.strikes;
       var observed=new ArrayList<ServerPlayer>(members);observed.add(other);
       Combat.Cast cast=null;
       for(int s=0;s<12;s++){
         boss.seconds=31+s;
         PactTowerVariety.tick(level,boss,observed);
         cast=Combat.casts.get(boss);
         if(cast!=null&&cast.left>0&&solo.bar.contains(selected.name()))break;
       }
       check(cast!=null&&cast.left>0&&solo.bar.contains(selected.name()),"labeled boss cast "+floor);
       int turn=cast.cycle;
       boolean placed=false;
       for(int x=-10;x<=10&&!placed;x++)for(int z=-10;z<=10&&!placed;z++)
         if(PactTowerVariety.safe(cast.form,x,z,cast.a,cast.b,boss,cast)){pos(solo,boss,x,z);placed=true;}
       check(placed,"usable safe tile");
       for(int left=cast.left;left>0;left--){boss.seconds++;PactTowerVariety.tick(level,boss,observed);}
       if(selected.move()==TowerProfiles.Move.ISLANDS)check(cast.window>=3,"mirror dodge opens the counter window");
       check(cast.cycle==turn&&cast.left==0&&cast.dodges.getOrDefault(Isekai.id(solo),0)==1,"canonical dodge/credit "+floor);
       check(other.bar.isEmpty()&&other.effects==oldEffects&&other.strikes==oldHits,"non-party immunity "+floor);
       var rift=Rift.runs.get(boss);
       check(rift!=null&&rift.safeCount.getOrDefault(Isekai.id(solo),0)==1,"canonical Rift safe progress "+floor);
       var dead=boss.dead;
       game.death(new net.minecraftforge.event.entity.living.LivingDeathEvent(boss.chief,boss.chief.m_269291_().m_269264_()));
       check(boss.dead==dead+1,"original chief death accounting "+floor);
       cleanup(level,game,boss);
     }
     var deep=new Isekai.Room(7,new Stage(BigInteger.valueOf(1_000_005),false,false),false);
     // The new exact ledger bounds exceptional migration to 100k rolls per
     // admission. Prepare this synthetic veteran floor in bounded admissions
     // before testing real combat. The separate progression fixture verifies
     // rejection of an unprepared giant jump, disk persistence and exact replay.
     boolean deepPrepared=false;
     for(int admission=0;admission<12&&!deepPrepared;admission++)
       deepPrepared=PactTowerProgressionData.prepare(level,deep.plan.depth);
     check(deepPrepared&&PactTowerProgressionData.get(level).ready(deep.plan.depth),"deep veteran floor prepared using bounded progression");
     setup(level,game,deep,List.of(solo),true);
     try{
       pos(solo,deep,0,0);Combat.Cast deepCast=null;
       for(int second=0;second<20;second++){
         deep.seconds=31+second;PactTowerVariety.tick(level,deep,List.of(solo));
         deepCast=Combat.casts.get(deep);if(deepCast!=null&&deepCast.left>0)break;
       }
       check(deepCast!=null&&deepCast.left>=3,"endless cast warning stays intact");
       int base=Boss13.delay(deep,deepCast),target=TowerProfiles.bossDelay(base,deep.plan.depth);
       for(int left=deepCast.left;left>0;left--){deep.seconds++;PactTowerVariety.tick(level,deep,List.of(solo));}
       check(deepCast.left==0&&deepCast.next-deepCast.age==target,"actual deep boss recovery "+(deepCast.next-deepCast.age)+" expected "+target);
       check(Titan.max(deep.chief)==Titan.total(deep.plan,1)&&Titan.max(deep.chief)>0,"actual deep bounded boss HP");
       System.out.println("TOWER ENDLESS CADENCE 0326 FORGE PASS: warning intact; downtime "+base+"->"+target);
     }finally{cleanup(level,game,deep);}
     check(profiles.size()==8,"all bosses reached");
     if("write".equals(System.getenv("ISEKAI_TEST_RESTART")))ticks=0;
     System.out.println("TOWER DIVERSITY FORGE PASS: actual wave, 8 boss profiles, 1/5 scaling, dodge/Rift/death accounting, roster and cancellation");
   }catch(Throwable t){System.out.println("TOWER DIVERSITY FORGE FAIL");t.printStackTrace();}
 }
}
