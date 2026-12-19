package vn.isekai;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.authlib.GameProfile;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.server.ServerStartedEvent;

@Mod.EventBusSubscriber(modid="isekai")
public class Upgrade222 {
 @SubscribeEvent public static void verify(ServerStartedEvent event){
  try{
   var server=event.getServer();
   var p=new ServerPlayer(server,server.m_129783_(),new GameProfile(new UUID(222,1),"Check222")){
    @Override public void m_213846_(net.minecraft.network.chat.Component message){System.out.println("Test chat: "+message.getString());}
   };
   String data=PactStatus.summary(p);
   if(!data.contains("337 Tinh sa"))throw new AssertionError(data);
   for(int i=1;i<=17;i++)Pact.panel(p,i,true);
   if(PactIndex.valid("rut kho",0)||PactIndex.raid(99,9))throw new AssertionError("range");
   if(PactMarket.valid(1,10,2,5,60)||PactMarket.valid(1,10,1,10,60)||PactMarket.valid(1,10,1,5,0)||!PactMarket.valid(1,10,1,5,10))throw new AssertionError("price");
   if(Boolean.getBoolean("testAuction230")){
    var board=server.m_129896_();
    board.m_83471_("#world",board.m_83477_("i2auction")).m_83402_(60);
    board.m_83471_("#world",board.m_83477_("i2lot")).m_83402_(123);
    board.m_83471_("#world",board.m_83477_("i2bid")).m_83402_(0);
    board.m_83471_("Check222",board.m_83477_("i2held")).m_83402_(0);
    if(PactMarket.bid(p,123,5)!=1||PactStatus.personal(p,"coin")!=332)throw new AssertionError("hold");
    if(PactMarket.bid(p,123,5)!=0||PactStatus.personal(p,"coin")!=332)throw new AssertionError("duplicate");
    if(PactMarket.bid(p,122,10)!=0||PactStatus.personal(p,"coin")!=332)throw new AssertionError("lot");
    if(PactMarket.bid(p,123,10)!=1||PactStatus.personal(p,"coin")!=327)throw new AssertionError("increment");
    System.out.println("AUCTION230 PASS");
   }
   System.out.println("UPGRADE230 PASS "+data);
  }catch(Throwable t){System.out.println("UPGRADE230 FAIL "+t);t.printStackTrace();}
 }
}
