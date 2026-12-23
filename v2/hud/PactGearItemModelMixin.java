package vn.isekai.mixin;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.isekai.PactGearModelClient;
/** Official 1.20.1 client getModel signature; the unmodified result is the fallback. */
@Mixin(targets="net.minecraft.client.renderer.entity.ItemRenderer",remap=false)
public abstract class PactGearItemModelMixin{
 @Inject(method="m_174264_(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)Lnet/minecraft/client/resources/model/BakedModel;",at=@At("RETURN"),cancellable=true,require=1)
 private void isekai$gear(ItemStack item,Level level,LivingEntity entity,int seed,CallbackInfoReturnable<BakedModel> info){
  var model=PactGearModelClient.model(item,entity);if(model!=null)info.setReturnValue(model);
 }
}
