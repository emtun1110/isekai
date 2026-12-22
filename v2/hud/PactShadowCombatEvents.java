package vn.isekai;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactShadowCombatEvents {
 @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p))return;
  PactEvolution.tick(p);
  if(PactShadowVeil.effectPending(p)&&!PactShadowVeil.active(p))PactShadowVeil.cancel(p);
  boolean active=PactShadowDash.pending(p)||PactShadowMark.pending(p)||PactShadowUltimate.active(p)||PactShadowVeil.active(p);
  if(active)PactJobCombat.tickShadow(p);
  boolean career=PactCareerRuntime.has(p);if(career)PactCareerRuntime.tick(p);
  if(active||career||PactWire.hasSkillEffectFrame(p))PactWire.syncSkillEffects(p);
 }
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){
  if(e.getEntity() instanceof ServerPlayer p)end(p);
 }
 @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){
  if(e.getEntity() instanceof ServerPlayer p)end(p);
 }
 @SubscribeEvent public static void died(LivingDeathEvent e){if(e.getEntity() instanceof ServerPlayer p)end(p);}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void hurt(LivingHurtEvent e){
  if(e.getEntity() instanceof ServerPlayer p&&e.getAmount()>0&&PactShadowDash.pending(p)&&!PactShadowVeil.active(p))PactShadowDash.cancel(p);
 }
 private static void end(ServerPlayer p){
  if(PactCareerRuntime.has(p)){PactJobCombat.cancelCharge(p);PactFlow.charging.remove(Star.id(p));PactCareerRuntime.clear(p);}
  PactShadowDash.cancel(p);PactEvolution.clear(p);PactShadowVeil.cancel(p);
  PactShadowMark.cancel(p);PactShadowUltimate.abort(p);PactWire.shadowHold(p,false);PactWire.clearSkillEffects(p);
 }
}
