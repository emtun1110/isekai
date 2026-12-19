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
   System.out.println("UPGRADE222 PASS "+data);
  }catch(Throwable t){System.out.println("UPGRADE222 FAIL "+t);t.printStackTrace();}
 }
}
