package vn.isekai.mixin;

import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="top.theillusivec4.champions.common.ChampionEventsHandler", remap=false)
public abstract class ChampionsTowerMixin {
    @Inject(method="onLivingJoinWorld", at=@At("HEAD"), cancellable=true, require=1)
    private void isekai$keepTowerStats(EntityJoinLevelEvent event, CallbackInfo ci) {
        var mob = event.getEntity();
        if (!(mob instanceof net.minecraft.world.entity.Mob)) return;
        if (!vn.isekai.PactWild.managed(mob) || mob.getPersistentData().m_128451_("ikWildStars")<=0) ci.cancel();
    }
}
