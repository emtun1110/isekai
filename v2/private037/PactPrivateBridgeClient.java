package vn.isekai;
import java.nio.file.*;
import java.net.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Optional one-time client invite. No server data or GitHub credential on client. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class PactPrivateBridgeClient {
 private static PrivateTunnel.Bridge bridge;
 @SubscribeEvent public static void setup(FMLClientSetupEvent e){
  if(!Files.exists(PrivateAccessConfig.CLIENT,LinkOption.NOFOLLOW_LINKS))return;
  try{
   var invite=PrivateAccessConfig.loadInvite(Path.of("."));
   var candidate=new PrivateTunnel.Bridge(new InetSocketAddress("127.0.0.1",PrivateAccessConfig.LOCAL_PORT),
    InetSocketAddress.createUnresolved(invite.address(),invite.port()),invite.id(),invite.name(),invite.key(),invite.pin());
   try{
    // resolve in a background thread before actual TLS connection (not in the
    // setup event); all listener sockets remain loopback only.
    candidate.start();bridge=candidate;Runtime.getRuntime().addShutdownHook(new Thread(()->bridge.close(),"isekai-private-stop"));
    System.out.println("[ISEKAI private] Local bridge: 127.0.0.1:"+PrivateAccessConfig.LOCAL_PORT);
   }catch(Exception ex){candidate.close();throw ex;}
  }catch(Exception ex){System.err.println("[ISEKAI private] Client invitation or local port unavailable.");}
 }
}
