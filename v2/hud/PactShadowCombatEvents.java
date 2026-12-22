package vn.isekai;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactShadowCombatEvents {
 @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p))return;
  PactEvolution.tick(p);
  if(PactShadowVeil.effectPending(p)&&!PactShadowVeil.active(p))PactShadowVeil.cancel(p);
  boolean active=PactShadowMark.pending(p)||PactShadowUltimate.active(p)||PactShadowVeil.active(p);
  if(active)PactJobCombat.tickShadow(p);
  if(active||PactWire.hasSkillEffectFrame(p))PactWire.syncSkillEffects(p);
 }
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){
  if(e.getEntity() instanceof ServerPlayer p)end(p);
 }
 @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){
  if(e.getEntity() instanceof ServerPlayer p)end(p);
 }
 @SubscribeEvent public static void died(LivingDeathEvent e){if(e.getEntity() instanceof ServerPlayer p)end(p);}
 private static void end(ServerPlayer p){
  PactEvolution.clear(p);
  PactShadowMark.cancel(p);PactShadowUltimate.abort(p);PactWire.shadowHold(p,false);PactWire.clearSkillEffects(p);
 }
}
