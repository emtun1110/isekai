package vn.isekai;
import net.minecraft.world.entity.Entity;
import net.bettercombat.client.animation.PlayerAttackAnimatable;
import net.bettercombat.logic.AnimatedHand;
final class PactMotion {
 static final String[] poses={"one_handed_slash_horizontal_right","one_handed_slash_horizontal_left","one_handed_stab","one_handed_uppercut_right","one_handed_slam"};
 static void show(Entity entity,int pose){
  if(entity instanceof PlayerAttackAnimatable animator&&pose>=0&&pose<poses.length)
   animator.playAttackAnimation("bettercombat:"+poses[pose],AnimatedHand.MAIN_HAND,pose==4?14f:9f,.45f);
 }
}
