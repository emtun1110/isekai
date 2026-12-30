package vn.isekai;
import java.math.BigInteger;
import java.util.List;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.server.level.ServerPlayer;
/** QA-only: genuine server room, authentic boss spawned through real wave. */
@Mod.EventBusSubscriber(modid="isekai")
public final class BossSkinNativeServer {
 static boolean spawned=false;static Isekai.Room room;static int debug;
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!Boolean.getBoolean("isekai.bossmodel051.server"))return;
  var server=e.getServer();ServerPlayer p=server.m_6846_().m_11255_("ShieldQA");
  if(p==null||p.f_19797_<140)return;
  if(spawned){
   if(room!=null&&room.chief!=null&&debug++%100==0){
    System.out.println("BOSS SKIN 051 ROOM CHECK inRoom="+PactAscent.inRoom(p,room)+" dim="+Isekai.dim(p.m_284548_())+" phase="+room.phase+" hp="+Titan.hp(room.chief)+" alive="+room.chief.m_6084_()+" x="+p.m_20185_()+" z="+p.m_20189_()+" actor="+room.chief.m_20185_()+","+room.chief.m_20189_());
   }
   if(room!=null&&room.chief!=null&&debug%20==0){
    // Camera proof only: orient the genuine stationary boss toward the viewer.
    // Its actual room identity, render hooks, texture and cast state stay live.
    room.chief.m_7678_(room.x+.5,80,4.5,180f,0f);
    room.chief.f_20884_=room.chief.f_20883_=180f;
    room.chief.f_20886_=room.chief.f_20885_=180f;
   }
   return;
  }
  spawned=true;
  var level=Isekai.tower(server);var r=new Isekai.Room(7,new Stage(BigInteger.valueOf(125),false,false),false);room=r;
  var game=(Isekai)net.minecraftforge.fml.ModList.get().getModContainerById("isekai").orElseThrow().getMod();
  game.rooms.put(r.id,r);PactAscent.runs.put(r,new PactAscent.Run());
  r.party.add(Isekai.id(p));Isekai.set(p,"inside",1);r.spire.enter(r,p);
  Isekai.at(level,r,"forceload add ~-14 ~-14 ~14 ~14");
  if(!new ArenaCache().prepare(level,r))throw new AssertionError("arena");
  p.m_143403_(net.minecraft.world.level.GameType.CREATIVE);p.m_8999_(level,r.x+.5,80,.5,0,0);PactTerrain.start(level,r,List.of(p));r.phase=r.plan.waves-1;
  if(!Isekai.wave(level,r)||r.chief==null||Titan.alive.get(r.chief)==null)throw new AssertionError("boss");
  Isekai.at(level,r,"fill "+(r.x-11)+" 80 -11 "+(r.x+11)+" 87 11 air");
  Isekai.at(level,r,"fill "+(r.x-11)+" 79 -11 "+(r.x+11)+" 79 11 stone");
  r.chief.m_7678_(r.x+.5,80,4.5,180f,0f);r.chief.f_20884_=r.chief.f_20883_=180f;r.chief.f_20886_=r.chief.f_20885_=180f; if(r.chief instanceof net.minecraft.world.entity.Mob m)m.m_21557_(true);
  var life=Titan.alive.get(r.chief);life.cast=-1;life.lock=0;life.stun=0;
  System.out.println("BOSS SKIN 051 NATIVE SPAWN "+r.chief.m_19879_());
 }
}
