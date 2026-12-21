package vn.isekai.mixin;

import vn.isekai.PactShadowVeilClient;
import xaero.map.radar.tracker.PlayerTrackerMapElement;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets="xaero.map.radar.tracker.PlayerTrackerMapElementReader",remap=false)
public abstract class ShadowVeilXaeroWorldTrackerMixin {
 @Inject(method="isHidden(Lxaero/map/radar/tracker/PlayerTrackerMapElement;Lxaero/map/radar/tracker/PlayerTrackerMapElementRenderContext;)Z",at=@At("HEAD"),cancellable=true,require=0)
 private void isekaiVeiledTrackedWorld(PlayerTrackerMapElement<?> element,@Coerce Object context,CallbackInfoReturnable<Boolean> result){
  if(element!=null&&PactShadowVeilClient.hiddenUuid(element.getPlayerId()))result.setReturnValue(true);
 }
}
