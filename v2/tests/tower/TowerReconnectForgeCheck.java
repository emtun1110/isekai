package vn.isekai;

import java.math.BigInteger;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class TowerReconnectForgeCheck {
 static void check(boolean v,String msg){if(!v)throw new AssertionError(msg);}
 static final class Player extends ServerPlayer {
  Player(MinecraftServer s,ServerLevel l,UUID id,String name){super(s,l,new GameProfile(id,name));
   f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(s,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){@Override public void m_129512_(net.minecraft.network.protocol.Packet<?> p){}},this);
  }
  @Override public void m_213846_(Component c){}
  @Override public void m_5661_(Component c,boolean b){}
 }
 static Isekai game; static ServerLevel level; static Isekai.Room r; static Player p,q;
 static LivingEntity boss; static Titan.Life life; static UUID id; static int ticks=-1; static long hp; static int phase; static String ticket;
 static void place(Player p,Isekai.Room room){p.m_7678_(room.x+.5,80,4.5,0,0);Isekai.set(p,"inside",1);room.party.add(Isekai.id(p));Isekai.book(p).save("floor",BigInteger.valueOf(4));Isekai.book(p).save("best",BigInteger.valueOf(4));room.spire.enter(room,p);}
 static int chiefs(Isekai.Room room){return level.m_6443_(LivingEntity.class,new AABB(room.x-52,70,-52,room.x+52,100,52),e->e.m_6084_()&&e.m_19880_().contains("ik_chief")&&e.m_19880_().contains("ik_room_"+room.id)).size();}
 @SubscribeEvent public static void start(ServerStartedEvent e){if(!Boolean.getBoolean("isekai.reconnectQA"))return;game=(Isekai)ModList.get().getModContainerById("isekai").orElseThrow().getMod();level=Isekai.tower(e.getServer());ticks=0;}
 static void setup(MinecraftServer s,int slot,boolean team){
  r=new Isekai.Room(slot,new Stage(BigInteger.valueOf(5),false,false),false);
  r.solo=!team; p=new Player(s,level,UUID.randomUUID(),"ReconnectA");place(p,r);
  List<ServerPlayer> players=new ArrayList<>();players.add(p);
  if(team){q=new Player(s,level,UUID.randomUUID(),"ReconnectB");place(q,r);players.add(q);}
  // Build exact actual arena and wave, without vanilla persistent force-load.
  game.rooms.put(r.id,r);
  check(new ArenaCache().prepare(level,r),"arena built");
  PactAscent.runs.computeIfAbsent(r,k->new PactAscent.Run()).count=players.size();
  PactTerrain.start(level,r,players);
  r.phase=r.plan.waves-1;r.seconds=60;
  check(Isekai.wave(level,r),"actual boss wave");
  boss=r.chief;life=Titan.alive.get(boss);check(boss!=null&&life!=null&&chiefs(r)==1,"exact single boss");
  life.hp=Math.max(1,life.max/2);life.phase=2;boss.m_21153_(Titan.proxy(boss,life));hp=life.hp;phase=life.phase;
  id=Isekai.id(p);ticket=PactAscent.runs.get(r).ticket;
  p.m_7678_(r.x+.5,110,.5,0,0);
  double gate=PactTerrain.distanceGate(p,r.x+.5,80,.5,r);
  check(gate<=625&&r.party.contains(id)&&r.chief==boss&&Titan.alive.get(boss)==life,"alive combat displacement must NOT eject/reset");
  check(life.hp==hp&&life.phase==phase,"boundary recovery unchanged boss life");
  var travel=new net.minecraftforge.event.entity.EntityTravelToDimensionEvent(p,net.minecraft.world.level.Level.f_46428_);
  net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(travel);
  check(travel.isCanceled(),"unexpected dimension trip blocked while boss active");
  check(PactRoomSession.leases.get(r).chunks().size()<=64,"bounded lease");
  PactAscent.runs.get(r).hits.addAll(r.party);
  System.out.println("TOWER FORCED EJECT PASS alive Y110 recovered, travel blocked, exact HP+phase");
  game.logout(new PlayerEvent.PlayerLoggedOutEvent(p));
  if(team)game.logout(new PlayerEvent.PlayerLoggedOutEvent(q));
  check(PactReturn.eligible(r,id),"logout reserves seat");
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(ticks<0||e.phase!=TickEvent.Phase.END)return;
  try{
   int t=++ticks;
   if(t==20){setup(e.getServer(),1,false);System.out.println("RECONNECT SOLO START "+Isekai.id(boss)+" hp="+hp+" phase="+phase);}
   // No connected players in this world. The server progresses its actual tick/chunk lifecycle.
   if(t==160){
    check(game.rooms.get(r.id)==r,"room reserved 140 ticks");
    check(level.m_8791_(Isekai.id(boss))==boss,"same native entity remained loaded without player");
    check(r.chief==boss&&Titan.alive.get(boss)==life&&life.hp==hp&&life.phase==phase,"original life HP and phase retained");
    var again=new Player(e.getServer(),level,id,"ReconnectA");again.m_7678_(r.x+.5,80,4.5,0,0);Isekai.set(again,"inside",1);
    check(PactReturn.resume(game,again),"native reconnect");
    check(r.chief==boss&&chiefs(r)==1&&PactAscent.runs.get(r).ticket.equals(ticket),"no new boss/run");
    check(!PactReturn.waiting(r,id),"seat removed after resume");
    game.logout(new PlayerEvent.PlayerLoggedOutEvent(again));
    var seat=PactReturn.away.get(id);
    PactReturn.away.put(id,new PactReturn.Seat(r,PactReturn.now()-1,seat.down(),seat.hp(),seat.name(),seat.phase(),seat.next(),seat.ratio(),seat.bag()));
    System.out.println("RECONNECT SOLO PASS entity="+Isekai.id(boss)+" hp="+life.hp+" phase="+life.phase+" ticket="+ticket);
   }
   if(t==200){
    check(!game.rooms.containsKey(r.id),"expired empty room retired");
    check(level.m_8791_(Isekai.id(boss))==null,"expired boss removed");
    check(!PactRoomSession.leases.containsKey(r),"expired lease released");
    var stale=new Zombie(level);stale.m_19880_().add("ik_foe");stale.m_19880_().add("ik_chief");stale.m_19880_().add("ik_room_1");
    setup(e.getServer(),1,true);
    var event=new EntityJoinLevelEvent(stale,level,true);
    net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(event);
    check(event.isCanceled()&&r.chief==boss&&chiefs(r)==1,"stale disk-loaded boss rejected on reused room");
    System.out.println("RECONNECT EXPIRED PASS old ghost blocked, new boss unique");
   }
   if(t==340){
    check(game.rooms.get(r.id)==r&&level.m_8791_(Isekai.id(boss))==boss,"team room retains actor");
    var again=new Player(e.getServer(),level,id,"ReconnectA");again.m_7678_(r.x+.5,80,4.5,0,0);Isekai.set(again,"inside",1);
    Isekai.book(again).save("floor",BigInteger.valueOf(4));Isekai.book(again).save("best",BigInteger.valueOf(4));
    check(PactReturn.resume(game,again),"team one seat restored");
    var again2=new Player(e.getServer(),level,Isekai.id(q),"ReconnectB");again2.m_7678_(r.x+.5,80,4.5,0,0);Isekai.set(again2,"inside",1);
    Isekai.book(again2).save("floor",BigInteger.valueOf(4));Isekai.book(again2).save("best",BigInteger.valueOf(4));
    check(PactReturn.resume(game,again2),"team second seat restored");
    check(r.chief==boss&&Titan.alive.get(boss)==life&&life.hp==hp&&life.phase==phase&&chiefs(r)==1,"team retained same identity and phase");
    game.logout(new PlayerEvent.PlayerLoggedOutEvent(again2));
    life.hp=0;
    for(var foe:level.m_6443_(LivingEntity.class,new AABB(r.x-52,70,-52,r.x+52,100,52),e2->e2.m_6084_()&&e2.m_19880_().contains("ik_foe")&&e2.m_19880_().contains("ik_room_"+r.id)))
     foe.m_6667_(foe.m_269291_().m_269075_(again));
    check(r.dead==r.expected,"native deaths satisfy exactly expected wave slots "+r.dead+"/"+r.expected);
    var team=new ArrayList<ServerPlayer>();team.add(again);PactRescue.step(level,r,team,game);
    check(PactAscent.runs.get(r).victory,"victory recorded on original boss attempt");
    game.win(again,r);
    var before=Isekai.book(again2).coin();
    PactCheckpoint.claim(again2);var after=Isekai.book(again2).coin();PactCheckpoint.claim(again2);
    check(after.compareTo(before)>0&&after.equals(Isekai.book(again2).coin()),"offline victory receipt exactly once");
    check(Isekai.book(again2).depth().intValue()==5,"earned offline floor advance");
    Isekai.clean(level,r);game.rooms.remove(r.id);
    check(!PactRoomSession.leases.containsKey(r),"victory lease released");
    check(level.m_8791_(Isekai.id(boss))==null,"final cleanup removed native entity");
    System.out.println("RECONNECT TEAM PASS entity="+Isekai.id(boss)+" hp="+life.hp+" phase="+life.phase);
    System.out.println("TOWER RECONNECT FORGE PASS");ticks=-1;
   }
  }catch(Throwable fail){System.out.println("TOWER RECONNECT FORGE FAIL "+fail);fail.printStackTrace();ticks=-1;}
 }
}
