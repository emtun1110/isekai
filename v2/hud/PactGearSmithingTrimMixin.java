package vn.isekai.mixin;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingTrimRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.isekai.PactGearIdentity;
/** A trim preserves its armor base, but its template and mineral are consumed. */
@Mixin(SmithingTrimRecipe.class)
public abstract class PactGearSmithingTrimMixin {
 @Inject(method="m_5818_(Lnet/minecraft/world/Container;Lnet/minecraft/world/level/Level;)Z",at=@At("RETURN"),cancellable=true,remap=false,require=1)
 private void isekai$matches(Container inv,Level level,CallbackInfoReturnable<Boolean> ci){if(ci.getReturnValue()&&(PactGearIdentity.specialArtifact(inv.m_8020_(0))||PactGearIdentity.specialArtifact(inv.m_8020_(2))))ci.setReturnValue(false);}
 @Inject(method="m_5874_(Lnet/minecraft/world/Container;Lnet/minecraft/core/RegistryAccess;)Lnet/minecraft/world/item/ItemStack;",at=@At("HEAD"),cancellable=true,remap=false,require=1)
 private void isekai$assemble(Container inv,RegistryAccess access,CallbackInfoReturnable<ItemStack> ci){if(PactGearIdentity.specialArtifact(inv.m_8020_(0))||PactGearIdentity.specialArtifact(inv.m_8020_(2)))ci.setReturnValue(ItemStack.f_41583_);}
}
