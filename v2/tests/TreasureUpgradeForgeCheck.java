package vn.isekai;
import java.util.*;
import java.time.Instant;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.*;
import com.mojang.authlib.GameProfile;
@Mod.EventBusSubscriber(modid="isekai")
public class TreasureUpgradeForgeCheck {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 @SubscribeEvent public static void run(ServerStartedEvent e){
  if(!"1".equals(System.getenv("ISEKAI_TREASURE_UPGRADE")))return;
  try{
   var s=e.getServer();var dir=s.m_129843_(LevelResource.f_78182_);
   UUID a=UUID.fromString("a3300000-0000-4000-8000-000000000001"),b=UUID.fromString("a3300000-0000-4000-8000-000000000002");
   var p=new ServerPlayer(s,s.m_129783_(),new GameProfile(a,"GiftRestartA"));
   var q=new ServerPlayer(s,s.m_129783_(),new GameProfile(b,"GiftRestartB"));
   var store=TreasureRestartForgeCheck.storage(s);
   check(store.m_78435_(p)!=null&&store.m_78435_(q)!=null,"original .22 player files loaded");
   check(PactTreasure.live(p).size()==0&&PactTreasure.live(q).size()==0,"no invented prior chest");
   var log=new PactGiftJournal(dir.resolve("gift-qa-v3.log"));
   for(var player:List.of(p,q)){
    check(PactGift3.wallet(player).m_128461_("big_coin").equals("500"),"existing gift coins");
    check(PactGift3.redeem(player,"NOEL",dir.resolve("gift-qa-input.txt"),log,Instant.now()).contains("đã dùng"),"existing .22 gift claim still denied");
    var id=PactTreasure.issue(player,"event:upgrade-fixture","gift_v");
    PactTreasure.confirm(player,id,new Random(1));check(PactTreasure.claim(player,id,0),"new chest after migration");
    check(PactGift3.wallet(player).m_128461_("big_coin").equals("500"),"no currency reset");
    check(PactGift3.history(PactGift3.wallet(player)).m_128471_("NOEL"),"gift claim retained");
   }
   check(PactGift3.wallet(p).m_128451_("level")==87&&log.total("NOEL")==2,"old progression and two claims retained");
   System.out.println("TREASURE UPGRADE FORGE PASS original .22 player files, claims, new chest");
  }catch(Throwable err){System.out.println("TREASURE UPGRADE FORGE FAIL");err.printStackTrace();}
 }
}
