package vn.isekai.mixin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.isekai.PactGearModelClient;
/** Preserve player cape/elytra and mod overrides; replace only native Tower wings' default art. */
@Mixin(targets="net.minecraft.client.renderer.entity.layers.ElytraLayer",remap=false)
public abstract class PactGearWingsMixin{
 @Inject(method="getElytraTexture(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/resources/ResourceLocation;",at=@At("RETURN"),cancellable=true,require=1)
 private void isekai$wings(ItemStack item,LivingEntity entity,CallbackInfoReturnable<ResourceLocation> info){
  var texture=PactGearModelClient.wings(item,info.getReturnValue());if(texture!=null)info.setReturnValue(texture);
 }
}
