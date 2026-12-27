package vn.isekai;
import com.mojang.authlib.GameProfile;
import java.math.BigInteger;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public final class CosmeticServerForgeCheck {
 static void need(boolean b,String m){if(!b)throw new AssertionError(m);}
 @SubscribeEvent public static void run(ServerStartedEvent e){
  var previous=PactCosmeticServer.allowed;
  try{
   var server=e.getServer();var p=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"CosmeticQA"));
   need("CosmeticQA".equals(PactCosmeticServer.selector(p)),"native YSM player-only selector uses profile name, not UUID");
   var before=PactGift3.wallet(p);new Journey(before).save("coin",BigInteger.valueOf(100000));before.m_128359_("cosmeticQAUnrelated","preserved");PactGift3.save(p,before);
   PactCosmeticServer.allowed=Map.of();
   need(PactCosmeticServer.availableMask(p)==0,"default unavailable");need(PactCosmeticServer.loadedModels(p).isEmpty(),"no native catalog without YSM/player");
   var nested=PactCosmeticAuthority.parse(List.of("C005\tmisc/2_steve\thttps://example.test/fixture")).get("C005");need(PactCosmeticServer.modelArgument(nested).equals("\"misc/2_steve\""),"native nested ID quoted");need("UNAVAILABLE".equals(PactCosmeticServer.buy(p,0)),"default deny");
   need(Isekai.book(p).coin().equals(BigInteger.valueOf(100000)),"no payment");
   // Synthetic allowlist entry: never a real grant or purchase. Native YSM is absent in this fixture.
   var row=PactCosmeticAuthority.parse(List.of("C005\tqa_only\thttps://example.test/fixture")).get("C005");PactCosmeticServer.allowed=Map.of("C005",row);
   need(PactCosmeticServer.availableMask(p)==0,"missing YSM unavailable");need("UNAVAILABLE".equals(PactCosmeticServer.buy(p,0)),"missing YSM no sale");
   var copy=PactGift3.wallet(p).m_6426_();
   need(PactCosmeticAuthority.purchase(new PactCosmeticServer.DetachedWallet(copy),row,true)==PactCosmeticAuthority.Result.PURCHASED,"detached fixture");
   need(Isekai.book(p).coin().equals(BigInteger.valueOf(100000))&&PactCosmeticServer.ownedMask(p)==0,"original unchanged");
   PactGift3.save(p,copy);
   need(Isekai.book(p).coin().equals(BigInteger.valueOf(50000))&&PactCosmeticServer.ownedMask(p)==1L,"same persisted wallet");
   need(PactGift3.wallet(p).m_128461_("cosmeticQAUnrelated").equals("preserved"),"unrelated untouched");
   need(PactCosmeticAuthority.purchase(new PactCosmeticServer.DetachedWallet(PactGift3.wallet(p).m_6426_()),row,true)==PactCosmeticAuthority.Result.OWNED,"duplicate");
   System.out.println("COSMETIC SERVER FORGE PASS (synthetic wallet; no YSM purchase)");
  }catch(Throwable t){System.out.println("COSMETIC SERVER FORGE FAIL");t.printStackTrace();}finally{PactCosmeticServer.allowed=previous;}
 }
}
