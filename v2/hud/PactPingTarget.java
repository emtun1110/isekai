package vn.isekai;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

final class PactPingTarget {
 static final double MAX_BLOCKS=100.0;
 private PactPingTarget(){}
 static BlockPos pick(ServerPlayer player){
  // Resolve the first outlined block from the server's position and view.
  // Do not trust target coordinates from a client or use its standing location on a miss.
  var hit=player.m_19907_(MAX_BLOCKS,1.0f,false);
  if(!(hit instanceof BlockHitResult block)||block.m_6662_()!=HitResult.Type.BLOCK)return null;
  return block.m_82425_();
 }
}
