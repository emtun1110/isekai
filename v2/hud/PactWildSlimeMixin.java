package vn.isekai.mixin;

import net.minecraft.world.entity.monster.Slime;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import vn.isekai.PactWild;

/** Change only the inherited name at the native slime split. */
@Mixin(targets="net.minecraft.world.entity.monster.Slime",remap=false)
public abstract class PactWildSlimeMixin{
 @Redirect(method="m_142687_(Lnet/minecraft/world/entity/Entity$RemovalReason;)V",
    at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/monster/Slime;m_6593_(Lnet/minecraft/network/chat/Component;)V"),require=1)
 private void isekai$splitName(Slime child,Component name){
  child.m_6593_(PactWild.slimeSplitName((Slime)(Object)this,name));
 }
}
