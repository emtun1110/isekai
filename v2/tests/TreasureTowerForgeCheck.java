package vn.isekai;
import java.util.*;
import java.math.BigInteger;
import java.time.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public final class TreasureTowerForgeCheck{
 static void req(boolean b,String m){if(!b)throw new AssertionError(m);}
 static ServerPlayer player(MinecraftServer s,ServerLevel l,String name){
  var p=new ServerPlayer(s,l,new GameProfile(UUID.randomUUID(),name)){
   @Override public void m_213846_(Component c){}
   @Override public void m_5661_(Component c,boolean b){}
   @Override public void m_9213_(net.minecraft.world.entity.Entity e){}
   @Override public void m_8999_(ServerLevel d,double x,double y,double z,float yaw,float pitch){}
  };
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(s,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
    @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
  },p);
  p.m_150109_().f_35977_=8;return p;
 }
 static void offline(MinecraftServer server) throws Exception{
  var tower=Isekai.tower(server);var game=(Isekai)ModList.get().getModContainerById("isekai").orElseThrow().getMod();
  for(int floor:new int[]{24,25,35,100,105,505}){
   var a=player(server,tower,"ParcelOnline"+floor);var b=player(server,tower,"ParcelOffline"+floor);
   for(var p:List.of(a,b)){Isekai.book(p).save("floor",BigInteger.valueOf(floor-1));Isekai.book(p).save("best",BigInteger.valueOf(floor-1));Isekai.book(p).select(0);Isekai.set(p,"inside",1);}
   var rr=new Isekai.Room(90+floor%3,new Stage(BigInteger.valueOf(floor),true,false),false);
   var run=new PactAscent.Run();rr.phase=rr.plan.waves;rr.expected=rr.dead=1;rr.seconds=60;rr.finishers=2;
   rr.party.add(Isekai.id(a));rr.party.add(Isekai.id(b));run.hits.addAll(rr.party);PactAscent.runs.put(rr,run);game.rooms.put(rr.id,rr);
   rr.spire.enter(rr,a);rr.spire.enter(rr,b);if(rr.plan.boss)Routes.raids.put(rr,new Routes.Raid(rr));
   var id=Isekai.id(b);
   PactReturn.logout(rr,id,new PlayerEvent.PlayerLoggedOutEvent(b));
   req(PactReturn.eligible(rr,id)&&run.contributed(id),"eligible and contributed");
   var team=new ArrayList<ServerPlayer>();team.add(a);
   PactRescue.step(tower,rr,team,game);
   req(run.victory,"cleared room victory");
   // Execute the actual legacy win entry for connected member, which calls Journey.record and PactEncounter.commit.
   int onlineBefore=Isekai.book(a).progress();int offlineBefore=Isekai.book(b).progress();
   game.win(a,rr);
   var receipt=Pact.world(a).m_128469_(PactCheckpoint.owner(id));req(receipt.m_128461_("ticket").equals(run.ticket),"offline victory receipt issued");
   var copy=receipt.m_6426_();
   int earned=Parcel.list(receipt.m_128469_("victory315").m_128469_("loot")).size();
   var offlineCoins=Isekai.book(b).coin();PactCheckpoint.claim(b);var credited=Isekai.book(b).coin();PactCheckpoint.claim(b);
   Realm.child(Pact.world(b),PactCheckpoint.owner(id)).m_128391_(copy);PactCheckpoint.claim(b);
   req(credited.compareTo(offlineCoins)>0&&credited.equals(Isekai.book(b).coin())&&Isekai.book(b).depth().equals(BigInteger.valueOf(floor)),"offline progress reward once");
   int onlineAfter=Isekai.book(a).progress(),offlineAfter=Isekai.book(b).progress();
   System.out.printf(Locale.ROOT,"DEEP OFFLINE RED CONTRACT floor=%d online_progress=%d->%d offline_progress=%d->%d both_depth=%s/%s offline_reward=%s%n",floor,onlineBefore,onlineAfter,offlineBefore,offlineAfter,Isekai.book(a).depth(),Isekai.book(b).depth(),credited.subtract(offlineCoins));
   System.out.printf(Locale.ROOT,"DEEP OFFLINE RED SECRET floor=%d onlineSecret=%d offlineSecret=%d stageRed=%s onlineStarlight=%s offlineStarlight=%s%n",floor,Isekai.val(a,"secret"),Isekai.val(b,"secret"),rr.plan.red,Isekai.book(a).read("starlight"),Isekai.book(b).read("starlight"));
   req(onlineAfter==offlineAfter,"same core contract progress "+floor);
   req(Isekai.val(a,"secret")==Isekai.val(b,"secret"),"same hidden job unlock "+floor);
   req(Isekai.book(a).read("starlight").equals(Isekai.book(b).read("starlight")),"same starlight "+floor);
   req(Isekai.book(a).coin().equals(Isekai.book(b).coin()),"same coin "+floor);
   req(Isekai.val(a,"dsDust")==Isekai.val(b,"dsDust"),"same dust "+floor);
   req(Parcel.list(Isekai.data(b)).size()==earned,"earned parcel roll preserved "+floor);
   req(rr.plan.boss?earned>=1&&earned<=2:earned==0,"valid parcel count "+floor);
   int family=Boss13.family(rr.plan.depth);
   System.out.printf(Locale.ROOT,"DEEP OFFLINE PARCEL REAL floor=%d onlineParcels=%d offlineParcels=%d onlineDawnDust=%d offlineDawnDust=%d onlineTrophy=%d offlineTrophy=%d onlineCoin=%s offlineCoin=%s%n",floor,Parcel.list(Isekai.data(a)).size(),Parcel.list(Isekai.data(b)).size(),Isekai.val(a,"dsDust"),Isekai.val(b,"dsDust"),Pact.n(a,"trophy33_"+family),Pact.n(b,"trophy33_"+family),Isekai.book(a).coin(),Isekai.book(b).coin());
   req(Pact.n(a,"trophy33_"+family)==Pact.n(b,"trophy33_"+family),"same trophy");
   int expected=rr.plan.boss?1:0;
   long onlineChests=PactTreasure.live(a).visible().stream().filter(v->v.source().startsWith("tower:boss:")).count();
   long offlineChests=PactTreasure.live(b).visible().stream().filter(v->v.source().startsWith("tower:boss:")).count();
   req(onlineChests==expected&&offlineChests==expected,"exact earned chests online/offline "+floor+" got "+onlineChests+"/"+offlineChests);
   
   PactReturn.away.remove(id);PactAscent.runs.remove(rr);game.rooms.remove(rr.id);game.retreat.remove(Isekai.id(a));game.retreat.remove(id);
  }
  System.out.println("DEEP OFFLINE CONTRACT FIXTURE DONE");
 }

 @SubscribeEvent public static void run(ServerStartedEvent e){
  try{offline(e.getServer());System.out.println("TREASURE TOWER FORGE PASS");}
  catch(Throwable t){System.out.println("TREASURE TOWER FORGE FAIL");t.printStackTrace();}
 }
}
