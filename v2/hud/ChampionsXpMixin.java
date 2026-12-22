package vn.isekai.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
@Mixin(targets="com.rpgleveling.event.CommonEvents",remap=false)
public abstract class ChampionsXpMixin {
 @Inject(method="onLivingDeath",at=@At("HEAD"),cancellable=true,require=1)
 private static void isekai$onePool(LivingDeathEvent event,CallbackInfo ci){
  if(vn.isekai.PactWild.skipRpg(event.getEntity()))ci.cancel();
 }
}
