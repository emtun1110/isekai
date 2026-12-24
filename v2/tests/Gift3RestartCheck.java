package vn.isekai;
import java.time.*;
import java.nio.file.*;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
@Mod.EventBusSubscriber(modid="isekai")
public class Gift3RestartCheck{
 static final UUID A=UUID.fromString("a3300000-0000-4000-8000-000000000001"),B=UUID.fromString("a3300000-0000-4000-8000-000000000002");
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 static ServerPlayer p(MinecraftServer s,UUID id){return new ServerPlayer(s,s.m_129783_(),new GameProfile(id,id.equals(A)?"GiftRestartA":"GiftRestartB"));}
 static PlayerDataStorage storage(MinecraftServer s)throws Exception{var f=net.minecraft.server.players.PlayerList.class.getDeclaredField("f_11204_");f.setAccessible(true);return (PlayerDataStorage)f.get(s.m_6846_());}
 static long count(ServerPlayer p,String key){long n=0;for(int i=0;i<36;i++){var x=p.m_150109_().m_8020_(i);if(!x.m_41619_()&&PactGearIdentity.key(x).equals(key))n+=x.m_41613_();}return n;}
 @SubscribeEvent public static void run(ServerStartedEvent e){
  String phase=System.getenv("ISEKAI_GIFT_PHASE");if(phase==null)return;
  try{
   var server=e.getServer();var dir=server.m_129843_(LevelResource.f_78182_);var file=dir.resolve("gift-qa-input.txt");var old=dir.resolve("gift-qa-old.log");var journal=dir.resolve("gift-qa-v3.log");
   var p=p(server,A);var b=p(server,B);var storage=storage(server);
   if(phase.equals("write")){
    Files.writeString(old,"old-code-original");Files.writeString(file,"NOEL=500 xu, 16 minecraft:diamond | luot=2 | dadung=999\n");
    var w=PactGift3.wallet(p);var h=new CompoundTag();h.m_128379_("NOEL",true);w.m_128365_("giftcode1",h);w.m_128405_("level",87);PactGift3.save(p,w);
    for(int i=0;i<36;i++)p.m_150109_().m_6836_(i,new ItemStack(Economy.item("minecraft:stone"),64));
    var log=new PactGiftJournal(journal);
    check(PactGift3.redeem(p,"NOEL",file,log,Instant.now()).startsWith("Đã nhận"),"old claim can redeem anew");
    storage.m_78433_(p);
    // Simulate crash after journal reservation, before any reward mutation.
    log.reserve("NOEL",B,PactGift3.snapshot(PactGiftConfig.parse("500 xu, 16 minecraft:diamond")));
    storage.m_78433_(b);
    Files.writeString(file,"NOEL=1 xu, 1 minecraft:dirt | luot=2\n");
    System.out.println("GIFT3 RESTART WRITE PASS");
   }else{
    check(storage.m_78435_(p)!=null&&storage.m_78435_(b)!=null,"both player.dat loaded");
    var log=new PactGiftJournal(journal);PactGift3.recover(p,log);PactGift3.recover(b,log);
    check(PactGift3.wallet(p).m_128461_("big_coin").equals("500"),"A coins once");
    check(PactGift3.wallet(b).m_128461_("big_coin").equals("500"),"B exact reserved coins");
    check(count(b,"minecraft:diamond")==16&&count(b,"minecraft:dirt")==0,"pending exact goods unchanged");
    check(PactGift3.redeem(p,"NOEL",file,log,Instant.now()).contains("đã dùng"),"A duplicate denied");
    check(PactGift3.redeem(b,"NOEL",file,log,Instant.now()).contains("đã dùng"),"B duplicate denied");
    check(log.total("NOEL")==2&&Files.readString(old).equals("old-code-original"),"stable counter and archive");
    check(PactGift3.wallet(p).m_128451_("level")==87&&PactGift3.wallet(p).m_128469_("giftcode1").m_128471_("NOEL"),"old progression unchanged");
    if(!PactGift3.inbox(PactGift3.wallet(p)).isEmpty())p.m_150109_().m_6836_(0,ItemStack.f_41583_);PactGift3.deliver(p);check(count(p,"minecraft:diamond")==16&&PactGift3.inbox(PactGift3.wallet(p)).isEmpty(),"mail delivered once");
    storage.m_78433_(p);storage.m_78433_(b);
    System.out.println("GIFT3 RESTART "+phase.toUpperCase(Locale.ROOT)+" PASS");
   }
  }catch(Throwable err){System.out.println("GIFT3 RESTART FAIL");err.printStackTrace();}
 }
}
