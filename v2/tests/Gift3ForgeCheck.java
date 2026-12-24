package vn.isekai;
import java.time.*;
import java.nio.file.*;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
@Mod.EventBusSubscriber(modid="isekai")
public class Gift3ForgeCheck{
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 @SubscribeEvent public static void run(ServerStartedEvent e){
  try{
   var server=e.getServer();var id=UUID.randomUUID();var p=new ServerPlayer(server,server.m_129783_(),new GameProfile(id,"GiftTester"));
   Path dir=Files.createTempDirectory("gift3-forge");Path file=dir.resolve("giftcode.txt");Path journal=PactGiftJournal.path(dir);
   Files.writeString(file,"NOEL=500 xu, 2 vethuong, 16 minecraft:diamond, 1 tower:1@XII/24+20#2:3 | luot=1 | dadung=99\nBAD=1 missing:air\n");
   var old=new CompoundTag();old.m_128379_("NOEL",true);var w=PactGift3.wallet(p);w.m_128365_("giftcode1",old);PactGift3.save(p,w);
   for(int i=0;i<36;i++)p.m_150109_().m_6836_(i,new ItemStack(Economy.item("minecraft:stone"),64));
   var log=new PactGiftJournal(journal);String r=PactGift3.redeem(p,"NOEL",file,log,Instant.now());
   check(r.startsWith("Đã nhận"),r);check(log.total("NOEL")==1,"reset ignores prior count");
   check(PactGift3.wallet(p).m_128469_("giftcode1").m_128471_("NOEL"),"old history retained");
   check(PactGift3.inbox(PactGift3.wallet(p)).size()==2,"full bag preserves both goods");
   var x=ItemStack.m_41712_(PactGift3.inbox(PactGift3.wallet(p)).m_128728_(1));
   check(PactGearAffixes.grade(x)==12&&PactAwake.tier(x)==20&&PactAwake.value(x,"G")==2&&PactAwake.value(x,"Q")==3,"actual tower gear");
   check(CelestialForge.preview(x).orElseThrow().design().equals(CelestialForge.DESIGNS.get(23)),"requested variant");
   var again=new PactGiftJournal(journal);check(PactGift3.redeem(p,"NOEL",file,again,Instant.now()).contains("đã dùng"),"repeat denied");
   check(PactGift3.redeem(p,"BAD",file,again,Instant.now()).contains("không hợp lệ"),"invalid registry rejected");
   check(again.total("BAD")==0,"invalid item never reserves");
   p.m_150109_().m_6836_(0,ItemStack.f_41583_);p.m_150109_().m_6836_(1,ItemStack.f_41583_);
   PactGift3.deliver(p);check(PactGift3.inbox(PactGift3.wallet(p)).isEmpty(),"free slots receive");
   check(PactGift3.wallet(p).m_128461_("big_coin").equals("500"),"currency not duplicated");
   System.out.println("GIFT3 FORGE PASS migration, native item/variant, full inventory, invalid ID, journal restart");
  }catch(Throwable err){System.out.println("GIFT3 FORGE FAIL");err.printStackTrace();}
 }
}
