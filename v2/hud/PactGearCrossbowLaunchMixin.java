package vn.isekai.mixin;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import vn.isekai.PactSaga;
/** The charged stack passed by native shoot, including multishot after durability break. */
@Mixin(CrossbowItem.class)
public abstract class PactGearCrossbowLaunchMixin {
 @Unique private static final ThreadLocal<Object[]> isekai$volley=new ThreadLocal<>();
 @Redirect(method="m_7203_(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResultHolder;",at=@At(value="INVOKE",target="Lnet/minecraft/world/item/CrossbowItem;m_40887_(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;FF)V"),remap=false,require=1)
 private void isekai$shootVolley(Level level,LivingEntity owner,InteractionHand hand,ItemStack weapon,float speed,float inaccuracy){
  var prior=isekai$volley.get();
  isekai$volley.set(new Object[]{owner,weapon,weapon.m_41777_()});
  try{CrossbowItem.m_40887_(level,owner,hand,weapon,speed,inaccuracy);}
  finally{if(prior==null)isekai$volley.remove();else isekai$volley.set(prior);}
 }
 @Inject(method="m_40894_(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;FZFFF)V",at=@At(value="INVOKE",target="Lnet/minecraft/world/item/ItemStack;m_41622_(ILnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V"),locals=LocalCapture.CAPTURE_FAILHARD,remap=false,require=1)
 private static void isekai$actualCrossbow(Level level,LivingEntity owner,InteractionHand hand,ItemStack weapon,ItemStack ammo,float pitch,boolean creative,float speed,float inaccuracy,float angle,CallbackInfo ci,boolean firework,Projectile projectile){
  if(!(projectile instanceof AbstractArrow arrow))return;
  var volley=isekai$volley.get();
  ItemStack chosen=weapon;
  if(volley!=null&&volley[1]==weapon&&volley[0]==owner){
   if(weapon.m_41619_())chosen=((ItemStack)volley[2]);
   // Persist the live seed into the backup before the first durability loss.
   else {PactSaga.markNativeArrow(arrow,owner,weapon);((ItemStack)volley[2]).m_41751_(weapon.m_41783_()==null?null:weapon.m_41783_().m_6426_());return;}
  }
  PactSaga.markNativeArrow(arrow,owner,chosen);
 }
}
