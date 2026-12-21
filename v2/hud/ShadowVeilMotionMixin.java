package vn.isekai.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerPlayer;
import vn.isekai.PactShadowVeil;
import vn.isekai.PactShadowVeilClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Forge production SRG names for Minecraft 1.20.1; no saved flags are changed. */
@Mixin(value=Entity.class,remap=false)
public abstract class ShadowVeilMotionMixin {
 private boolean isekaiShadowQuiet(){
  var self=(Entity)(Object)this;
  if(self instanceof ServerPlayer player)return PactShadowVeil.active(player);
  return self.m_9236_().m_5776_()&&PactShadowVeilClient.hidden(self);
 }
 @Inject(method={"m_20076_()V","m_280447_()V","m_277116_()V"},at=@At("HEAD"),cancellable=true,require=3)
 private void isekaiShadowMoveFx(CallbackInfo ci){if(isekaiShadowQuiet())ci.cancel();}
 @Inject(method={"m_280440_(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V","m_7355_(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V"},at=@At("HEAD"),cancellable=true,require=2)
 private void isekaiShadowStep(BlockPos pos,BlockState state,CallbackInfo ci){if(isekaiShadowQuiet())ci.cancel();}
}
