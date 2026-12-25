package vn.isekai;
import java.util.*;
import java.nio.file.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.*;
import com.mojang.authlib.GameProfile;
@Mod.EventBusSubscriber(modid="isekai")
public final class TreasureRestartForgeCheck{
 static final UUID A=UUID.fromString("c0300323-0000-4000-8000-000000000001");
 static void check(boolean ok,String s){if(!ok)throw new AssertionError(s);}
 static ServerPlayer player(MinecraftServer s){return new ServerPlayer(s,s.m_129783_(),new GameProfile(A,"TreasureRestart"));}
 static PlayerDataStorage storage(MinecraftServer s)throws Exception{
  var f=net.minecraft.server.players.PlayerList.class.getDeclaredField("f_11204_");f.setAccessible(true);return (PlayerDataStorage)f.get(s.m_6846_());
 }
 @SubscribeEvent public static void run(ServerStartedEvent e){
  String phase=System.getenv("ISEKAI_TREASURE_PHASE");if(phase==null)return;
  try{
   var server=e.getServer();var p=player(server);var store=storage(server);var dir=server.m_129843_(LevelResource.f_78182_);
   var chest=dir.resolve("treasure-qa-id");var bytes=dir.resolve("treasure-qa-bytes");
   if(phase.equals("write")){
    var wallet=PactGift3.wallet(p);wallet.m_128405_("level",87);var history=PactGift3.history(wallet);history.m_128379_("OLDCODE",true);wallet.m_128365_(PactGift3.HISTORY,history);PactGift3.save(p,wallet);
    UUID id=PactTreasure.issue(p,"event:restart","gift_v");
    var opts=PactTreasure.confirm(p,id,new Random(11));
    Files.writeString(chest,id.toString());Files.write(bytes,opts.get(0).payload());
    store.m_78433_(p);
   }else{
    check(store.m_78435_(p)!=null,"player.dat loaded");UUID id=UUID.fromString(Files.readString(chest));
    var l=PactTreasure.live(p);
    if(phase.equals("read"))check(Arrays.equals(Files.readAllBytes(bytes),l.view(id).options().get(0).payload()),"reserved exact item persisted");
    else{
     check(l.view(id).claimed()==0&&l.view(id).options().isEmpty(),"completed receipt compacted");
     var expected=TreasureItems.decode(Files.readAllBytes(bytes));var actual=p.m_150109_().m_8020_(0);
     check(net.minecraft.world.item.ItemStack.m_150942_(expected,actual)&&expected.m_41613_()==actual.m_41613_(),"delivered actual reward persisted exactly");
    }
    check(PactGift3.wallet(p).m_128451_("level")==87&&PactGift3.history(PactGift3.wallet(p)).m_128471_("OLDCODE"),"old data retained");
    if(phase.equals("read")){
     check(Arrays.equals(PactTreasure.confirm(p,id,new Random(99)).get(0).payload(),Files.readAllBytes(bytes)),"no reroll");
     check(PactTreasure.claim(p,id,0),"claim once on restart");
    }
    check(!PactTreasure.claim(p,id,0),"duplicate blocked after restart");
    store.m_78433_(p);
   }
   System.out.println("TREASURE RESTART "+phase.toUpperCase(Locale.ROOT)+" PASS");
  }catch(Throwable t){System.out.println("TREASURE RESTART FAIL");t.printStackTrace();}
 }
}
