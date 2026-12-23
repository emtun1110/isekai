package vn.isekai.mixin;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.isekai.PactGearIdentity;
@Mixin(RepairItemRecipe.class)
public abstract class PactGearRepairMixin{
 @org.spongepowered.asm.mixin.Unique private static boolean isekai$blocked(CraftingContainer inv){for(int i=0;i<inv.m_6643_();i++)if(PactGearIdentity.protectRepair(inv.m_8020_(i)))return true;return false;}
 @Inject(method="m_5818_(Lnet/minecraft/world/inventory/CraftingContainer;Lnet/minecraft/world/level/Level;)Z",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void isekai$matches(CraftingContainer inv,Level level,CallbackInfoReturnable<Boolean> ci){if(isekai$blocked(inv))ci.setReturnValue(false);}
 @Inject(method="m_5874_(Lnet/minecraft/world/inventory/CraftingContainer;Lnet/minecraft/core/RegistryAccess;)Lnet/minecraft/world/item/ItemStack;",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void isekai$assemble(CraftingContainer inv,RegistryAccess access,CallbackInfoReturnable<ItemStack> ci){if(isekai$blocked(inv))ci.setReturnValue(ItemStack.f_41583_);}
}
