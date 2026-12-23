package vn.isekai;

import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import top.theillusivec4.champions.common.capability.ChampionCapability;
import top.theillusivec4.champions.common.rank.RankManager;

/** Actual Forge launch, damage, reload and direct-event spawn regressions. */
final class WildRangedForgeCheck{
 static void require(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 static Mob mob(ServerLevel l,String type){
  return (Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft",type)).m_20615_(l);
 }
 // The installed ApothicAttributes applies a 5% 1.5x crit to ANY causing
 // LivingEntity in LivingHurtEvent, even vanilla arrows. Exact arithmetic
 // fixtures must disable that random multiplier on their synthetic shooters.
 // Production attributes and genuine gameplay crits are not modified.
 static void crit(Mob mob,double chance,double damage){
  critAttr(mob,"crit_chance",chance);critAttr(mob,"crit_damage",damage);
 }
 static void critAttr(Mob mob,String key,double value){
  var attr=ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("attributeslib",key));
  require(attr!=null,"expected bundled ApothicAttributes "+key);
  var instance=mob.m_21051_(attr);require(instance!=null,"test shooter attribute "+key);
  for(var mod:new ArrayList<>(instance.m_22122_()))instance.m_22120_(mod.m_22209_());
  instance.m_22100_(value);
 }
 static void scale(ServerLevel l,Mob m,int level,int stars){
  var d=m.getPersistentData();d.m_128405_("rpgleveling_level",level);d.m_128405_(PactWild.STAR,stars);d.m_128379_(PactWild.LEVEL_FINAL,true);
  ChampionCapability.getCapability(m).ifPresent(c->c.getServer().setRank(RankManager.getEmptyRank()));
  MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(m,l));
  crit(m,0,1);
 }
 static AbstractArrow launch(ServerLevel l,Mob owner){
  var a=ProjectileUtil.m_37300_(owner,new ItemStack(Economy.item("minecraft:arrow")),1f);
  double base=a.m_36789_();
  MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(a,l));
  require(a.m_36789_()==base,"vanilla projectile base preserved");
  return a;
 }
 static LivingEntity target(ServerLevel l){
  var cow=(LivingEntity)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft","cow")).m_20615_(l);
  cow.m_21051_(Attributes.f_22276_).m_22100_(1000);cow.m_21153_(1000);
  return cow;
 }
 static float hurt(ServerLevel l,DamageSource source){
  var cow=target(l);float before=cow.m_21223_();
  require(cow.m_6469_(source,6),"real damage declined");
  return before-cow.m_21223_();
 }
 static float event(ServerLevel l,DamageSource source,LivingEntity target){
  var e=new LivingHurtEvent(target,source,6);MinecraftForge.EVENT_BUS.post(e);return e.getAmount();
 }
 // Invoke the real vanilla collision path, not a fabricated hurt event.
 // Fixed equal launch speed, 256 independent normal damage rolls per shooter.
 static double actualArrows(ServerLevel l,Mob shooter) throws ReflectiveOperationException{
  var hit=AbstractArrow.class.getDeclaredMethod("m_5790_",net.minecraft.world.phys.EntityHitResult.class);hit.setAccessible(true);
  double sum=0;
  // Actual collision distribution keeps the bundled default crit chance.
  crit(shooter,.05,1.5);
  try{
   for(int i=0;i<256;i++){
    var arrow=launch(l,shooter);
    arrow.m_6686_(1,0,0,3f,0f);
    var cow=target(l);float before=cow.m_21223_();
    hit.invoke(arrow,new net.minecraft.world.phys.EntityHitResult(cow));sum+=before-cow.m_21223_();
   }
   return sum/256;
  }finally{crit(shooter,0,1);}
 }
 static float instantHarm(ServerLevel l,ThrownPotion shot,Mob witch){
  var cow=target(l);float before=cow.m_21223_();
  net.minecraft.world.effect.MobEffects.f_19602_.m_19461_(shot,witch,cow,0,1d);
  return before-cow.m_21223_();
 }
 static float isolated(DamageSource source,LivingEntity target){
  var e=new LivingHurtEvent(target,source,6);PactWildRanged.hurt(e);return e.getAmount();
 }
 static void verify(net.minecraft.server.MinecraftServer server) throws ReflectiveOperationException{
  var l=server.m_129783_();
  for(String kind:List.of("skeleton","stray","pillager")){
   Mob low=mob(l,kind),high=mob(l,kind),normal=mob(l,kind);
   for(var m:List.of(low,high,normal))m.m_8061_(EquipmentSlot.MAINHAND,new ItemStack(Economy.item(kind.equals("pillager")?"minecraft:crossbow":"minecraft:bow")));
   scale(l,low,1,0);scale(l,normal,500,0);scale(l,high,500,5);
   double melee=high.m_21133_(Attributes.f_22281_);
   var a=launch(l,low);var b=launch(l,normal);var c=launch(l,high);
   require(a.getPersistentData().m_128441_(PactWildRanged.MARK)&&c.getPersistentData().m_128441_(PactWildRanged.MARK),"launch snapshot "+kind);
   float lo=hurt(l,low.m_269291_().m_269418_(a,low)),
     middle=hurt(l,normal.m_269291_().m_269418_(b,normal)),hi=hurt(l,high.m_269291_().m_269418_(c,high));
   float normalBaseline=isolated(normal.m_269291_().m_269418_(b,normal),target(l));
   double expected=PactWildBalance.rangedHit(6,c.getPersistentData().m_128469_(PactWildRanged.MARK).m_128459_("factor"),5);
   require(lo==6&&middle>lo*3&&hi>normalBaseline&&hi<=216&&Math.abs(hi-expected)<.02,
     "actual ranged progression/damage applied once "+kind+" "+lo+"/"+middle+"/"+hi);
   require(high.m_21133_(Attributes.f_22281_)==melee,"ranged must not alter melee");
   double realLow=actualArrows(l,low),realHigh=actualArrows(l,high);
   require(realLow>0&&realHigh>realLow*3&&realHigh<=Math.max(216,melee*2),"actual arrow collision 256 samples "+kind+" "+realLow+"/"+realHigh);
   System.out.printf(Locale.ROOT,"WILD RANGED COLLISION %s n_each=256 low_mean=%.3f high_mean=%.3f%n",kind,realLow,realHigh);

   var snapshot=c.getPersistentData().m_128469_(PactWildRanged.MARK).m_6426_();
   MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(c,l));
   require(c.getPersistentData().m_128469_(PactWildRanged.MARK).equals(snapshot),"repeat launch no duplicate");
   var lowSnapshot=a.getPersistentData().m_128469_(PactWildRanged.MARK).m_6426_();
   require(lowSnapshot.m_128459_("factor")==1&&lowSnapshot.m_128451_("stars")==0,"starter arrow snapshot is exactly vanilla");
   low.getPersistentData().m_128405_("rpgleveling_level",500);
   MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(a,l));
   var lowSource=low.m_269291_().m_269418_(a,low);
   float isolatedLow=isolated(lowSource,target(l));
   float fullLow=event(l,lowSource,target(l));
   float fullUnmarked=event(l,low.m_269291_().m_269418_(new Arrow(l,low),low),target(l));
   // Other Forge mods can independently alter LivingHurtEvent. Pin the
   // exact persisted launch snapshot and this handler's contribution;
   // full real collision/progression assertions above remain unchanged.
   require(a.getPersistentData().m_128469_(PactWildRanged.MARK).equals(lowSnapshot)&&isolatedLow==6&&fullLow==6&&fullUnmarked==6,
     "low launch cannot retroactively grow factor="+lowSnapshot.m_128459_("factor")+" isolated="+isolatedLow);
   System.out.printf(Locale.ROOT,"WILD SNAPSHOT STARTER %s factor=%.3f isolated=%.3f full_marked=%.3f full_unmarked=%.3f%n",kind,lowSnapshot.m_128459_("factor"),isolatedLow,fullLow,fullUnmarked);
   if(kind.equals("skeleton")){
    // Demonstrate the independent legitimate crit on the unchanged
    // starter snapshot, equally with and without our projectile mark.
    crit(low,1,1.5);
    var critTarget=target(l);critTarget.m_217043_().m_188584_(313L);
    var unmarkedTarget=target(l);unmarkedTarget.m_217043_().m_188584_(313L);
    float markedCrit=event(l,lowSource,critTarget),unmarkedCrit=event(l,low.m_269291_().m_269418_(new Arrow(l,low),low),unmarkedTarget);
    require(isolated(lowSource,target(l))==6&&markedCrit==9&&unmarkedCrit==9,"independent ApothicAttributes crit "+markedCrit+"/"+unmarkedCrit);
    crit(low,0,1);crit(high,1,1.5);
    var scaledTarget=target(l);scaledTarget.m_217043_().m_188584_(313L);
    var highSource=high.m_269291_().m_269418_(c,high);
    float scaledCrit=event(l,highSource,scaledTarget);
    require(Math.abs(isolated(highSource,target(l))-expected)<.02&&Math.abs(scaledCrit-expected*1.5)<.05,
      "RPG projectile and native crit each multiply once "+scaledCrit+"/"+expected);
    System.out.printf(Locale.ROOT,"WILD EXTERNAL CRIT PASS base=6.000 marked=%.3f unmarked=%.3f scaled=%.3f scaledCrit=%.3f%n",markedCrit,unmarkedCrit,expected,scaledCrit);
    crit(high,0,1);
   }
   high.getPersistentData().m_128405_("rpgleveling_level",1);
   require(Math.abs(hurt(l,high.m_269291_().m_269418_(c,high))-hi)<.01,"high launch retains strength");
   var saved=c.m_20240_(new CompoundTag());var loaded=new Arrow(l,high);loaded.m_20258_(saved);
   MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(loaded,l,true));
   require(loaded.getPersistentData().m_128469_(PactWildRanged.MARK).equals(snapshot),"snapshot saved reload");
   require(Math.abs(hurt(l,high.m_269291_().m_269418_(loaded,high))-hi)<.01,"reload no double scale");
   var protectedTarget=target(l);protectedTarget.m_19880_().add("ik_pet");
   var unmarked=new Arrow(l,high);
   float protectedMarked=event(l,high.m_269291_().m_269418_(c,high),protectedTarget);
   float protectedBaseline=event(l,high.m_269291_().m_269418_(unmarked,high),protectedTarget);
   require(isolated(high.m_269291_().m_269418_(c,high),protectedTarget)==6&&Math.abs(protectedMarked-protectedBaseline)<.001,
     "protected target receives no added ranged scaling "+protectedMarked+"/"+protectedBaseline);
   float meleeEvent=isolated(high.m_269291_().m_269333_(high),target(l));require(meleeEvent==6,"melee event not multiplied");
   var player=new ServerPlayer(server,l,new GameProfile(UUID.randomUUID(),"ArrowOwner"+kind));
   var playerArrow=new Arrow(l,player);MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(playerArrow,l));
   require(!playerArrow.getPersistentData().m_128441_(PactWildRanged.MARK)&&isolated(player.m_269291_().m_269418_(playerArrow,player),target(l))==6,"player projectile untouched");
   c.m_5602_(player);
   require(isolated(player.m_269291_().m_269418_(c,player),target(l))==6,"re-owned projectile not amplified");
   System.out.printf(Locale.ROOT,"WILD RANGED REAL DAMAGE %s L1=%.2f L500_0star=%.2f L500_5star=%.2f melee=%.2f%n",kind,lo,middle,hi,melee);
  }
  var lowWitch=mob(l,"witch");var highWitch=mob(l,"witch");scale(l,lowWitch,1,0);scale(l,highWitch,500,5);
  var lowPotion=new ThrownPotion(l,lowWitch);var highPotion=new ThrownPotion(l,highWitch);
  MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(lowPotion,l));MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(highPotion,l));
  float lowHarm=instantHarm(l,lowPotion,lowWitch),highHarm=instantHarm(l,highPotion,highWitch);
  require(lowHarm==6&&highHarm>lowHarm*3&&highHarm<=216,"actual instant witch splash "+lowHarm+"/"+highHarm);
  require(isolated(highWitch.m_269291_().m_269390_(highPotion,highWitch),target(l))==6,"non-magic potion damage unchanged");
  System.out.printf(Locale.ROOT,"WILD RANGED REAL DAMAGE witch instant harm L1=%.2f L500_5star=%.2f%n",lowHarm,highHarm);
  // A tagged but unmanaged RPG hostile with actual RPG modifier and standard arrow
  // can benefit; an already boosted projectile is excluded.
  var ordinary=mob(l,"skeleton");scale(l,ordinary,500,0);ordinary.getPersistentData().m_128473_(PactWild.STAR);
  var standard=new Arrow(l,ordinary);standard.m_36781_(2);MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(standard,l));
  require(event(l,ordinary.m_269291_().m_269418_(standard,ordinary),target(l))>6,"existing RPG damage modifier native arrow");
  var custom=new Arrow(l,ordinary);custom.m_36781_(20);MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(custom,l));
  require(isolated(ordinary.m_269291_().m_269418_(custom,ordinary),target(l))==6,"already boosted unmanaged arrow left alone");
  var tower=Isekai.tower(server);var towerOwner=mob(tower,"skeleton");scale(tower,towerOwner,500,5);
  var towerArrow=new Arrow(tower,towerOwner);MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(towerArrow,tower));
  require(!towerArrow.getPersistentData().m_128441_(PactWildRanged.MARK),"Tower projectile untouched");
  eventGuards(server,l);
  System.out.println("WILD RANGED AND EVENT GUARDS FORGE PASS");
 }
 public static final class ShotCapture {
  final Mob owner;final List<AbstractArrow> arrows=new ArrayList<>();
  ShotCapture(Mob owner){this.owner=owner;}
  @net.minecraftforge.eventbus.api.SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST,receiveCanceled=true)
  public void join(EntityJoinLevelEvent e){if(!e.isCanceled()&&e.getEntity() instanceof AbstractArrow a&&a.m_19749_()==owner)arrows.add(a);}
 }
 static void eventGuards(net.minecraft.server.MinecraftServer server,ServerLevel l){
  var actor=new ServerPlayer(server,l,new GameProfile(UUID.randomUUID(),"WildGuardProbe"));
  var spawn=l.m_220360_();int x=((spawn.m_123341_()+432)&~15)+6,z=(spawn.m_123343_()&~15)+8;
  var pos=new net.minecraft.core.BlockPos(x,176,z);l.m_6325_(x>>4,z>>4);
  actor.m_7678_(x-18,173,z,0,0);
  server.m_129892_().m_230957_(server.m_129893_(),"fillbiome "+(x-6)+" 168 "+(z-8)+" "+(x+9)+" 184 "+(z+7)+" minecraft:plains");
  for(int i=0;i<=4;i+=2){var p=pos.m_7918_(i,0,0);l.m_7731_(p.m_7495_(),Island.block("grass_block"),3);for(int y=0;y<=3;y++)l.m_7731_(p.m_7918_(0,y,0),Island.block("air"),3);}
  var n=new PactWildEvents.Notice(pos,l.m_46467_(),"minecraft:plains");var added=PactWildEvents.start(l,n,n.due(),List.of(actor));
  try{
   require(added.size()==3,"actual event spawned "+added.size());
   var guards=added.stream().filter(m->m instanceof Pillager).map(m->(Pillager)m).toList();
   require(guards.size()==2,"two event guards");
   for(var guard:guards){
    var crossbow=guard.m_21205_();require(crossbow.m_41720_() instanceof CrossbowItem cb&&guard.m_5886_(cb),"event Pillager crossbow usable");
    var nbt=guard.m_20240_(new CompoundTag());require(nbt.m_128437_("HandDropChances",5).m_128775_(0)==0,"event crossbow not farmable");
    int level=guard.getPersistentData().m_128451_("rpgleveling_level"),stars=guard.getPersistentData().m_128451_(PactWild.STAR);
    // Native charge/release routine and a real world-registered target.
    var victim=(LivingEntity)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft","villager")).m_20615_(l);
    victim.m_7678_(guard.m_20185_()-5,guard.m_20186_(),guard.m_20189_(),0,0);
    require(l.m_7967_(victim),"test target spawn");
    var capture=new ShotCapture(guard);MinecraftForge.EVENT_BUS.register(capture);
    try{
     guard.m_6710_(victim);
     require(guard.m_5448_()==victim,"guard actual target");
     ((CrossbowItem)crossbow.m_41720_()).m_5551_(crossbow,l,guard,0);
     require(CrossbowItem.m_40932_(crossbow),"event guard native charge");
     guard.m_6504_(victim,1f);
     require(!capture.arrows.isEmpty(),"event guard actual Forge arrow spawn");
     require(crossbow.m_41783_().m_128437_("ChargedProjectiles",10).isEmpty(),"actual shot consumes charged ammo");
    }finally{MinecraftForge.EVENT_BUS.unregister(capture);for(var a:capture.arrows)a.m_146870_();victim.m_146870_();}

    require(guard.getPersistentData().m_128451_("rpgleveling_level")==level&&guard.getPersistentData().m_128451_(PactWild.STAR)==stars,"equipment preserves RPG identity");
    guard.m_8061_(EquipmentSlot.MAINHAND,ItemStack.f_41583_);
    PactWildEvents.armEventGuard(l,guard);
    require(guard.m_21205_().m_41619_(),"no repeat arm exploit");
   }
   var legacy=(Pillager)mob(l,"pillager");scale(l,legacy,40,3);legacy.getPersistentData().m_128356_(PactWild.EXTRA,l.m_46467_()+100);
   PactWildEvents.armEventGuard(l,legacy);require(legacy.m_21205_().m_41720_() instanceof CrossbowItem&&legacy.getPersistentData().m_128451_(PactWild.STAR)==3,"legacy event guard one-time migration");
   var oldEquipped=(Pillager)mob(l,"pillager");scale(l,oldEquipped,30,1);oldEquipped.getPersistentData().m_128356_(PactWild.EXTRA,l.m_46467_()+100);
   var kept=new ItemStack(Economy.item("minecraft:crossbow"));kept.m_41784_().m_128405_("Audit",7);
   oldEquipped.m_8061_(EquipmentSlot.MAINHAND,kept);oldEquipped.m_21409_(EquipmentSlot.MAINHAND,.08f);
   PactWildEvents.armEventGuard(l,oldEquipped);
   require(oldEquipped.m_21205_()==kept&&kept.m_41783_().m_128451_("Audit")==7&&Math.abs(oldEquipped.m_20240_(new CompoundTag()).m_128437_("HandDropChances",5).m_128775_(0)-.08f)<.0001,"legacy equipped item and drop chance preserved");
   var control=(Pillager)mob(l,"pillager");control.m_6518_(l,l.m_6436_(pos),MobSpawnType.NATURAL,null,null);
   var original=control.m_21205_();PactWildEvents.armEventGuard(l,control);require(control.m_21205_()==original&&original.m_41720_() instanceof CrossbowItem,"natural Pillager untouched");
   System.out.println("WILD EVENT PILLAGER PASS 2/2 equipped fired and no equipment farming");
  }finally{for(var m:added)m.m_146870_();}
 }
}
