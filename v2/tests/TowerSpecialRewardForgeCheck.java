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
public final class TowerSpecialRewardForgeCheck{
 static void req(boolean b,String m){if(!b)throw new AssertionError(m);}
 static ServerPlayer player(MinecraftServer s,ServerLevel l,String name){
  return player(s,l,UUID.randomUUID(),name);
 }
 static ServerPlayer player(MinecraftServer s,ServerLevel l,UUID uid,String name){
  var p=new ServerPlayer(s,l,new GameProfile(uid,name)){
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
  int floor=0,wave=0;
  for(int d=301;d<2500&&floor==0;d++){
   var st=new Stage(BigInteger.valueOf(d),false,false);
   if(st.boss)continue;
   for(int w=2;w<st.waves;w++)if(TowerDirector.preview(st.depth,w,st.waves,st.boss,false).objective().family()==TowerDirector.Family.TREASURE){floor=d;wave=w;break;}
  }
  req(floor>0,"actual special floor found");
  var a=player(server,tower,"SpecialOnline");var b=player(server,tower,"SpecialOffline");var c=player(server,tower,"SpecialNoChoice");
  for(var p:List.of(a,b,c)){Isekai.book(p).save("floor",BigInteger.valueOf(floor-1));Isekai.book(p).save("best",BigInteger.valueOf(floor-1));Isekai.book(p).select(0);Isekai.set(p,"inside",1);}
  var rr=new Isekai.Room(98,new Stage(BigInteger.valueOf(floor),false,false),false);var run=new PactAscent.Run();
  rr.phase=wave;rr.party.addAll(List.of(Isekai.id(a),Isekai.id(b),Isekai.id(c)));run.hits.addAll(rr.party);PactAscent.runs.put(rr,run);game.rooms.put(rr.id,rr);
  run.sky.kind=PactRegions.Kind.TREASURE;
  req(run.sky.choose(Isekai.id(a),run.sky.target(rr))&&run.sky.choose(Isekai.id(b),run.sky.target(rr)),"special selection");
  req(!run.sky.choose(Isekai.id(a),run.sky.target(rr)),"same room choice no replay");
  run.sky.chosen.clear();run.sky.kind=PactRegions.Kind.TRADE;req(run.sky.choose(Isekai.id(a),0)&&run.sky.earnedTreasure(Isekai.id(a)),"spending token does not erase earned chest");
  PactCheckpoint.save(a,Isekai.id(a),rr,wave,wave);PactCheckpoint.save(b,Isekai.id(b),rr,wave,wave);
  var restored=new PactAscent.Run();PactCheckpoint.restore(a,rr,restored,wave);req(restored.sky.earnedTreasure(Isekai.id(a)),"completed checkpoint restores earned treasure");
  var snap=run.sky.snapshot();var restoredSky=new PactSky();restoredSky.restoreSnapshot(snap);req(restoredSky.earnedTreasure(Isekai.id(b)),"serialized restart state preserves earned treasure");
  rr.phase=rr.plan.waves;rr.expected=rr.dead=1;rr.seconds=60;rr.finishers=3;
  for(var p:List.of(a,b,c))rr.spire.enter(rr,p);
  for(int i=0;i<36;i++)b.m_150109_().m_6836_(i,new net.minecraft.world.item.ItemStack(Economy.item("minecraft:cobblestone"),64));
  var id=Isekai.id(b);PactReturn.logout(rr,id,new PlayerEvent.PlayerLoggedOutEvent(b));
  req(PactReturn.eligible(rr,id)&&run.contributed(id),"offline eligible");
  PactRescue.step(tower,rr,new ArrayList<>(List.of(a,c)),game);
  req(run.victory,"cleared room victory");
  game.win(a,rr);game.win(c,rr);
  var receipt=Pact.world(a).m_128469_(PactCheckpoint.owner(id));req(receipt.m_128469_("victory315").m_128471_("specialTreasure330"),"offline captured choice");
  var copy=receipt.m_6426_();PactCheckpoint.claim(b);PactCheckpoint.claim(b);Realm.child(Pact.world(b),PactCheckpoint.owner(id)).m_128391_(copy);PactCheckpoint.claim(b);
  String source=TowerSpecialReward.source(rr.plan.depth);
  for(var p:List.of(a,b))req(PactTreasure.live(p).visible().stream().filter(v->v.source().equals(source)).count()==1,"exact one chest online/offline full bag");
  var awarded=PactTreasure.live(b).visible().stream().filter(v->v.source().equals(source)).findFirst().orElseThrow();
  req(PactGift3.inbox(PactGift3.wallet(b)).stream().anyMatch(row->awarded.id().equals(TreasureToken.id(net.minecraft.world.item.ItemStack.m_41712_((net.minecraft.nbt.CompoundTag)row),b.m_20148_()))),"full inventory preserves token in real gift mailbox");
  req(PactTreasure.live(c).visible().stream().noneMatch(v->v.source().equals(source)),"non-chooser gets only base reward");
  PactVictory.specialReward(a,rr);req(PactTreasure.live(a).visible().stream().filter(v->v.source().equals(source)).count()==1,"source replay inert");
  System.out.println("TOWER SPECIAL REWARD NATIVE floor="+floor+" wave="+wave+" online/offline/choice/replay/checkpoint/full bag PASS");
  System.out.println("DEEP OFFLINE CONTRACT FIXTURE DONE");
 }

 @SubscribeEvent public static void run(ServerStartedEvent e){
  if(!System.getProperty("isekai.rewardOverflow","").isEmpty())return;
  try{offline(e.getServer());System.out.println("TOWER SPECIAL REWARD FORGE PASS");}
  catch(Throwable t){System.out.println("TOWER SPECIAL REWARD FORGE FAIL");t.printStackTrace();}
 }
}
