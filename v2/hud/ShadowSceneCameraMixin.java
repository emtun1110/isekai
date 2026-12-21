package vn.isekai.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.isekai.PactShadowSceneClient;

/** One camera setup frame, after vanilla has already calculated its untouched fallback view. */
@Mixin(value=Camera.class,remap=false)
public abstract class ShadowSceneCameraMixin {
 @Shadow protected abstract void m_90572_(float yaw,float pitch);
 @Shadow protected abstract void m_90568_(double distance,double up,double side);
 @Shadow protected abstract void m_90584_(double x,double y,double z);
 @Shadow private double m_90566_(double distance){throw new AssertionError();}
 @Unique private boolean isekai$overview;

 @Inject(method="m_90575_(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",at=@At("TAIL"),require=1)
 private void isekai$overviewFrame(BlockGetter level,Entity target,boolean detached,boolean mirrored,float partial,CallbackInfo ci){
  isekai$overview=false;
  float yaw=PactShadowSceneClient.yaw(target,detached,mirrored);
  if(!Float.isFinite(yaw))return;
  Camera c=(Camera)(Object)this;
  var original=c.m_90583_();
  float originalYaw=c.m_90590_(),originalPitch=c.m_90589_();
  var eye=target.m_20299_(partial);
  m_90584_(eye.f_82479_,eye.f_82480_,eye.f_82481_);
  m_90572_(yaw,63f);
  double distance=m_90566_(11d);
  // In a low room use the normal POV instead of a cramped overhead camera.
  if(distance<6.5d){
   m_90584_(original.f_82479_,original.f_82480_,original.f_82481_);
   m_90572_(originalYaw,originalPitch);
   return;
  }
  m_90568_(-distance,0d,0d);
  isekai$overview=true;
 }
 @Inject(method="m_90593_()Z",at=@At("HEAD"),cancellable=true,require=1)
 private void isekai$detached(CallbackInfoReturnable<Boolean> ci){
  if(isekai$overview)ci.setReturnValue(true);
 }
}
