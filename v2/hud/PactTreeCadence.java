package vn.isekai;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactTreeCadence {
 private static final class Swing {
  final PactTreeCadenceMath budget=new PactTreeCadenceMath();
  ItemStack weapon;
  Entity target;
  long tick;
  int revision;
  double charge,basis;
  boolean offered;
 }
 private static final Map<ServerPlayer,Swing> swings=new WeakHashMap<>();
 static boolean swingTarget(ServerPlayer p,Entity victim){
  // No global attack speed attribute or modification of the attack ticker: a following PvP attack
  // cannot inherit the adjustment, including when a mod cancels a prior near-ready hit.
  return p.m_20096_()&&PactTreeEffects.overworldPve(p)&&PactTreeEffects.ordinary(victim)&&
    victim.m_9236_()==p.m_9236_()&&victim.m_6084_();
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void prepare(AttackEntityEvent e){
  if(!(e.getEntity() instanceof ServerPlayer p))return;
  if(!swingTarget(p,e.getTarget())){swings.remove(p);return;}
  var weapon=p.m_21205_();
  if(!(weapon.m_41720_() instanceof SwordItem||weapon.m_41720_() instanceof AxeItem)){swings.remove(p);return;}
  var ledger=PactTreeServer.allocation(p);
  double basis=ledger==null?0:ledger.basis(PactTreeBalance.Stat.ATTACK_SPEED,id->id==63);
  if(!(basis>0)){swings.remove(p);return;}
  var s=swings.computeIfAbsent(p,k->new Swing());
  if(s.weapon!=weapon||s.revision!=ledger.revision())s.budget.clear();
  s.weapon=weapon;s.revision=ledger.revision();s.target=e.getTarget();s.tick=p.m_284548_().m_46467_();
  s.charge=p.m_36403_(.5f);s.basis=basis;s.offered=false;
 }
 private static Swing matching(ServerPlayer p,Entity target){
  var s=swings.get(p);
  return s!=null&&s.target==target&&s.tick==p.m_284548_().m_46467_()&&p.m_21205_()==s.weapon&&
    swingTarget(p,target)?s:null;
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void recover(LivingHurtEvent e){
  var d=e.getSource();
  if(!(d.m_7639_() instanceof ServerPlayer p)||d.m_7640_()!=p||!d.m_276093_(DamageTypes.f_268464_)||
      PactTreeEffects.originalPactStrike()||!(e.getAmount()>0)||!Float.isFinite(e.getAmount()))return;
  var s=matching(p,e.getEntity());
  if(s==null||s.offered)return;
  s.offered=true;double amount=s.budget.offer(s.charge);
  if(amount>0&&e.getAmount()<=Float.MAX_VALUE/(1+amount))e.setAmount((float)(e.getAmount()*(1+amount)));
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void accept(LivingDamageEvent e){
  var d=e.getSource();
  if(!(d.m_7639_() instanceof ServerPlayer p)||d.m_7640_()!=p||!d.m_276093_(DamageTypes.f_268464_)||
    PactTreeEffects.originalPactStrike()||!(e.getAmount()>0)||!Float.isFinite(e.getAmount()))return;
  var s=matching(p,e.getEntity());
  if(s==null||!s.offered)return;
  s.target=null;
  if(s.charge>=.90)s.budget.earn(s.basis);
 }
}
