package vn.isekai.mixin;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.isekai.PactGearModelClient;
/** Separate sparse emissive rune layer, original armor render and trims remain untouched. */
@Mixin(targets="net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer",remap=false)
public abstract class PactGearArmorGlowMixin{
 @Inject(method="m_117118_(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;)V",at=@At("TAIL"),require=1)
 private void isekai$glow(PoseStack pose,MultiBufferSource buffers,LivingEntity entity,EquipmentSlot slot,int light,HumanoidModel model,CallbackInfo info){
  var texture=PactGearModelClient.armor(entity,slot);if(texture==null)return;
  model.m_7695_(pose,buffers.m_6299_(RenderType.m_234338_(texture)),15728880,655360,1f,1f,1f,1f);
 }
}
