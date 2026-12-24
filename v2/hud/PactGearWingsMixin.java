package vn.isekai.mixin;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.isekai.CelestialPlumes;
import vn.isekai.PactGearModelClient;

@Mixin(targets="net.minecraft.client.renderer.entity.layers.ElytraLayer",remap=false)
public abstract class PactGearWingsMixin{
 @Shadow public abstract ResourceLocation getElytraTexture(ItemStack stack,LivingEntity entity);
 @Shadow public abstract boolean shouldRender(ItemStack stack,LivingEntity entity);
 @Inject(method="m_6494_(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",at=@At("HEAD"),cancellable=true,require=1)
 private void isekai$plumes(PoseStack pose,MultiBufferSource buffers,int light,LivingEntity actor,
   float stride,float power,float partial,float age,float yaw,float pitch,CallbackInfo ci){
  var stack=actor.m_6844_(EquipmentSlot.CHEST);
  if(!(stack.m_41720_() instanceof net.minecraft.world.item.ElytraItem)||!PactGearModelClient.designated(stack))return;
  if(!shouldRender(stack,actor)||PactGearModelClient.wings(stack,getElytraTexture(stack,actor))==null)return;
  if(CelestialPlumes.render(actor,stack,pose,buffers,light,age,power,stride))ci.cancel();
 }
}
