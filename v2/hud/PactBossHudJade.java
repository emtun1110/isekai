package vn.isekai;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import snownee.jade.api.*;
/** Optional Jade plugin; the ISEKAI HUD remains independent of Jade. */
@WailaPlugin("isekai")
public final class PactBossHudJade implements IWailaPlugin {
 @Override public void registerClient(IWailaClientRegistration registration){
  registration.addTooltipCollectedCallback((tooltip,accessor)->{
   if(accessor instanceof EntityAccessor entity&&entity.getEntity() instanceof LivingEntity target)replace(tooltip,target);
  });
 }
 private static boolean has(ITooltip tooltip,ResourceLocation key){
  var elements=tooltip.get(key);return elements!=null&&!elements.isEmpty();
 }
 static void replace(ITooltip tooltip,LivingEntity target){
  // Do not change user-disabled Jade components, ordinary mobs or unrelated providers.
  if(!PactBossHudClient.knownTarget(target))return;
  var d=PactBossHudClient.target(target);
  var health=Identifiers.MC_ENTITY_HEALTH;var armor=Identifiers.MC_ENTITY_ARMOR;
  boolean showHealth=has(tooltip,health),showArmor=has(tooltip,armor);
  if(showHealth)tooltip.remove(health);
  if(showArmor)tooltip.remove(armor);
  if(showHealth)tooltip.add(Math.min(1,tooltip.size()),Component.m_237113_(d==null?"HP đang đồng bộ":d.hpText()),health);
  if(showArmor&&d!=null)tooltip.add(Math.min(showHealth?2:1,tooltip.size()),Component.m_237113_(d.armorText()),armor);
 }
}
