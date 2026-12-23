package vn.isekai.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import vn.isekai.PactWild;

/** Hook the common native outcome join: Skeleton lacks Forge's post event. */
@Mixin(targets="net.minecraft.world.entity.Mob", remap=false)
public abstract class PactWildConversionMixin {
 @Redirect(method="m_21406_(Lnet/minecraft/world/entity/EntityType;Z)Lnet/minecraft/world/entity/Mob;",
   at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;m_7967_(Lnet/minecraft/world/entity/Entity;)Z"),require=1)
 private boolean isekai$inheritWild(Level level,Entity outcome){
  return PactWild.conversionSpawn((Mob)(Object)this,level,outcome);
 }
}
