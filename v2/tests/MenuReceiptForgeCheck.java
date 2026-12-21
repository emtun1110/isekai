package vn.isekai;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import java.math.BigInteger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class MenuReceiptForgeCheck {
 static void has(Pact.MenuResult r,String text){if(r==null||!r.text().contains(text))throw new AssertionError("Expected receipt: "+text+"; got "+r);}
 @SubscribeEvent public static void run(ServerStartedEvent event){
  var prev=Star.srv;
  try{
   var server=event.getServer();Star.srv=server;
   var p=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"MenuReceipt")){
    @Override public void m_213846_(net.minecraft.network.chat.Component text){}
   };
   has(Pact.menuOutcome(p,"menuresult 1 tp NotOnline"),"đang online");
   has(Pact.menuOutcome(p,"menuresult 2 dongy"),"Không có yêu cầu");
   has(Pact.menuOutcome(p,"menuresult 3 gui NotOnline"),"Không tìm thấy");
   has(Pact.menuOutcome(p,"menuresult 4 luu 1"),"Đã lưu bộ");
   has(Pact.menuOutcome(p,"menuresult 5 mac 1"),"Không có món nào");
   Pact.set(p,"mission",1);
   has(Pact.menuOutcome(p,"menuresult 6 huy"),"Đã hủy");
   if(Pact.n(p,"mission")!=0)throw new AssertionError("quest state not cleared");
   server.m_129892_().m_230957_(server.m_129893_(),"function i2:load");
   Isekai.book(p).save("coin",BigInteger.valueOf(100));
   int cost=PactStore.total(0,1);
   var completed=Pact.menuOutcome(p,"menuresult 7 mua 0 1");
   has(completed,"Nhận qua thư");
   if(!Isekai.book(p).coin().equals(BigInteger.valueOf(100-cost)))throw new AssertionError("shop debit");
   if(!completed.equals(Pact.menuOutcome(p,"menuresult 7 mua 0 1")))throw new AssertionError("receipt idempotency");
   has(Pact.menuOutcome(p,"menuresult 6 mua 0 1"),"Mã thao tác cũ");
   if(!Isekai.book(p).coin().equals(BigInteger.valueOf(100-cost)))throw new AssertionError("replayed action debited coins");
   System.out.println("MENU RECEIPT FORGE PASS");
  }catch(Throwable t){t.printStackTrace();System.out.println("MENU RECEIPT FORGE FAIL");}
  finally{Star.srv=prev;}
 }
}
