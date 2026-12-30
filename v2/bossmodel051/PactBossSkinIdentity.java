package vn.isekai;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** The sentinel uses the existing room-authenticated packet. Stage 6 has no
 * visual warning or impact. Color + move reserve a recognizable identity cue. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactBossSkinIdentity {
 static final int MARK=0x1b051a;
 @SubscribeEvent public static void heartbeat(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||e.getServer().m_129921_()%20!=0)return;
  for(var room:PactAscent.runs.keySet()){
   var boss=room.chief;
   if(boss==null||!boss.m_6084_()||!(boss.m_9236_() instanceof ServerLevel level))continue;
   var life=Titan.alive.get(boss);if(life==null)continue;
   PactSignals.visual(level,room,life.phase,life.turn,3,11,6,0,0,1,MARK);
  }
 }
}
