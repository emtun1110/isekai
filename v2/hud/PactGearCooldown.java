package vn.isekai;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

/** Per-physical-weapon absolute G deadline; server-owned, persisted with the item.
 * The player's short-lived seed journal also catches replacement copies of a
 * previously cast item (inventory sync, recipe copy, reconnect, death). */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactGearCooldown {
 static final String SELECTION="gearSelection313", CAST_AT="gearCastAt326";
 static final String ITEM_READY="ikGearReady328", LEDGER="gearReadyBySeed328";
 static final String NONE="-";
 static boolean active(ItemStack item){return item!=null&&!item.m_41619_()&&PactGearCatalog.hasG(PactGearAffixes.family(item),PactGearAffixes.grade(item));}
 static String identity(ItemStack item){return Long.toUnsignedString(PactGearAffixes.seed(item),16);}
 static long remaining(long deadline,long now){return deadline>now?deadline-now:0;}
 static long deadline(long item,long journal){return Math.max(item,journal);}
 static CompoundTag ledger(CompoundTag data){return data.m_128469_(LEDGER);}
 static void remember(CompoundTag data,String identity,long deadline,long now){
  var l=ledger(data);
  for(String key:new java.util.ArrayList<>(l.m_128431_()))if(l.m_128454_(key)<=now)l.m_128473_(key);
  if(deadline>now)l.m_128356_(identity,Math.max(deadline,l.m_128454_(identity)));
  data.m_128365_(LEDGER,l);
 }
 static long observe(ServerPlayer p,ItemStack item,long time){
  if(item==null||!active(item))return 0;
  var data=Pact.d(p);
  long legacy=data.m_128454_(PactGearCombat.READY);
  // .27 had a single player-wide deadline, with no authoritative weapon seed.
  // Apply it once to the first selected eligible weapon; never spread it to B.
  if(legacy>0){
   if(legacy>time){PactGearAffixes.ensure(item);remember(data,identity(item),legacy,time);}
   data.m_128473_(PactGearCombat.READY);data.m_128473_(CAST_AT);data.m_128473_(SELECTION);
  }
  var tag=item.m_41783_();
  if(tag==null||!tag.m_128441_(PactGearAffixes.SEED))return 0;
  long own=tag.m_128454_(ITEM_READY),saved=ledger(data).m_128454_(identity(item));
  long deadline=deadline(own,saved);
  if(deadline>time&&deadline>own)tag.m_128356_(ITEM_READY,deadline);
  return remaining(deadline,time);
 }
 static long ready(ServerPlayer p){return observe(p,PactGearCombat.selected(p),System.currentTimeMillis());}
 static void start(ServerPlayer p,ItemStack item,int seconds){
  if(!active(item)||seconds<=0)return;
  PactGearAffixes.ensure(item);
  long now=System.currentTimeMillis();
  long end=now+seconds*1000L;
  var tag=item.m_41784_();
  tag.m_128356_(ITEM_READY,Math.max(end,tag.m_128454_(ITEM_READY)));
  remember(Pact.d(p),identity(item),end,now);
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void equipped(LivingEquipmentChangeEvent e){
  if(e.getSlot()==EquipmentSlot.MAINHAND&&e.getEntity() instanceof ServerPlayer p&&p.m_6084_())ready(p);
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void loggedIn(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p)ready(p);}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void cloned(PlayerEvent.Clone e){
  if(!(e.getOriginal() instanceof ServerPlayer old)||!(e.getEntity() instanceof ServerPlayer fresh))return;
  var from=Pact.d(old);var to=Pact.d(fresh);long now=System.currentTimeMillis();
  var l=ledger(from);for(String key:l.m_128431_())if(l.m_128454_(key)>now)remember(to,key,l.m_128454_(key),now);
  long legacy=from.m_128454_(PactGearCombat.READY);
  if(legacy>now)to.m_128356_(PactGearCombat.READY,Math.max(legacy,to.m_128454_(PactGearCombat.READY)));
 }
}
