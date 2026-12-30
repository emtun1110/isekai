package vn.isekai.mixin;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.isekai.PactBossSkinClient;
/** Every living entity renderer (vanilla and modded) shares this dispatcher.
 * Only authenticated room bosses are affected; other entities remain native. */
@Mixin(value=EntityRenderDispatcher.class,remap=false)
public abstract class PactBossSkinRenderMixin {
 @Inject(method="m_114384_(Lnet/minecraft/world/entity/Entity;DDDFFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",at=@At("HEAD"),cancellable=true,require=1)
 private void isekai$bossModel(Entity actor,double x,double y,double z,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light,CallbackInfo ci){
  if(PactBossSkinClient.render(actor,x,y,z,partial,pose,buffers,light))ci.cancel();
 }
}
