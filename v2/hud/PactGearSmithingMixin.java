package vn.isekai.mixin;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.isekai.PactGearIdentity;
/** Common client/server native recipe guard; result guard also protects direct assemble callers. */
@Mixin(SmithingTransformRecipe.class)
public abstract class PactGearSmithingMixin{
 @Inject(method="m_5818_(Lnet/minecraft/world/Container;Lnet/minecraft/world/level/Level;)Z",at=@At("RETURN"),cancellable=true,require=1,remap=false)
 private void isekai$matches(Container inv,Level level,CallbackInfoReturnable<Boolean> ci){if(ci.getReturnValue()&&(PactGearIdentity.specialArtifact(inv.m_8020_(0))||PactGearIdentity.specialArtifact(inv.m_8020_(2))||!PactGearIdentity.smithingAllowed(inv.m_8020_(1),((SmithingTransformRecipe)(Object)this).m_8043_(level.m_9598_()))))ci.setReturnValue(false);}
 @Inject(method="m_5874_(Lnet/minecraft/world/Container;Lnet/minecraft/core/RegistryAccess;)Lnet/minecraft/world/item/ItemStack;",at=@At("RETURN"),cancellable=true,require=1,remap=false)
 private void isekai$assemble(Container inv,RegistryAccess access,CallbackInfoReturnable<ItemStack> ci){if(PactGearIdentity.specialArtifact(inv.m_8020_(0))||PactGearIdentity.specialArtifact(inv.m_8020_(2))||!PactGearIdentity.smithingAllowed(inv.m_8020_(1),ci.getReturnValue())||!PactGearIdentity.smithingSpecialResult(inv.m_8020_(1),ci.getReturnValue()))ci.setReturnValue(ItemStack.f_41583_);}
}
