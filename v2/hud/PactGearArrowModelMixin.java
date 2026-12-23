package vn.isekai.mixin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.Arrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.isekai.PactGearModelClient;
@Mixin(targets="net.minecraft.client.renderer.entity.TippableArrowRenderer",remap=false)
public abstract class PactGearArrowModelMixin{
 @Inject(method="m_5478_(Lnet/minecraft/world/entity/projectile/Arrow;)Lnet/minecraft/resources/ResourceLocation;",at=@At("RETURN"),cancellable=true,require=1)
 private void isekai$arrow(Arrow arrow,CallbackInfoReturnable<ResourceLocation> info){
  var texture=PactGearModelClient.arrow(arrow);if(texture!=null)info.setReturnValue(texture);
 }
}
