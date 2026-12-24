package vn.isekai.mixin;

import com.github.L_Ender.cataclysm.crafting.WeaponfusionRecipe;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.isekai.PactGearIdentity;

/** Native fusion transfers slot 0's tag only. Preserve protected slot 1; leave all valid base transformations intact. */
@Mixin(value=WeaponfusionRecipe.class,remap=false)
public abstract class PactGearFusionMixin {
 @Inject(method="m_5818_(Lnet/minecraft/world/Container;Lnet/minecraft/world/level/Level;)Z",at=@At("RETURN"),cancellable=true,require=1,remap=false)
 private void isekai$protectSecondary(Container in,Level level,CallbackInfoReturnable<Boolean> ci){
  if(ci.getReturnValue()&&(PactGearIdentity.specialArtifact(in.m_8020_(0))||PactGearIdentity.protectRepair(in.m_8020_(1))))ci.setReturnValue(false);
 }
 @Inject(method="m_5874_(Lnet/minecraft/world/Container;Lnet/minecraft/core/RegistryAccess;)Lnet/minecraft/world/item/ItemStack;",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void isekai$protectDirect(Container in,RegistryAccess access,CallbackInfoReturnable<ItemStack> ci){
  if(in.m_6643_()>1&&(PactGearIdentity.specialArtifact(in.m_8020_(0))||PactGearIdentity.protectRepair(in.m_8020_(1))))ci.setReturnValue(ItemStack.f_41583_);
 }
}
