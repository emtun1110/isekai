package vn.isekai;
import java.util.*;
import java.math.BigInteger;
import net.minecraft.server.level.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import com.rpgleveling.player.*;
import com.mojang.authlib.GameProfile;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import top.theillusivec4.champions.common.capability.ChampionCapability;
import top.theillusivec4.champions.common.rank.RankManager;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactMobXpForgeCheck {
 static ServerLevel level;
 static MinecraftServer server;
 static int ticks,x,z; static boolean done;
 static void need(boolean b,String what){if(!b)throw new AssertionError(what);}
 static PlayerLevelData data(ServerPlayer p){return p.getCapability(PlayerLevelProvider.PLAYER_LEVEL).resolve().orElseThrow();}
 static ServerPlayer player(int lv,int id){
  var p=new ServerPlayer(server,level,new GameProfile(new UUID(412026,100+id),"MobXpProbe"+id)){
   @Override public void m_213846_(net.minecraft.network.chat.Component c){}
   @Override public void m_5661_(net.minecraft.network.chat.Component c,boolean overlay){}
  };
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(server,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
   @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
  },p);
  p.m_143403_(GameType.SURVIVAL);data(p).setLevel(lv);p.m_7678_(x+.5,309,z+.5,0,0);
  if(lv==500){var b=Isekai.book(p);b.save("rpg500",BigInteger.ONE);b.save("asc",BigInteger.ONE);b.save("ascN",BigInteger.valueOf(12));b.save("ascXP",BigInteger.ZERO);}
  return p;
 }
 static Mob mob(String name,int lv,int stars,boolean managed){
  var m=(Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft",name)).m_20615_(level);
  m.m_7678_(x+.5,309,z+.5,0,0);m.m_21530_();m.m_21557_(true);
  var d=m.getPersistentData();d.m_128405_("rpgleveling_level",lv);
  if(managed){d.m_128405_(PactWild.STAR,stars);d.m_128379_(PactWild.LEVEL_FINAL,true);}
  ChampionCapability.getCapability(m).ifPresent(c->c.getServer().setRank(RankManager.getEmptyRank()));
  return m;
 }
 static BigInteger asc(ServerPlayer p){var b=Isekai.book(p);return Ascension.total(b.read("ascN")).add(b.read("ascXP"));}
 static int earned(PlayerLevelData d,int beforeLevel,double beforeXp){
  double xp=d.getXp()-beforeXp;
  for(int level=beforeLevel;level<d.getLevel();level++)xp+=PlayerLevelData.xpForNextLevel(level);
  return (int)Math.round(xp);
 }
 static int kill(String name,int lv,int stars,boolean managed,ServerPlayer actor){
  var m=mob(name,lv,stars,managed);
  need(PactWild.balancedXp(m)&&PactWild.skipRpg(m),"one owner for "+name);
  level.m_6907_().add(actor);
  try{
   need(level.m_7967_(m),"real spawn "+name);
   need(m.getPersistentData().m_128451_("rpgleveling_level")==lv,"retain monster level "+name);
   var d=data(actor);double before=d.getXp();BigInteger prev=asc(actor);int pl=d.getLevel();
   int expected=PactMobXp.award(PactWild.xpBoostPool(m,stars,PactWild.reward(com.rpgleveling.config.PlayerConfig.XP_KILL_BASE.get(),
         com.rpgleveling.config.PlayerConfig.XP_PER_MOB_LEVEL.get(),lv,stars,PactWild.xpSpecies(m,stars),1)),lv,PactTowerXp.playerLevel(actor),1);
   need(m.m_6469_(actor.m_269291_().m_269075_(actor),m.m_21233_()*20)&&!m.m_6084_(),"actual native death "+name);
   need(m.getPersistentData().m_128471_(PactWild.PAID),"kill receipt "+name);
   int got=pl==500?asc(actor).subtract(prev).intValueExact():earned(d,pl,before);
   need(got==expected,"exact real reward "+name+" got="+got+" expected="+expected);
   var event=new LivingDeathEvent(m,actor.m_269291_().m_269075_(actor));
   PactWild.death(event);PactWild.ascensionKill(actor,75,event);com.rpgleveling.event.CommonEvents.onLivingDeath(event);
   need(pl==500?asc(actor).subtract(prev).intValueExact()==got:earned(d,pl,before)==got,"duplicate prevention "+name);
   if(pl==500)need(d.getXp()==before,"capped RPG XP not silently accumulated");
   return got;
  }finally{level.m_6907_().remove(actor);m.m_146870_();}
 }
 static void party(){
  var members=List.of(player(90,11),player(90,12),player(90,13),player(90,14));
  var m=mob("zombie",90,0,true);level.m_6907_().addAll(members);
  try{
   need(level.m_7967_(m),"party mob spawned");
   var a=members.get(0);var b=members.get(1);var healer=members.get(2);
   PactWild.damage(new net.minecraftforge.event.entity.living.LivingDamageEvent(m,a.m_269291_().m_269075_(a),20));
   PactWild.damage(new net.minecraftforge.event.entity.living.LivingDamageEvent(m,b.m_269291_().m_269075_(b),10));
   PactWild.support(healer,a,8);
   need(PactWild.hits.get(m).size()==3,"attackers plus support");
   var initial=members.stream().map(p->data(p).getXp()).toList();
   int expected=PactWild.reward(com.rpgleveling.config.PlayerConfig.XP_KILL_BASE.get(),com.rpgleveling.config.PlayerConfig.XP_PER_MOB_LEVEL.get(),90,0,PactWild.xpSpecies(m,0),1);
   need(m.m_6469_(a.m_269291_().m_269075_(a),m.m_21233_()*20)&&!m.m_6084_(),"party actual death");
   int sum=0;
   for(int i=0;i<members.size();i++){int delta=(int)(data(members.get(i)).getXp()-initial.get(i));need(i==3?delta==0:delta>0,"party contributor/AFK "+i);sum+=delta;}
   need(sum==PactMobXp.boostPool(expected),"one conserved same-level party pool");
  }finally{level.m_6907_().removeAll(members);m.m_146870_();}
 }
 static void capOverflow(){
  var actor=player(499,21);var d=data(actor);
  int amount=Integer.MAX_VALUE;
  long expected=(long)(d.getXp()+amount-PlayerLevelData.xpForNextLevel(499));
  PactWild.grantKillXp(actor,amount);
  need(d.getLevel()==500&&asc(actor).equals(BigInteger.valueOf(expected)),"Lv499->500 extreme XP carry "+asc(actor)+" expected="+expected);
  var before=asc(actor);
  PactWild.grantKillXp(actor,amount);
  need(asc(actor).subtract(before).equals(BigInteger.valueOf(amount)),"post-cap extreme reward conserved");
  System.out.println("XP CAP OVERFLOW NATIVE PASS "+expected);
 }
 static void randomLevels(){
  var veteran=player(500,20);
  Isekai.book(veteran).save("ascN",BigInteger.valueOf(12000));
  level.m_6907_().add(veteran);
  try{
   for(String type:List.of("zombie","creeper","slime")){
    var m=(Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft",type)).m_20615_(level);
    m.m_7678_(x+.5,309,z+.5,0,0);
    PactWild.prepare(level,m);
    var d=m.getPersistentData();
    need(PactWild.reference(m,List.of(veteran))==12500,"effective progression reference");
    boolean original=type.equals("zombie");
    int lv=d.m_128451_(original?"rpgleveling_level":PactWild.TARGET_LEVEL);
    need(original||!d.m_128441_("rpgleveling_level"),"native rarity scaler gets its normal chance");
    need(lv>=12000&&d.m_128471_(PactWild.LEVEL_FINAL),"spawn level above old ceiling "+type+" "+lv);
    need(type.equals("zombie")?PactWild.managed(m):d.m_128471_(PactWild.LEVEL_ONLY),"eligible species "+type);
    float base=m.m_21233_();
    ChampionCapability.getCapability(m).ifPresent(c->c.getServer().setRank(RankManager.getEmptyRank()));
    double oldChance=com.rpgleveling.config.MobConfig.ELITE_CHANCE.get();
    try{
     if(!original)com.rpgleveling.config.MobConfig.ELITE_CHANCE.set(1d);
     need(level.m_7967_(m),"random actual native spawn "+type);
    }finally{if(!original)com.rpgleveling.config.MobConfig.ELITE_CHANCE.set(oldChance);}
    need(original||d.m_128451_("rpgleveling_rarity")>0,"native rarity preserved");
    need(d.m_128451_("rpgleveling_level")==lv&&!d.m_128441_(PactWild.TARGET_LEVEL),"target level committed once");
    if(type.equals("slime"))need(PactWild.slimeSplitName((net.minecraft.world.entity.monster.Slime)m,m.m_7770_())==null,
        "random level native slime label remains splittable");
    need(m.m_21233_()>base&&m.m_7755_().getString().startsWith("[Lv."+lv+"] "),"stats and label agree "+type);
    float hp=m.m_21233_();var nbt=m.m_20240_(new net.minecraft.nbt.CompoundTag());
    m.m_146870_();
    var restored=(Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft",type)).m_20615_(level);
    restored.m_20258_(nbt);
    need(!PactWild.resolvePending(restored,9999,1),"saved level never rerolled");
    PactWild.scale(level,restored);
    need(restored.getPersistentData().m_128451_("rpgleveling_level")==lv&&restored.m_21233_()==hp,"native NBT level and modifiers stable");
    restored.m_146870_();
   }
   var scripted=(Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft","zombie")).m_20615_(level);
   scripted.m_19880_().add("ik_npc");PactWild.prepare(level,scripted);
   need(!scripted.getPersistentData().m_128441_("rpgleveling_level"),"scripted excluded");
   scripted.m_146870_();
  }finally{level.m_6907_().remove(veteran);}
  System.out.println("WILD RANDOM NATIVE PASS effective level and saved spawn identity");
 }
 @SubscribeEvent public static void start(ServerStartedEvent e){
  server=e.getServer();level=server.m_129783_();var pos=level.m_220360_();
  x=((pos.m_123341_()>>4)<<4)+5;z=((pos.m_123343_()>>4)<<4)+5;
  level.m_6325_(x>>4,z>>4);for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++)level.m_7731_(new BlockPos(x+i,308,z+j),Island.block("stone"),3);
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(done||level==null||e.phase!=TickEvent.Phase.END||++ticks!=60)return;
  done=true;
  try{
   int zombie=kill("zombie",90,0,true,player(90,1));
   int warden=kill("warden",90,0,false,player(90,2));
   int weak=kill("zombie",45,0,true,player(90,3));
   int strong=kill("zombie",135,0,true,player(90,4));
   int elite=kill("zombie",90,3,true,player(90,5));
   int capped=kill("zombie",500,0,true,player(500,6));
   var starter=player(1,7);int starterReward=kill("zombie",100,0,true,starter);
   need(data(starter).getLevel()>11&&starterReward>=21000&&starterReward<=21100,"actual boosted starter XP="+starterReward+" Lv="+data(starter).getLevel());
   int muchHigher=kill("zombie",500,0,true,player(100,8));
   need(muchHigher>=21190&&muchHigher<=21200,"Lv100 vs Lv500 "+muchHigher);
   need(zombie==2605&&warden==38810&&elite==5635,"exact tier uplift "+zombie+"/"+warden+"/"+elite);
   need(warden>=zombie*6&&weak<zombie&&strong>zombie&&elite>zombie&&capped>75,"difficulty and cap award ordering");party();
   var protectedMob=mob("warden",90,0,false);protectedMob.m_19880_().add("ik_foe");
   need(!PactWild.balancedXp(protectedMob),"scripted Tower actor unchanged");protectedMob.m_146870_();
   var unscaled=mob("warden",90,0,false);unscaled.getPersistentData().m_128379_("rpgleveling_no_scale",true);
   need(!PactWild.balancedXp(unscaled),"no-scale actor unchanged");unscaled.m_146870_();
   capOverflow();
   randomLevels();
   PactTowerXpForgeCheck.verify(server);
   PactBossPartyHpForgeCheck.verify();
   System.out.println("MOB XP NATIVE PASS zombie="+zombie+" warden="+warden+" weak="+weak+" strong="+strong+" elite="+elite+" capped="+capped+" starter="+starterReward+" starterLv="+data(starter).getLevel()+" muchHigher="+muchHigher);
  }catch(Throwable t){t.printStackTrace();System.out.println("MOB XP NATIVE FAIL "+t);}
 }
}
