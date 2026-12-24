package vn.isekai.mixin;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import vn.isekai.PactSaga;
/** Capture the final custom arrow and exact bow argument before its native durability use. */
@Mixin(BowItem.class)
public abstract class PactGearBowLaunchMixin {
 @Inject(method="m_5551_(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)V",at=@At(value="INVOKE",target="Lnet/minecraft/world/item/ItemStack;m_41622_(ILnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V"),locals=LocalCapture.CAPTURE_FAILHARD,remap=false,require=1)
 private void isekai$actualBow(ItemStack weapon,Level level,LivingEntity shooter,int time,CallbackInfo ci,Player player,boolean infinite,ItemStack ammo,int charge,float pull,boolean free,ArrowItem item,AbstractArrow arrow){
  PactSaga.markNativeArrow(arrow,shooter,weapon);
 }
}
