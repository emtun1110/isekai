package vn.isekai;

import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid="isekai")
public final class SkillTreeRemainingForgeCheck {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 static ServerPlayer player(ServerStartedEvent event,ServerLevel world,String name,double x){
  var p=new ServerPlayer(event.getServer(),world,new GameProfile(UUID.randomUUID(),name)){
   @Override protected void m_142540_(MobEffectInstance e,Entity source){}
   @Override protected void m_141973_(MobEffectInstance e,boolean update,Entity source){}
   @Override protected void m_7285_(MobEffectInstance e){}
  };
  // Exercise the real dedicated-server event stack; only discard client-bound notifications.
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(event.getServer(),
   new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND),p){
    @Override public void m_9829_(net.minecraft.network.protocol.Packet<?> packet){}
   };
  var spawn=world.m_220360_();
  p.m_7678_(spawn.m_123341_()+x,318,spawn.m_123343_()+1,0,0);
  return p;
 }
 static void allocate(ServerPlayer p){
  var tag=new CompoundTag();tag.m_128405_("highest",4000);tag.m_128405_("revision",1);
  tag.m_128359_("ranks","1".repeat(PactTreeBalance.COUNT-1));Isekai.data(p).m_128365_("skill_tree_400_v1",tag);
 }
 @SubscribeEvent public static void start(ServerStartedEvent event){
  try{
   var world=event.getServer().m_129783_();
   var a=player(event,world,"PveA",1);var b=player(event,world,"PvpB",2);
   allocate(a);allocate(b);
   var z=(Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft:zombie")).m_20615_(world);
   z.m_7678_(a.m_20185_()+3,318,a.m_20189_(),0,0);check(world.m_7967_(z),"actual ordinary Mob");
   var hit=a.m_269291_().m_269333_(z);
   float hp=a.m_21233_();a.m_21153_(hp-2);float current=a.m_21223_();
   PactTreeRemaining.hostileHit(new LivingHurtEvent(a,hit,1f));
   check(a.m_21233_()>hp&&a.m_21223_()==current,"true max HP with no free healing");
   var unrelated=new LivingKnockBackEvent(a,1f,3,0);
   PactTreeRemaining.footing(unrelated);
   check(unrelated.getStrength()==1,"even aligned knockback needs exact native damage path");
   a.m_21153_(a.m_21233_());
   PactTreeRemaining.earlyPvp(new AttackEntityEvent(a,b));
   check(a.m_21233_()==hp&&a.m_21223_()<=hp,"base restored before PvP action");
   PactTreeRemaining.hostileHit(new LivingHurtEvent(a,hit,1f));
   check(a.m_21233_()==hp,"cannot reactivate during same PvP context");

   var k=player(event,world,"NativeKb",1);allocate(k);
   var field=ServerPlayer.class.getDeclaredField("f_8921_");field.setAccessible(true);field.setInt(k,0);
   k.m_20256_(Vec3.f_82478_);
   int uses=PactTreeRemaining.knockbackUses;
   boolean hurt=k.m_6469_(k.m_269291_().m_269333_(z),2f);
   check(hurt&&PactTreeRemaining.knockbackUses==uses+1,"true native melee hurt emitted exactly one source-bound knockback: hurt="+hurt+" count="+(PactTreeRemaining.knockbackUses-uses));

   var cast=player(event,world,"PveCaster",1);var far=player(event,world,"PveFar",33.2);
   var near=player(event,world,"PveNear",3);var outsider=player(event,world,"FarForeign",33.2);
   allocate(cast);
   for(var p:List.of(cast,far,near))Pact.world(p).m_128359_("t"+Isekai.id(p),"aidCheck");
   for(var p:List.of(far,near,outsider))p.m_21153_(p.m_21233_()-2);
   check(PactTreeRemaining.extendedHeal(cast,List.of(cast,near),List.of(cast,near,far,outsider)).equals(List.of(far)),
      "narrow bonus, same-party LOS, no base or foreign duplicate");
   check(PactTreeRemaining.extendedHeal(cast,List.of(cast,near,near,near,near),List.of(far)).isEmpty(),"party cap preserved");
   Pact.set(cast,"mana",40);
   Pact.set(cast,"cd2",Star.now()+9);
   long expiry=1000L*Pact.n(cast,"cd2");float before=near.m_21223_();
   check(!PactTreeRemaining.earlyAllyCleanse(cast,2,14,expiry-1,List.of(near)),"never expedite before actual successful ally cleanse");
   near.m_7292_(new MobEffectInstance(MobEffects.f_19614_,180,0));
   PactTreeRemaining.recordAllyCleanse(cast,near,2,9);
   check(near.m_21124_(MobEffects.f_19614_)==null,"real vanilla poison removed");
   near.m_7292_(new MobEffectInstance(MobEffects.f_19614_,180,0));
   check(!PactTreeRemaining.earlyAllyCleanse(cast,2,14,expiry-1_000,List.of(near))&&Pact.n(cast,"mana")==40,"early outside tiny window untouched");
   check(PactTreeRemaining.earlyAllyCleanse(cast,2,14,expiry-1,List.of(near))&&Pact.n(cast,"mana")==26&&
      near.m_21124_(MobEffects.f_19614_)==null&&near.m_21223_()==before,"real conditional early cleanse pays full cost without healing");
   near.m_7292_(new MobEffectInstance(MobEffects.f_19614_,180,0));
   check(!PactTreeRemaining.earlyAllyCleanse(cast,2,14,expiry-1,List.of(near))&&Pact.n(cast,"mana")==26,"no duplicate early spend");
   z.m_146870_();System.out.println("TREE REMAINING FORGE PASS");
  }catch(Throwable failure){
   System.out.println("TREE REMAINING FORGE FAIL "+failure);failure.printStackTrace();throw new AssertionError(failure);
  }
 }
}
