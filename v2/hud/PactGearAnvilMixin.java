package vn.isekai.mixin;

import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.isekai.PactGearIdentity;

/** Keep uniquely invested secondary gear out of a destructive native anvil combine. */
@Mixin(AnvilMenu.class)
public abstract class PactGearAnvilMixin {
 @Inject(method="m_6640_()V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void isekai$preserveSecondary(CallbackInfo ci){
  var menu=(AnvilMenu)(Object)this;
  if(!PactGearIdentity.protectRepair(menu.m_38853_(1).m_7993_()))return;
  // Forge's AnvilUpdateEvent cancel path does not clear an earlier preview.
  menu.m_38853_(2).m_5852_(ItemStack.f_41583_);
  menu.setMaximumCost(0);
  menu.f_39000_=0;
  menu.m_38946_();
  ci.cancel();
 }
}
