package vn.isekai;

import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityMobGriefingEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

/** Optional namespace integration; no hard dependency on mutant classes. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactMutants {
 static final String NS="mutantmonsters",TOWER="ik_mutant_tower";
 static final List<String> TYPES=List.of("mutant_zombie","mutant_skeleton","mutant_creeper","mutant_enderman");
 static ResourceLocation id(Entity e){return ForgeRegistries.ENTITY_TYPES.getKey(e.m_6095_());}
 static boolean nativeEntity(Entity e){var id=id(e);return id!=null&&NS.equals(id.m_135827_());}
 static boolean hostile(Entity e){var id=id(e);return e instanceof Mob&&id!=null&&NS.equals(id.m_135827_())&&TYPES.contains(id.m_135815_());}
 static String name(Entity e){var id=id(e);if(id==null)return "Đột biến";return switch(id.m_135815_()){case "mutant_zombie"->"Zombie đột biến";case "mutant_creeper"->"Creeper đột biến";case "mutant_skeleton"->"Skeleton đột biến";case "mutant_enderman"->"Enderman đột biến";default->"Đột biến";};}
 public static boolean towerElite(Entity e){return hostile(e)&&e.m_19880_().contains(TOWER)&&e.m_19880_().contains("ik_foe")&&e.m_19880_().contains("ik_elite")&&!e.m_9236_().m_5776_()&&e.m_9236_() instanceof ServerLevel l&&Isekai.dim(l).equals("isekai:tower");}
 // Native mutant spawn replacement does not always call vanilla FinalizeSpawn.
 // Mark a fresh eligible hostile at the start of join, ahead of RPG/Champions.
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void join(EntityJoinLevelEvent event){
  if(!(event.getLevel() instanceof ServerLevel l)||!nativeEntity(event.getEntity()))return;
  var e=event.getEntity();
  if(Isekai.dim(l).equals("isekai:tower")){
   // No native clone/minion/loose-part loot or orphaned hostile in tower.
   // Projectiles/visual attacks remain native, but child mobs and item-like
   // mutant parts are not separately rewardable tower foes.
   if(e instanceof Mob&&!towerElite(e)||Set.of("body_part","creeper_minion_egg","endersoul_fragment").contains(id(e).m_135815_()))event.setCanceled(true);
   return;
  }
  if(l==l.m_7654_().m_129783_()&&!event.loadedFromDisk()&&hostile(e)&&PactWild.enabled())PactWild.prepare(l,(Mob)e);
 }
 static String pick(java.math.BigInteger floor,int phase){
  if(floor.compareTo(java.math.BigInteger.valueOf(100))<0)return null;
  int cycle=floor.divide(java.math.BigInteger.valueOf(5)).mod(java.math.BigInteger.valueOf(16)).intValue();
  if(Math.floorMod(cycle+phase,4)!=0)return null;
  return TYPES.get(Math.floorMod(cycle/4+phase/4,TYPES.size()));
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void natural(MobSpawnEvent.FinalizeSpawn event){
  if(event.getSpawnType()!=MobSpawnType.NATURAL||!hostile(event.getEntity())||!(event.getEntity().m_9236_() instanceof ServerLevel l)||l!=l.m_7654_().m_129783_())return;
  var m=event.getEntity();
  double distance=PactWild.distance(l,m.m_20185_(),m.m_20189_());
  if(distance<300||PactWild.reference(l,m)<10||PactWild.nearby(m,64).stream().anyMatch(x->x!=m&&hostile(x)))event.setSpawnCancelled(true);
 }
 static int summon(ServerLevel l,Isekai.Room r,String command,boolean boss,boolean elite,int slot){
  if(boss||!elite||slot!=0||!Isekai.dim(l).equals("isekai:tower"))return 0;
  String species=pick(r.plan.depth,r.phase);
  if(species==null)return 0;
  ResourceLocation id=new ResourceLocation(NS,species);
  if(!ForgeRegistries.ENTITY_TYPES.containsKey(id)||!command.startsWith("summon minecraft:"))return 0;
  int pos=command.indexOf(' ',7);if(pos<0||!command.endsWith("}"))return 0;
  String repl="summon "+id+command.substring(pos);
  int hand=repl.indexOf(",HandItems:");if(hand>=0)repl=repl.substring(0,hand)+"}";
  // Keep original tower's actual health, armor and damage, loot routing and
  // floor label. Drop chance zero prevents an independent mod loot farm.
  repl=repl.replace("ForgeData:{rpgleveling_no_scale:1b}","ForgeData:{rpgleveling_no_scale:1b,rpgleveling_level:"+Math.max(10,r.plan.n)+",ikWildStars:0}")
           .replace(",\"ik_elite\"]",",\"ik_elite\",\""+TOWER+"\"]");
  if(!repl.contains(TOWER))return 0;
  return Isekai.at(l,r,repl.substring(0,repl.length()-1)+",DeathLootTable:\"minecraft:empty\",ArmorDropChances:[0f,0f,0f,0f],HandDropChances:[0f,0f]}");
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void grief(EntityMobGriefingEvent event){if(nativeEntity(event.getEntity()))event.setResult(Event.Result.DENY);}
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void explosion(ExplosionEvent.Detonate event){
  var cause=event.getExplosion().m_252906_();
  if(cause!=null&&nativeEntity(cause))event.getAffectedBlocks().clear();
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void loot(LivingDropsEvent event){if(towerElite(event.getEntity()))event.getDrops().clear();}
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void xp(LivingExperienceDropEvent event){if(towerElite(event.getEntity()))event.setDroppedExperience(0);}
}
