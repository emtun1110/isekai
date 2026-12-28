package vn.isekai;
import net.minecraft.server.level.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
/** Only untouched worldgen chests grant an additional bound earned receipt. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactWorldRelic{
 static String reward(String table){return switch(table){
  case "isekai:chests/world_ruins"->"mystery";
  case "isekai:chests/world_dungeon"->"event";
  default->null;
 };}
 static boolean discover(ServerPlayer p,RandomizableContainerBlockEntity be,BlockPos pos){
  if(!PactWorldChill.eligible(p)||p.m_20183_().m_123331_(pos)>36)return false;
  var l=p.m_284548_();if(!l.m_46805_(pos)||l.m_7702_(pos)!=be||Protection.block(l,p,pos))return false;
  var tag=be.m_187482_();String type=reward(tag.m_128461_("LootTable"));if(type==null)return false;
  // Vanilla consumes the LootTable at first legitimate opening. Receipt by
  // exact position is idempotent if the open event is replayed before unpack.
  PactTreasure.earned(p,"world:ruin:"+pos.m_123341_()+":"+pos.m_123342_()+":"+pos.m_123343_(),type);
  return true;
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void open(PlayerInteractEvent.RightClickBlock e){
  if(e.isCanceled()||e.getHand()!=InteractionHand.MAIN_HAND||!(e.getEntity() instanceof ServerPlayer p))return;
  if(p.m_284548_().m_7702_(e.getPos()) instanceof RandomizableContainerBlockEntity be)discover(p,be,e.getPos());
 }
}
