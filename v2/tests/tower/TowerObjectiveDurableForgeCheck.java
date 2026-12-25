package vn.isekai;
import java.math.BigInteger;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public final class TowerObjectiveDurableForgeCheck {
 static final UUID ID=UUID.fromString("33000000-0000-4000-8000-000000000071");
 static final UUID EXPIRE=UUID.fromString("33000000-0000-4000-8000-000000000072");
 static int tick=-1;static String mode;static Set<UUID> expiredActors=Set.of();static final UUID MUTANT=UUID.fromString("33000000-0000-4000-8000-000000000073");static ServerPlayer mutantPlayer;static UUID defeatedMutant;static BigInteger mutantBefore;
 static void req(boolean b,String m){if(!b)throw new AssertionError(m);}
 static Set<UUID> actors(ServerLevel l,Isekai.Room r){var out=new HashSet<UUID>();for(var e:l.m_8583_())if(e.m_19880_().contains("ik_foe")&&e.m_19880_().contains("ik_room_"+r.id))out.add(Isekai.id(e));return out;}
 @SubscribeEvent public static void start(ServerStartedEvent e){mode=System.getProperty("isekai.objectiveDurableQA","");if(!mode.isEmpty())tick=0;}
 static void move(ServerPlayer p,Isekai.Room r,PactSky sky){var pt=TowerObjectiveRules.point(PactSky.objective(r),sky.progress,sky.seed(r));p.m_7678_(r.x+.5+pt.x(),80,.5+pt.z(),0,0);}
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){if(tick<0||e.phase!=TickEvent.Phase.END)return;
 ++tick;
 try{
  if(tick==70&&mode.equals("read")){var l=Isekai.tower(e.getServer());var g=PactRoomSession.game();req(!g.rooms.containsKey(5)&&!PactReturn.away.containsKey(EXPIRE)&&PactRoomSession.leases.keySet().stream().noneMatch(r->r.id==5),"expired restored room and ticket gone");for(var u:expiredActors)req(l.m_8791_(u)==null,"expired actor gone");req(mutantPlayer!=null&&mutantPlayer.m_284548_()==e.getServer().m_129783_()&&Isekai.book(mutantPlayer).depth().intValue()==295&&Isekai.book(mutantPlayer).coin().compareTo(mutantBefore)>0&&!g.rooms.containsKey(6)&&l.m_8791_(defeatedMutant)==null,"deferred native mutant victory settled once without resurrection");
   var coins=Isekai.book(mutantPlayer).coin();PactCheckpoint.claim(mutantPlayer);req(coins.equals(Isekai.book(mutantPlayer).coin()),"no duplicate clear reward");
   var f=net.minecraft.server.players.PlayerList.class.getDeclaredField("f_11197_");f.setAccessible(true);((Map<?,?>)f.get(e.getServer().m_6846_())).remove(MUTANT);f=net.minecraft.server.players.PlayerList.class.getDeclaredField("f_11196_");f.setAccessible(true);((List<?>)f.get(e.getServer().m_6846_())).remove(mutantPlayer);
   mutantPlayer.m_284548_().m_143261_(mutantPlayer,net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
   System.out.println("TOWER OBJECTIVE DURABLE RESTART PASS same solo attempt/layout/actors/progress 1->2, explicit retreat, native expiry cleanup, deferred mutant death rewarded once");tick=-1;return;}
  if(tick!=30)return;
  var s=e.getServer();var l=Isekai.tower(s);var g=PactRoomSession.game();
  if(mode.equals("corrupt")){
   req(g.rooms.isEmpty()&&PactRoomSession.leases.isEmpty()&&PactReturn.away.isEmpty(),"corrupt journal cannot resurrect rooms/seats");
   try(var files=java.nio.file.Files.list(PactDurableRoom.path(s).getParent())){req(files.anyMatch(f->f.getFileName().toString().startsWith(PactDurableRoom.NAME+".invalid.")),"malformed journal quarantined for diagnosis");}
   System.out.println("TOWER OBJECTIVE DURABLE CORRUPT PASS no room/seat resurrected");
  }else if(mode.equals("seed")){
   Isekai.Room r=null;int wave=0;
   outer:for(int i=15;i<400;i++){var candidate=new Isekai.Room(4,new Stage(BigInteger.valueOf(i),false,false),false);for(int w=1;w<=candidate.plan.waves;w++)if(!candidate.plan.bossWave(w)&&PactSky.encounter(candidate,w).objective().family()==TowerDirector.Family.ESCORT&&PactSky.encounter(candidate,w).objective().target()>1){r=candidate;wave=w;break outer;}}
   req(r!=null,"escort objective available");r.solo=true;var p=TowerDurableRestartForgeCheck.p(s,l,ID,"ObjectiveQA");Isekai.set(p,"inside",1);p.m_7678_(r.x+.5,80,4.5,0,0);r.party.add(ID);r.spire.enter(r,p);g.rooms.put(r.id,r);var a=new PactAscent.Run();PactAscent.runs.put(r,a);
   req(new ArenaCache().prepare(l,r),"arena");PactTerrain.start(l,r,List.of(p));r.phase=wave-1;r.seconds=60;
   req(PactSky.wave(l,r),"authoritative native objective wave");req(PactSky.objective(r).family()==TowerDirector.Family.ESCORT,"escort");
   move(p,r,a.sky);r.seconds++;PactSky.tick(l,r,a,List.of(p));req(a.sky.progress==1&&!a.sky.done,"one actual escort waypoint");
   PactReturn.logout(r,ID,new net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(p));req(PactReturn.eligible(r,ID),"native logout seat");
   var t=new CompoundTag();t.m_128365_("sky",a.sky.snapshot());t.m_128365_("frontier",PactFrontier.snapshot(r));t.m_128365_("layout",PactTerrain.plans.get(r).snapshot());t.m_128359_("depth",r.plan.depth.toString());t.m_128359_("ticket",a.ticket);t.m_128365_("actors",PactDurableRoom.ids(actors(l,r)));t.m_128405_("wave",r.phase);
   // Separate ordinary solo room will verify expiry cleanup after restart.
   var er=new Isekai.Room(5,new Stage(BigInteger.ONE,false,false),false);er.solo=true;
   var ep=TowerDurableRestartForgeCheck.p(s,l,EXPIRE,"ExpireQA");Isekai.set(ep,"inside",1);ep.m_7678_(er.x+.5,80,4.5,0,0);er.party.add(EXPIRE);er.spire.enter(er,ep);g.rooms.put(er.id,er);PactAscent.runs.put(er,new PactAscent.Run());
   req(new ArenaCache().prepare(l,er),"expiry arena");PactTerrain.start(l,er,List.of(ep));er.seconds=60;req(PactSky.wave(l,er),"expiry native wave");PactReturn.logout(er,EXPIRE,new net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(ep));req(PactReturn.eligible(er,EXPIRE),"expiry room seat");
   req(!actors(l,er).isEmpty(),"expiry native actors");t.m_128365_("expiryActors",PactDurableRoom.ids(actors(l,er)));
   // Native mutant delayed death: virtual HP reaches zero before the vanilla
   // LivingDeathEvent. The journal must not create another boss or lose the win.
   var mr=new Isekai.Room(6,new Stage(BigInteger.valueOf(295),false,false),false);mr.solo=true;
   var mp=TowerDurableRestartForgeCheck.p(s,l,MUTANT,"MutantDeathQA");mp.m_7678_(mr.x+.5,80,4.5,0,0);Isekai.set(mp,"inside",1);Isekai.book(mp).save("floor",BigInteger.valueOf(294));Isekai.book(mp).save("best",BigInteger.valueOf(294));mr.party.add(MUTANT);mr.spire.enter(mr,mp);g.rooms.put(mr.id,mr);
   var ma=new PactAscent.Run();PactAscent.runs.put(mr,ma);ma.hits.add(MUTANT);req(new ArenaCache().prepare(l,mr),"mutant arena");PactTerrain.start(l,mr,List.of(mp));mr.phase=mr.plan.waves-1;mr.seconds=60;req(PactSky.wave(l,mr)&&PactMutants.towerActor(mr.chief)&&PactMutants.id(mr.chief).m_135815_().equals("mutant_zombie"),"native mutant zombie boss");
   for(var foe:l.m_6443_(net.minecraft.world.entity.LivingEntity.class,new net.minecraft.world.phys.AABB(mr.x-52,70,-52,mr.x+52,100,52),v->v!=mr.chief&&v.m_6084_()&&v.m_19880_().contains("ik_foe")&&v.m_19880_().contains("ik_room_"+mr.id)))foe.m_6667_(foe.m_269291_().m_269075_(mp));
   var ml=Titan.alive.get(mr.chief);ml.phase=ml.phases;ml.hp=1;ml.lock=0;mr.chief.m_21153_(Titan.proxy(mr.chief,ml));mr.chief.m_6469_(mr.chief.m_269291_().m_269075_(mp),1000000f);
   req(ml.hp==0&&mr.dead==mr.expected-1&&!mr.chief.getPersistentData().m_128471_(PactRoomSession.COUNTED),"actual native delayed death boundary");
   t.m_128362_("mutant",Isekai.id(mr.chief));t.m_128359_("mutantTicket",ma.ticket);t.m_128405_("mutantExpected",mr.expected);
   PactReturn.logout(mr,MUTANT,new net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(mp));TowerDurableRestartForgeCheck.storage(s).m_78433_(mp);
   NbtIo.m_128944_(t,new java.io.File("objective-expected.dat"));System.out.println("TOWER OBJECTIVE DURABLE SEED floor="+r.plan.depth+" wave="+r.phase+" progress="+a.sky.progress+" native actors="+actors(l,r).size());
  }else{
   var t=NbtIo.m_128937_(new java.io.File("objective-expected.dat"));var r=g.rooms.get(4);req(r!=null&&r.party.equals(Set.of(ID))&&PactReturn.eligible(r,ID),"solo roster restored");var a=PactAscent.runs.get(r);
   req(r.plan.depth.toString().equals(t.m_128461_("depth"))&&r.phase==t.m_128451_("wave")&&a.ticket.equals(t.m_128461_("ticket")),"same attempt and wave");
   req(a.sky.snapshot().equals(t.m_128469_("sky"))&&PactFrontier.snapshot(r).equals(t.m_128469_("frontier"))&&PactTerrain.plans.get(r).snapshot().equals(t.m_128469_("layout")),"exact objective/map/layout state");
   var expected=new HashSet<UUID>();PactDurableRoom.ids(t,"actors",expected);req(actors(l,r).equals(expected),"exact native objective actors");
   var p=TowerDurableRestartForgeCheck.p(s,l,ID,"ObjectiveQA");Isekai.set(p,"inside",1);var over=s.m_129783_();var sp=over.m_220360_();var safe=Retreat.returnPoint(over,sp.m_123341_(),sp.m_123342_(),sp.m_123343_());req(safe!=null,"safe return");Isekai.data(p).m_128347_("x",safe.m_123341_()+.5);Isekai.data(p).m_128347_("y",safe.m_123342_());Isekai.data(p).m_128347_("z",safe.m_123343_()+.5);move(p,r,a.sky);g.login(new net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent(p));req(!PactReturn.waiting(r,ID),"actual login resume");
   move(p,r,a.sky);r.seconds++;PactSky.tick(l,r,a,List.of(p));req(a.sky.progress==2,"continued actual escort not reset/reroll");
   g.act(p,"ve");req(p.m_284548_()==over&&!r.party.contains(ID)&&Isekai.val(p,"inside")==0,"genuine restored retreat to overworld");p.m_284548_().m_143261_(p,net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);Isekai.clean(l,r);g.rooms.remove(r.id);
   var er=g.rooms.get(5);req(er!=null&&PactReturn.eligible(er,EXPIRE),"expiry seat restored");var old=PactReturn.away.get(EXPIRE);var set=new HashSet<UUID>();PactDurableRoom.ids(t,"expiryActors",set);req(actors(l,er).equals(set),"exact expiring actors");expiredActors=set;
   PactReturn.away.put(EXPIRE,new PactReturn.Seat(er,PactReturn.now()-1,old.down(),old.hp(),old.name(),old.phase(),old.next(),old.ratio(),old.bag()));
   var mr=g.rooms.get(6);req(mr!=null,"mutant room restored");req(PactReturn.eligible(mr,MUTANT),"mutant seat restored");req(mr.chief==null,"no ghost chief adopted: "+mr.chief);req(mr.dead==t.m_128451_("mutantExpected")&&mr.expected==mr.dead,"pending native mutant defeat counted exactly once: "+mr.dead+"/"+mr.expected+" expected="+t.m_128451_("mutantExpected"));req(PactAscent.runs.get(mr).ticket.equals(t.m_128461_("mutantTicket")),"mutant attempt ticket unchanged");defeatedMutant=t.m_128342_("mutant");req(l.m_8791_(defeatedMutant)==null,"no mutant resurrection");
   mutantPlayer=TowerDurableRestartForgeCheck.p(s,l,MUTANT,"MutantDeathQA");req(TowerDurableRestartForgeCheck.storage(s).m_78435_(mutantPlayer)!=null,"mutant winner data");mutantBefore=Isekai.book(mutantPlayer).coin();Isekai.set(mutantPlayer,"inside",1);mutantPlayer.m_7678_(mr.x+.5,80,4.5,0,0);var over2=s.m_129783_();var sp2=over2.m_220360_();var safe2=Retreat.returnPoint(over2,sp2.m_123341_(),sp2.m_123342_(),sp2.m_123343_());req(safe2!=null,"winner safe return");Isekai.data(mutantPlayer).m_128347_("x",safe2.m_123341_()+.5);Isekai.data(mutantPlayer).m_128347_("y",safe2.m_123342_());Isekai.data(mutantPlayer).m_128347_("z",safe2.m_123343_()+.5);
   var f=net.minecraft.server.players.PlayerList.class.getDeclaredField("f_11197_");f.setAccessible(true);@SuppressWarnings("unchecked") var lookup=(Map<UUID,ServerPlayer>)f.get(s.m_6846_());lookup.put(MUTANT,mutantPlayer);f=net.minecraft.server.players.PlayerList.class.getDeclaredField("f_11196_");f.setAccessible(true);@SuppressWarnings("unchecked") var online=(List<ServerPlayer>)f.get(s.m_6846_());online.add(mutantPlayer);l.m_8622_(mutantPlayer);
   g.login(new net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent(mutantPlayer));req(!PactReturn.waiting(mr,MUTANT),"actual login pending victory");
   System.out.println("TOWER OBJECTIVE DURABLE PROGRESS PASS; awaiting actual expiry cleanup and native mutant victory");
   return;
  }
 }catch(Throwable f){System.out.println("TOWER OBJECTIVE DURABLE FAIL "+f);f.printStackTrace();}tick=-1;}
}
