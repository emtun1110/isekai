package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.PlayLevelSoundEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactShadowVeil {
 private static final UUID SPEED=UUID.fromString("266c94f6-c9e8-4c5e-ba3b-5d27bb7bf3b8");
 private record Veil(ServerLevel level,PactShadowVeilClock clock,int page){}
 private static final Map<ServerPlayer,Veil> states=new IdentityHashMap<>();
 static void start(ServerPlayer p,int seconds){start(p,seconds,null);}
 static void start(ServerPlayer p,int seconds,Runnable after){
  if(!p.m_6084_()||states.containsKey(p))return;
  var level=p.m_284548_();
  states.put(p,new Veil(level,new PactShadowVeilClock(level,level.m_46467_(),seconds,after),Pact.n(p,"page")));
  var speed=p.m_21051_(Attributes.f_22279_);
  if(speed!=null){speed.m_22120_(SPEED);speed.m_22118_(new AttributeModifier(SPEED,"ISEKAI Ẩn Thân",.15,AttributeModifier.Operation.MULTIPLY_TOTAL));}
  PactShadowFxServer.play(p,PactShadowFxPlan.VANISH,p.m_20182_(),p.m_20182_(),-1,10,0);
  announce(p,true);
  PactBossFocus.vanish(p);
  for(var mob:level.m_6443_(Mob.class,p.m_20191_().m_82400_(96),m->m.m_5448_()==p))clear(mob);
 }
 public static boolean active(ServerPlayer p){
  var v=states.get(p);
  return v!=null&&Pact.n(p,"page")==v.page&&v.clock.valid(p.m_284548_(),v.level.m_46467_(),p.m_6084_());
 }
 static boolean effectPending(ServerPlayer p){return states.containsKey(p);}
 static long effectTicks(ServerPlayer p){var v=states.get(p);return v==null?0:v.clock.remaining(p.m_284548_(),v.level.m_46467_(),p.m_6084_());}
 static boolean cancel(ServerPlayer p){
  var v=states.remove(p);if(v==null)return false;
  var speed=p.m_21051_(Attributes.f_22279_);if(speed!=null)speed.m_22120_(SPEED);
  try{announce(p,false);if(p.m_6084_()&&p.m_284548_()==v.level)PactShadowFxServer.play(p,PactShadowFxPlan.REVEAL,p.m_20182_(),p.m_20182_(),-1,12,0);}
  finally{v.clock.finish();}
  return true;
 }
 private static void announce(ServerPlayer target,boolean hidden){
  for(var p:target.m_20194_().m_6846_().m_11314_())PactWire.shadow(p,target.m_19879_(),target.m_20148_(),hidden);
 }
 private static void clear(Mob mob){mob.m_6710_(null);mob.m_21573_().m_26573_();}
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||states.isEmpty())return;
  for(var p:new ArrayList<>(states.keySet()))if(!active(p))cancel(p);
 }
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){
  if(e.getEntity() instanceof ServerPlayer p)cancel(p);
 }
 private static void refresh(ServerPlayer viewer){
  viewer.m_20194_().execute(()->{
   for(var target:new ArrayList<>(states.keySet()))if(active(target))
    PactWire.shadow(viewer,target.m_19879_(),target.m_20148_(),true);
  });
 }
 @SubscribeEvent public static void joined(PlayerEvent.PlayerLoggedInEvent e){
  if(e.getEntity() instanceof ServerPlayer p)refresh(p);
 }
 @SubscribeEvent public static void changed(PlayerEvent.PlayerChangedDimensionEvent e){
  if(e.getEntity() instanceof ServerPlayer p){cancel(p);refresh(p);}
 }
 @SubscribeEvent public static void tracking(PlayerEvent.StartTracking e){
  if(e.getEntity() instanceof ServerPlayer viewer&&e.getTarget() instanceof ServerPlayer p&&active(p))
   PactWire.shadow(viewer,p.m_19879_(),p.m_20148_(),true);
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void target(LivingChangeTargetEvent e){
  if(!(e.getEntity() instanceof Mob mob)||!(e.getNewTarget() instanceof ServerPlayer p))return;
  if(active(p)){PactTargetGuard.reject(e);return;}
  if(Titan.alive.containsKey(mob))for(var r:PactAscent.runs.keySet())if(r.chief==mob){
   if(!PactBossFocus.valid(r,mob,p))PactTargetGuard.reject(e);
   break;
  }
 }
 @SubscribeEvent public static void oldTarget(LivingEvent.LivingTickEvent e){
  if(e.getEntity() instanceof Mob boss && !boss.m_9236_().f_46443_ && boss.m_19880_().contains("ik_chief")){
   var life=Titan.alive.get(boss);
   if(life!=null)for(var r:PactAscent.runs.keySet())if(r.chief==boss){PactBossFocus.tick(r,boss,life);break;}
  }
  if(!states.isEmpty()&&e.getEntity() instanceof Mob mob&&mob.m_5448_() instanceof ServerPlayer p&&active(p))clear(mob);
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void swing(AttackEntityEvent e){
  if(e.getEntity() instanceof ServerPlayer p&&active(p))e.setCanceled(true);
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void outgoing(LivingAttackEvent e){
  if(e.getSource().m_7639_() instanceof ServerPlayer p&&e.getEntity()!=p&&active(p))e.setCanceled(true);
  if(e.getEntity() instanceof ServerPlayer p&&active(p)&&!e.getSource().m_276093_(DamageTypes.f_286979_)&&!e.getSource().m_276093_(DamageTypes.f_268724_))e.setCanceled(true);
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void sound(PlayLevelSoundEvent.AtEntity e){
  if(e.getEntity() instanceof ServerPlayer p&&active(p))e.setCanceled(true);
 }
}
