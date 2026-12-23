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
 static String selection(ServerPlayer p,ItemStack item){
  if(item.m_41619_())return NONE;
  int f=PactGearAffixes.family(item),g=PactGearAffixes.grade(item);
  if(!PactGearCatalog.hasG(f,g))return NONE;
  // The affix seed is assigned once by the existing gear migration; durability,
  // enchantment, upgrade, tooltip and equivalent same-slot copies are not swaps.
  if(item.m_41783_()==null||!item.m_41783_().m_128441_(PactGearAffixes.SEED))PactGearAffixes.ensure(item);
  return p.m_150109_().f_35977_+"/"+PactGearAffixes.id(item)+"/"+f+"/"+g+"/"+PactGearAffixes.seed(item);
 }
 static long afterChange(long deadline,long time,int seconds,boolean changed){
  if(!changed||deadline<=time||seconds<=0)return deadline;
  return Math.max(deadline,time+1000L*seconds);
 }
 static long observe(ServerPlayer p,ItemStack item,long time){
  var data=Pact.d(p);long deadline=data.m_128454_(PactGearCombat.READY);
  String current=selection(p,item),before=data.m_128461_(SELECTION);
  // A missing key is a legacy save, not an observed swap. Initialize once.
  if(!current.equals(before)){
   data.m_128359_(SELECTION,current);
   int seconds=current.equals(NONE)?0:PactGearCatalog.cd(PactGearAffixes.family(item),PactGearAffixes.grade(item));
   long updated=afterChange(deadline,time,seconds,!before.isEmpty());
   if(updated!=deadline){data.m_128356_(PactGearCombat.READY,updated);deadline=updated;}
  }
  return Math.max(0,deadline-time);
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
