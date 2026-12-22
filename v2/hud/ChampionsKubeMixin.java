package vn.isekai.mixin;

import net.minecraftforge.fml.loading.LoadingModList;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="top.theillusivec4.champions.common.integration.kubejs.eventjs.EventJSHandler", remap=false)
public abstract class ChampionsKubeMixin {
    @Inject(method="registerAffix", at=@At("HEAD"), cancellable=true, require=1)
    private static void isekai$optionalScripts(CallbackInfo ci) {
        if (LoadingModList.get().getModFileById("kubejs")==null) ci.cancel();
    }
}
