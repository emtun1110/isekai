package vn.isekai.mixin;

import net.minecraft.core.RegistryAccess;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.isekai.PactGearIdentity;

/** Ordinary vanilla-shaped/static outputs do not transfer the ingredient's individual metadata. */
@Mixin({ShapedRecipe.class,ShapelessRecipe.class})
public abstract class PactGearCraftingMixin {
 @Unique private boolean isekai$consumesProtected(CraftingContainer in){
  // Leave custom subclasses and specialty recipes (e.g. dye, smithing with
  // metadata transfer) alone. Those are not the proved static-result behavior.
  Class<?> kind=((Object)this).getClass();
  if(kind!=ShapedRecipe.class&&kind!=ShapelessRecipe.class)return false;
  for(int i=0;i<in.m_6643_();i++)if(PactGearIdentity.protectRepair(in.m_8020_(i)))return true;
  return false;
 }
 @Inject(method="m_5818_(Lnet/minecraft/world/inventory/CraftingContainer;Lnet/minecraft/world/level/Level;)Z",at=@At("RETURN"),cancellable=true,require=1,remap=false)
 private void isekai$match(CraftingContainer in,Level level,CallbackInfoReturnable<Boolean> ci){
  if(ci.getReturnValue()&&isekai$consumesProtected(in))ci.setReturnValue(false);
 }
 @Inject(method="m_5874_(Lnet/minecraft/world/inventory/CraftingContainer;Lnet/minecraft/core/RegistryAccess;)Lnet/minecraft/world/item/ItemStack;",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void isekai$assemble(CraftingContainer in,RegistryAccess access,CallbackInfoReturnable<ItemStack> ci){
  if(isekai$consumesProtected(in))ci.setReturnValue(ItemStack.f_41583_);
 }
}
