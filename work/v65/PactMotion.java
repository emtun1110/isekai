package vn.isekai;
import net.minecraft.world.entity.Entity;
import net.bettercombat.client.animation.PlayerAttackAnimatable;
import net.bettercombat.logic.AnimatedHand;
final class PactMotion {
 static final String[] poses={"one_handed_slash_horizontal_right","one_handed_slash_horizontal_left","one_handed_stab","one_handed_uppercut_right","one_handed_slam",
  "one_handed_slash_switch_blade_left","one_handed_slash_switch_blade_right","one_handed_swipe_horizontal_right",
  "dual_handed_slash_cross","dual_handed_slash_uncross","dual_handed_stab","two_handed_slam_heavy"};
 static void show(Entity entity,int pose){
  if(entity instanceof PlayerAttackAnimatable animator&&pose>=0&&pose<poses.length)
   animator.playAttackAnimation("bettercombat:"+poses[pose],AnimatedHand.MAIN_HAND,pose==11?17f:pose==4?14f:pose>=5?8f:9f,.45f);
 }
}
