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
  conversions(server,l);
  fixedSpellDamage(server,l);
  contributionContinuity(server,l);
  System.out.println("WILD RANGED AND EVENT GUARDS FORGE PASS");
 }
 // Combat participation must survive unloading a living mob and a normal
 // save/restart. Exercise the actual Forge handlers, entity NBT and conversion.
 static ServerPlayer contributionPlayer(net.minecraft.server.MinecraftServer server,ServerLevel l,String name,int x,int z){
  var p=new ServerPlayer(server,l,new GameProfile(UUID.randomUUID(),name)){
   @Override public void m_5661_(net.minecraft.network.chat.Component c,boolean overlay){}
   @Override public void m_213846_(net.minecraft.network.chat.Component c){}
  };
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(server,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
   @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
  },p);
  p.getCapability(com.rpgleveling.player.PlayerLevelProvider.PLAYER_LEVEL).resolve().orElseThrow().setLevel(100);
  p.m_7678_(x+.5,309,z+.5,0,0);
  return p;
 }
 static void contributionHit(Mob m,ServerPlayer p,float amount){
  PactWild.damage(new net.minecraftforge.event.entity.living.LivingDamageEvent(m,p.m_269291_().m_269075_(p),amount));
 }
 static void contributionContinuity(net.minecraft.server.MinecraftServer server,ServerLevel l)throws ReflectiveOperationException{
  var spawn=l.m_220360_();int x=spawn.m_123341_()+10,z=spawn.m_123343_()+10;
  l.m_6325_(x>>4,z>>4);
  var lead=contributionPlayer(server,l,"WildSaveLead",x,z);
  var ally=contributionPlayer(server,l,"WildSaveAlly",x,z);
  var healer=contributionPlayer(server,l,"WildSaveHeal",x,z);
  var late=contributionPlayer(server,l,"WildSaveLate",x,z);
  var indirect=contributionPlayer(server,l,"WildSaveIndirect",x,z);
  var uuidLead=lead.m_20148_();var uuidAlly=ally.m_20148_();var uuidHeal=healer.m_20148_();var uuidLate=late.m_20148_();
  var mob=mob(l,"zombie");Mob loaded=null,converted=null,reloaded=null;
  try{
   mob.m_7678_(x+.5,309,z+.5,0,0);scale(l,mob,100,3);
   require(l.m_7967_(mob),"wild contribution source join");
   contributionHit(mob,lead,20);contributionHit(mob,ally,10);
   PactWild.support(healer,lead,8);PactWild.support(indirect,healer,10);
   var before=Map.of(uuidLead,20d,uuidAlly,10d,uuidHeal,4d);
   require(before.equals(PactWild.hits.get(mob)),"pre-save participation "+PactWild.hits.get(mob));
   var saved=mob.m_20240_(new CompoundTag());
   PactWild.hits.remove(mob);mob.m_146870_(); // deterministic cache loss
   loaded=mob(l,"zombie");loaded.m_20258_(saved);
   require(l.m_7967_(loaded),"wild contributor mob reload join");
   PactWild.support(healer,lead,4); // support must work before another hit
   PactWild.support(indirect,healer,10);
   contributionHit(loaded,late,5);
   var expected=Map.of(uuidLead,20d,uuidAlly,10d,uuidHeal,6d,uuidLate,5d);
   require(expected.equals(PactWild.hits.get(loaded)),"pre-save contributors lost after real entity NBT load: "+PactWild.hits.get(loaded));
   converted=convert(l,loaded,"drowned");
   var convertedSave=converted.m_20240_(new CompoundTag());
   PactWild.hits.remove(converted);converted.m_146870_();
   reloaded=mob(l,"drowned");reloaded.m_20258_(convertedSave);
   require(l.m_7967_(reloaded),"converted contributor mob reload join");
   contributionHit(reloaded,ally,2);PactWild.support(indirect,healer,8);
   var after=Map.of(uuidLead,20d,uuidAlly,12d,uuidHeal,6d,uuidLate,5d);
   var actual=PactWild.hits.get(reloaded);
   require(after.equals(actual)&&!actual.attackers.contains(uuidHeal)&&actual.attackers.contains(uuidLead),
     "native conversion then NBT reload preserves exact attack/support roles");
   int pool=PactWild.reward(com.rpgleveling.config.PlayerConfig.XP_KILL_BASE.get(),
      com.rpgleveling.config.PlayerConfig.XP_PER_MOB_LEVEL.get(),100,3,1,1);
   var shares=PactMobXp.shares(PactWild.xpBoostPool(reloaded,3,pool),actual,uuidLate);
   require(shares.values().stream().mapToInt(Integer::intValue).sum()==PactWild.xpBoostPool(reloaded,3,pool)&&shares.size()==4&&shares.get(uuidHeal)>0,
     "one conserved XP pool after saved mob reload");
   // Register only these isolated synthetic players in the level's audience
   // for the synchronous real death payout. Never add them to PlayerList or
   // leave them in the level beyond this test.
   var players=List.of(lead,ally,healer,late,indirect);
   var xp=new HashMap<UUID,Double>();
   var playerLevels=new HashMap<UUID,Integer>();
   for(var p:players){
    var data=p.getCapability(com.rpgleveling.player.PlayerLevelProvider.PLAYER_LEVEL).resolve().orElseThrow();
    xp.put(p.m_20148_(),data.getXp());
    playerLevels.put(p.m_20148_(),data.getLevel());
   }
   var itemArea=reloaded.m_20191_().m_82400_(3);
   var existingItems=new HashSet<UUID>();
   for(var item:l.m_6443_(net.minecraft.world.entity.item.ItemEntity.class,itemArea,e->true))existingItems.add(item.m_20148_());
   l.m_6907_().addAll(players);
   try{
    var death=new net.minecraftforge.event.entity.living.LivingDeathEvent(reloaded,late.m_269291_().m_269075_(late));
    PactWild.death(death);PactWild.death(death);
    for(var p:players){
     var data=p.getCapability(com.rpgleveling.player.PlayerLevelProvider.PLAYER_LEVEL).resolve().orElseThrow();
     double earned=data.getXp()-xp.get(p.m_20148_());
     for(int lv=playerLevels.get(p.m_20148_());lv<data.getLevel();lv++)earned+=com.rpgleveling.player.PlayerLevelData.xpForNextLevel(lv);
     require(Math.abs(earned-shares.getOrDefault(p.m_20148_(),0))<.001,
       "actual saved contribution XP payout once for "+p.m_7755_().getString());
    }
    require(reloaded.getPersistentData().m_128471_(PactWild.PAID)&&
      !reloaded.getPersistentData().m_128441_(PactWild.CREDIT),"paid mob retires saved credits");
   }finally{
    l.m_6907_().removeAll(players);
    for(var item:l.m_6443_(net.minecraft.world.entity.item.ItemEntity.class,itemArea,e->!existingItems.contains(e.m_20148_())))item.m_146870_();
   }
   // The durable payload stays bounded even for an abnormally long-lived
   // entity visited by far more accounts than the supported five-player party.
   var boundProbe=mob(l,"zombie");
   var history=new PactWild.Contributions();
   for(int i=1;i<=300;i++)history.hit(new UUID(0,i),i);
   history.save(boundProbe);
   var retained=PactWild.Contributions.load(boundProbe);
   require(history.size()==300&&retained.size()==256&&
     retained.get(new UUID(0,45))==45d&&retained.get(new UUID(0,300))==300d&&
     !retained.containsKey(new UUID(0,44))&&retained.attackers.size()==256,
     "bounded deterministic durable contributor payload");
   System.out.println("WILD CONTRIBUTION RELOAD FORGE PASS 4 ELIGIBLE CONTRIBUTORS EXACT XP "+pool);
  }finally{
   for(Mob m:new Mob[]{mob,loaded,converted,reloaded})if(m!=null){PactWild.hits.remove(m);m.m_146870_();}
  }
 }
 // Execute the native conversion methods; testing only the Forge post event
 // would miss Skeleton -> Stray (its vanilla conversion fires no post event).
 static Mob convert(ServerLevel l,Mob source,String expected) throws ReflectiveOperationException{
  var area=source.m_20191_().m_82400_(3);
  var known=new HashSet<UUID>();
  for(var mob:l.m_6443_(Mob.class,area,m->true))known.add(mob.m_20148_());
  String method=source instanceof Skeleton?"m_149840_":"m_7595_";
  java.lang.reflect.Method nativeMethod=null;
  for(Class<?> cls=source.getClass();cls!=null&&nativeMethod==null;cls=cls.getSuperclass())
   try{nativeMethod=cls.getDeclaredMethod(method);}catch(NoSuchMethodException ignored){}
  require(nativeMethod!=null,"native conversion method "+method);
  nativeMethod.setAccessible(true);nativeMethod.invoke(source);
  var converted=l.m_6443_(Mob.class,area,m->!known.contains(m.m_20148_())&&
    new ResourceLocation("minecraft",expected).equals(ForgeRegistries.ENTITY_TYPES.getKey(m.m_6095_())));
  require(converted.size()==1,"native conversion spawns exactly one "+expected+" got "+converted.size());
  return converted.get(0);
 }
 static void conversions(net.minecraft.server.MinecraftServer server,ServerLevel l) throws ReflectiveOperationException{
  var spawn=l.m_220360_();
  int x=spawn.m_123341_()+10,z=spawn.m_123343_()+10;
  l.m_6325_(x>>4,z>>4);
  for(String kind:List.of("zombie","husk","skeleton")){
   String next=switch(kind){case "zombie"->"drowned";case "husk"->"zombie";default->"stray";};
   for(int stars:new int[]{5,0}){
    var old=mob(l,kind);
    old.m_7678_(x+.5,309,z+.5,0,0);
    old.getPersistentData().m_128405_("rpgleveling_level",500);
    old.getPersistentData().m_128405_(PactWild.STAR,stars);
    old.getPersistentData().m_128379_(PactWild.LEVEL_FINAL,true);
    ChampionCapability.getCapability(old).ifPresent(c->{
     // Pin the rank: the new mob must inherit this decision, not roll again.
     c.getServer().setRank(stars==0?RankManager.getRank(1):RankManager.getEmptyRank());
     if(stars==0)top.theillusivec4.champions.common.util.ChampionBuilder.applyGrowth(c,RankManager.getRank(1).getGrowthFactor());
    });
    if(kind.equals("husk")&&stars==5){
     old.m_6593_(net.minecraft.network.chat.Component.m_237113_("Phân thân kiểm thử"));
     old.m_19880_().add(PactWildEvents.BOSS);
     old.getPersistentData().m_128356_(PactWild.EXTRA,l.m_46467_()+2400);
     old.getPersistentData().m_128379_(PactWild.PAID,true);
    }
    require(l.m_7967_(old),"old managed spawn "+kind);
    old.m_21153_(old.m_21233_()*.375f);
    var weights=new PactWild.Contributions();
    var attacker=UUID.randomUUID();var healer=UUID.randomUUID();
    weights.hit(attacker,15);weights.heal(healer,attacker,4);
    PactWild.hits.put(old,weights);
    float ratio=old.m_21223_()/old.m_21233_();
    var result=convert(l,old,next);
    try{
     var d=result.getPersistentData();
     require(!old.m_6084_()&&PactWild.managed(result)&&d.m_128451_("rpgleveling_level")==500&&
        d.m_128451_(PactWild.STAR)==stars&&d.m_128471_(PactWild.LEVEL_FINAL),"native conversion authoritative identity "+kind+" stars="+stars+" actual="+d);
     require(result.m_21233_()>100&&result.m_21133_(Attributes.f_22281_)>10&&
        Math.abs(result.m_21223_()/result.m_21233_()-ratio)<.01,"native conversion actual stats and remaining health "+kind+" HP="+result.m_21223_()+"/"+result.m_21233_());
     var label=result.m_7755_().getString();
     String expectedName=kind.equals("husk")&&stars==5?"Phân thân kiểm thử":result.m_6095_().m_20676_().getString();
     require(label.equals("[Lv.500] "+(stars>0?"★".repeat(stars)+" ":"")+expectedName),"native conversion truthful label "+label);
     require(PactWild.hits.get(result)==weights&&!PactWild.hits.containsKey(old)&&weights.get(attacker)==15&&weights.get(healer)==2,
         "participant weights transferred once");
     int rank=ChampionCapability.getCapability(result).resolve().flatMap(c->c.getServer().getRank()).map(r->r.getTier()).orElse(-1);
     require(rank==(stars==0?1:0),"no Champion reroll/stack "+rank);
     if(kind.equals("husk")&&stars==5)require(result.m_19880_().contains(PactWildEvents.BOSS)&&
       d.m_128454_(PactWild.EXTRA)==old.getPersistentData().m_128454_(PactWild.EXTRA)&&d.m_128471_(PactWild.PAID),
       "event expiry/role and paid marker retained");
     if(result instanceof Stray)require(launch(l,result).getPersistentData().m_128469_(PactWildRanged.MARK).m_128459_("factor")>1,
       "converted shooter has full inherited ranged damage");
     var save=result.m_20240_(new CompoundTag());var loaded=mob(l,next);loaded.m_20258_(save);
     MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(loaded,l,true));
     require(loaded.getPersistentData().m_128451_(PactWild.STAR)==stars&&loaded.getPersistentData().m_128451_("rpgleveling_level")==500&&
       Math.abs(loaded.m_21233_()-result.m_21233_())<.01&&Math.abs(loaded.m_21133_(Attributes.f_22281_)-result.m_21133_(Attributes.f_22281_))<.01,
       "converted NBT stable after reload");
     System.out.printf(Locale.ROOT,"WILD CONVERSION REAL %s->%s level=500 stars=%d champion=%d HP=%.2f/%.2f%n",kind,next,stars,rank,result.m_21223_(),result.m_21233_());
    }finally{PactWild.hits.remove(result);PactWild.hits.remove(old);result.m_146870_();}
   }
  }
  var low=mob(l,"skeleton");low.m_7678_(x+.5,309,z+.5,0,0);
  low.getPersistentData().m_128405_("rpgleveling_level",1);
  low.getPersistentData().m_128405_(PactWild.STAR,0);
  low.getPersistentData().m_128379_(PactWild.LEVEL_FINAL,true);
  ChampionCapability.getCapability(low).ifPresent(c->c.getServer().setRank(RankManager.getEmptyRank()));
  require(l.m_7967_(low),"starter managed spawn");
  var lowNext=convert(l,low,"stray");
  try {
   require(PactWild.managed(lowNext)&&lowNext.getPersistentData().m_128451_("rpgleveling_level")==1&&
    lowNext.getPersistentData().m_128451_(PactWild.STAR)==0&&Math.abs(lowNext.m_21233_()-20)<.01,
    "starter managed conversion stays Lv1 zero-star and vanilla HP");
  }finally{lowNext.m_146870_();}
  // Untagged RPG mobs retain the ordinary mod's reroll policy, not an
  // independent ISEKAI star roll. Excluded/protected paths never gain stars.
  var ordinary=mob(l,"zombie");ordinary.m_7678_(x+.5,309,z+.5,0,0);
  unmanaged(l,ordinary,100);
  ordinary.m_6593_(net.minecraft.network.chat.Component.m_237113_("[Lv.100] "+ordinary.m_6095_().m_20676_().getString()));
  require(l.m_7967_(ordinary),"ordinary conversion source");
  var ordinaryNew=convert(l,ordinary,"drowned");
  try{
   require(!PactWild.managed(ordinaryNew)&&!ordinaryNew.m_7755_().getString().equals(ordinary.m_7755_().getString()),
     "unmanaged conversion no stars and no stale default label");
  }finally{ordinaryNew.m_146870_();}
  var protectedMob=mob(l,"skeleton");protectedMob.m_7678_(x+.5,309,z+.5,0,0);
  protectedMob.getPersistentData().m_128405_("rpgleveling_level",500);protectedMob.getPersistentData().m_128405_(PactWild.STAR,5);
  protectedMob.m_19880_().add("ik_foe");require(l.m_7967_(protectedMob),"protected conversion source");
  var excluded=convert(l,protectedMob,"stray");
  try{require(!excluded.getPersistentData().m_128441_(PactWild.STAR),"protected conversion does not inherit wild identity");}
  finally{excluded.m_146870_();}
  System.out.println("WILD NATIVE CONVERSION FORGE PASS");
 }
 // Let the actual RPG scaler install its normal unmanaged mob modifiers,
 // not synthetic attack attributes. This matches default natural max Lv100.
 static void unmanaged(ServerLevel level,Mob mob,int lv)throws ReflectiveOperationException{
  mob.getPersistentData().m_128405_("rpgleveling_level",lv);
  var key=ForgeRegistries.ENTITY_TYPES.getKey(mob.m_6095_());var rules=com.rpgleveling.config.ScalingRules.get();
  double intensity=com.rpgleveling.config.MobConfig.GLOBAL_INTENSITY.get()*rules.multiplierFor(key)*
   com.rpgleveling.data.MobRulesManager.multiplier(mob.m_6095_(),key)*rules.dimensionIntensity(level.m_46472_().m_135782_());
  var function=com.rpgleveling.mob.MobScaler.class.getDeclaredMethod("applyModifiers",Mob.class,int.class,double.class);
  function.setAccessible(true);function.invoke(null,mob,lv,intensity);
  crit(mob,0,1);
 }
 static float fireball(ServerLevel level,Mob owner,SmallFireball shot)throws ReflectiveOperationException{
  var cow=target(level);float hp=cow.m_21223_();
  var hit=SmallFireball.class.getDeclaredMethod("m_5790_",net.minecraft.world.phys.EntityHitResult.class);
  hit.setAccessible(true);hit.invoke(shot,new net.minecraft.world.phys.EntityHitResult(cow));
  return hp-cow.m_21223_();
 }
 static io.redspace.ironsspellbooks.entity.spells.ExtendedEvokerFang spellFang(ServerLevel l,Mob owner)throws ReflectiveOperationException{
  var spell=io.redspace.ironsspellbooks.api.registry.SpellRegistry.FANG_STRIKE_SPELL.get();
  var function=spell.getClass().getDeclaredMethod("getDamage",int.class,LivingEntity.class);
  function.setAccessible(true);
  float damage=(float)function.invoke(spell,3,owner);
  return new io.redspace.ironsspellbooks.entity.spells.ExtendedEvokerFang(l,0,0,0,0,0,owner,damage);
 }
 static float fang(ServerLevel level,EvokerFangs shot)throws ReflectiveOperationException{
  var cow=target(level);float hp=cow.m_21223_();
  var hit=shot.getClass().getDeclaredMethod("m_36944_",LivingEntity.class);hit.setAccessible(true);hit.invoke(shot,cow);
  return hp-cow.m_21223_();
 }
 static void fixedSpellDamage(net.minecraft.server.MinecraftServer server,ServerLevel l)throws ReflectiveOperationException{
  float[] fire=new float[3],magic=new float[3],nativeFang=new float[3];
  int i=0;
  for(int lv:new int[]{1,20,100}){
   var blaze=mob(l,"blaze");unmanaged(l,blaze,lv);
   var ball=new SmallFireball(l,blaze,1,0,0);MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(ball,l));
   fire[i]=fireball(l,blaze,ball);
   var archevoker=(Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("irons_spellbooks:archevoker")).m_20615_(l);
   unmanaged(l,archevoker,lv);
   var fang=spellFang(l,archevoker);MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(fang,l));
   magic[i]=fang(l,fang);
   var evoker=mob(l,"evoker");unmanaged(l,evoker,lv);
   var nativeSpell=new EvokerFangs(l,0,0,0,0,0,evoker);
   MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(nativeSpell,l));
   nativeFang[i]=fang(l,nativeSpell);
   if(lv==100){
    var fireSnap=ball.getPersistentData().m_128469_(PactWildRanged.MARK).m_6426_();
    var fangSnap=fang.getPersistentData().m_128469_(PactWildRanged.MARK).m_6426_();
    require(fireSnap.m_128459_("factor")>1&&fangSnap.m_128459_("factor")>1,"fixed native source persisted launch scaling");
    blaze.getPersistentData().m_128405_("rpgleveling_level",1);
    archevoker.getPersistentData().m_128405_("rpgleveling_level",1);
    MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(ball,l));MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(fang,l));
    require(ball.getPersistentData().m_128469_(PactWildRanged.MARK).equals(fireSnap)&&fang.getPersistentData().m_128469_(PactWildRanged.MARK).equals(fangSnap),
      "fixed spell launch snapshots immutable");
    var savedBall=ball.m_20240_(new CompoundTag());var loadedBall=new SmallFireball(l,blaze,1,0,0);loadedBall.m_20258_(savedBall);
    MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(loadedBall,l,true));
    require(loadedBall.getPersistentData().m_128469_(PactWildRanged.MARK).equals(fireSnap),"fireball reload persisted mark");
    var player=new ServerPlayer(server,l,new GameProfile(UUID.randomUUID(),"FixedSpellPlayer"));
    var playerBall=new SmallFireball(l,player,1,0,0);MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(playerBall,l));
    require(!playerBall.getPersistentData().m_128441_(PactWildRanged.MARK),"player fireball unchanged");
    ball.m_5602_(player);require(isolated(player.m_269291_().m_269453_(ball,player),target(l))==6,"changed fireball owner not amplified");
    var protectedTarget=target(l);protectedTarget.m_19880_().add("ik_pet");
    var spell=io.redspace.ironsspellbooks.api.registry.SpellRegistry.FANG_STRIKE_SPELL.get();
    require(isolated(spell.getDamageSource(fang,archevoker),protectedTarget)==6,"protected fang target not amplified");
    require(isolated(archevoker.m_269291_().m_269333_(archevoker),target(l))==6,"spell source never changes melee");
    // Prior supported kind saved before 0.3.15 lacked a discriminator.
    var oldArrow=new Arrow(l,blaze);oldArrow.m_36781_(2);
    MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(oldArrow,l));
    oldArrow.getPersistentData().m_128469_(PactWildRanged.MARK).m_128473_("kind");
    require(isolated(blaze.m_269291_().m_269418_(oldArrow,blaze),target(l))>6,"old saved arrow snapshot still works");
    var tower=Isekai.tower(server);var towerBlaze=mob(tower,"blaze");unmanaged(tower,towerBlaze,100);
    var towerBall=new SmallFireball(tower,towerBlaze,1,0,0);MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(towerBall,tower));
    require(!towerBall.getPersistentData().m_128441_(PactWildRanged.MARK),"Tower fireball remains scripted vanilla");
    var unmarkedBlaze=mob(l,"blaze");
    var unscaled=new SmallFireball(l,unmarkedBlaze,1,0,0);MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(unscaled,l));
    require(!unscaled.getPersistentData().m_128441_(PactWildRanged.MARK),"no RPG tag no amplification");
   }
   i++;
  }
  require(Math.abs(fire[0]-5)<.01&&fire[1]>fire[0]&&fire[2]>fire[1]&&fire[2]<=96,"actual fixed Blaze fireball "+Arrays.toString(fire));
  require(Math.abs(magic[0]-8)<.01&&magic[1]>magic[0]&&magic[2]>magic[1]&&magic[2]<=96,"actual Archevoker Fang Strike "+Arrays.toString(magic));
  require(Math.abs(nativeFang[0]-6)<.01&&nativeFang[1]>nativeFang[0]&&nativeFang[2]>nativeFang[1]&&nativeFang[2]<=96,
    "actual vanilla Evoker fang "+Arrays.toString(nativeFang));
  System.out.printf(Locale.ROOT,"WILD FIXED SPELL REAL Blaze=%s Archevoker=%s vanillaEvoker=%s%n",Arrays.toString(fire),Arrays.toString(magic),Arrays.toString(nativeFang));
  System.out.println("WILD FIXED SPELL DAMAGE FORGE PASS");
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
