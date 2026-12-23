package vn.isekai.mixin;

import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.isekai.PactGearIdentity;

/** Native two-item grindstone recipes copy the first item only; do not discard a protected second one. */
@Mixin(GrindstoneMenu.class)
public abstract class PactGearGrindstoneMixin {
 @Inject(method="m_39593_()V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void isekai$preserveSecondary(CallbackInfo ci){
  var menu=(GrindstoneMenu)(Object)this;
  if(menu.m_38853_(0).m_7993_().m_41619_()||!PactGearIdentity.protectRepair(menu.m_38853_(1).m_7993_()))return;
  menu.m_38853_(2).m_5852_(ItemStack.f_41583_);
  menu.m_38946_();
  ci.cancel();
 }
}
