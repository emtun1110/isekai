package vn.isekai.mixin;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.sounds.*;
import vn.isekai.PactGearLaunchAudio;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import vn.isekai.PactSaga;
/** Capture the final custom arrow and exact bow argument before its native durability use. */
@Mixin(BowItem.class)
public abstract class PactGearBowLaunchMixin {
 @Unique private static final ThreadLocal<Object[]> isekai$release=new ThreadLocal<>();
 @Inject(method="m_5551_(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)V",at=@At("HEAD"),remap=false,require=1)
 private void isekai$clearRelease(ItemStack weapon,Level level,LivingEntity shooter,int time,CallbackInfo ci){isekai$release.remove();}
 @Inject(method="m_5551_(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)V",at=@At("RETURN"),remap=false,require=1)
 private void isekai$finishRelease(ItemStack weapon,Level level,LivingEntity shooter,int time,CallbackInfo ci){isekai$release.remove();}
 @Inject(method="m_5551_(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)V",at=@At(value="INVOKE",target="Lnet/minecraft/world/item/ItemStack;m_41622_(ILnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V"),locals=LocalCapture.CAPTURE_FAILHARD,remap=false,require=1)
 private void isekai$actualBow(ItemStack weapon,Level level,LivingEntity shooter,int time,CallbackInfo ci,Player player,boolean infinite,ItemStack ammo,int charge,float pull,boolean free,ArrowItem item,AbstractArrow arrow){
  PactSaga.markNativeArrow(arrow,shooter,weapon);
  isekai$release.set(new Object[]{shooter,weapon,PactGearLaunchAudio.classify(weapon,false)});
 }
 @Redirect(method="m_5551_(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)V",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;m_6263_(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"),remap=false,require=1)
 private void isekai$bowSound(Level level,Player excluded,double x,double y,double z,SoundEvent sound,SoundSource source,float volume,float pitch,ItemStack weapon,Level nativeLevel,LivingEntity shooter,int time){
  var data=isekai$release.get();isekai$release.remove();
  var cue=data!=null&&data[0]==shooter&&data[1]==weapon?(PactGearLaunchAudio.Cue)data[2]:null;
  PactGearLaunchAudio.play(level,excluded,x,y,z,sound,source,volume,pitch,shooter,cue);
 }
}
