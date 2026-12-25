package vn.isekai.mixin;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import net.minecraft.world.item.ItemDisplayContext;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.renderer.MultiBufferSource;
import vn.isekai.PactHeldGripClient;
import vn.isekai.PactGearModelClient;
/** Official 1.20.1 client getModel signature; the unmodified result is the fallback. */
@Mixin(targets="net.minecraft.client.renderer.entity.ItemRenderer",remap=false)
public abstract class PactGearItemModelMixin{
 @Inject(method="m_174264_(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)Lnet/minecraft/client/resources/model/BakedModel;",at=@At("RETURN"),cancellable=true,require=1)
 private void isekai$gear(ItemStack item,Level level,LivingEntity entity,int seed,CallbackInfoReturnable<BakedModel> info){
  var model=PactGearModelClient.model(item,entity);if(model!=null)info.setReturnValue(model);
 }
 /** Before the native item transforms are applied, render the real
  * first-person player skin at our selected hand anchor. No cancel. */
 @Inject(method="m_115143_(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V",at=@At("HEAD"),require=1)
 private void isekai$attachedHands(ItemStack stack,ItemDisplayContext context,boolean left,PoseStack pose,MultiBufferSource buffers,int light,int overlay,BakedModel model,CallbackInfo info){
  PactHeldGripClient.render(stack,context,left,pose,buffers,light,model);
 }
 /** Vanilla forces the trident inventory model and special in-hand renderer
  * after getModel(), even when our wardrobe already selected a baked model.
  * Suppress only that override for an explicitly selected trident cosmetic.
  * The unselected vanilla trident, thrown trident, and spyglass are unchanged. */
 @Redirect(method="m_115143_(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V",at=@At(value="INVOKE",target="Lnet/minecraft/world/item/ItemStack;m_150930_(Lnet/minecraft/world/item/Item;)Z"),require=1)
 private boolean isekai$nativeSpecial(ItemStack stack,Item candidate){
  boolean nativeMatch=stack.m_150930_(candidate);
  if(nativeMatch&&candidate instanceof TridentItem&&PactGearModelClient.model(stack,null)!=null)return false;
  return nativeMatch;
 }
 @Redirect(method="m_115143_(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V",at=@At(value="INVOKE",target="Lnet/minecraftforge/client/ForgeHooksClient;handleCameraTransforms(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/item/ItemDisplayContext;Z)Lnet/minecraft/client/resources/model/BakedModel;"),require=1)
 private BakedModel isekai$smallGui(PoseStack pose,BakedModel model,ItemDisplayContext context,boolean left){
  return net.minecraftforge.client.ForgeHooksClient.handleCameraTransforms(pose,PactGearModelClient.guiModel(model,context,pose),context,left);
 }
}
