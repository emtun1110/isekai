package vn.isekai;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.bettercombat.api.client.BetterCombatClientEvents;
import net.bettercombat.logic.WeaponRegistry;
/** Isolate optional Better Combat symbols from common and non-BC client classes. */
final class PactBetterCombatFx {
 private static boolean initialized;
 static void install(){
  if(initialized)return;
  initialized=true;
  BetterCombatClientEvents.ATTACK_HIT.register((player,hand,targets,cursor)->{
   var mc=Minecraft.m_91087_();
   if(player!=mc.f_91074_||mc.f_91073_==null||mc.f_91080_!=null)return;
   var item=hand.itemStack();int f=PactGearAffixes.family(item),g=PactGearAffixes.grade(item);
   if(PactOrdinaryInput.actual(true,PactGearCatalog.weapon(f)&&PactGearCatalog.valid(f,g),PactGearVisualProfile.bow(f),hand.isOffHand(),PactGearCatalog.hasNormalLaunch(f)))
    PactWire.requestNormal(hand.isOffHand(),f,g);
  });
 }
 static boolean owns(ItemStack stack){
  if(!net.bettercombat.client.BetterCombatClient.ENABLED)return false;
  var attributes=WeaponRegistry.getAttributes(stack);
  return attributes!=null&&attributes.attacks()!=null&&attributes.attacks().length>0;
 }
}
