package vn.isekai;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.projectile.*;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import com.rpgleveling.config.MobConfig;
import com.rpgleveling.config.ScalingRules;
import com.rpgleveling.data.MobRulesManager;

/** Server-owned snapshot for supported wild projectiles; vanilla projectile mechanics and melee stay intact. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactWildRanged{
 static final String MARK="ikWildRangedV1";
 static boolean overworld(ServerLevel l){return l==l.m_7654_().m_129783_();}
 static boolean supported(Projectile projectile){
  // Native arrows/tridents and instant splash damage are fixed by vanilla.
  // Unknown mod-specific projectiles may already multiply their own dealt damage.
  var id=ForgeRegistries.ENTITY_TYPES.getKey(projectile.m_6095_());
  return id!=null&&id.m_135827_().equals("minecraft")&&(projectile instanceof AbstractArrow||projectile instanceof ThrownPotion);
 }
 static boolean eligible(Mob mob,ServerLevel l){
  return overworld(l)&&mob.m_9236_()==l&&mob instanceof Enemy&&!PactWild.protectedMob(mob)&&
   mob.m_19880_().stream().noneMatch(t->t.startsWith("ik_room_"))&&
   !mob.getPersistentData().m_128471_("rpgleveling_no_scale")&&MobConfig.ENABLED.get();
 }
 static double multiplier(Mob mob,Projectile projectile,ServerLevel l){
  if(!eligible(mob,l))return 1;
  var data=mob.getPersistentData();
  if(!data.m_128441_("rpgleveling_level"))return 1;
  var id=ForgeRegistries.ENTITY_TYPES.getKey(mob.m_6095_());
  var rules=ScalingRules.get();
  if(id==null||rules.isBlacklisted(id)||MobRulesManager.isBlacklisted(mob.m_6095_(),id))return 1;
  if(PactWild.managed(mob)){
   int level=Math.max(1,data.m_128451_("rpgleveling_level")),stars=Math.max(0,Math.min(5,data.m_128451_(PactWild.STAR)));
   double growth=(level-1d)*MobConfig.GLOBAL_INTENSITY.get()*rules.multiplierFor(id)*
     MobRulesManager.multiplier(mob.m_6095_(),id)*rules.dimensionIntensity(l.m_46472_().m_135782_());
   return PactWildBalance.rangedMultiplier(level,growth,MobConfig.DAMAGE_PER_LEVEL.get(),stars);
  }
  // Other RPG-levelled hostiles (including modded archers using vanilla arrows):
  // require an actual RPG damage modifier and standard low base arrow damage.
  // Never apply generic damage scaling to a bespoke or already-boosted shot.
  if(projectile instanceof AbstractArrow arrow&&arrow.m_36789_()>4.0)return 1;
  var attack=mob.m_21051_(Attributes.f_22281_);
  var mod=attack==null?null:attack.m_22111_(PactWild.RPG_STAT_IDS[1]);
  return mod!=null&&mod.m_22217_()==AttributeModifier.Operation.MULTIPLY_TOTAL?
    PactWildBalance.rangedFromBonus(mod.m_22218_(),0):1;
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void launch(EntityJoinLevelEvent event){
  if(event.loadedFromDisk()||!(event.getLevel() instanceof ServerLevel l)||!overworld(l)||
   !(event.getEntity() instanceof Projectile shot)||!supported(shot)||!(shot.m_19749_() instanceof Mob owner))return;
  var data=shot.getPersistentData();
  if(data.m_128441_(MARK)||!eligible(owner,l)||!owner.getPersistentData().m_128441_("rpgleveling_level"))return;
  double factor=multiplier(owner,shot,l);
  if(!Double.isFinite(factor)||factor<1)return;
  int stars=PactWild.managed(owner)?Math.max(0,Math.min(5,owner.getPersistentData().m_128451_(PactWild.STAR))):0;
  var mark=new net.minecraft.nbt.CompoundTag();
  mark.m_128362_("owner",owner.m_20148_());mark.m_128347_("factor",factor);mark.m_128405_("stars",stars);
  data.m_128365_(MARK,mark);
 }
 @SubscribeEvent(priority=EventPriority.HIGH)
 public static void hurt(LivingHurtEvent event){
  var target=event.getEntity();
  if(!(target.m_9236_() instanceof ServerLevel l)||!overworld(l)||!MobConfig.ENABLED.get()||event.getAmount()<=0||
    !(event.getSource().m_7640_() instanceof Projectile shot)||shot.m_9236_()!=l||!supported(shot))return;
  var src=event.getSource();
  if(shot instanceof ThrownPotion&&!src.m_276093_(net.minecraft.world.damagesource.DamageTypes.f_268530_)||
    shot instanceof AbstractArrow&&!src.m_276093_(net.minecraft.world.damagesource.DamageTypes.f_268739_)&&
      !src.m_276093_(net.minecraft.world.damagesource.DamageTypes.f_268714_))return;
  var mark=shot.getPersistentData().m_128469_(MARK);
  if(!mark.m_128403_("owner"))return;
  var uuid=mark.m_128342_("owner");
  var cause=event.getSource().m_7639_();
  var current=shot.m_19749_();
  // The persisted launch owner is authoritative, but never boost if the
  // projectile was re-owned, deflected, or is now a player's shot.
  if(cause!=null&&cause!=shot&&(!(cause instanceof Mob m)||!uuid.equals(m.m_20148_())||!eligible(m,l)))return;
  if(current!=null&&(!(current instanceof Mob m)||!uuid.equals(m.m_20148_())||!eligible(m,l)))return;
  var owner=current instanceof Mob m?m:cause instanceof Mob m?m:null;
  if(owner!=null&&(owner==target||owner.m_7307_(target)))return;
  if(PactWild.protectedMob(target)||target.m_19880_().stream().anyMatch(t->t.startsWith("ik_room_"))||
    target instanceof TamableAnimal pet&&pet.m_21824_()||
    target instanceof net.minecraft.world.entity.animal.horse.AbstractHorse horse&&horse.m_30614_()||
    target instanceof net.minecraft.server.level.ServerPlayer p&&(p.m_5833_()||p.m_7500_()||Isekai.val(p,"inside")!=0))return;
  int stars=mark.m_128451_("stars");double factor=mark.m_128459_("factor");
  double damage=PactWildBalance.rangedHit(event.getAmount(),factor,stars);
  if(damage>event.getAmount()&&Double.isFinite(damage))event.setAmount((float)damage);
 }
}
