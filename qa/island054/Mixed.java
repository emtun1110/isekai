package vn.isekai;

import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Disposable loopback worlds only. Scene placement, class selection and combat are controlled. */
@Mod.EventBusSubscriber(modid="isekai")
public final class Mixed {
 static int cycle,age,casts;
 static Isekai.Room room;
 static UUID id;
 static long start;
 static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
 static void begin(ServerPlayer p){
  var s=p.m_20194_();
  var game=PactRoomSession.game();
  check(game.rooms.isEmpty()&&PactRoomSession.leases.isEmpty(),"retained room");
  check(PactCosmeticNet.pending.isEmpty(),"pending purchase");
  var w=PactGift3.wallet(p);
  if(cycle==0){
   start=System.nanoTime();id=Isekai.id(p);
   new Journey(w).save("coin",BigInteger.valueOf(1000000));PactGift3.save(p,w);
   check("PURCHASED".equals(PactCosmeticServer.buy(p,0,7951)),"initial cosmetic");
  }
  check(id.equals(Isekai.id(p)),"rejoin identity");
  var balance=Isekai.book(p).coin();
  check("PURCHASED".equals(PactCosmeticServer.buy(p,0,7951))&&balance.equals(Isekai.book(p).coin()),"cosmetic replay");
  check("EQUIPPED".equals(PactCosmeticServer.equip(p,0)),"wear after login");
  int kit=1+cycle%5;
  Isekai.set(p,"job",0);Pact.set(p,"base",kit);Pact.set(p,"job",0);
  check(PactJobCombat.kit(p)!=null,"load career");
  for(var level:s.m_129785_())if(Isekai.dim(level).equals("isekai:maydao")){
   check(Retreat.safe(level,0,286,8),"island landing");
   p.m_8999_(level,.5,286,8.5,180,0);
   System.out.println("MIX ISLAND "+cycle+" career="+kit);return;
  }
  throw new AssertionError("missing island");
 }
 static void arena(ServerPlayer p){
  var game=PactRoomSession.game();var l=Isekai.tower(p.m_20194_());
  room=new Isekai.Room(7,new Stage(BigInteger.valueOf(125),false,false),false);
  game.rooms.put(room.id,room);PactAscent.runs.put(room,new PactAscent.Run());
  check(new ArenaCache().prepare(l,room),"arena");
  room.party.add(Isekai.id(p));Isekai.set(p,"inside",1);
  p.m_8999_(l,room.x-2.5,80,6.5,180,0);
  p.m_143403_(net.minecraft.world.level.GameType.ADVENTURE);
  room.spire.enter(room,p);Isekai.fx(p,"resistance",600,4);
  var kit=PactJobCombat.kit(p);
  for(int j=0;j<4;j++)Pact.set(p,PactJobCombat.prefix(p,kit)+"r"+j,1);
  p.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22276_).m_22100_(1024);
  p.m_21153_(p.m_21233_());PactAscent.runs.get(room).count=1;
  room.seconds=30;PactTerrain.start(l,room,List.of(p));room.phase=room.plan.waves-1;
  check(Isekai.wave(l,room),"boss wave");casts=0;
  System.out.println("MIX BOSS "+cycle);
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!Boolean.getBoolean("isekai.mixed054"))return;
  var s=e.getServer();var p=s.m_6846_().m_11255_("ShieldQA");
  if(age==0){
   if(!Files.isRegularFile(Path.of("cycle-"+cycle)))return;
   check(p!=null,"no active client");begin(p);
  }
  check(p!=null&&p.m_6084_(),"lost player");
  if(++age==1800)arena(p);
  if(age>1800&&age<5400&&age%40==0){
   var life=Titan.alive.get(room.chief);check(life!=null&&room.chief.m_6084_(),"boss lost");
   life.hp=Math.max(life.hp,life.max/2);
   p.m_146922_((float)Math.toDegrees(Math.atan2(p.m_20185_()-room.chief.m_20185_(),room.chief.m_20189_()-p.m_20189_())));
   Pact.set(p,"mana",200);PactJobCombat.cast(p,(age/40)%4,false,(age/40)%4+1);
   if(Pact.n(p,"mana")<200)casts++;
  }
  if(age==5400){
   check(casts>0,"no real casts");PactRoomSession.game().leave(p);room=null;
  }
  if(age==6000){
   check(PactRoomSession.game().rooms.isEmpty()&&PactRoomSession.leases.isEmpty(),"room cleanup");
   check(PactCosmeticNet.pending.isEmpty()&&PactMayaAccess.sessions.isEmpty(),"queue cleanup");
   var rt=Runtime.getRuntime();
   System.out.println("MIX DONE "+cycle+" casts="+casts+" heapMiB="+(rt.totalMemory()-rt.freeMemory())/1048576+" elapsed="+(System.nanoTime()-start)/1000000000L);
   cycle++;age=0;
  }
 }
}
