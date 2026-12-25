package vn.isekai;
import java.util.*;
import java.math.BigInteger;
import java.nio.file.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.PlayerDataStorage;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import static vn.isekai.TowerSpecialRewardForgeCheck.*;
@Mod.EventBusSubscriber(modid="isekai")
public final class TowerRewardOverflowForgeCheck {
 static final UUID OWNER=UUID.fromString("33003300-0000-4000-8000-000000000001");
 static PlayerDataStorage storage(MinecraftServer s)throws Exception{var f=net.minecraft.server.players.PlayerList.class.getDeclaredField("f_11204_");f.setAccessible(true);return (PlayerDataStorage)f.get(s.m_6846_());}
 static void seed(MinecraftServer s)throws Exception{
  var l=Isekai.tower(s);var game=(Isekai)ModList.get().getModContainerById("isekai").orElseThrow().getMod();
  var ref=player(s,l,"OverflowRef");var p=player(s,l,OWNER,"OverflowOwner");
  int floor=301,wave=13;var st=new Stage(BigInteger.valueOf(floor),false,false);
  req(TowerDirector.preview(st.depth,wave,st.waves,st.boss,false).objective().family()==TowerDirector.Family.TREASURE,"real treasure floor");
  var r=new Isekai.Room(99,st,false);var a=new PactAscent.Run();PactAscent.runs.put(r,a);game.rooms.put(r.id,r);
  for(var q:List.of(ref,p)){Isekai.book(q).save("floor",BigInteger.valueOf(floor-1));Isekai.book(q).save("best",BigInteger.valueOf(floor-1));Isekai.book(q).select(0);Isekai.set(q,"inside",1);r.party.add(Isekai.id(q));r.spire.enter(r,q);}
  a.hits.addAll(r.party);a.sky.kind=PactRegions.Kind.TREASURE;r.phase=wave;req(a.sky.choose(OWNER,a.sky.target(r)),"earned actual choice");
  var t=Realm.child(Pact.world(ref),PactCheckpoint.owner(OWNER));var q=new ListTag();
  for(int i=0;i<PactCheckpoint.MAX_QUEUE;i++){
   var old=new CompoundTag();old.m_128359_("ticket","overflow-legacy-"+i);old.m_128359_("depth","1");if(i>0)old.m_128405_("state315",2);q.add(old);
  }
  t.m_128365_(PactCheckpoint.QUEUE,q);req(PactCheckpoint.admit(p),"one reserved seat available");
  r.phase=r.plan.waves;r.expected=r.dead=1;r.seconds=60;r.finishers=2;
  PactReturn.logout(r,OWNER,new PlayerEvent.PlayerLoggedOutEvent(p));
  PactRescue.step(l,r,new ArrayList<>(List.of(ref)),game);req(a.victory,"earned ordinary victory");game.win(ref,r);
  var reserved=t.m_128469_(PactCheckpoint.RESERVE);req(a.ticket.equals(reserved.m_128461_("ticket"))&&reserved.m_128469_("victory315").m_128471_("specialTreasure330"),"full queue stored real earned special receipt");
  req(PactCheckpoint.queue(t).size()==64&&!PactCheckpoint.admit(p),"bounded reserve blocks next ascent");
  req(PactCheckpoint.enqueue(ref,OWNER,r,reserved)==PactCheckpoint.MailResult.ALREADY,"reserve dedupe");
  storage(s).m_78433_(p);Files.writeString(Path.of("reward-overflow-fixture.txt"),a.ticket+" "+Isekai.book(p).coin());
  System.out.println("TOWER REWARD OVERFLOW SEED PASS");
 }
 static void read(MinecraftServer s)throws Exception{
  var p=player(s,s.m_129783_(),OWNER,"OverflowOwner");req(storage(s).m_78435_(p)!=null,"saved player loaded");
  var game=(Isekai)ModList.get().getModContainerById("isekai").orElseThrow().getMod();
  var level=s.m_129783_();var pos=new net.minecraft.core.BlockPos(0,100,0);
  var stone=net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation("minecraft:stone")).m_49966_();
  var air=net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation("minecraft:air")).m_49966_();
  level.m_7731_(pos.m_7495_(),stone,3);level.m_7731_(pos,air,3);level.m_7731_(pos.m_7494_(),air,3);
  p.m_143403_(net.minecraft.world.level.GameType.SURVIVAL);p.m_7678_(.5,100,.5,0,0);p.m_289603_(true,new net.minecraft.world.phys.Vec3(0,0,0));
  Isekai.set(p,"inside",0);Isekai.set(p,"race",1);Isekai.set(p,"job",1);Isekai.set(p,"battle",0);
  boolean wait=game.canWait(p),ready=Isekai.ready(p),safe=Retreat.safe(level,0,100,0);
  System.out.println("TOWER REWARD ADMISSION PRECHECK wait="+wait+" ready="+ready+" safe="+safe+" ground="+p.m_20096_()+" alive="+p.m_6084_()+" level="+(p.m_284548_()==level)+" survival="+Retreat.player(p)+" underwater="+p.m_20160_()+" sleeping="+p.m_5803_()+" mode="+p.f_8941_.m_9290_()+" difficulty="+level.m_46791_());
  req(wait&&ready&&safe,"otherwise eligible actor");
  var parts=Files.readString(Path.of("reward-overflow-fixture.txt")).split(" ");var t=Realm.child(Pact.world(p),PactCheckpoint.owner(OWNER));
  req(PactCheckpoint.queue(t).size()==64&&parts[0].equals(t.m_128469_(PactCheckpoint.RESERVE).m_128461_("ticket"))&&!PactCheckpoint.admit(p),"reserve survived real restart");
  req(!game.eligible(p)&&game.create(p,false,false,false)==null,"actual admission rejects reserved owner");
  var copy=t.m_128469_(PactCheckpoint.RESERVE).m_6426_();PactCheckpoint.claim(p);var coins=Isekai.book(p).coin();
  req(PactCheckpoint.queue(t).size()==63&&!t.m_128441_(PactCheckpoint.RESERVE)&&PactCheckpoint.admit(p),"valid prior receipt drains, reserve settles, 63 quarantined retained");
  req(game.eligible(p),"actual admission reopens after reserve settles");
  req(Isekai.book(p).depth().equals(BigInteger.valueOf(301))&&coins.compareTo(new BigInteger(parts[1]))>0,"earned progression exact");
  var source=TowerSpecialReward.source(BigInteger.valueOf(301));req(PactTreasure.live(p).visible().stream().filter(v->v.source().equals(source)).count()==1,"one special chest across restart");
  t.m_128365_(PactCheckpoint.RESERVE,copy);PactCheckpoint.claim(p);req(coins.equals(Isekai.book(p).coin())&&PactTreasure.live(p).visible().stream().filter(v->v.source().equals(source)).count()==1,"reserve replay inert");
  TreasurePersistence.flush(p);System.out.println("TOWER REWARD OVERFLOW RESTART PASS");
 }
 @SubscribeEvent public static void test(ServerStartedEvent e){String mode=System.getProperty("isekai.rewardOverflow","");if(mode.isEmpty())return;try{if(mode.equals("seed"))seed(e.getServer());else if(mode.equals("read"))read(e.getServer());else throw new IllegalArgumentException(mode);}catch(Throwable t){t.printStackTrace();System.out.println("TOWER REWARD OVERFLOW FAIL");}}
}
