package vn.isekai.mixin;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import vn.isekai.PactGearLaunchAudio;

/** Native position sound broadcast only; no recipient, radius, dimension, or
 * unrelated packet is changed. The helper is inert outside exact bow release. */
@Mixin(PlayerList.class)
public abstract class PactGearReleaseBroadcastMixin {
 @Redirect(method="m_11241_(Lnet/minecraft/world/entity/player/Player;DDDDLnet/minecraft/resources/ResourceKey;Lnet/minecraft/network/protocol/Packet;)V",at=@At(value="INVOKE",target="Lnet/minecraft/server/network/ServerGamePacketListenerImpl;m_9829_(Lnet/minecraft/network/protocol/Packet;)V"),remap=false,require=1)
 private void isekai$releaseSound(ServerGamePacketListenerImpl listener,Packet<?> packet){
  listener.m_9829_(PactGearLaunchAudio.packet(listener,packet));
 }
}
