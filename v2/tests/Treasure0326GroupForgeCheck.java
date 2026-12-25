package vn.isekai;
import java.util.*;
import java.nio.file.*;
import java.time.Instant;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import com.mojang.authlib.GameProfile;
@Mod.EventBusSubscriber(modid="isekai")
public final class Treasure0326GroupForgeCheck {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 @SubscribeEvent public static void group0326(ServerStartedEvent e){
  try{
   var s=e.getServer();var p=new ServerPlayer(s,s.m_129783_(),new GameProfile(UUID.randomUUID(),"Group0326Check"));
   var temp=Files.createTempDirectory("gift-group-0326");var gift=temp.resolve("giftcode.txt");
   var d=PactTreasure.definition("gift_v");int count=(int)d.pool(5).stream().map(TreasureRules.Entry::type).distinct().count();
   var content=new StringBuilder();for(int i=0;i<=count;i++)content.append("CHEST").append(i).append("=1 chest:gift_v, 1 xu\n");
   Files.writeString(gift,content.toString());var journal=new PactGiftJournal(PactGiftJournal.path(temp));var types=new HashSet<String>();
   for(int i=0;i<count;i++){
    check(PactGift3.redeem(p,"CHEST"+i,gift,journal,Instant.now()).startsWith("Đã nhận"),"earned code "+i);
   }
   for(var row:PactTreasure.live(p).visible()){
    var reward=PactTreasure.confirm(p,row.id(),new Random(4)).get(0);
    check(reward.grade()==5&&types.add(reward.entry().type()),"same group non-overlap");
    check(PactTreasure.claim(p,row.id(),0),"claim eligible");
   }
   TreasurePersistence.flush(p);var before=PactGift3.wallet(p).m_6426_();
   String refused=PactGift3.redeem(p,"CHEST"+count,gift,journal,Instant.now());
   check(!refused.startsWith("Đã nhận"),"overflow rejected before code consumption");
   check(!PactGift3.history(PactGift3.wallet(p)).m_128441_("CHEST"+count)&&journal.pending("CHEST"+count,p.m_20148_())==null&&!journal.claimed("CHEST"+count,p.m_20148_()),"overflow code not reserved or used");
   check(before.equals(PactGift3.wallet(p)),"wallet/inbox unchanged on refusal");
   System.out.println("TREASURE 0326 GROUP FORGE PASS "+count+" distinct rewards; next code unused");
  }catch(Throwable t){t.printStackTrace();System.out.println("TREASURE 0326 GROUP FORGE FAIL");}
 }
}
