package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import static vn.isekai.PactTreeProtection.*;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactTreeAid {
 private record Shield(UUID caster,ServerLevel level,long until,int revision,float left){}
 private record Credit(int fraction,int revision,long until){}
 private static final Map<ServerPlayer,Shield> wards=new WeakHashMap<>();
 private static final Map<ServerPlayer,Map<ServerPlayer,Credit>> credits=new WeakHashMap<>();
 private static long clock(ServerPlayer p){return p.m_284548_().m_46467_();}
 private static boolean pvpHistory(ServerPlayer p){
  var attacker=p.m_21188_();
  return PactTreeEffects.fightingPlayer(p)||attacker instanceof Player||
    attacker instanceof TamableAnimal owned&&owned.m_269323_() instanceof Player;
 }
 static Defense defense(DamageSource s){
  var attacker=s.m_7639_();
  if(attacker instanceof WitherBoss boss&&boss.m_19880_().isEmpty()&&!Titan.alive.containsKey(boss)&&
     (s.m_7640_()==boss&&s.m_276093_(DamageTypes.f_268566_)||
      s.m_7640_() instanceof WitherSkull&&s.m_276093_(DamageTypes.f_268641_)))return Defense.WITHER;
  if(attacker!=null||s.m_7640_()!=null)return Defense.EXCLUDED;
  if(s.m_276093_(DamageTypes.f_268671_))return Defense.FALL;
  if(s.m_276093_(DamageTypes.f_268631_)||s.m_276093_(DamageTypes.f_268546_)||
     s.m_276093_(DamageTypes.f_268434_)||s.m_276093_(DamageTypes.f_268722_)||
     s.m_276093_(DamageTypes.f_268585_)||s.m_276093_(DamageTypes.f_268469_)||
     s.m_276093_(DamageTypes.f_268444_))return Defense.HAZARD;
  return Defense.EXCLUDED;
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void guard(LivingHurtEvent e){
  if(!(e.getEntity() instanceof ServerPlayer p)||!PactTreeEffects.overworldPve(p)||pvpHistory(p))return;
  var kind=defense(e.getSource());
  if(kind!=Defense.EXCLUDED)e.setAmount(incoming(PactTreeServer.allocation(p),e.getAmount(),kind));
 }
 private static boolean sameTeam(ServerPlayer caster,ServerPlayer target){
  if(caster==null||caster==target||caster.m_284548_()!=target.m_284548_()||
     !PactTreeEffects.overworldPve(caster)||!PactTreeEffects.overworldPve(target)||
     pvpHistory(caster)||pvpHistory(target))return false;
  var team=Pact.team(caster,false);
  return !team.isEmpty()&&team.equals(Pact.team(target,false));
 }
 private static boolean directAid(ServerPlayer caster,ServerPlayer target){
  return sameTeam(caster,target)&&Pact.close(caster,target)&&caster.m_142582_(target)&&
    Pact.targets(caster,12).stream().anyMatch(PactTreeEffects::ordinary);
 }
 /** Preserve the paid cast, and only extend an actual new/refreshed Absorption I. */
 static void support(ServerPlayer caster,List<ServerPlayer> targets,int branch){
  if(branch!=14){PactFlow.support(caster,targets,branch);return;}
  var ledger=PactTreeServer.allocation(caster);
  if(shield(ledger,4.0f)<=0){PactFlow.support(caster,targets,branch);return;}
  var fresh=new ArrayList<ServerPlayer>();
  for(var target:targets){
   var prior=target.m_21124_(MobEffects.f_19617_);
   if((prior==null||prior.m_19564_()==0&&prior.m_19557_()<120)&&directAid(caster,target))fresh.add(target);
  }
  PactFlow.support(caster,targets,branch);
  for(var target:fresh){
   var effect=target.m_21124_(MobEffects.f_19617_);
   if(effect!=null&&effect.m_19564_()==0&&effect.m_19557_()>=120)ward(caster,target,ledger);
  }
 }
 private static void ward(ServerPlayer caster,ServerPlayer target,PactTreeBalance.State ledger){
  float bonus=shield(ledger,4.0f);
  long time=clock(target),end=time+wardTicks(ledger,120);
  var old=active(target,time);
  if(old!=null&&!keep(bonus,old.left(),end-old.until()))return;
  wards.put(target,new Shield(Isekai.id(caster),target.m_284548_(),end,ledger.revision(),bonus));
 }
 private static Shield active(ServerPlayer target,long time){
  var state=wards.get(target);
  if(state==null)return null;
  var caster=target.m_20194_().m_6846_().m_11259_(state.caster());
  if(state.until()<=time||state.level()!=target.m_284548_()||!sameTeam(caster,target)){
   wards.remove(target);return null;
  }
  var ledger=PactTreeServer.allocation(caster);
  if(ledger==null||ledger.revision()!=state.revision()){
   wards.remove(target);return null;
  }
  return state;
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void absorb(LivingDamageEvent e){
  var s=e.getSource();var source=s.m_7639_();
  if(!(e.getEntity() instanceof ServerPlayer target)||!PactTreeEffects.ordinary(source)||
     !(e.getAmount()>0)||!Float.isFinite(e.getAmount()))return;
  var state=active(target,clock(target));if(state==null)return;
  float spent=Math.min(state.left(),e.getAmount());
  e.setAmount(e.getAmount()-spent);
  if(state.left()<=spent)wards.remove(target);
  else wards.put(target,new Shield(state.caster(),state.level(),state.until(),state.revision(),state.left()-spent));
 }
 /** Called for the existing source whose cast already paid mana; no self recirculation. */
 static void restore(ServerPlayer caster,ServerPlayer target,int amount){
  int before=Pact.n(target,"mana");
  PactFlow.restore(target,amount);
  int after=Pact.n(target,"mana"),actual=Math.max(0,after-before);
  if(actual<=0||after>=100||Pact.n(caster,"mana")<=0||!directAid(caster,target))return;
  var ledger=PactTreeServer.allocation(caster);
  if(basis(ledger,PactTreeBalance.Stat.ALLY_MANA,183)<=0)return;
  var pair=credits.computeIfAbsent(caster,p->new WeakHashMap<>());
  var old=pair.get(target);long time=clock(target);
  int previous=old!=null&&old.until()>time&&old.revision()==ledger.revision()?old.fraction():0;
  int credit=mana(ledger,actual,previous),delta=Math.min(100-after,Math.min(Pact.n(caster,"mana"),credit/ONE_MANA));
  if(delta>0){
   Pact.set(caster,"mana",Pact.n(caster,"mana")-delta);
   Pact.set(target,"mana",after+delta);
  }
  pair.put(target,new Credit(credit%ONE_MANA,ledger.revision(),time+12_000));
 }
 static int rescueThreshold(ServerPlayer p,int original){
  return p==null||pvpHistory(p)?original:rescue(PactTreeServer.allocation(p),original);
 }
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){
  if(e.getEntity() instanceof ServerPlayer p){wards.remove(p);credits.remove(p);}
 }
 @SubscribeEvent public static void stop(ServerStoppedEvent e){wards.clear();credits.clear();}
}
