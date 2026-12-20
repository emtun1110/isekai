package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import static vn.isekai.PactTreeImpact.*;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactTreeEffects {
 private static final Set<String> NATURAL=Set.of("minecraft:zombie","minecraft:husk","minecraft:drowned",
  "minecraft:skeleton","minecraft:stray","minecraft:spider","minecraft:cave_spider","minecraft:creeper",
  "minecraft:witch","minecraft:pillager","minecraft:slime","minecraft:silverfish","minecraft:enderman",
  "minecraft:phantom","minecraft:zombie_villager");
 private static final Map<ServerPlayer,Long> pvpUntil=new WeakHashMap<>();
 private static final long PVP_QUIET=300;
 private static final ThreadLocal<Boolean> treeCast=ThreadLocal.withInitial(()->false);
 static void hitWithSkill(Runnable work){
  if(treeCast.get()){work.run();return;}
  treeCast.set(true);try{work.run();}finally{treeCast.remove();}
 }
 static boolean originalPactStrike(){return treeCast.get();}
 static boolean fightingPlayer(ServerPlayer p){
  return pvpUntil.getOrDefault(p,Long.MIN_VALUE)>p.m_284548_().m_46467_();
 }
 static boolean overworldPve(ServerPlayer p){
  return Star.open(p)&&!PactRescue.fallen(p)&&!Pact.runs.containsKey(Isekai.id(p))&&
    !Pact.games.containsKey(Isekai.id(p))&&PactEncounter.room(p)==null&&!fightingPlayer(p);
 }
 static boolean ordinary(Entity e){
  if(!(e instanceof Monster mob)||Titan.alive.containsKey(mob))return false;
  var key=ForgeRegistries.ENTITY_TYPES.getKey(mob.m_6095_());
  return key!=null&&NATURAL.contains(key.toString())&&mob.m_19880_().isEmpty();
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST,receiveCanceled=true)
 public static void ignorePvp(LivingAttackEvent e){
  if(e.getSource().m_7639_() instanceof ServerPlayer from&&e.getEntity() instanceof Player to&&from!=to){
   pvpUntil.put(from,from.m_284548_().m_46467_()+PVP_QUIET);
   if(to instanceof ServerPlayer p)pvpUntil.put(p,p.m_284548_().m_46467_()+PVP_QUIET);
  }
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void scale(LivingHurtEvent e){
  var source=e.getSource();
  var attacker=source.m_7639_();
  var direct=source.m_7640_();
  float value=e.getAmount();
  if(!(value>0))return;
  if(attacker instanceof ServerPlayer p&&ordinary(e.getEntity())&&overworldPve(p)){
   var kind=direct instanceof AbstractArrow?Kind.PROJECTILE:
    direct==p&&!treeCast.get()&&source.m_276093_(DamageTypes.f_268464_)?Kind.MELEE:Kind.EXCLUDED;
   if(kind!=Kind.EXCLUDED)e.setAmount(outgoing(PactTreeServer.allocation(p),value,kind));
  }else if(e.getEntity() instanceof ServerPlayer q&&ordinary(attacker)&&overworldPve(q)){
   var kind=direct instanceof AbstractArrow?Kind.PROJECTILE:direct==attacker?Kind.MELEE:Kind.EXCLUDED;
   if(kind!=Kind.EXCLUDED)e.setAmount(incoming(PactTreeServer.allocation(q),value,kind));
  }
 }
 static float allyHeal(ServerPlayer caster,ServerPlayer ally,float amount){
  if(caster==ally||!overworldPve(caster)||!overworldPve(ally)||!Pact.close(caster,ally)||ally.m_21223_()>=ally.m_21233_())return amount;
  var group=Pact.team(caster,false);
  if(group.isEmpty()||!group.equals(Pact.team(ally,false)))return amount;
  var ledger=PactTreeServer.allocation(caster);
  if(ledger==null||Pact.targets(caster,12).stream().noneMatch(PactTreeEffects::ordinary))return amount;
  return heal(ledger,amount,true);
 }
}
