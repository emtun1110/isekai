package vn.isekai;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
/** The marker uses the existing authenticated Book packet with a dedicated
 * prefix. Older clients reject the prefixed scene rather than cancel VFX. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactBossSkinIdentity {
 static final int MARK=0x1b051a;static final String PREFIX="skin051|";
 @SubscribeEvent public static void heartbeat(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||e.getServer().m_129921_()%20!=0)return;
  for(var room:PactAscent.runs.keySet()){
   var boss=room.chief;
   if(boss==null||!boss.m_6084_()||!(boss.m_9236_() instanceof ServerLevel level))continue;
   var life=Titan.alive.get(boss);if(life==null)continue;
   if(PactWire.channel==null)continue;
   var scene=new PactBossFxPlan.Scene(boss.m_19879_(),Math.max(5,room.plan.n),Math.max(1,life.phase),Math.max(0,life.turn),
    3,11,6,room.x,PactTerrain.lo(room),PactTerrain.hi(room),0,0,boss.m_20185_()-room.x-.5,boss.m_20189_()-.5,1,MARK,false);
   String raw=PactBossFxPlan.encode(scene);if(PactBossFxPlan.decode(raw)==null)continue;
   for(var uid:room.party){
    var viewer=level.m_7654_().m_6846_().m_11259_(uid);
    if(viewer==null||viewer.f_8906_==null||!PactAscent.inRoom(viewer,room))continue;
    PactWire.channel.send(PacketDistributor.PLAYER.with(()->viewer),new PactWire.Book("~B"+PREFIX+raw));
   }
  }
 }
}
