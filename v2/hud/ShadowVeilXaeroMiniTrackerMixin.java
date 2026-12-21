package vn.isekai.mixin;

import vn.isekai.PactShadowVeilClient;
import xaero.hud.minimap.player.tracker.PlayerTrackerMinimapElement;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets="xaero.hud.minimap.player.tracker.PlayerTrackerMinimapElementReader",remap=false)
public abstract class ShadowVeilXaeroMiniTrackerMixin {
 @Inject(method="isHidden(Lxaero/hud/minimap/player/tracker/PlayerTrackerMinimapElement;Lxaero/hud/minimap/player/tracker/PlayerTrackerMinimapElementRenderContext;)Z",at=@At("HEAD"),cancellable=true,require=0)
 private void isekaiVeiledTrackedMini(PlayerTrackerMinimapElement<?> element,@Coerce Object context,CallbackInfoReturnable<Boolean> result){
  if(element!=null&&PactShadowVeilClient.hiddenUuid(element.getPlayerId()))result.setReturnValue(true);
 }
}
