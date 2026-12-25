package vn.isekai.mixin;
import net.minecraft.world.item.ItemStack;
import net.bettercombat.api.WeaponAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.isekai.PactStaffMagic;
/** Preserve all Better Combat weapons except a staff owned by ISEKAI's
 * explicit spell-only input route. Prevents sword animation/attack ownership
 * even when Better Combat claims the key before Forge's input event. */
@Pseudo
@Mixin(targets="net.bettercombat.logic.WeaponRegistry",remap=false)
public abstract class PactStaffBetterCombatMixin {
 @Inject(method="getAttributes(Lnet/minecraft/world/item/ItemStack;)Lnet/bettercombat/api/WeaponAttributes;",at=@At("HEAD"),cancellable=true,remap=false,require=1)
 private static void isekai$spellOnly(ItemStack stack,CallbackInfoReturnable<WeaponAttributes> callback){
  if(PactStaffMagic.isStaff(stack))callback.setReturnValue(null);
 }
}
