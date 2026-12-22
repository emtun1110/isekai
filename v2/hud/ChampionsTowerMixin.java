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
        var tags = event.getEntity().m_19880_();
        if (tags.contains("ik_foe") || tags.contains("ik_chief")) ci.cancel();
    }
}
