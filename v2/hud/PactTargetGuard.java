package vn.isekai;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
/** Forge StartAttacking writes the new target into Optional.of; cancel a
 * rejected behavior target rather than supplying null. Ordinary Mob#setTarget
 * still clears the target, preserving the existing room/veil protection. */
final class PactTargetGuard {
 static void reject(LivingChangeTargetEvent e){
  if(e.getTargetType()==LivingChangeTargetEvent.LivingTargetType.BEHAVIOR_TARGET)e.setCanceled(true);
  else e.setNewTarget(null);
 }
}
