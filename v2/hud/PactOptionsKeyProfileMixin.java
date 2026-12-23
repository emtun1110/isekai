package vn.isekai.mixin;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.isekai.PactKeyProfileClient;

/** Forge reloads Options after RegisterKeyMappingsEvent; update default/reset values
 * before the user's existing options.txt is restored. Client mixin only. */
@Mixin(value=Options.class,remap=false)
public abstract class PactOptionsKeyProfileMixin {
 @Shadow public KeyMapping[] f_92059_;
 @Inject(method="load(Z)V",at=@At("HEAD"),remap=false)
 private void isekai$installProfile(boolean limited,CallbackInfo ci){
  PactKeyProfileClient.install(f_92059_);
 }
}
