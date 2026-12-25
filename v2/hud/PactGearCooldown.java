package vn.isekai;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

/** Shared server-owned G timer. The deadline and logical selection survive player save/clone. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactGearCooldown {
 static final String SELECTION="gearSelection313";
 static final String CAST_AT="gearCastAt326";
 static final String NONE="-";
 // A shared absolute deadline anchored to the accepted cast, not a
 // weapon-selection time. Swapping while unready can lengthen once to
 // castAt + new weapon cooldown, never shorten or extend by repeated swaps.
 static long afterChange(long deadline,long castAt,long time,int seconds){
  if(deadline<=time||castAt<=0||castAt>time||seconds<=0||castAt>Long.MAX_VALUE-seconds*1000L)return deadline;
  return Math.max(deadline,castAt+seconds*1000L);
 }
 static long observe(ServerPlayer p,ItemStack item,long time){
  var data=Pact.d(p);long deadline=data.m_128454_(PactGearCombat.READY);
  int f=PactGearAffixes.family(item),g=PactGearAffixes.grade(item);
  int seconds=PactGearCatalog.hasG(f,g)?PactGearCatalog.cd(f,g):0;
  long extended=afterChange(deadline,data.m_128454_(CAST_AT),time,seconds);
  if(extended>deadline)data.m_128356_(PactGearCombat.READY,extended);
  return Math.max(0,extended-time);
 }
 static long ready(ServerPlayer p){return observe(p,PactGearCombat.selected(p),System.currentTimeMillis());}
 static void start(ServerPlayer p,ItemStack item,int seconds){
  long now=System.currentTimeMillis();
  var data=Pact.d(p);data.m_128356_(CAST_AT,now);
  data.m_128356_(PactGearCombat.READY,Math.max(data.m_128454_(PactGearCombat.READY),now+seconds*1000L));
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void equipped(LivingEquipmentChangeEvent e){
  if(e.getSlot()==EquipmentSlot.MAINHAND&&e.getEntity() instanceof ServerPlayer p&&p.m_6084_())ready(p);
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void loggedIn(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p)ready(p);}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void cloned(PlayerEvent.Clone e){
  if(!(e.getOriginal() instanceof ServerPlayer old)||!(e.getEntity() instanceof ServerPlayer fresh))return;
  var from=Pact.d(old);var to=Pact.d(fresh);long deadline=from.m_128454_(PactGearCombat.READY);
  if(deadline>=to.m_128454_(PactGearCombat.READY)){
   to.m_128356_(PactGearCombat.READY,deadline);
   if(from.m_128441_(CAST_AT))to.m_128356_(CAST_AT,from.m_128454_(CAST_AT));else to.m_128473_(CAST_AT);
   if(from.m_128441_(SELECTION))to.m_128359_(SELECTION,from.m_128461_(SELECTION));
  }
 }
}
