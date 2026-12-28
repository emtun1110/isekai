package vn.isekai;
import java.nio.file.*;
import java.util.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** On the disposable native server, read server-authoritative accepted ping count. */
@Mod.EventBusSubscriber(modid="isekai") public final class WheelCountQA {
 static String last="";static final Path CMD=Path.of("qa-wheel-count.txt");
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e)throws Exception{
  if(e.phase!=TickEvent.Phase.END||!Files.isRegularFile(CMD))return;
  String step=Files.readString(CMD).trim();if(last.equals(step))return;last=step;
  var rates=PactWire.pingSent.get(e.getServer());int total=0;
  if(rates!=null){var f=PactPing.Rates.class.getDeclaredField("players");f.setAccessible(true);
   var c=PactPing.Gate.class.getDeclaredField("count");c.setAccessible(true);
   for(Object gate:((Map<?,?>)f.get(rates)).values())total+=c.getInt(gate);}
  System.out.println("WHEEL SERVER COUNT "+step+" "+total);
 }
}
