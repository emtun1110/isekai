package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerEvent;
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
  if(arrow.m_19749_() instanceof ServerPlayer owner&&owner!=viewer&&(owner.m_20145_()||PactShadowVeil.active(owner)))return;
  PactWire.channel.send(PacketDistributor.PLAYER.with(()->viewer),new PactWire.GearArrow(arrow.m_20148_(),mark.family(),mark.grade()));
 }
 static final Map<ServerPlayer,Long> last=new WeakHashMap<>();
 static void ordinary(ServerPlayer p,int f,int g,Vec3 hit,boolean magic,boolean ranged){
  if(g<5||ranged||p.m_20145_()||PactShadowVeil.active(p)||!PactGearCatalog.weapon(f))return;
  long t=PactGearAffixes.ticks(p);var old=last.get(p);
  if(old!=null&&t>=old&&t-old<5)return;last.put(p,t);
  var room=PactEncounter.room(p);
  var viewers=p.m_284548_().m_6907_().stream().filter(q->q.f_8906_!=null&&q.m_20280_(p)<=1024&&PactEncounter.room(q)==room).sorted(Comparator.comparingDouble(p::m_20280_)).limit(5).toList();
  if(viewers.isEmpty())return;
  if(PactWire.channel==null)return;
  double yaw=Math.atan2(p.m_20154_().f_82481_,p.m_20154_().f_82479_);
  Vec3 at=magic?hit:p.m_20182_();
  var event=new PactWire.GearImpact(f,g,magic,at.f_82479_,at.f_82480_,at.f_82481_,yaw);
  for(var q:viewers)PactWire.channel.send(PacketDistributor.PLAYER.with(()->q),event);

 }
}
