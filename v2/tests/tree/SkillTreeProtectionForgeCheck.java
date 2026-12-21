package vn.isekai;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import vn.isekai.PactTreeProtection.Defense;

@Mod.EventBusSubscriber(modid="isekai")
public final class SkillTreeProtectionForgeCheck {
 static void check(boolean o,String why){if(!o)throw new AssertionError(why);}
 static ServerPlayer player(ServerStartedEvent event,ServerLevel world,String name,double x){
  var p=new ServerPlayer(event.getServer(),world,new GameProfile(UUID.randomUUID(),name)){
   // Server-side simulated player: keep vanilla effect storage, omit the client packet callback.
   @Override protected void m_142540_(net.minecraft.world.effect.MobEffectInstance e,net.minecraft.world.entity.Entity origin){}
   @Override protected void m_141973_(net.minecraft.world.effect.MobEffectInstance e,boolean update,net.minecraft.world.entity.Entity origin){}
  };
  var spawn=world.m_220360_();
  p.m_7678_(spawn.m_123341_()+x,318,spawn.m_123343_()+1,0,0);
  return p;
 }
 static void allocate(ServerPlayer p){
  var tree=new CompoundTag();tree.m_128405_("revision",1);tree.m_128405_("highest",4_000);
  tree.m_128359_("ranks","1".repeat(PactTreeBalance.COUNT-1));
  Isekai.data(p).m_128365_("skill_tree_400_v1",tree);
 }
 @SubscribeEvent public static void verified(ServerStartedEvent event){
  try{
   var world=event.getServer().m_129783_();
   var target=player(event,world,"PanelPve",1);
   var partner=player(event,world,"PanelPvp",2);
   allocate(target);allocate(partner);
   var sources=target.m_269291_();
   var fall=new LivingHurtEvent(target,sources.m_268989_(),20f);
   PactTreeAid.guard(fall);check(fall.getAmount()<20,"qualified fall");
   var lava=new LivingHurtEvent(target,sources.m_269233_(),20f);
   PactTreeAid.guard(lava);check(lava.getAmount()<20,"qualified contact hazard");
   var voidDamage=new LivingHurtEvent(target,sources.m_269341_(),20f);
   PactTreeAid.guard(voidDamage);check(voidDamage.getAmount()==20,"void/obligate damage unchanged");
   var boss=(WitherBoss)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft:wither")).m_20615_(world);
   var bossAtk=sources.m_269333_(boss);
   check(PactTreeAid.defense(bossAtk)==Defense.WITHER,"untagged vanilla boss");
   var hit=new LivingHurtEvent(target,bossAtk,20f);
   PactTreeAid.guard(hit);check(hit.getAmount()<20,"natural Wither damage");
   boss.m_19880_().add("scripted");
   check(PactTreeAid.defense(bossAtk)==Defense.EXCLUDED,"scripted boss unchanged");
   var pvp=sources.m_269075_(partner);
   PactTreeEffects.ignorePvp(new LivingAttackEvent(target,pvp,1));
   var laterFall=new LivingHurtEvent(target,sources.m_268989_(),20f);
   PactTreeAid.guard(laterFall);check(laterFall.getAmount()==20,"post-PvP hazard unchanged");
   var pveRescuer=player(event,world,"PanelRescue",3);allocate(pveRescuer);
   check(PactTreeAid.rescueThreshold(pveRescuer,60)==59,"eligible already-approved rescue gets duration adjustment");
   check(PactTreeAid.rescueThreshold(target,60)==60,"PvP history keeps original rescue timing");
   var caster=player(event,world,"PanelCaster",1.5);var ally=player(event,world,"PanelAlly",2.5);
   allocate(caster);allocate(ally);
   Pact.world(caster).m_128359_("t"+Isekai.id(caster),"fixtureAid");
   Pact.world(ally).m_128359_("t"+Isekai.id(ally),"fixtureAid");
   var zombie=(Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft:zombie")).m_20615_(world);
   zombie.m_7678_(caster.m_20185_()+2.5,318,caster.m_20189_(),0,0);
   check(world.m_7967_(zombie)&&Pact.targets(caster,12).contains(zombie),"eligible actual PvE target in reach");
   Pact.set(caster,"mana",90);
   int extra=0;
   for(int i=0;i<230;i++){
    Pact.set(ally,"mana",0);PactTreeAid.restore(caster,ally,6);extra+=Pact.n(ally,"mana")-6;
   }
   int expected=230*PactTreeProtection.mana(PactTreeServer.allocation(caster),6,0)/PactTreeProtection.ONE_MANA;
   check(expected==12&&extra==expected&&90-Pact.n(caster,"mana")==expected,
      "bounded whole units transferred exactly from caster: extra="+extra+" donor="+Pact.n(caster,"mana"));
   ward(event,caster,ally,zombie);
   Pact.world(ally).m_128359_("t"+Isekai.id(ally),"incorrectTeam");
   for(int i=0;i<230;i++){Pact.set(ally,"mana",0);PactTreeAid.restore(caster,ally,6);check(Pact.n(ally,"mana")==6,"foreign team kept baseline");}
   zombie.m_146870_();
   System.out.println("TREE PROTECTION FORGE PASS");
  }catch(Throwable t){
   System.out.println("TREE PROTECTION FORGE FAIL "+t);t.printStackTrace();throw new AssertionError(t);
  }
 }

 @SuppressWarnings("unchecked")
 static void ward(ServerStartedEvent event,ServerPlayer caster,ServerPlayer ally,Mob zombie)throws Exception{
  // Populate the exact look-up used by a real online caster, but never register a networkless
  // simulation in the server's ticking/broadcast player list.
  var players=event.getServer().m_6846_();
  var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("f_11197_");
  field.setAccessible(true);
  var lookup=(java.util.Map<UUID,ServerPlayer>)field.get(players);
  lookup.put(Isekai.id(caster),caster);
  try{
   PactTreeAid.support(caster,java.util.List.of(ally),14);
   var effect=ally.m_21124_(net.minecraft.world.effect.MobEffects.f_19617_);
   check(effect!=null&&effect.m_19557_()==120,"real paid Absorption path remains 120 vanilla ticks");
   var pvp=new LivingDamageEvent(ally,ally.m_269291_().m_269075_(caster),5f);
   PactTreeAid.absorb(pvp);
   check(pvp.getAmount()==5,"tree ward never absorbs PvP");
   var hit=new LivingDamageEvent(ally,ally.m_269291_().m_269333_(zombie),5f);
   PactTreeAid.absorb(hit);
   float expected=5f-PactTreeProtection.shield(PactTreeServer.allocation(caster),4f);
   check(Math.abs(hit.getAmount()-expected)<.0001f&&expected<5,"true targeted ally PvE shield");
   PactTreeAid.support(caster,java.util.List.of(ally),14);
   var repeated=new LivingDamageEvent(ally,ally.m_269291_().m_269333_(zombie),5f);
   PactTreeAid.absorb(repeated);
   check(repeated.getAmount()==5,"no stacking or fresh shield on same active effect");
  }finally{lookup.remove(Isekai.id(caster));}
 }
}
