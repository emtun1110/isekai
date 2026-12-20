package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.SwordItem;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import static vn.isekai.PactTreeOffenseMath.*;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactTreeOffense {
 private record Swing(Entity target,long tick){}
 private static final Map<ServerPlayer,Swing> chargedSwing=new WeakHashMap<>();
 private static final Map<LivingHurtEvent,PactSaga.Rhythm> pendingRiposte=new WeakHashMap<>();
 private static boolean physicalWeapon(ServerPlayer player){
  var item=player.m_21205_().m_41720_();
  return item instanceof SwordItem||item instanceof AxeItem;
 }
 private static boolean pendingRiposte(ServerPlayer p){
  var r=PactSaga.rhythms.get(p);
  return r!=null&&r.until>p.m_284548_().m_46467_();
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void attack(AttackEntityEvent e){
  if(!(e.getEntity() instanceof ServerPlayer p))return;
  chargedSwing.remove(p);
  // Forge's critical event is posted after vanilla resets its attack strength ticker.
  // Capture the real weapon charge, target and server tick at the preceding accepted attack.
  if(physicalWeapon(p)&&p.m_36403_(.5f)>=.90f&&PactTreeEffects.overworldPve(p)&&PactTreeEffects.ordinary(e.getTarget()))
   chargedSwing.put(p,new Swing(e.getTarget(),p.m_284548_().m_46467_()));
 }
 @SubscribeEvent(priority=EventPriority.LOW)
 public static void crit(CriticalHitEvent e){
  if(!(e.getEntity() instanceof ServerPlayer p))return;
  var swing=chargedSwing.remove(p);
  if(swing==null||swing.target!=e.getTarget()||swing.tick!=p.m_284548_().m_46467_()||e.getResult()!=Event.Result.DEFAULT||
     !physicalWeapon(p)||!PactTreeEffects.overworldPve(p)||!PactTreeEffects.ordinary(e.getTarget()))return;
  var ledger=PactTreeServer.allocation(p);
  if(ledger==null)return;
  var plan=critical(ledger,pendingRiposte(p));
  if(e.isVanillaCritical()){
   // Don't layer on a changed result or multiplier supplied by another mod.
   if(e.getOldDamageModifier()==1.5f&&e.getDamageModifier()==1.5f)
    e.setDamageModifier((float)(1.5*plan.naturalScale()));
  }else if(e.getOldDamageModifier()==1f&&e.getDamageModifier()==1f&&
      plan.force(java.util.concurrent.ThreadLocalRandom.current().nextDouble())){
   e.setResult(Event.Result.ALLOW);e.setDamageModifier(1.5f);
  }
 }
 private static boolean physicalDamage(ServerPlayer p,LivingHurtEvent e){
  var src=e.getSource();
  return !PactTreeEffects.originalPactStrike()&&src.m_7640_()==p&&src.m_276093_(DamageTypes.f_268464_);
 }
 @SubscribeEvent(priority=EventPriority.HIGH)
 public static void prepareRiposte(LivingHurtEvent e){
  if(!(e.getAmount()>0)||!(e.getSource().m_7639_() instanceof ServerPlayer p)||!physicalWeapon(p)||
      !physicalDamage(p,e)||!PactTreeEffects.overworldPve(p)||!PactTreeEffects.ordinary(e.getEntity()))return;
  var r=PactSaga.rhythms.get(p);
  if(r!=null&&pendingRiposte(p))pendingRiposte.put(e,r);
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void damage(LivingHurtEvent e){
  var riposte=pendingRiposte.remove(e);
  float amount=e.getAmount();
  if(!(amount>0)||!Float.isFinite(amount)||!(e.getSource().m_7639_() instanceof ServerPlayer p)||!PactTreeEffects.overworldPve(p))return;
  var target=e.getEntity();
  if(riposte!=null&&riposte.until==0&&PactSaga.rhythms.get(p)==riposte&&physicalDamage(p,e)&&PactTreeEffects.ordinary(target)){
   var ledger=PactTreeServer.allocation(p);
   if(ledger!=null)e.setAmount((float)(amount*riposteFactor(ledger)));
  }else if(target==Star.wild&&!Titan.alive.containsKey(target)&&target.m_9236_()==p.m_284548_()&&
      (physicalDamage(p,e)||e.getSource().m_7640_() instanceof AbstractArrow)){
   var ledger=PactTreeServer.allocation(p);
   if(ledger!=null)e.setAmount(boss(ledger,amount,target.m_21223_(),target.m_21233_()));
  }
 }
}
