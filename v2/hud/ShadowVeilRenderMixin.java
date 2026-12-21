package vn.isekai.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import vn.isekai.PactShadowVeilClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Skip the complete dispatcher before shadow, fire overlay, debug bounds, or nameplate are drawn. */
@Mixin(value=EntityRenderDispatcher.class,remap=false)
public abstract class ShadowVeilRenderMixin {
 @Inject(method="m_114384_(Lnet/minecraft/world/entity/Entity;DDDFFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",at=@At("HEAD"),cancellable=true,require=1)
 private void isekaiShadowRender(Entity entity,double x,double y,double z,float yaw,float partial,PoseStack stack,MultiBufferSource buffers,int light,CallbackInfo info){
  if(PactShadowVeilClient.hidden(entity)||vn.isekai.PactShadowAvatar.anchorHidden(entity))info.cancel();
 }
}
