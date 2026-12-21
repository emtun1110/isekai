package vn.isekai;
import java.nio.file.*;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.SubscribeEvent;
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid="isekai")
public class Check {
 @SubscribeEvent public static void run(net.minecraftforge.event.server.ServerStartedEvent e){
  try{
   var s=e.getServer();var f=Path.of("giftcode.txt");
   if(!Files.exists(f))throw new AssertionError("sample");
   var p=new ServerPlayer(s,s.m_129783_(),new GameProfile(UUID.randomUUID(),"GiftCheck")){
    @Override public void m_213846_(net.minecraft.network.chat.Component msg){System.out.println("GIFT "+msg.getString());}
   };
   var disp=s.m_129892_().m_82094_();
   var src=p.m_20194_().m_129893_().m_81329_(p);
   var book=Isekai.book(p);var bag=Shop14.bag(p);var initial=new java.math.BigInteger("456789000000");
   book.save("coin",initial);
   Files.writeString(f,"\uFEFFGift=5000xu,5vethuong,2vecaocap\n");
   if(disp.execute("giftcode gift",src)!=1||!book.coin().equals(initial.add(java.math.BigInteger.valueOf(5000)))||Realm.get(bag,Luck.key[0])!=5||Realm.get(bag,Luck.key[1])!=2)throw new AssertionError("wallet "+book.coin()+" "+bag);
   Thread.sleep(1050);
   if(disp.execute("giftcode GIFT",src)!=0)throw new AssertionError("repeat");
   Files.writeString(f,"NEW=12xu\nBAD=10xu,oops\n");
   Thread.sleep(1050);
   if(disp.execute("giftcode BAD",src)!=0)throw new AssertionError("bad");
   Thread.sleep(1050);
   if(disp.execute("giftcode NEW",src)!=1||!book.coin().equals(initial.add(java.math.BigInteger.valueOf(5012))))throw new AssertionError("live");
   System.out.println("GIFTCHECK PASS");
  }catch(Throwable t){t.printStackTrace();System.out.println("GIFTCHECK FAIL");}
 }
}
