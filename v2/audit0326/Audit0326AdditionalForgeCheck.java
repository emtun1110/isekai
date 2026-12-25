package vn.isekai;
import java.util.UUID;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
/** Older reusable fixtures are static helpers, not event subscribers. Call explicitly. */
@Mod.EventBusSubscriber(modid="isekai")
public final class Audit0326AdditionalForgeCheck {
 @SubscribeEvent public static void additional0326(ServerStartedEvent e){
  try {
   WildRangedForgeCheck.verify(e.getServer());
   WildRangedForgeCheckExpanded.verify(e.getServer());
   var p=GearCooldownForgeCheck.player(e.getServer(),UUID.randomUUID());
   DailyShop341Check.verify(p);
   System.out.println("AUDIT0326 ADDITIONAL FORGE PASS");
  }catch(Throwable t){System.out.println("AUDIT0326 ADDITIONAL FORGE FAIL");t.printStackTrace();}
 }
}
