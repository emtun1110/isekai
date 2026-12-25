package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
/** No projectile type/damage/recovery changes. Sync cosmetics only to normal tracking clients. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactGearVisualFx{
 static PactGearArrowState.Mark mark(AbstractArrow arrow){
  var shot=PactSaga.shots.get(arrow);if(shot==null)return null;
  int f=PactGearAffixes.family(shot.weapon()),g=PactGearAffixes.grade(shot.weapon());
  return PactGearVisualProfile.arrow(f,g)!=null?new PactGearArrowState.Mark(f,g):null;
 }
 @SubscribeEvent public static void tracking(PlayerEvent.StartTracking event){
  if(!(event.getEntity() instanceof ServerPlayer viewer)||!(event.getTarget() instanceof AbstractArrow arrow)||PactWire.channel==null||viewer.f_8906_==null)return;
  var mark=mark(arrow);if(mark==null)return;
  if(arrow.m_19749_() instanceof ServerPlayer owner&&owner!=viewer&&hidden(owner))return;
  PactWire.channel.send(PacketDistributor.PLAYER.with(()->viewer),new PactWire.GearArrow(arrow.m_20148_(),mark.family(),mark.grade()));
 }
 static String dimension(ServerPlayer p){return p.m_284548_().m_46472_().m_135782_().toString();}
 static boolean hidden(ServerPlayer p){return p.m_20145_()||PactShadowVeil.active(p)||p.m_21124_(net.minecraft.world.effect.MobEffects.f_19609_)!=null;}
 static List<ServerPlayer> audience(ServerPlayer p){
  var room=PactEncounter.room(p);boolean concealed=hidden(p);
  return p.m_284548_().m_6907_().stream().filter(q->q.f_8906_!=null&&q.m_20280_(p)<=1024&&PactEncounter.room(q)==room&&(q==p||!concealed&&Pact.n(q,"fps")==0))
   .sorted(Comparator.<ServerPlayer>comparingInt(q->q==p?0:1).thenComparingDouble(p::m_20280_)).limit(5).toList();
 }
 static void cast(ServerPlayer p,PactGearFxPlan.Cast cast){if(PactWire.channel==null||!cast.valid())return;for(var q:audience(p))PactWire.channel.send(PacketDistributor.PLAYER.with(()->q),cast);}
 static final Map<ServerPlayer,Long> GUARD_LAST=new WeakHashMap<>();
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void shield(ShieldBlockEvent event){
  if(event.isCanceled()||!(event.getEntity() instanceof ServerPlayer p)||p.f_8906_==null||PactWire.channel==null||!Float.isFinite(event.getBlockedDamage())||event.getBlockedDamage()<=0||!p.m_21254_())return;
  var active=p.m_21211_();int grade=PactGearAffixes.grade(active);if(PactGearAffixes.family(active)!=12||grade<5||grade>12)return;
  long now=PactGearAffixes.ticks(p);var prior=GUARD_LAST.get(p);if(prior!=null&&now>=prior&&now-prior<10)return;GUARD_LAST.put(p,now);
  var o=p.m_20182_();var look=p.m_20154_();double yaw=Math.atan2(look.f_82481_,look.f_82479_);
  cast(p,new PactGearFxPlan.Cast(PactGearFxPlan.GUARD,p.m_19879_(),dimension(p),12,grade,false,o.f_82479_,o.f_82480_,o.f_82481_,yaw,0,0,0));
 }
 // Both request-time ordinary FX and the legacy successful-hit fallback share
 // the same gate. No extra visual event or sound on a hit immediately after a swing.
 static final Map<ServerPlayer,Long> last=new WeakHashMap<>();
 static boolean permitOrdinary(ServerPlayer p){
  long t=PactGearAffixes.ticks(p);var old=last.get(p);
  if(old!=null&&t>=old&&t-old<5)return false;last.put(p,t);return true;
 }
 static void normalSwing(ServerPlayer p,int f,int g,Vec3 endpoint,boolean launched){normalSwing(p,f,g,endpoint,launched,false);}
 static void normalSwing(ServerPlayer p,int f,int g,Vec3 endpoint,boolean launched,boolean offhand){
  if(p==null||p.f_8906_==null||PactWire.channel==null||!p.m_6084_()||endpoint==null)return;
  var held=offhand?p.m_21206_():p.m_21205_();
  if(PactGearAffixes.family(held)!=f||PactGearAffixes.grade(held)!=g)return;
  var o=p.m_20182_();var look=p.m_20154_();double yaw=Math.atan2(look.f_82481_,look.f_82479_);
  double x=launched?endpoint.f_82479_-o.f_82479_:0,y=launched?endpoint.f_82480_-o.f_82480_:0,z=launched?endpoint.f_82481_-o.f_82481_:0;
  var cue=new PactGearFxPlan.Cast(launched?PactGearFxPlan.NORMAL_LAUNCH:PactGearFxPlan.NORMAL_SWING,p.m_19879_(),dimension(p),f,g,false,o.f_82479_,o.f_82480_,o.f_82481_,yaw,x,y,z);
  if(!cue.valid()||!permitOrdinary(p))return;
  cast(p,cue);
 }
 static void ordinary(ServerPlayer p,int f,int g,Vec3 hit,boolean magic,boolean ranged){
  if(ranged||!PactGearCatalog.weapon(f))return;
  // Direct melee hits retain the same visual even if an old/modded client did
  // not send the optional swing request. Native bow trails remain untouched.
  if(!magic&&PactGearFxPlan.normalMelee(f)){normalSwing(p,f,g,p.m_20182_(),false);return;}
  // Preserve existing mod-native spell impact FX at the actual hit location.
  if(g<5||PactWire.channel==null||!permitOrdinary(p))return;
  var viewers=audience(p);if(viewers.isEmpty())return;
  double yaw=Math.atan2(p.m_20154_().f_82481_,p.m_20154_().f_82479_);
  Vec3 at=magic?hit:p.m_20182_();
  var event=new PactWire.GearImpact(p.m_19879_(),dimension(p),f,g,magic,at.f_82479_,at.f_82480_,at.f_82481_,yaw);
  for(var q:viewers)PactWire.channel.send(PacketDistributor.PLAYER.with(()->q),event);
 }
}
