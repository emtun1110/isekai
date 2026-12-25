package vn.isekai;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public final class Additional0328ForgeCheck{
 @SubscribeEvent public static void run(ServerStartedEvent e){try{LegacyCrate0328ForgeCheck.verify(e.getServer());}catch(Throwable t){System.out.println("LEGACY CRATE FORGE FAIL");t.printStackTrace();}}
}
