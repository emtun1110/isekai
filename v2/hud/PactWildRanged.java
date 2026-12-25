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
 enum Kind { ARROW, POTION, FIREBALL, FANG, SPELL_FANG, MAGIC_MISSILE, ICICLE, FIRECRACKER, CORAL_SPEAR, CORAL_BARDICHE, WATCHER_LASER, MUTANT_ARROW }
 static Kind kind(Entity shot){
  var id=ForgeRegistries.ENTITY_TYPES.getKey(shot.m_6095_());
  if(id==null)return null;
  // Exact pinned native classes. Coral projectiles must be classified before
  // AbstractArrow; their contact damage is fixed rather than vanilla arrow math.
  if(shot.getClass()==io.redspace.ironsspellbooks.entity.spells.magic_missile.MagicMissileProjectile.class)return Kind.MAGIC_MISSILE;
  if(shot.getClass()==io.redspace.ironsspellbooks.entity.spells.icicle.IcicleProjectile.class)return Kind.ICICLE;
  if(shot.getClass()==io.redspace.ironsspellbooks.entity.spells.ExtendedFireworkRocket.class)return Kind.FIRECRACKER;
  if(shot.getClass()==com.github.L_Ender.cataclysm.entity.projectile.ThrownCoral_Spear_Entity.class)return Kind.CORAL_SPEAR;
  if(shot.getClass()==com.github.L_Ender.cataclysm.entity.projectile.ThrownCoral_Bardiche_Entity.class)return Kind.CORAL_BARDICHE;
  if(shot.getClass()==com.github.L_Ender.cataclysm.entity.projectile.Laser_Beam_Entity.class)return Kind.WATCHER_LASER;
  if(id.toString().equals("mutantmonsters:mutant_arrow")&&shot instanceof AbstractArrow)return Kind.MUTANT_ARROW;
  if(!id.m_135827_().equals("minecraft"))return null;
  if(shot instanceof AbstractArrow)return Kind.ARROW;
  if(shot instanceof ThrownPotion)return Kind.POTION;
  if(shot.getClass()==SmallFireball.class)return Kind.FIREBALL;
  if(shot.getClass()==EvokerFangs.class)return Kind.FANG;
  if(shot.getClass()==io.redspace.ironsspellbooks.entity.spells.ExtendedEvokerFang.class)return Kind.SPELL_FANG;
  return null;
 }
 static boolean ownerMatches(Kind kind,Mob owner){
  var id=ForgeRegistries.ENTITY_TYPES.getKey(owner.m_6095_());
  if(id==null)return false;
  return switch(kind){
   case ARROW,POTION->true;
   case MUTANT_ARROW->id.toString().equals("mutantmonsters:mutant_skeleton");
   case FIREBALL->id.toString().equals("minecraft:blaze");
   case FANG->id.toString().equals("minecraft:evoker");
   case SPELL_FANG->id.toString().equals("irons_spellbooks:archevoker")||id.toString().equals("irons_spellbooks:necromancer");
   case MAGIC_MISSILE,ICICLE->id.toString().equals("irons_spellbooks:necromancer");
   case FIRECRACKER->id.toString().equals("irons_spellbooks:archevoker");
   case CORAL_SPEAR->id.toString().equals("cataclysm:deepling");
   case CORAL_BARDICHE->id.toString().equals("cataclysm:deepling_brute");
   case WATCHER_LASER->id.toString().equals("cataclysm:the_watcher");
  };
 }
 static boolean sourceMatches(Kind kind,net.minecraft.world.damagesource.DamageSource src){
  return switch(kind){
   case MUTANT_ARROW->src.m_276093_(net.minecraft.resources.ResourceKey.m_135785_(net.minecraft.resources.ResourceKey.<net.minecraft.world.damagesource.DamageType>m_135788_(new net.minecraft.resources.ResourceLocation("minecraft","damage_type")),new net.minecraft.resources.ResourceLocation("mutantmonsters","mutant_arrow")))||src.m_276093_(net.minecraft.world.damagesource.DamageTypes.f_268739_);
   case POTION,FANG->src.m_276093_(net.minecraft.world.damagesource.DamageTypes.f_268530_);
   case ARROW->src.m_276093_(net.minecraft.world.damagesource.DamageTypes.f_268739_)||
    src.m_276093_(net.minecraft.world.damagesource.DamageTypes.f_268714_);
   case FIREBALL->src.m_276093_(net.minecraft.world.damagesource.DamageTypes.f_268684_);
   case SPELL_FANG->src instanceof io.redspace.ironsspellbooks.damage.SpellDamageSource spell&&
    spell.spell()==io.redspace.ironsspellbooks.api.registry.SpellRegistry.FANG_STRIKE_SPELL.get();
   // Both native fang strike and ward explicitly report FANG_STRIKE_SPELL.
   case MAGIC_MISSILE->src instanceof io.redspace.ironsspellbooks.damage.SpellDamageSource spell&&spell.spell()==io.redspace.ironsspellbooks.api.registry.SpellRegistry.MAGIC_MISSILE_SPELL.get();
   case ICICLE->src instanceof io.redspace.ironsspellbooks.damage.SpellDamageSource spell&&spell.spell()==io.redspace.ironsspellbooks.api.registry.SpellRegistry.ICICLE_SPELL.get();
   case FIRECRACKER->src instanceof io.redspace.ironsspellbooks.damage.SpellDamageSource spell&&spell.spell()==io.redspace.ironsspellbooks.api.registry.SpellRegistry.FIRECRACKER_SPELL.get();
   case CORAL_SPEAR,CORAL_BARDICHE->src.m_276093_(net.minecraft.world.damagesource.DamageTypes.f_268714_);
   case WATCHER_LASER->src.m_276093_(com.github.L_Ender.cataclysm.util.CMDamageTypes.LASER);
  };
 }
 static boolean eligible(Mob mob,ServerLevel l){
  return overworld(l)&&mob.m_9236_()==l&&mob instanceof Enemy&&!PactWild.protectedMob(mob)&&
   mob.m_19880_().stream().noneMatch(t->t.startsWith("ik_room_"))&&
   !mob.getPersistentData().m_128471_("rpgleveling_no_scale")&&MobConfig.ENABLED.get();
 }
 static double multiplier(Mob mob,Entity projectile,ServerLevel l){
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
  if(kind(projectile)==Kind.ARROW&&projectile instanceof AbstractArrow arrow&&arrow.m_36789_()>4.0)return 1;
  var attack=mob.m_21051_(Attributes.f_22281_);
  var mod=attack==null?null:attack.m_22111_(PactWild.RPG_STAT_IDS[1]);
  if(mod!=null&&mod.m_22217_()==AttributeModifier.Operation.MULTIPLY_TOTAL)
   return PactWildBalance.rangedFromBonus(mod.m_22218_(),0);
  // Vanilla Evoker has no attack-damage attribute. Only for its fixed six-HP
  // fang contact, use the actual RPG health modifier as proof the RPG scaler
  // has run, then calculate the same RPG level/rules intensity and rarity.
  if(kind(projectile)==Kind.FANG){
   var health=mob.m_21051_(Attributes.f_22276_);
   var scaled=health==null?null:health.m_22111_(PactWild.RPG_STAT_IDS[0]);
   if(scaled!=null&&scaled.m_22217_()==AttributeModifier.Operation.MULTIPLY_TOTAL){
    int level=Math.max(1,data.m_128451_("rpgleveling_level")),rarity=data.m_128451_("rpgleveling_rarity");
    double rarityFactor=rarity==2?MobConfig.LEGENDARY_STAT_MULTIPLIER.get():rarity==1?MobConfig.ELITE_STAT_MULTIPLIER.get():1;
    double growth=(level-1d)*MobConfig.GLOBAL_INTENSITY.get()*rules.multiplierFor(id)*
      MobRulesManager.multiplier(mob.m_6095_(),id)*rules.dimensionIntensity(l.m_46472_().m_135782_())*rarityFactor;
    return PactWildBalance.rangedFromBonus(growth*MobConfig.DAMAGE_PER_LEVEL.get(),0);
   }
  }
  return 1;
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void launch(EntityJoinLevelEvent event){
  if(event.loadedFromDisk()||!(event.getLevel() instanceof ServerLevel l)||!overworld(l)||
   !(event.getEntity() instanceof TraceableEntity tracked)||!(tracked.m_19749_() instanceof Mob owner))return;
  var shot=event.getEntity();var kind=kind(shot);
  if(kind==null||!ownerMatches(kind,owner))return;
  var data=shot.getPersistentData();
  if(data.m_128441_(MARK)||!eligible(owner,l)||!owner.getPersistentData().m_128441_("rpgleveling_level"))return;
  double factor=multiplier(owner,shot,l);
  if(!Double.isFinite(factor)||factor<1)return;
  int stars=PactWild.managed(owner)?Math.max(0,Math.min(5,owner.getPersistentData().m_128451_(PactWild.STAR))):0;
  var mark=new net.minecraft.nbt.CompoundTag();
  mark.m_128362_("owner",owner.m_20148_());mark.m_128347_("factor",factor);mark.m_128405_("stars",stars);mark.m_128359_("kind",kind.name());
  if(kind==Kind.SPELL_FANG||kind.ordinal()>Kind.SPELL_FANG.ordinal())mark.m_128359_("ownerType",ForgeRegistries.ENTITY_TYPES.getKey(owner.m_6095_()).toString());
  data.m_128365_(MARK,mark);
 }
 @SubscribeEvent(priority=EventPriority.HIGH)
 public static void hurt(LivingHurtEvent event){
  var target=event.getEntity();
  if(!(target.m_9236_() instanceof ServerLevel l)||!overworld(l)||!MobConfig.ENABLED.get()||event.getAmount()<=0||
    !(event.getSource().m_7640_() instanceof TraceableEntity tracked))return;
  var src=event.getSource();var shot=src.m_7640_();var kind=kind(shot);
  if(shot.m_9236_()!=l||kind==null||!sourceMatches(kind,src))return;
  var mark=shot.getPersistentData().m_128469_(MARK);
  if(!mark.m_128403_("owner"))return;
  // Old arrow/potion snapshots lacked a kind tag. For newly supported sources
  // require it, so a reloaded subclass whose native entity type changed cannot
  // inherit the wrong spell multiplier.
  if(mark.m_128441_("kind")?!mark.m_128461_("kind").equals(kind.name()):kind!=Kind.ARROW&&kind!=Kind.POTION)return;
  var uuid=mark.m_128342_("owner");
  var cause=event.getSource().m_7639_();
  var current=tracked.m_19749_();
  // The persisted launch owner is authoritative, but never boost if the
  // projectile was re-owned, deflected, or is now a player's shot.
  if(cause!=null&&cause!=shot&&(!(cause instanceof Mob m)||!uuid.equals(m.m_20148_())||!eligible(m,l)||!ownerMatches(kind,m)))return;
  if(current!=null&&(!(current instanceof Mob m)||!uuid.equals(m.m_20148_())||!eligible(m,l)||!ownerMatches(kind,m)))return;
  var owner=current instanceof Mob m?m:cause instanceof Mob m?m:null;
  if(owner!=null&&(owner==target||owner.m_7307_(target)))return;
  if(mark.m_128441_("ownerType")&&owner!=null){
   var ownerType=ForgeRegistries.ENTITY_TYPES.getKey(owner.m_6095_());
   if(ownerType==null||!mark.m_128461_("ownerType").equals(ownerType.toString()))return;
  }
  if(PactWild.protectedMob(target)||target.m_19880_().stream().anyMatch(t->t.startsWith("ik_room_"))||
    target instanceof TamableAnimal pet&&pet.m_21824_()||
    target instanceof net.minecraft.world.entity.animal.horse.AbstractHorse horse&&horse.m_30614_()||
    target instanceof net.minecraft.server.level.ServerPlayer p&&(p.m_5833_()||p.m_7500_()||Isekai.val(p,"inside")!=0))return;
  int stars=mark.m_128451_("stars");double factor=mark.m_128459_("factor");
  double damage=PactWildBalance.rangedHit(event.getAmount(),factor,stars);
  if(damage>event.getAmount()&&Double.isFinite(damage))event.setAmount((float)damage);
 }
}
