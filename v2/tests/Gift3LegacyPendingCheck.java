package vn.isekai;
import java.time.*;
import java.nio.file.*;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
/** Pre-v3 reservations remain authoritative even if the old gift has changed. */
@Mod.EventBusSubscriber(modid="isekai")
public final class Gift3LegacyPendingCheck {
 static void check(boolean yes,String why){if(!yes)throw new AssertionError(why);}
 @SubscribeEvent public static void run(ServerStartedEvent e){
  try{
   var s=e.getServer();Path d=Files.createTempDirectory("gift3-v2-");Path file=d.resolve("giftcode.txt");
   Files.writeString(file,"NOEL=100 xu | luot=1 | dadung=40\n");
   Path path=d.resolve("giftcode.txt.log");var log=new PactGift.Ledger(path);
   var id=UUID.randomUUID();var p=new ServerPlayer(s,s.m_129783_(),new GameProfile(id,"OldPending"));
   log.append("NOEL",id.toString(),41,new int[]{400,2,1});
   String result=PactGift.resume(p,"NOEL",file,log);
   check(result!=null&&result.startsWith("Đã nhận"),"old pending exact payout");
   var w=PactGift3.wallet(p);
   check(w.m_128461_("big_coin").equals("400")&&w.m_128469_("vanbao14").m_128451_("ticket")==2&&w.m_128469_("vanbao14").m_128451_("gold")==1,"original snapshot not new config");
   var oldAgain=new PactGift.Ledger(path);
   PactGift.resume(p,"NOEL",file,oldAgain);
   check(PactGift3.wallet(p).m_128461_("big_coin").equals("400"),"old pending not duplicated");
   var newLog=new PactGiftJournal(PactGiftJournal.path(d));
   check(PactGift3.redeem(p,"NOEL",file,newLog,Instant.now()).startsWith("Đã nhận"),"one intended fresh v3 use");
   check(PactGift3.wallet(p).m_128461_("big_coin").equals("500"),"old pending plus intentional one v3 grant");
   check(PactGift3.redeem(p,"NOEL",file,new PactGiftJournal(PactGiftJournal.path(d)),Instant.now()).contains("đã dùng"),"no additional grant");
   System.out.println("GIFT3 LEGACY PENDING PASS");
  }catch(Throwable t){System.out.println("GIFT3 LEGACY PENDING FAIL");t.printStackTrace();}
 }
}
