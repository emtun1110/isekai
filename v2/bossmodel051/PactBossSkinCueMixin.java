package vn.isekai.mixin;
import vn.isekai.PactBossSkinClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(targets="vn.isekai.PactBossFxClient",remap=false)
public abstract class PactBossSkinCueMixin{
 @Inject(method="accept",at=@At("HEAD"),cancellable=true,require=1)
 private static void isekai$bossSkinIdentity(String raw,CallbackInfo ci){
  if(PactBossSkinClient.identity(raw))ci.cancel();
 }
}
