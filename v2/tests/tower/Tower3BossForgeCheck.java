package vn.isekai;
import java.math.BigInteger;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.GameType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityMobGriefingEvent;
import net.minecraftforge.event.entity.EntityTeleportEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModList;

@Mod.EventBusSubscriber(modid="isekai")
public final class Tower3BossForgeCheck {
 static void req(boolean yes,String msg){if(!yes)throw new AssertionError(msg);}
 static ServerPlayer player(MinecraftServer server,ServerLevel level,int n){
  var p=new ServerPlayer(server,level,new GameProfile(new UUID(330,n),"BossProbe"+n)){
   @Override public void m_213846_(net.minecraft.network.chat.Component c){}
   @Override public void m_5661_(net.minecraft.network.chat.Component c,boolean action){}
  };
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(server,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
   @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
  },p);
  p.m_143403_(GameType.SURVIVAL);p.m_8959_();
  // Synthetic players have not experienced normal login ticks. Clear
  // only the exact vanilla spawn grace; never bypass hurt pipeline.
  try{
   var grace=ServerPlayer.class.getDeclaredField("f_8921_");grace.setAccessible(true);
   int initial=grace.getInt(p);grace.setInt(p,0);req(grace.getInt(p)==0,"actual spawn grace cleared");
   System.out.println("TOWER3 TEST ACTOR spawnGrace="+initial+"->"+grace.getInt(p)+" changingDimension="+p.m_8958_());
  }catch(ReflectiveOperationException ex){throw new AssertionError(ex);}
  return p;
 }
 static int maxSkill(){
  int value=0;for(int f=1;f<=42;f++)value=Math.max(value,PactGearCatalog.power(f,12,20));return value;
 }
 static void timeModel(){
  int skill=maxSkill();req(skill>500,"XII +20 real gear curve");
  for(int floor:new int[]{2500,2505,100000000})for(int n=1;n<=5;n++)for(boolean risk:new boolean[]{false,true}){
   var s=new Stage(BigInteger.valueOf(floor),risk,risk);var life=new Titan.Life(s,n);
   long original=life.hp;int seconds=0,attacks=0,phaseChanges=0;
   // Optimistic full-party synchronized XII+20 hits and one real Titan
   // counter each six seconds. This is an upper-bound attack-rate model,
   // not a claim about human kill times or every skill.
   while(life.hp>0&&seconds<30000){
    if(life.lock>0){life.lock--;seconds++;continue;}
    int phase=life.phase;
    for(int i=0;i<n&&life.lock==0&&life.hp>0;i++){
     long amount=skill;
     if(seconds%6==0)amount+=Titan.bonus(life.base,skill);
     life.take(amount);attacks++;
    }
    if(life.phase!=phase)phaseChanges++;
    seconds++;
   }
   req(life.hp==0&&phaseChanges==life.phases-1&&seconds>=2*(life.phases-1),"real phase model bounded "+floor+" "+n+" "+risk);
   req(original==PactBossScale.total(floor,n,risk?114:100),"exact party risk scale");
   System.out.println("TOWER3 COMBAT MODEL floor="+floor+" party="+n+" risk="+risk+" hp="+original+" maxSkill="+skill+" optimisticSec="+seconds+" attacks="+attacks+" unchangedStageCoins="+s.coins(false));
  }
 }
 @SubscribeEvent public static void tower3BossStartup(ServerStartedEvent event){
  var server=event.getServer();var level=Isekai.tower(server);var game=(Isekai)ModList.get().getModContainerById("isekai").orElseThrow().getMod();
  try{
   timeModel();
   var nativeKinds=new HashSet<String>();int id=7;
   for(int floor=125;floor<1000&&nativeKinds.size()<4;floor+=5){
    String kind=PactMutants.bossSpecies(BigInteger.valueOf(floor));if(kind==null||!nativeKinds.add(kind))continue;
    var room=new Isekai.Room(id,new Stage(BigInteger.valueOf(floor),false,false),false);
    game.rooms.put(id,room);var run=new PactAscent.Run();PactAscent.runs.put(room,run);
    var p=player(server,level,floor);room.party.add(Isekai.id(p));run.count=1;Isekai.set(p,"inside",1);room.spire.enter(room,p);
    Isekai.at(level,room,"forceload add ~-12 ~-12 ~12 ~12");
    req(new ArenaCache().prepare(level,room),"arena prep");
    p.m_7678_(room.x+.5,80,3.5,0,0);PactTerrain.start(level,room,List.of(p));room.phase=room.plan.waves-1;
    req(Isekai.wave(level,room),"actual native wave "+kind);
    req(room.chief instanceof Mob&&PactMutants.towerActor(room.chief)&&kind.equals(PactMutants.id(room.chief).m_135815_()),"actual native chief "+kind+" got "+room.chief);
    var m=(Mob)room.chief;
    req(Titan.alive.containsKey(m)&&Titan.hp(m)==Titan.max(m),"native Titan binding");
    req(Titan.max(m)==PactBossScale.solo(floor),"scaled pool");
    var life=Titan.alive.get(m);
    long oldLife=life.hp;
    var combatHit=new net.minecraftforge.event.entity.living.LivingDamageEvent(m,p.m_269291_().m_269075_(p),(float)Math.max(1,oldLife/life.phases));
    Titan.damage(combatHit);
    req(life.hp<oldLife&&life.phase>=1&&life.hp>0,"native boss actual virtual phase damage");

    m.m_6710_(p);
    float hpBefore=p.m_21223_();
    req(PactTowerVariety.participant(level,room,p),"actual same-room actor before native hit");
    boolean nativeAttack=m.m_7327_(p);
    System.out.println("TOWER3 NATIVE MELEE DIAGNOSTIC "+kind+" result="+nativeAttack+" hp="+hpBefore+"->"+p.m_21223_()+" target="+(m.m_5448_()==p)+" invulnerable="+p.m_6673_(m.m_269291_().m_269333_(m)));
    if(kind.equals("mutant_creeper"))req(nativeAttack&&p.m_21223_()<hpBefore&&hpBefore-p.m_21223_()<=14.001f,"actual bounded native melee after login grace");
    else {
     req(m instanceof fuzs.mutantmonsters.animation.AnimatedEntity,"native animated mutant");
     var animated=(fuzs.mutantmonsters.animation.AnimatedEntity)m;
     // A freshly spawned AI actor has not ticked onto its arena floor. Native
     // zombie requires grounded state; Enderman's attack return is false while
     // animation selection is real, random teleport branch can defer it.
     for(int attempt=0;attempt<32&&!animated.isAnimationPlaying();attempt++){m.m_6853_(true);m.m_7327_(p);}
     req(animated.isAnimationPlaying(),"native attack animation actually selected "+kind);
     System.out.println("TOWER3 NATIVE ATTACK ANIMATION "+kind+" active="+animated.isAnimationPlaying());
    }
    if(kind.equals("mutant_skeleton")){
     var arrow=new fuzs.mutantmonsters.world.entity.projectile.MutantArrow(level,m);
     MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(arrow,level));
     req(arrow.m_19880_().contains(PactMutants.TOWER),"actual native arrow owner room snapshot");
     var ranged=new LivingHurtEvent(p,m.m_269291_().m_269418_(arrow,m),40);
     PactMutants.towerNativeHit(ranged);req(!ranged.isCanceled()&&ranged.getAmount()==14,"native ranged cap");
    }
    var same=new LivingHurtEvent(p,m.m_269291_().m_269333_(m),120);
    PactMutants.towerNativeHit(same);req(!same.isCanceled()&&same.getAmount()==14,"native damage cap and participant");
    var outsider=player(server,level,10000+floor);outsider.m_7678_(room.x+.5,80,4,0,0);
    var outsiderTarget=new net.minecraftforge.event.entity.living.LivingChangeTargetEvent(m,outsider,net.minecraftforge.event.entity.living.LivingChangeTargetEvent.LivingTargetType.MOB_TARGET);
    PactMutants.towerNativeTarget(outsiderTarget);req(outsiderTarget.getNewTarget()==null,"native target rejects outsider");
    var foreign=new LivingHurtEvent(outsider,m.m_269291_().m_269333_(m),120);
    PactMutants.towerNativeHit(foreign);req(foreign.isCanceled(),"isolated native outsider");
    var grief=new EntityMobGriefingEvent(m);MinecraftForge.EVENT_BUS.post(grief);req(grief.getResult()==Event.Result.DENY,"native grief blocked");
    var tele=new EntityTeleportEvent(m,room.x+200,80,0);PactMutants.towerNativeTeleport(tele);
    req(tele.isCanceled(),"native room teleport boundary");
    var drops=new net.minecraftforge.event.entity.living.LivingDropsEvent(m,m.m_269291_().m_269264_(),new ArrayList<>(),0,false);
    drops.getDrops().add(new net.minecraft.world.entity.item.ItemEntity(level,room.x,80,0,new net.minecraft.world.item.ItemStack(Economy.item("minecraft:dirt"))));
    PactMutants.loot(drops);req(drops.getDrops().isEmpty(),"no native independent loot");
    var mutantChild=net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(new net.minecraft.resources.ResourceLocation("mutantmonsters:creeper_minion")).m_20615_(level);
    var child=new EntityJoinLevelEvent(mutantChild,level);PactMutants.join(child);req(child.isCanceled(),"no uncounted native summoned children");
    if(kind.equals("mutant_zombie")){req(m.m_20240_(new net.minecraft.nbt.CompoundTag()).m_128451_("Lives")==0,"native resurrection disabled; Titan owns phases");}
    System.out.println("TOWER3 NATIVE BOSS "+kind+" floor="+floor+" hp="+Titan.max(m)+" nativeAttackInvocation="+nativeAttack+" hpBefore="+hpBefore+" hpAfter="+p.m_21223_()+"");
    Isekai.clean(level,room);Isekai.at(level,room,"forceload remove ~-12 ~-12 ~12 ~12");game.rooms.remove(id);PactAscent.runs.remove(room);
   }
   req(nativeKinds.size()==4,"all four native boss wave spawns");
   var battle=new Isekai.Room(7,new Stage(BigInteger.valueOf(555),false,false),false);battle.phase=2;
   game.rooms.put(7,battle);PactAscent.runs.put(battle,new PactAscent.Run());
   Isekai.at(level,battle,"forceload add ~-12 ~-12 ~12 ~12");
   var actualRoles=new HashSet<TowerCombatRoles.Role>();
   for(int slot=2;slot<8;slot++){
     String cmd="summon minecraft:zombie ~"+(slot-4)+" ~ ~2 {PersistenceRequired:1b,ForgeData:{rpgleveling_no_scale:1b},Tags:[\"ik_foe\",\"ik_room_7\"],Health:180f,Attributes:[{Name:\"minecraft:generic.max_health\",Base:180d},{Name:\"minecraft:generic.attack_damage\",Base:12d},{Name:\"minecraft:generic.armor\",Base:5d}]}";
     req(PactTowerVariety.summon(level,battle,cmd,false,slot)>0,"role live spawn "+slot);
   }
   var mobs=level.m_6443_(Mob.class,new net.minecraft.world.phys.AABB(battle.x-15,60,-15,battle.x+15,100,15),
    actor->actor.m_19880_().contains("ik_room_7")&&actor.m_19880_().contains("ik_foe"));
   for(var actor:mobs){
     var role=TowerCombatRoles.of(actor);actualRoles.add(role);
     if(role==TowerCombatRoles.Role.RANGED)req(actor instanceof net.minecraft.world.entity.monster.AbstractSkeleton,"real bow AI");
     if(role==TowerCombatRoles.Role.CASTER)req(actor instanceof net.minecraft.world.entity.monster.Witch,"real witch AI");
     if(role==TowerCombatRoles.Role.SUMMONER)req(actor instanceof net.minecraft.world.entity.monster.Evoker,"native fang caster");
     var stats=PactTowerProgressionData.get(level).at(battle.plan.depth);
     var tags=actor.getPersistentData();
     double full=PactTowerProgression.targetHp(stats,PactTowerStats.member(battle),false);
     double logical=PactTowerStats.logical(actor)?tags.m_128459_(PactTowerStats.MAX):actor.m_21233_();
     req(Math.abs(logical-full)<.001,"fixed floor actual/logical HP "+role+": "+logical+" expected "+full);
     req(Math.abs(tags.m_128459_(PactTowerStats.ATTACK)-stats.attack())<.001,"fixed floor attack "+role);
     req(Math.abs(actor.m_21051_(Attributes.f_22284_).m_22115_()-stats.armor())<.001,"fixed floor armor "+role);
     double nativeSpeed=tags.m_128459_("ikTowerNativeSpeed051");
     req(nativeSpeed>0&&Math.abs(actor.m_21051_(Attributes.f_22279_).m_22115_()-nativeSpeed*(1+stats.speedBonus()))<.001,"species speed plus shared progression "+role);
   }
   req(mobs.size()==6&&actualRoles.size()==6,"all six ordinary roles, no added counted actors "+actualRoles+" size="+mobs.size());
   Isekai.clean(level,battle);Isekai.at(level,battle,"forceload remove ~-12 ~-12 ~12 ~12");game.rooms.remove(7);PactAscent.runs.remove(battle);
   System.out.println("TOWER3 ROLE FORGE PASS "+actualRoles);
   System.out.println("TOWER3 BOSS FORGE PASS");
  }catch(Throwable t){System.out.println("TOWER3 BOSS FORGE FAIL");t.printStackTrace();}
 }
}
