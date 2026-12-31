package vn.isekai;
import java.math.BigInteger;
import java.util.*;
import net.minecraft.world.entity.Mob;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.level.GameType;
import com.mojang.authlib.GameProfile;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModList;
@Mod.EventBusSubscriber(modid="isekai")
public final class BossRecovery0331ForgeCheck{
 static void ck(boolean ok,String s){if(!ok)throw new AssertionError(s);}
  static ServerPlayer player(MinecraftServer server,ServerLevel level,int n){
  var p=new ServerPlayer(server,level,new GameProfile(new UUID(330,n),"BossProbe"+n)){
   @Override public void m_213846_(net.minecraft.network.chat.Component c){}
   @Override public void m_5661_(net.minecraft.network.chat.Component c,boolean action){}
  };
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(server,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
   @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
  },p);
  p.m_143403_(GameType.SURVIVAL);p.m_8959_();
  // Synthetic players have not experienced normal login ticks. Clear
  // only the exact vanilla spawn grace; never bypass hurt pipeline.
  try{
   var grace=ServerPlayer.class.getDeclaredField("f_8921_");grace.setAccessible(true);
   int initial=grace.getInt(p);grace.setInt(p,0);ck(grace.getInt(p)==0,"actual spawn grace cleared");
   System.out.println("TOWER3 TEST ACTOR spawnGrace="+initial+"->"+grace.getInt(p)+" changingDimension="+p.m_8958_());
  }catch(ReflectiveOperationException ex){throw new AssertionError(ex);}
  return p;
 }

 @SubscribeEvent public static void run(ServerStartedEvent event){
  var server=event.getServer();var level=Isekai.tower(server);
  var game=(Isekai)ModList.get().getModContainerById("isekai").orElseThrow().getMod();
  var r=new Isekai.Room(7,new Stage(BigInteger.valueOf(125),false,false),false);
  try{
   game.rooms.put(r.id,r);PactAscent.runs.put(r,new PactAscent.Run());
   var p=player(server,level,1331);r.party.add(Isekai.id(p));Isekai.set(p,"inside",1);r.spire.enter(r,p);
   Isekai.at(level,r,"forceload add ~-14 ~-14 ~14 ~14");
   ck(new ArenaCache().prepare(level,r),"real arena");
   p.m_7678_(r.x+.5,80,0.5,0,0);PactTerrain.start(level,r,List.of(p));r.phase=r.plan.waves-1;
   ck(Isekai.wave(level,r)&&r.chief instanceof Mob,"actual boss wave");
   var boss=(Mob)r.chief;var life=Titan.alive.get(boss);ck(life!=null,"life");
   ck(PactBossFocus.valid(r,boss,p),"eligible target");
   // Clear the intended test lane without touching any player world, and
   // deliberately pin the actor in a corner by holding its position.
   Isekai.at(level,r,"fill "+(r.x-11)+" 80 -11 "+(r.x+11)+" 87 11 air");
   Isekai.at(level,r,"fill "+(r.x-11)+" 79 -11 "+(r.x+11)+" 79 11 stone");
   boss.m_6021_(r.x-9.5,80,-9.5);boss.m_6710_(p);life.cast=-1;life.lock=0;life.stun=0;
   var state=life.focus;
   var expected=PactBossRecovery.choose(boss.m_20185_(),boss.m_20189_(),p.m_20185_(),p.m_20189_(),(x,z)->PactBossFocus.landing(r,boss,p,x,z));
   ck(expected!=null,"safe visible in-room landing");
   ck(!PactBossFocus.landing(r,boss,p,r.x+100,0),"boundary denied");
   ck(!PactBossFocus.landing(r,boss,p,r.x+.5,.5),"no landing on participant");
   long hp=life.hp;int phase=life.phase;float playerHp=p.m_21223_();
   double bx=boss.m_20185_(),bz=boss.m_20189_();
   for(long t=100;t<=160;t+=20){state.pursue(r,boss,life,p,t);ck(Math.hypot(boss.m_20185_()-bx,boss.m_20189_()-bz)<.1,"no snap before warning");}
   state.pursue(r,boss,life,p,180); // schedules warning
   ck(Math.hypot(boss.m_20185_()-bx,boss.m_20189_()-bz)<.1,"warning precedes escape");
   state.pursue(r,boss,life,p,195);ck(Math.hypot(boss.m_20185_()-bx,boss.m_20189_()-bz)<.1,"warning interval");
   state.pursue(r,boss,life,p,196);
   ck(Math.hypot(boss.m_20185_()-expected.x(),boss.m_20189_()-expected.z())<.1,"relocated to warned safe spot");
   ck(life.hp==hp&&life.phase==phase&&p.m_21223_()==playerHp,"no health/phase/damage mutation");
   bx=boss.m_20185_();bz=boss.m_20189_();
   for(long t=200;t<=330;t+=20)state.pursue(r,boss,life,p,t);
   ck(Math.hypot(boss.m_20185_()-bx,boss.m_20189_()-bz)<.1,"cooldown prevents repeated escape");
   // Reproduce the visible close-range pin that the old distance-only
   // predicate excluded. Use an open test patch at the real arena edge.
   int lo=PactTerrain.lo(r);
   double halfX=(boss.m_20191_().f_82291_-boss.m_20191_().f_82288_)/2;
   double halfZ=(boss.m_20191_().f_82293_-boss.m_20191_().f_82290_)/2;
   double edge=r.x+lo+halfX+1.1, ez=lo+halfZ+1.1;
   int minX=r.x+lo+1,minZ=lo+1;
   Isekai.at(level,r,"forceload add "+minX+" "+minZ+" "+(minX+12)+" "+(minZ+12));
   Isekai.at(level,r,"fill "+minX+" 80 "+minZ+" "+(minX+8)+" 87 "+(minZ+8)+" air");
   Isekai.at(level,r,"fill "+minX+" 79 "+minZ+" "+(minX+8)+" 79 "+(minZ+8)+" stone");
   boss.m_6021_(edge,80,ez);p.m_7678_(edge+2,80,ez,0,0);
   ck(PactBossFocus.wallPressure(r,boss),"actual near-wall pressure");
   ck(boss.m_142582_(p),"visible close player");
   var close=new PactBossFocus();
   var targetSpot=PactBossRecovery.choose(edge,ez,p.m_20185_(),p.m_20189_(),(x,z)->PactBossFocus.landing(r,boss,p,x,z));
   ck(targetSpot!=null,"close pin safe landing");
   for(long t=400;t<=480;t+=20){close.pursue(r,boss,life,p,t);ck(Math.hypot(boss.m_20185_()-edge,boss.m_20189_()-ez)<.1,"close pin warning first");}
   close.pursue(r,boss,life,p,496);
   ck(Math.hypot(boss.m_20185_()-targetSpot.x(),boss.m_20189_()-targetSpot.z())<.1,"close pin relocated after warning");
   ck(life.hp==hp&&life.phase==phase&&p.m_21223_()==playerHp,"close pin preserves hp/phase");
   Isekai.at(level,r,"forceload remove "+minX+" "+minZ+" "+(minX+12)+" "+(minZ+12));
   System.out.println("BOSS RECOVERY 0331 FORGE PASS");
  }catch(Throwable t){System.out.println("BOSS RECOVERY 0331 FORGE FAIL");t.printStackTrace();}
  finally{Isekai.clean(level,r);Isekai.at(level,r,"forceload remove ~-14 ~-14 ~14 ~14");game.rooms.remove(r.id);PactAscent.runs.remove(r);}
 }
}
