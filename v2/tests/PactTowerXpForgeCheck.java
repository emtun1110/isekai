package vn.isekai;

import java.util.*;
import java.math.BigInteger;
import com.mojang.authlib.GameProfile;
import com.rpgleveling.player.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.event.entity.living.*;
import vn.isekai.Isekai.Room;

/** Native Tower death callbacks with actual party/room and player XP. */
final class PactTowerXpForgeCheck {
 static int serial=81;
 static void need(boolean b,String why){if(!b)throw new AssertionError(why);}
 static PlayerLevelData data(ServerPlayer p){return p.getCapability(PlayerLevelProvider.PLAYER_LEVEL).resolve().orElseThrow();}
 static ServerPlayer player(MinecraftServer s,ServerLevel l,int lv,int depth,int id){
  var p=new ServerPlayer(s,l,new GameProfile(new UUID(0432026,id),"TowerXP"+id)){
   @Override public void m_213846_(net.minecraft.network.chat.Component c){}
   @Override public void m_5661_(net.minecraft.network.chat.Component c,boolean overlay){}
   @Override public void m_9213_(net.minecraft.world.entity.Entity e){}
  };
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(s,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
   @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
  },p);
  p.m_143403_(GameType.ADVENTURE);data(p).setLevel(lv);
  Isekai.book(p).save("floor",BigInteger.valueOf(depth));Isekai.book(p).select(0);
  Isekai.set(p,"inside",1);return p;
 }
 static Room open(Isekai game,ServerLevel l,int floor,boolean boss,boolean training,List<ServerPlayer> party){
  var r=new Room(serial++,new Stage(BigInteger.valueOf(floor),false,false),training);
  r.phase=boss?r.plan.waves:1;r.expected=1;r.seconds=31;r.finishers=party.size();
  var run=new PactAscent.Run();PactAscent.runs.put(r,run);game.rooms.put(r.id,r);
  // Native room coordinate and real player/party state, no artificial floor clear.
  l.m_6325_(r.x>>4,0);
  for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++)l.m_7731_(new BlockPos(r.x+dx,79,dz),Island.block("stone"),3);
  for(var p:party){r.party.add(Isekai.id(p));r.spire.enter(r,p);p.m_7678_(r.x+.5,80,.5,0,0);Isekai.set(p,"inside",1);}
  l.m_6907_().addAll(party);
  return r;
 }
 static void close(Isekai game,ServerLevel l,Room r,List<ServerPlayer> party){
  l.m_6907_().removeAll(party);PactAscent.runs.remove(r);game.rooms.remove(r.id);for(var p:party)game.retreat.remove(Isekai.id(p));
 }
 static Mob mob(ServerLevel l,Room r,String type,boolean boss,boolean elite){
  var m=(Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft",type)).m_20615_(l);
  m.m_7678_(r.x+.5,80,.5,0,0);m.m_21530_();m.m_21557_(true);
  m.getPersistentData().m_128379_("rpgleveling_no_scale",true);
  m.m_19880_().add("ik_foe");m.m_19880_().add("ik_room_"+r.id);
  if(boss)m.m_19880_().add("ik_chief");if(elite)m.m_19880_().add("ik_elite");
  need(l.m_7967_(m),"native Tower spawn");
  return m;
 }
 static int earned(PlayerLevelData d,int beforeLevel,double beforeXp){return PactMobXpForgeCheck.earned(d,beforeLevel,beforeXp);}
 static int kill(Isekai game,ServerLevel l,ServerPlayer p,int floor,boolean boss,boolean elite,boolean training,double expectedRate){
  var party=List.of(p);var r=open(game,l,floor,boss,training,party);
  var m=mob(l,r,boss?"warden":"zombie",boss,elite);
  try{
   need(PactTowerXp.actor(m)&&PactWild.skipRpg(m),"one owner Tower");
   need(training?PactTowerXp.room(m)==null:PactTowerXp.validHit(m,p),"Tower active/training eligibility");
   var d=data(p);int lv=d.getLevel();double before=d.getXp();var depth=Isekai.book(p).depth();
   int expected=expectedRate==0?0:PactTowerXpModel.discount(PactTowerXp.pool(r,m),expectedRate);
   need(m.m_6469_(p.m_269291_().m_269075_(p),m.m_21233_()*20)&&!m.m_6084_(),"real Tower death "+floor);
   int got=earned(d,lv,before);
   need(got==expected,"native Tower XP "+got+" != "+expected+" rate="+expectedRate+" floor="+floor);
   var replay=new LivingDeathEvent(m,p.m_269291_().m_269075_(p));
   PactWild.death(replay);PactWild.ascensionKill(p,120,replay);com.rpgleveling.event.CommonEvents.onLivingDeath(replay);
   need(earned(d,lv,before)==got,"duplicate event inert");
   need(Isekai.book(p).depth().equals(depth),"kill XP never clears floor");
   return got;
  }finally{m.m_146870_();close(game,l,r,party);}
 }
 static void party(MinecraftServer s,Isekai game,ServerLevel l){
  var a=player(s,l,100,99,11);var b=player(s,l,100,99,12);var idle=player(s,l,100,99,13);var outsider=player(s,l,100,99,14);
  var team=List.of(a,b,idle);var r=open(game,l,100,false,false,team);var m=mob(l,r,"zombie",false,false);
  try{
   outsider.m_7678_(r.x+.5,80,.5,0,0);l.m_6907_().add(outsider);
   PactWild.damage(new LivingDamageEvent(m,a.m_269291_().m_269075_(a),12));
   PactWild.damage(new LivingDamageEvent(m,b.m_269291_().m_269075_(b),8));
   PactWild.damage(new LivingDamageEvent(m,outsider.m_269291_().m_269075_(outsider),100));
   need(PactWild.hits.get(m).size()==2,"only actual room participants credited");
   double aa=data(a).getXp(),bb=data(b).getXp(),cc=data(idle).getXp(),dd=data(outsider).getXp();int pool=PactTowerXp.pool(r,m);
   need(m.m_6469_(b.m_269291_().m_269075_(b),m.m_21233_()*20)&&!m.m_6084_(),"real team death");
   int da=earned(data(a),100,aa),db=earned(data(b),100,bb);
   need(da>0&&db>da&&da+db==pool,"Tower pool conserved; finisher earned more");
   need(data(idle).getXp()==cc&&data(outsider).getXp()==dd,"AFK and outsider zero");
  }finally{l.m_6907_().remove(outsider);m.m_146870_();close(game,l,r,team);}
 }
 static void verify(MinecraftServer s){
  var l=Isekai.tower(s);need(l!=null,"actual Tower dimension");
  var game=(Isekai)ModList.get().getModContainerById("isekai").orElseThrow().getMod();
  var frontier=player(s,l,100,99,1);
  int normal=kill(game,l,frontier,100,false,false,false,1);
  int retry=kill(game,l,frontier,100,false,false,false,.5);
  // Deep copy persisted data into a fresh player instance, like death/reconnect.
  var copied=player(s,l,100,99,2);Isekai.data(copied).m_128391_(Isekai.data(frontier).m_6426_());
  int secondRetry=kill(game,l,copied,100,false,false,false,.25);
  int elite=kill(game,l,player(s,l,100,99,3),100,false,true,false,1);
  int boss=kill(game,l,player(s,l,100,99,4),100,true,false,false,1);
  var replayPlayer=player(s,l,100,100,5);
  int old=kill(game,l,replayPlayer,100,false,false,false,.25);
  int oldAgain=kill(game,l,replayPlayer,100,false,false,false,.125);
  int training=kill(game,l,player(s,l,100,99,6),100,false,false,true,0);
  need(normal>retry&&retry>secondRetry&&boss>elite&&elite>normal&&old>oldAgain&&training==0,"Tower reward orders");
  int weak=kill(game,l,player(s,l,1,99,15),100,false,false,false,1);
  int strong=kill(game,l,player(s,l,499,99,16),100,false,false,false,1);
  need(normal==1500&&elite==4500&&boss==15000&&weak==normal&&strong==normal,"exact floor payout independent of player level");
  party(s,game,l);
  TowerProgressionForgeCheck.verify(s,game,l);
  System.out.println("TOWER XP NATIVE PASS normal="+normal+" elite="+elite+" boss="+boss+" retry="+retry+" secondRetry="+secondRetry+" replay="+old+" replayAgain="+oldAgain+" practice="+training);
 }
}
