package vn.isekai.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vn.isekai.PactGearIdentity;

/** Both tools in a player's hand and dispenser automation use the same destructive board entry. */
@Mixin(value=CuttingBoardBlockEntity.class,remap=false)
public abstract class PactGearCuttingMixin {
 @Inject(method="processStoredItemUsingTool(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;)Z",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void isekai$preserveItem(ItemStack tool,Player player,CallbackInfoReturnable<Boolean> ci){
  var board=(CuttingBoardBlockEntity)(Object)this;
  if(!PactGearIdentity.protectRepair(board.getStoredItem()))return;
  // Leave the stored item recoverable; no tool damage, drops or state mutation.
  if(player instanceof ServerPlayer p)p.m_5661_(Component.m_237113_("Món được bảo vệ, không phân rã trên thớt."),true);
  ci.setReturnValue(false);
 }
}
