package vn.isekai.mixin;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.isekai.PactBossPoseClient;
@Mixin(value=LivingEntityRenderer.class,remap=false)
public abstract class PactBossPoseMixin {
 @Shadow protected EntityModel<?> f_115290_;
 @Unique private final java.util.ArrayDeque<PactBossPoseClient.Saved> isekai$poses=new java.util.ArrayDeque<>();
 @Inject(method="m_7392_(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;m_7523_(Lnet/minecraft/world/entity/LivingEntity;Lcom/mojang/blaze3d/vertex/PoseStack;FFF)V",shift=At.Shift.AFTER),require=1)
 private void isekai$root(LivingEntity actor,float yaw,float partial,PoseStack stack,MultiBufferSource buffers,int light,CallbackInfo ci){PactBossPoseClient.root(actor,partial,stack);}
 @Inject(method="m_7392_(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",at=@At(value="INVOKE",target="Lnet/minecraft/client/model/EntityModel;m_6973_(Lnet/minecraft/world/entity/Entity;FFFFF)V",shift=At.Shift.AFTER),require=1)
 private void isekai$limbs(LivingEntity actor,float yaw,float partial,PoseStack stack,MultiBufferSource buffers,int light,CallbackInfo ci){
  var saved=PactBossPoseClient.limbs(actor,partial,f_115290_);if(saved!=null)isekai$poses.push(saved);
 }
 @Inject(method="m_7392_(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/vertex/PoseStack;m_85849_()V",shift=At.Shift.BEFORE),require=1)
 private void isekai$restore(LivingEntity actor,float yaw,float partial,PoseStack stack,MultiBufferSource buffers,int light,CallbackInfo ci){
  if(!isekai$poses.isEmpty()&&isekai$poses.peek().actor()==actor.m_19879_())PactBossPoseClient.restore(isekai$poses.pop());
 }
}
