package vn.isekai;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.ChatFormatting;
import com.rpgleveling.config.MobConfig;
import com.rpgleveling.config.ScalingRules;
import com.rpgleveling.data.MobRulesManager;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import com.rpgleveling.player.*;
import com.rpgleveling.network.NetworkHandler;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactWild {
 static final String STAR="ikWildStars", PAID="ikWildPaid", EXTRA="ikWildUntil";
 static final String LEVEL_FINAL="ikWildLevelV2", STATS_LEVEL="ikWildStatsV2", LEVEL_ONLY="ikWildLevelOnlyV3", TARGET_LEVEL="ikWildTargetLevelV3", WARNED="ikWildWarnedV3";
 static final String CREDIT="ikWildContributionV1";
 static final int CREDIT_LIMIT=256;
 static final Set<String> TYPES=Set.of("zombie","skeleton","spider","husk","stray","drowned","witch","pillager","vindicator");
 static final double[] BONUS={1,1.15,1.35,1.6,2,2.5};
 static final class Contributions extends HashMap<UUID,Double>{
  final Set<UUID> attackers=new HashSet<>();
  void hit(UUID id,double amount){
   if(amount<=0||!Double.isFinite(amount))return;
   attackers.add(id);
   merge(id,amount,Double::sum);
  }
  void heal(UUID healer,UUID target,double amount){
   if(!healer.equals(target)&&attackers.contains(target)&&amount>0&&Double.isFinite(amount))
    merge(healer,amount*.5,Double::sum);
  }
  // Entity saves are authoritative between chunk unloads and normal restarts.
  // Keep the existing in-memory map as a cache; persist attack/support roles
  // separately so support credit alone never qualifies another healer.
  static Contributions load(LivingEntity mob){
   var weights=new Contributions();
   for(var tag:mob.getPersistentData().m_128437_(CREDIT,10)){
    if(weights.size()>=CREDIT_LIMIT)break;
    if(!(tag instanceof CompoundTag entry)||!entry.m_128403_("player"))continue;
    var id=entry.m_128342_("player");double amount=entry.m_128459_("weight");
    if(!(amount>0)||!Double.isFinite(amount)||weights.containsKey(id))continue;
    weights.put(id,amount);
    if(entry.m_128471_("attacker"))weights.attackers.add(id);
   }
   return weights;
  }
  void save(LivingEntity mob){
   var list=new net.minecraft.nbt.ListTag();
   var ids=new ArrayList<>(keySet());
   ids.removeIf(id->!(get(id)>0)||!Double.isFinite(get(id)));
   if(ids.size()>CREDIT_LIMIT){
    // The active combat cache keeps every share. Only an unusually long
    // historical save is bounded; retain the strongest contributions.
    ids.sort(Comparator.<UUID>comparingDouble(this::get).reversed().thenComparing(Comparator.naturalOrder()));
    ids.subList(CREDIT_LIMIT,ids.size()).clear();
   }
   Collections.sort(ids);
   for(var id:ids){
    double amount=get(id);
    var entry=new CompoundTag();
    entry.m_128362_("player",id);entry.m_128347_("weight",amount);
    entry.m_128379_("attacker",attackers.contains(id));list.add(entry);
   }
   var data=mob.getPersistentData();
   if(list.isEmpty())data.m_128473_(CREDIT);else data.m_128365_(CREDIT,list);
  }
 }
 static final Map<LivingEntity,Contributions> hits=new WeakHashMap<>();
 static final Map<Source,Farm> farms=new HashMap<>();
 record Source(UUID player,String type,int x,int z){}
 record Farm(long tick,int count){}
 static int repeat(Source key,long now){
  var old=farms.get(key);
  int count=old!=null&&now>=old.tick&&now-old.tick<1200?old.count+1:1;
  farms.put(key,new Farm(now,count));
  return count;
 }
 static double penalty(int count){return count<=10?1:count<=25?.7:.4;}
 static int reward(double base,double perLevel,int level,int stars,double species,double penalty){
  return xp((base+perLevel*level)*species,perLevel>0?0:level,stars,0,penalty);
 }
 static boolean enabled(){return net.minecraftforge.fml.ModList.get().isLoaded("champions");}
 static int rank(int n){
  if(n<0||n>=100000)throw new IllegalArgumentException();
  return n<95000?0:n<98000?1:n<99250?2:n<99750?3:n<99950?4:5;
 }
 static int xp(double base,int level,int stars,int floor,double repeat){
  return (int)Math.min(Integer.MAX_VALUE,Math.max(0L,Math.round(base*(1+Math.min(0.5,level/500.0))*BONUS[stars]*(1+floor/5000.0)*repeat)));
 }
 static int median(int[] levels,int low,int high,int percent){
  if(levels.length==0)return low;
  Arrays.sort(levels);
  int n=levels.length;
  double middle=(levels[n/2]+levels[(n-1)/2])/2.0;
  return Math.min(high,Math.max(low,(int)Math.round(middle*percent/100)));
 }
 static int playerLevel(ServerPlayer p){
  return p.getCapability(PlayerLevelProvider.PLAYER_LEVEL).resolve().map(PlayerLevelData::getLevel).orElse(0);
 }
 // Natural spawns can occur up to 128 blocks away; use the closest real
 // adventurer, not the median of unrelated beginners and veterans.
 static int reference(ServerLevel l,Mob m){
  return reference(m,l.m_6907_());
 }
 static int reference(Mob m,java.util.Collection<ServerPlayer> players){
  double nearest=160d*160;int result=0;
  for(var p:players){
   if(p.m_5833_()||p.m_7500_()||!p.m_6084_())continue;
   double d=p.m_20280_(m);int lv=playerLevel(p)>0?PactTowerXp.playerLevel(p):0;
   if(lv>0&&d<=nearest){nearest=d;result=lv;}
  }
  return result;
 }
 static int encounterRoll(Mob m){return Math.floorMod(m.m_20148_().hashCode(),100000);}
 static boolean resolvePending(Mob m,double dist,int reference){
  var data=m.getPersistentData();
  if(data.m_128471_(LEVEL_FINAL)||reference<=0)return false;
  int before=data.m_128451_("rpgleveling_level");
  int level=PactWildBalance.migrate(before,PactWildBalance.level(reference,dist,encounterRoll(m)));
  setRandomLevel(m,level);
  data.m_128379_(LEVEL_FINAL,true);
  return level!=before;
 }
 static ItemStack prize(int tier){
  if(tier<1||tier>5)throw new IllegalArgumentException("tier");
  String[] names={"","Mảnh cường hóa","Nguyên liệu tinh anh","Túi tinh thạch","Rương hiếm","Rương tinh anh"};
  var item=new ItemStack(Economy.item(tier==1?"minecraft:iron_nugget":tier==2?"minecraft:gold_ingot":tier==3?"minecraft:barrel":"minecraft:chest"),tier==2?3:1);
  item.m_41714_(Component.m_237113_(names[tier]));
  if(tier>=3){
   var block=new CompoundTag();
   var contents=new net.minecraft.nbt.ListTag();
   String[] ids={"amethyst_shard","emerald","diamond","golden_helmet"};
   for(int slot=0;slot<(tier==5?4:tier-2);slot++){
    var gift=new ItemStack(Economy.item("minecraft:"+ids[slot]),slot==0?8:slot==1?3:1);
    if(slot==3)gift.m_41714_(Component.m_237113_("§6Vương miện Ngũ Tinh"));
    var tag=gift.m_41739_(new CompoundTag());tag.m_128344_("Slot",(byte)slot);contents.add(tag);
   }
   block.m_128365_("Items",contents);item.m_41784_().m_128365_("BlockEntityTag",block);
  }
  return item;
 }
 public static boolean skipRpg(Entity m){
  return PactTowerXp.actor(m)||balancedXp(m)||(enabled()&&m.m_19880_().contains("ik_summon"));
 }
 static boolean protectedMob(Entity m){
  var t=m.m_19880_();
  return t.contains("ik_chief")||t.contains("ik_foe")||t.contains("ik_boss")||t.contains("scripted")
    ||t.contains("ally6")||t.contains("pact6")||t.contains("ik_pet")||t.contains("ik_npc")||t.contains("ik_summon");
 }
 public static boolean managed(Entity m){
  return m.getPersistentData().m_128441_(STAR)&&!protectedMob(m);
 }
 // XP eligibility is deliberately broader than the spawn/stat manager. Never
 // alter unmanaged monsters' stats, appearance or drops just to balance XP.
 static boolean balancedXp(Entity m){
  if(!(m instanceof Mob)||m.m_9236_() instanceof ServerLevel l&&Isekai.dim(l).equals("isekai:tower"))return false;
  if(managed(m))return true;
  if(!(m instanceof Enemy||PactMutants.hostile(m))||protectedMob(m))return false;
  var d=m.getPersistentData();
  return d.m_128451_("rpgleveling_level")>0&&!d.m_128471_("rpgleveling_no_scale")&&
      m.m_19880_().stream().noneMatch(t->t.startsWith("ik_room_"));
 }
 static double xpBaseSpecies(Mob m){
  var id=ForgeRegistries.ENTITY_TYPES.getKey(m.m_6095_());
  return PactMobXp.species(id==null?"":id.toString(),base(m,Attributes.f_22276_,20),base(m,Attributes.f_22281_,3));
 }
 static int xpChampionTier(Mob m,int stars){
  if(stars!=0||!enabled())return 0;
  return top.theillusivec4.champions.common.capability.ChampionCapability.getCapability(m)
      .map(c->c.getServer().getRank().map(r->r.getTier()).orElse(0)).orElse(0);
 }
 static double xpSpecies(Mob m,int stars){return xpBaseSpecies(m)*PactMobXp.champion(xpChampionTier(m,stars));}
 static int xpBoostPool(Mob m,int stars,int base){
  double species=xpBaseSpecies(m);
  boolean elite=stars>0||xpChampionTier(m,stars)>0;
  return PactMobXp.boostPool(base,species,elite,species>=6||m.m_19880_().contains(PactWildEvents.BOSS),
      elite||m.getPersistentData().m_128451_("rpgleveling_rarity")>0);
 }
 static void grantKillXp(ServerPlayer p,int amount){
  if(amount<=0)return;
  p.getCapability(PlayerLevelProvider.PLAYER_LEVEL).ifPresent(data->{
   if(data.getLevel()>=500)Isekai.xp(p,amount);
   else{
    int carry=PactMobXp.overflowAtCap(data.getLevel(),data.getXp(),amount,PlayerLevelData::xpForNextLevel);
    boolean changed=data.addXp(amount-carry);
    // At a fractional floating-point boundary the smaller first chunk can
    // leave the character a tiny fraction short. Spend the remaining XP in
    // bounded curve-sized chunks before handing the rest to Ascension.
    while(carry>0&&data.getLevel()<500){
     int step=(int)Math.min(carry,Math.max(1,Math.ceil(PlayerLevelData.xpForNextLevel(data.getLevel())-data.getXp())));
     changed|=data.addXp(step);carry-=step;
    }
    if(changed)StatModifiers.applyAll(p,data);
    if(data.getLevel()>=500)Isekai.xp(p,carry);
    else NetworkHandler.sync(p);
   }
   NetworkHandler.sendXpPopup(p,amount);
  });
 }
 static double distance(ServerLevel l,double x,double z){
  var s=l.m_220360_();return Math.hypot(x-s.m_123341_(),z-s.m_123343_());
 }
 static List<Mob> nearby(Mob m,int radius){
  return m.m_9236_().m_6443_(Mob.class,m.m_20191_().m_82400_(radius),x->x instanceof Enemy&&x.m_6084_()&&x.m_20280_(m)<=radius*radius);
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void natural(MobSpawnEvent.FinalizeSpawn e){
  if((e.getSpawnType()!=MobSpawnType.NATURAL&&e.getSpawnType()!=MobSpawnType.TRIGGERED)||!enabled()||!(e.getEntity().m_9236_() instanceof ServerLevel l)
     ||l!=l.m_7654_().m_129783_())return;
  prepare(l,e.getEntity());
 }
 static void prepare(ServerLevel l,Mob m){
  var id=ForgeRegistries.ENTITY_TYPES.getKey(m.m_6095_());
  var d=m.getPersistentData();
  boolean original=id!=null&&(id.m_135827_().equals("minecraft")&&TYPES.contains(id.m_135815_())||PactMutants.hostile(m));
  if(id==null||!(original||m instanceof Enemy)||protectedMob(m)||d.m_128471_("rpgleveling_no_scale")
     ||d.m_128441_("rpgleveling_level")||d.m_128441_("ChampionsData")||m.m_8077_()
     ||!MobConfig.ENABLED.get()||ScalingRules.get().isBlacklisted(id)||MobRulesManager.isBlacklisted(m.m_6095_(),id))return;
  var rng=ThreadLocalRandom.current();
  double dist=distance(l,m.m_20185_(),m.m_20189_());
  int ref=reference(l,m);
  int level=PactWildBalance.level(ref,dist,encounterRoll(m));
  int stars=!original||dist<256?0:rank(rng.nextInt(100000));
  if(stars>0&&nearby(m,64).stream().filter(x->x.getPersistentData().m_128451_(STAR)>0).count()>=2)stars=0;
  if(original){d.m_128405_("rpgleveling_level",level);d.m_128405_(STAR,stars);}
  else{
   // Let native MobScaler select rarity, affixes and their own modifiers
   // at EntityJoin before we replace just the level-based growth.
   d.m_128379_(LEVEL_ONLY,true);d.m_128405_(TARGET_LEVEL,level);
  }
  d.m_128379_(LEVEL_FINAL,ref>0);
  // Star ratings are owned by ISEKAI and never passed to Champions.
 }
 // The new spawn path owns level and tier before MobScaler runs. Restore just
 // the level modifier and label parts of that scaler, without rerolling rarity or XP.
 static final UUID[] RPG_STAT_IDS={
  UUID.fromString("8f7a2b34-0d11-4e2a-9b3c-aa0102030401"),
  UUID.fromString("8f7a2b34-0d11-4e2a-9b3c-aa0102030402"),
  UUID.fromString("8f7a2b34-0d11-4e2a-9b3c-aa0102030403"),
  UUID.fromString("8f7a2b34-0d11-4e2a-9b3c-aa0102030404")};
 static void label(LivingEntity mob,String level,int stars,ChatFormatting color){
  label(mob,level,stars,color,ChatFormatting.GOLD);
 }
 static void label(LivingEntity mob,String level,int stars,ChatFormatting color,ChatFormatting starColor){
  String head="[Lv."+level+"] ";
  String prefix=head+(stars>0?"★".repeat(stars)+" ":"");
  Component old=mob.m_7755_();
  if(old.getString().startsWith(prefix))return;
  if(old.getString().matches("(?s)^\\[Lv\\.\\d+\\] .*")){
   old=Component.m_237113_(old.getString().replaceFirst("^\\[Lv\\.\\d+\\] (?:★+ )?",""));
  }
  var text=Component.m_237113_(head).m_130940_(color);
  if(stars>0)text.m_7220_(Component.m_237113_("★".repeat(stars)+" ").m_130940_(starColor));
  text.m_7220_(old);
  mob.m_6593_(text);
 }
 // Vanilla builds a different mob instance, copies only its visible name and
 // equipment, and then joins it to the world. Preserve the authoritative wild
 // state BEFORE the destination runs its RPG/Champion EntityJoinLevel events.
 // The three native environmental conversions are deliberately allowlisted.
 // Native slime children have fresh RPG level, rarity and affixes. The
 // inherited name prevents MobScaler from writing those values. Only clear an
 // exact structured name the bundled scaler could have generated from parent
 // metadata; a custom literal even with the same displayed text is untouched.
 public static Component slimeSplitName(Slime parent,Component name){
  if(name==null||!(parent.m_9236_() instanceof ServerLevel l)||l!=l.m_7654_().m_129783_()||
     !new net.minecraft.resources.ResourceLocation("minecraft:slime").equals(ForgeRegistries.ENTITY_TYPES.getKey(parent.m_6095_()))||protectedMob(parent)||managed(parent)||
     parent.getPersistentData().m_128471_("rpgleveling_no_scale")||
     parent.m_19880_().stream().anyMatch(t->t.startsWith("ik_room_"))||
     !MobConfig.ENABLED.get())return name;
  int level=parent.getPersistentData().m_128451_("rpgleveling_level");
  Component expected=nativeGeneratedName(parent,level);
  return expected!=null&&expected.equals(name)?null:name;
 }
 static Component nativeGeneratedName(Mob mob,int level){
  var d=mob.getPersistentData();int rarity=d.m_128451_("rpgleveling_rarity");
  if(level<1||rarity<0||rarity>2)return null;
  var expected=Component.m_237113_("[Lv."+level+"] ").m_130940_(ScalingRules.get().colorForLevel(level));
  if(rarity>0)expected.m_7220_(Component.m_237113_(rarity==1?"★ ":"★★ ").m_130940_(rarity==1?ChatFormatting.GOLD:ChatFormatting.LIGHT_PURPLE));
  String affixes=d.m_128461_("rpgleveling_affixes");
  if(!affixes.isEmpty()){
   if(rarity==0)return null;
   for(String affix:affixes.split(",",-1)){
    if(!com.rpgleveling.mob.AffixManager.ALL_AFFIXES.contains(affix))return null;
    expected.m_7220_(Component.m_237115_("affix.rpgleveling."+affix).m_130940_(rarity==2?ChatFormatting.LIGHT_PURPLE:ChatFormatting.GOLD));
    expected.m_130946_(" ");
   }
  }
  expected.m_7220_(mob.m_6095_().m_20676_());
  return expected;
 }
 static void setRandomLevel(Mob m,int level){
  var data=m.getPersistentData();
  if(data.m_128471_(LEVEL_ONLY)){
   // Preserve translatable rarity/affix and species components. In particular
   // the existing exact slime-name cleanup must still recognize native names.
   Component old=nativeGeneratedName(m,data.m_128451_("rpgleveling_level"));
   if(old!=null&&old.equals(m.m_7770_()))m.m_6593_(nativeGeneratedName(m,level));
  }
  data.m_128405_("rpgleveling_level",level);
 }

 static boolean nativePair(Mob old,Mob next){
  var before=ForgeRegistries.ENTITY_TYPES.getKey(old.m_6095_());
  var after=ForgeRegistries.ENTITY_TYPES.getKey(next.m_6095_());
  if(before==null||after==null||!before.m_135827_().equals("minecraft")||!after.m_135827_().equals("minecraft"))return false;
  String a=before.m_135815_(),b=after.m_135815_();
  return a.equals("zombie")&&b.equals("drowned")||a.equals("husk")&&b.equals("zombie")||a.equals("skeleton")&&b.equals("stray");
 }
 static boolean conversionAllowed(ServerLevel l,Mob old,Mob next){
  return enabled()&&l==l.m_7654_().m_129783_()&&old.m_9236_()==l&&next.m_9236_()==l&&nativePair(old,next)&&
   !protectedMob(old)&&!protectedMob(next)&&
   old.m_19880_().stream().noneMatch(t->t.startsWith("ik_room_"))&&
   next.m_19880_().stream().noneMatch(t->t.startsWith("ik_room_"))&&
   !old.getPersistentData().m_128471_("rpgleveling_no_scale")&&
   !next.getPersistentData().m_128471_("rpgleveling_no_scale");
 }
 static void conversionName(Mob old,Mob next,boolean managed){
  var oldName=old.m_7770_();
  if(oldName==null)return;
  String text=oldName.getString();
  // Clear only generated default-species names. Named event mobs and explicit
  // player custom names are retained. Unmanaged RPG conversions keep their
  // native reroll policy but must allow their fresh generated label.
  String species=old.m_6095_().m_20676_().getString();
  if(managed){
   String tail=text.replaceFirst("^\\[Lv\\.\\d+\\] (?:★+ )?","");
   if(tail.equals(species)&&!tail.equals(text))next.m_6593_(null);
  }else if(old.getPersistentData().m_128441_("rpgleveling_level")&&
    text.startsWith("[Lv.")&&text.endsWith(" "+species))next.m_6593_(null);
 }
 static void inheritChampion(Mob old,Mob next,int level,int stars){
  // The destination has a fresh capability. Pin its already-decided outcome
  // BEFORE joining: no new roll and, for a star mob, no affixes/growth.
  top.theillusivec4.champions.common.capability.ChampionCapability.getCapability(next).ifPresent(c->{
   var target=c.getServer();
   target.setRank(top.theillusivec4.champions.common.rank.RankManager.getEmptyRank());
   target.setAffixes(List.of());
   if(stars!=0||level<10||!top.theillusivec4.champions.common.util.ChampionHelper.isValidChampionEntity(next))return;
   top.theillusivec4.champions.common.capability.ChampionCapability.getCapability(old).ifPresent(source->{
    var state=source.getServer();
    var rank=state.getRank().orElse(top.theillusivec4.champions.common.rank.RankManager.getEmptyRank());
    if(rank.getTier()<=0)return;
    target.setRank(rank);
    target.setAffixes(List.copyOf(state.getAffixes()));
    top.theillusivec4.champions.common.util.ChampionBuilder.applyGrowth(c,rank.getGrowthFactor());
    // Normal Champion join runs affix onSpawn once and refreshes rank effects.
    // Preserve each affix's own persistent state without copying third-party NBT.
    for(var affix:state.getAffixes()){
     var key=affix.getIdentifier().toString();
     var value=state.getData(key);if(value!=null)target.setData(key,value.m_6426_());
    }
   });
  });
 }
 static float healthFraction(Mob old){
  return old.m_21233_()>0?Math.max(0,Math.min(1,old.m_21223_()/old.m_21233_())):1;
 }
 static void applyFraction(Mob next,float fraction){
  next.m_21153_(next.m_21233_()*fraction);
 }
 public static boolean conversionSpawn(Mob old,net.minecraft.world.level.Level level,Entity result){
  if(!(level instanceof ServerLevel l)||!(result instanceof Mob next)||!conversionAllowed(l,old,next))
   return level.m_7967_(result);
  var source=old.getPersistentData();
  boolean inherit=managed(old)&&source.m_128441_("rpgleveling_level");
  conversionName(old,next,inherit);
  if(!inherit)return level.m_7967_(result);
  int lv=Math.max(1,source.m_128451_("rpgleveling_level")),stars=Math.max(0,Math.min(5,source.m_128451_(STAR)));
  var data=next.getPersistentData();
  data.m_128405_("rpgleveling_level",lv);data.m_128405_(STAR,stars);
  data.m_128379_(LEVEL_FINAL,source.m_128471_(LEVEL_FINAL));
  data.m_128473_(STATS_LEVEL); // recalculate stable RPG UUIDs for the new species
  if(source.m_128441_(PAID))data.m_128379_(PAID,source.m_128471_(PAID));
  if(source.m_128471_(TreasureDrops.NATURAL))data.m_128379_(TreasureDrops.NATURAL,true);
  if(source.m_128471_(TreasureDrops.ROLLED))data.m_128379_(TreasureDrops.ROLLED,true);
  if(source.m_128441_(EXTRA))data.m_128356_(EXTRA,source.m_128454_(EXTRA));
  if(source.m_128403_(PactWorldDirector.EVENT))data.m_128362_(PactWorldDirector.EVENT,source.m_128342_(PactWorldDirector.EVENT));
  if(source.m_128441_(PactWorldDirector.DIFFICULTY))data.m_128405_(PactWorldDirector.DIFFICULTY,source.m_128451_(PactWorldDirector.DIFFICULTY));
  if(source.m_128441_(CREDIT))data.m_128365_(CREDIT,source.m_128437_(CREDIT,10).m_6426_());
  if(old.m_19880_().contains(PactWildEvents.BOSS))next.m_19880_().add(PactWildEvents.BOSS);
  float fraction=healthFraction(old);
  inheritChampion(old,next,lv,stars);
  boolean added=level.m_7967_(result);
  if(added){
   applyFraction(next,fraction);
   var contribution=hits.remove(old);
   if(contribution!=null){hits.put(next,contribution);contribution.save(next);}
  }
  return added;
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void converted(LivingConversionEvent.Post e){
  // Zombie conversion does native spawn-bonus initialization AFTER adding the
  // entity; preserve the same remaining-health ratio once those bonuses settle.
  // Skeleton's conversion lacks this Forge post hook, but the join wrapper
  // above has already applied its ratio. No state is transferred twice.
  if(e.getEntity() instanceof Mob old&&e.getOutcome() instanceof Mob next&&
    old.m_9236_() instanceof ServerLevel l&&conversionAllowed(l,old,next)&&managed(old)&&managed(next))
   applyFraction(next,healthFraction(old));
 }
 static double cap(Attribute attribute,double fallback){
  return attribute instanceof RangedAttribute ranged?ranged.m_147362_():fallback;
 }
 static double base(Mob mob,Attribute attribute,double fallback){
  var instance=mob.m_21051_(attribute);
  return instance==null?fallback:instance.m_22115_();
 }
 static void modifier(Mob mob,Attribute attribute,int i,String key,double amount,AttributeModifier.Operation operation){
  var instance=mob.m_21204_().m_22146_(attribute);
  if(instance==null||!Double.isFinite(amount))return;
  instance.m_22120_(RPG_STAT_IDS[i]);
  if(amount==0)return;
  instance.m_22125_(new AttributeModifier(RPG_STAT_IDS[i],"rpgleveling:mob_"+key,amount,operation));
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void repairLevel(EntityJoinLevelEvent event){
  if(!(event.getLevel() instanceof ServerLevel l)||!(event.getEntity() instanceof Mob mob))return;
  var data=mob.getPersistentData();
  if((balancedXp(mob)||PactTowerXp.actor(mob))&&data.m_128441_(CREDIT)&&!data.m_128471_(PAID))hits.computeIfAbsent(mob,Contributions::load);
  if(protectedMob(mob)||!managed(mob)&&!data.m_128471_(LEVEL_ONLY))return;
  if(l!=l.m_7654_().m_129783_()||data.m_128471_("rpgleveling_no_scale"))return;
  if(data.m_128471_(LEVEL_ONLY)&&data.m_128441_(TARGET_LEVEL)){
   setRandomLevel(mob,Math.max(1,data.m_128451_(TARGET_LEVEL)));
   data.m_128473_(TARGET_LEVEL);
  }
  if(!data.m_128441_("rpgleveling_level"))return;
  resolvePending(mob,distance(l,mob.m_20185_(),mob.m_20189_()),reference(l,mob));
  scale(l,mob);
 }
 @SubscribeEvent public static void pending(LivingEvent.LivingTickEvent event){
  if(!(event.getEntity() instanceof Mob mob)||mob.f_19797_%20!=0||
     !(mob.m_9236_() instanceof ServerLevel l)||l!=l.m_7654_().m_129783_()||protectedMob(mob))return;
  var data=mob.getPersistentData();
  if(!managed(mob)&&!data.m_128471_(LEVEL_ONLY))return;
  if(!data.m_128441_("rpgleveling_level")||data.m_128471_("rpgleveling_no_scale"))return;
  if(!data.m_128471_(LEVEL_FINAL)&&resolvePending(mob,distance(l,mob.m_20185_(),mob.m_20189_()),reference(l,mob)))scale(l,mob);
  int lv=data.m_128451_("rpgleveling_level");
  if(lv>=1000&&!data.m_128471_(WARNED)){
   for(var p:l.m_6907_())if(p.m_6084_()&&!p.m_5833_()&&!p.m_7500_()&&p.m_20280_(mob)<=32*32
       &&(long)lv-PactTowerXp.playerLevel(p)>500){
    p.m_5661_(Component.m_237113_("§cCảnh báo: quái Lv."+lv+" cực mạnh ở gần!"),true);
    data.m_128379_(WARNED,true);
   }
  }
 }
 // Reapply only when the schema/level changes. Stable UUIDs replace V1
 // modifiers; other mods, health ratio and the saved reward state are untouched.
 static void scale(ServerLevel l,Mob mob){
  var data=mob.getPersistentData();
  int level=Math.max(1,data.m_128451_("rpgleveling_level"));
  int stars=Math.max(0,Math.min(5,data.m_128451_(STAR)));
  var rules=ScalingRules.get();
  int nativeRarity=data.m_128471_(LEVEL_ONLY)?Math.max(0,Math.min(2,data.m_128451_("rpgleveling_rarity"))):0;
  if(MobConfig.SHOW_LEVEL_IN_NAME.get())label(mob,Integer.toString(level),nativeRarity>0?nativeRarity:stars,rules.colorForLevel(level),
       nativeRarity==2?ChatFormatting.LIGHT_PURPLE:ChatFormatting.GOLD);
  if(!MobConfig.ENABLED.get()||data.m_128451_(STATS_LEVEL)==level)return;
  var id=ForgeRegistries.ENTITY_TYPES.getKey(mob.m_6095_());
  if(id==null||rules.isBlacklisted(id)||MobRulesManager.isBlacklisted(mob.m_6095_(),id))return;
  double bonus=(level-1d)*MobConfig.GLOBAL_INTENSITY.get()*rules.multiplierFor(id)*
      MobRulesManager.multiplier(mob.m_6095_(),id)*rules.dimensionIntensity(l.m_46472_().m_135782_());
  if(nativeRarity>0)bonus*=nativeRarity==2?MobConfig.LEGENDARY_STAT_MULTIPLIER.get():MobConfig.ELITE_STAT_MULTIPLIER.get();
  if(!Double.isFinite(bonus)||bonus<0)return;
  float before=mob.m_21233_(), hp=mob.m_21223_();
  modifier(mob,Attributes.f_22276_,0,"health",PactWildBalance.boundedHealthBonus(level,bonus,MobConfig.HEALTH_PER_LEVEL.get(),stars,base(mob,Attributes.f_22276_,20),cap(Attributes.f_22276_,1024)),AttributeModifier.Operation.MULTIPLY_TOTAL);
  modifier(mob,Attributes.f_22281_,1,"damage",PactWildBalance.boundedDamageBonus(level,bonus,MobConfig.DAMAGE_PER_LEVEL.get(),stars,base(mob,Attributes.f_22281_,3),cap(Attributes.f_22281_,2048)),AttributeModifier.Operation.MULTIPLY_TOTAL);
  modifier(mob,Attributes.f_22284_,2,"armor",PactWildBalance.armorBonus(bonus,MobConfig.ARMOR_PER_LEVEL.get(),stars,base(mob,Attributes.f_22284_,0),cap(Attributes.f_22284_,30)),AttributeModifier.Operation.ADDITION);
  modifier(mob,Attributes.f_22278_,3,"kb",PactWildBalance.knockbackBonus(bonus,MobConfig.KNOCKBACK_RESIST_PER_LEVEL.get(),stars,cap(Attributes.f_22278_,1)),AttributeModifier.Operation.ADDITION);
  if(before>0&&mob.m_21233_()!=before)mob.m_21153_(mob.m_21233_()*Math.min(1,hp/before));
  data.m_128405_(STATS_LEVEL,level);
  data.m_128379_("ikWildScaleV1",true);
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void damage(LivingDamageEvent e){
  var m=e.getEntity();
  double actual=PactTowerStats.damage(e);
  if(e.getSource().m_7639_() instanceof ServerPlayer p&&(balancedXp(m)||PactTowerXp.validHit(m,p))&&actual>0){
   var weights=hits.computeIfAbsent(m,Contributions::load);
   if((managed(m)||m.getPersistentData().m_128471_(LEVEL_ONLY))&&!weights.containsKey(p.m_20148_())){
    var data=m.getPersistentData();
    int stars=Math.min(5,Math.max(0,data.m_128451_(STAR)));
    String name=m.m_7755_().getString();
    p.m_5661_(Component.m_237113_(name.startsWith("[Lv.")?name:name+" • Cấp "+data.m_128451_("rpgleveling_level")+
       (stars>0?" • "+"★".repeat(stars):"")),true);
   }
   weights.hit(p.m_20148_(),actual);
   weights.save(m);
  }
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void towerHeal(LivingHealEvent e){PactTowerStats.heal(e);}
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void towerHurt(LivingHurtEvent e){PactTowerStats.hurt(e);}
 static void support(ServerPlayer healer,ServerPlayer target,float actual){
  if(actual<=0||!Float.isFinite(actual)||healer==target||hits.isEmpty())return;
  for(var m:target.m_284548_().m_6443_(Mob.class,target.m_20191_().m_82400_(32),mob->balancedXp(mob)||PactTowerXp.validSupport(mob,healer,target))){
   var map=hits.get(m);
   if(map==null&&m.getPersistentData().m_128441_(CREDIT))map=hits.computeIfAbsent(m,Contributions::load);
   if(map!=null&&map.attackers.contains(target.m_20148_())){
    map.heal(healer.m_20148_(),target.m_20148_(),actual);
    map.save(m);
   }
  }
 }
 static Map<UUID,Integer> split(int pool,Map<UUID,Double> weights){
  var result=new TreeMap<UUID,Integer>();
  if(pool<=0)return result;
  var order=new ArrayList<>(weights.keySet());
  order.removeIf(id->!(weights.get(id)>0)||!Double.isFinite(weights.get(id)));
  if(order.isEmpty())return result;
  order.sort(Comparator.<UUID>comparingDouble(weights::get).reversed().thenComparing(Comparator.naturalOrder()));
  // Reserve at most 20% for meaningful participation, allocating the rest
  // proportionally. A token or zero hit cannot claim an equal-share reward.
  double peak=weights.get(order.get(0));
  double threshold=Math.min(3,Math.max(1,peak*.0025));
  var meaningful=order.stream().filter(id->weights.get(id)>=threshold).toList();
  int floor=meaningful.isEmpty()?0:(pool/5)/meaningful.size();
  int weighted=pool-floor*meaningful.size();
  double total=order.stream().mapToDouble(id->weights.get(id)/peak).sum();
  var fractions=new HashMap<UUID,Double>();
  int left=weighted;
  for(var id:order){
   double share=weighted*((weights.get(id)/peak)/total);
   int whole=(int)share;
   result.put(id,whole+(meaningful.contains(id)?floor:0));
   fractions.put(id,share-whole);
   left-=whole;
  }
  var byFraction=new ArrayList<>(order);
  byFraction.sort(Comparator.<UUID>comparingDouble(fractions::get).reversed());
  for(int i=0;i<left;i++)result.merge(byFraction.get(i%byFraction.size()),1,Integer::sum);
  // Transfer only when an eligible contributor would otherwise receive zero.
  if(pool>=order.size())for(var id:order)if(result.get(id)==0){
   var donor=Collections.max(order,Comparator.comparingInt(result::get));
   result.merge(donor,-1,Integer::sum);
   result.put(id,1);
  }
  return result;
 }
 /** Preserve legacy scripted/Tower awards; balanced mobs use one kill payout. */
 static void ascensionKill(ServerPlayer killer,int pool,LivingDeathEvent event){
  if(!PactTowerXp.actor(event.getEntity())&&!balancedXp(event.getEntity()))Isekai.xp(killer,pool);
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void death(LivingDeathEvent e){
  var m=e.getEntity();var d=m.getPersistentData();
  if(PactTowerXp.actor(m)){PactTowerXp.death(e);return;}
  if(!(m.m_9236_() instanceof ServerLevel l)||!balancedXp(m)||d.m_128471_(PAID))return;
  Map<UUID,Double> map=hits.remove(m);
  if(map==null)map=Contributions.load(m);
  if(e.getSource().m_7639_() instanceof ServerPlayer killer)map.putIfAbsent(killer.m_20148_(),1d);
  var players=new HashMap<UUID,ServerPlayer>();
  for(var p:l.m_6907_())if(p.m_6084_()&&!p.m_5833_()&&p.m_20280_(m)<=4096)players.put(p.m_20148_(),p);
  if(e.getSource().m_7639_() instanceof ServerPlayer killer&&killer.f_8906_!=null&&killer.m_6084_()&&!killer.m_5833_()&&killer.m_284548_()==l&&killer.m_20280_(m)<=4096)
   players.put(killer.m_20148_(),killer);
  map.keySet().retainAll(players.keySet());
  if(map.isEmpty())return;
  d.m_128379_(PAID,true);
  d.m_128473_(CREDIT);
  int stars=Math.max(0,Math.min(5,d.m_128451_(STAR)));
  var lead=Collections.max(map.entrySet(),Map.Entry.comparingByValue()).getKey();
  long now=l.m_46467_();
  var pos=m.m_20183_();
  int count=repeat(new Source(lead,m.m_6095_().toString(),pos.m_123341_()>>6,pos.m_123343_()>>6),now);
  int pool=reward(com.rpgleveling.config.PlayerConfig.XP_KILL_BASE.get(),
      com.rpgleveling.config.PlayerConfig.XP_PER_MOB_LEVEL.get(),d.m_128451_("rpgleveling_level"),stars,
      xpSpecies((Mob)m,stars),penalty(count));
  int difficulty=d.m_128451_(PactWorldDirector.DIFFICULTY);
  boolean roaming=d.m_128403_(PactWorldDirector.EVENT)&&difficulty>0&&l==l.m_7654_().m_129783_()&&m.m_19880_().contains(PactWildEvents.BOSS);
  if(roaming)pool=PactWorldRules.eventXp(pool,difficulty);
  int mobLevel=Math.max(1,d.m_128451_("rpgleveling_level"));
  int boosted=xpBoostPool((Mob)m,stars,pool);
  UUID finisher=e.getSource().m_7639_() instanceof ServerPlayer killer?killer.m_20148_():null;
  var contribution=map;
  PactMobXp.shares(boosted,contribution,finisher).forEach((id,amount)->{
   var p=players.get(id);
   // Compare against the same effective progression used to spawn encounters.
   grantKillXp(p,PactMobXp.award(amount,mobLevel,PactTowerXp.playerLevel(p),PactMobXp.participation(contribution,id)));
  });
  if(roaming){
   var event=PactWorldEventData.get(l).event(d.m_128342_(PactWorldDirector.EVENT));
   if(event!=null&&event.active()&&l.m_46467_()<event.expires()){
    double peak=map.values().stream().mapToDouble(Double::doubleValue).max().orElse(0);
    double threshold=Math.min(3,Math.max(1,peak*.0025));
    for(var row:map.entrySet())if(row.getValue()>=threshold){
     var p=players.get(row.getKey());if(p!=null&&!(p instanceof net.minecraftforge.common.util.FakePlayer)&&PactWildEvents.eligible(p))
      PactTreasure.earned(p,"world:boss:"+event.id(),"boss");
    }
   }
  }
  if(managed(m)&&stars>0){
   m.m_19983_(prize(stars));
   players.get(lead).m_213846_(Component.m_237113_("Tinh anh "+"★".repeat(stars)+" • Quỹ XP cơ bản "+boosted+" XP"));
  }
 }
 @SubscribeEvent public static void stop(net.minecraftforge.event.server.ServerStoppedEvent e){hits.clear();farms.clear();}
}
