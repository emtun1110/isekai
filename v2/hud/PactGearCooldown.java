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
 static final String NONE="-";
 // A single absolute deadline is shared by all equipped G weapons.
 // Switching, dropping, relogging or replacing a stack cannot restart or shorten it.
 static long afterChange(long deadline,long time,int seconds,boolean changed){return deadline;}
 static long observe(ServerPlayer p,ItemStack item,long time){
  return Math.max(0,Pact.d(p).m_128454_(PactGearCombat.READY)-time);
 }
 static long ready(ServerPlayer p){return observe(p,PactGearCombat.selected(p),System.currentTimeMillis());}
 static void start(ServerPlayer p,ItemStack item,int seconds){
  long now=System.currentTimeMillis();observe(p,item,now);
  var data=Pact.d(p);data.m_128356_(PactGearCombat.READY,Math.max(data.m_128454_(PactGearCombat.READY),now+seconds*1000L));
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
   if(from.m_128441_(SELECTION))to.m_128359_(SELECTION,from.m_128461_(SELECTION));
  }
 }
}
