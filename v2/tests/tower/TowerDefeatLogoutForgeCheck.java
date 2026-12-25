package vn.isekai;
import java.math.BigInteger;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public final class TowerDefeatLogoutForgeCheck {
 static int ticks=-1;static String mode;static Isekai game;static MinecraftServer s;static ServerLevel tower,overworld;
 static Player returned;static Isekai.Room defeated;
 static class Player extends ServerPlayer{
  Player(UUID id,String name)throws Exception{super(s,tower,new GameProfile(id,name));f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(s,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){@Override public void m_129512_(net.minecraft.network.protocol.Packet<?> p){}@Override public void m_243124_(net.minecraft.network.protocol.Packet<?> p,net.minecraft.network.PacketSendListener c){}},this);
   var f=ServerPlayer.class.getDeclaredField("f_8921_");f.setAccessible(true);f.setInt(this,0);}
  @Override public void m_213846_(Component c){}
  @Override public void m_5661_(Component c,boolean b){}
 }
 static void req(boolean b,String m){if(!b)throw new AssertionError(m);}
 static void data(Player p,Isekai.Room r){
  p.m_7678_(r.x+.5,80,4.5,0,0);p.m_143403_(GameType.ADVENTURE);Isekai.set(p,"inside",1);Isekai.book(p).save("floor",BigInteger.valueOf(4));Isekai.book(p).save("best",BigInteger.valueOf(4));
  var sp=overworld.m_220360_();var safe=Retreat.returnPoint(overworld,sp.m_123341_(),sp.m_123342_(),sp.m_123343_());req(safe!=null,"safe return coordinate");
  Isekai.data(p).m_128347_("x",safe.m_123341_()+.5);Isekai.data(p).m_128347_("y",safe.m_123342_());Isekai.data(p).m_128347_("z",safe.m_123343_()+.5);
 }
 static Isekai.Room setup(Player p){
  var r=new Isekai.Room(4,new Stage(BigInteger.valueOf(5),false,false),false);r.solo=true;data(p,r);r.party.add(Isekai.id(p));r.spire.enter(r,p);game.rooms.put(r.id,r);
  req(new ArenaCache().prepare(tower,r),"arena built");PactAscent.runs.computeIfAbsent(r,k->new PactAscent.Run()).count=1;
  PactTerrain.start(tower,r,List.of(p));r.phase=r.plan.waves-1;r.seconds=60;req(Isekai.wave(tower,r)&&r.chief!=null,"actual boss");return r;
 }
 @SuppressWarnings("unchecked") static List<ServerPlayer> players()throws Exception{var f=net.minecraft.server.players.PlayerList.class.getDeclaredField("f_11196_");f.setAccessible(true);return (List<ServerPlayer>)f.get(s.m_6846_());}
 @SuppressWarnings("unchecked") static Map<UUID,ServerPlayer> lookup()throws Exception{var f=net.minecraft.server.players.PlayerList.class.getDeclaredField("f_11197_");f.setAccessible(true);return (Map<UUID,ServerPlayer>)f.get(s.m_6846_());}
 @SubscribeEvent public static void start(ServerStartedEvent e){mode=System.getProperty("isekai.defeatLogoutQA","");if(mode.isEmpty())return;s=e.getServer();tower=Isekai.tower(s);overworld=s.m_129783_();game=(Isekai)ModList.get().getModContainerById("isekai").orElseThrow().getMod();ticks=0;}
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){if(ticks<0||e.phase!=TickEvent.Phase.END)return;
  try{
   if(++ticks==20){
    var ordinary=new Player(UUID.randomUUID(),"OrdinaryLogoutQA");var normal=setup(ordinary);var chief=normal.chief;var life=Titan.alive.get(chief);
    game.logout(new PlayerEvent.PlayerLoggedOutEvent(ordinary));req(PactReturn.eligible(normal,Isekai.id(ordinary)),"ordinary seat reserved");
    var same=new Player(Isekai.id(ordinary),"OrdinaryLogoutQA");data(same,normal);req(PactReturn.resume(game,same)&&normal.chief==chief&&Titan.alive.get(chief)==life,"ordinary reconnect unchanged");
    game.act(same,"ve");req(same.m_284548_()==overworld&&!normal.party.contains(Isekai.id(same)),"explicit leave not resumable");same.m_284548_().m_143261_(same,Entity.RemovalReason.DISCARDED);
    Isekai.clean(tower,normal);game.rooms.remove(normal.id);
    var p=new Player(UUID.randomUUID(),"DefeatThenLogoutQA");defeated=setup(p);var id=Isekai.id(p);
    p.m_6469_(p.m_269291_().m_269333_(defeated.chief),1000000f);
    req(p.m_6084_()&&game.retreat.contains(id)&&Math.abs(p.m_21223_()-Math.max(1,p.m_21233_()*.35f))<.01f,"genuine native lethal damage triggered retreat");
    // Same server tick: actual network logout handler before one-second return sweep.
    game.logout(new PlayerEvent.PlayerLoggedOutEvent(p));
    boolean reserved=PactReturn.eligible(defeated,id);
    returned=new Player(id,"DefeatThenLogoutQA");data(returned,defeated);
    boolean resumed=PactReturn.resume(game,returned);
    if(mode.equals("repro")){
     req(reserved&&resumed&&defeated.party.contains(id),"defeat bypass actually reproduced");
     System.out.println("DEFEAT LOGOUT BYPASS REPRODUCED genuine lethal -> logout -> reserved="+reserved+" resumed="+resumed+" same boss "+Isekai.id(defeated.chief));
     Isekai.clean(tower,defeated);game.rooms.remove(defeated.id);ticks=-1;
    }else{
     req(!reserved&&!resumed&&!defeated.party.contains(id),"defeated seat not reserved or resumed");
     // Login before ordinary cleanup: the saved inside flag must route to normal retreat.
     lookup().put(id,returned);players().add(returned);tower.m_8622_(returned);
     game.login(new PlayerEvent.PlayerLoggedInEvent(returned));
     req(game.retreat.contains(id),"normal login marks old inside state for return");
     System.out.println("DEFEAT LOGOUT FIX PASS no defeated seat; actual login recovery scheduled");
    }
   }
   if(ticks==85&&mode.equals("fixed")){
    var id=Isekai.id(returned);req(returned.m_284548_()==overworld&&Isekai.val(returned,"inside")==0&&!game.retreat.contains(id)&&!PactReturn.away.containsKey(id),"actual tick returns defeated reconnect overworld");
    req(!game.rooms.containsKey(defeated.id)&&!PactRoomSession.leases.containsKey(defeated),"defeated room retired");
    players().remove(returned);lookup().remove(id);returned.m_284548_().m_143261_(returned,Entity.RemovalReason.DISCARDED);
    System.out.println("DEFEAT LOGOUT FORGE PASS ordinary reconnect, explicit exit, genuine defeat+disconnect, native overworld return");ticks=-1;
   }
  }catch(Throwable f){System.out.println("DEFEAT LOGOUT FORGE FAIL "+f);f.printStackTrace();ticks=-1;}
 }
}
