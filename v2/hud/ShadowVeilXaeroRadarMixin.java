package vn.isekai.mixin;

import net.minecraft.world.entity.Entity;
import vn.isekai.PactShadowVeilClient;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Shared Xaero radar renderer used by the HUD minimap and full-screen world map. */
@Pseudo
@Mixin(targets="xaero.hud.minimap.radar.render.element.RadarRenderer",remap=false)
public abstract class ShadowVeilXaeroRadarMixin {
 @Inject(method="renderElement(Lnet/minecraft/world/entity/Entity;ZZDFDDLxaero/hud/minimap/element/render/MinimapElementRenderInfo;Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;)Z",at=@At("HEAD"),cancellable=true,require=0)
 private void isekaiVeiledRadar(Entity entity,boolean icons,boolean hovered,double scale,float partial,double x,double y,
  @Coerce Object info,@Coerce Object gui,@Coerce Object buffers,CallbackInfoReturnable<Boolean> result){
  if(PactShadowVeilClient.hidden(entity))result.setReturnValue(false);
 }
}
