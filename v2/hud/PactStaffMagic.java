package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import vn.isekai.PactGearCatalog.Stat;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** No client-provided target, coordinates, damage or timing. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactStaffMagic {
 public static boolean isStaff(net.minecraft.world.item.ItemStack stack){
  if(stack==null||stack.m_41619_()||!PactGearAffixes.id(stack).startsWith("irons_spellbooks:"))return false;
  return PactStaffSpell.available(PactGearAffixes.family(stack),PactGearAffixes.grade(stack));
 }
 // Defense in depth: a native use/attack/mining packet must not produce
 // additional actions behind our explicit spell-only input protocol.
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void nativeInteraction(PlayerInteractEvent event){
  if(!(event.getEntity() instanceof ServerPlayer p))return;
  var main=p.m_21205_();
  if(!PactStaffSpell.available(PactGearAffixes.family(main),PactGearAffixes.grade(main)))return;
  if(event instanceof PlayerInteractEvent.RightClickItem||event instanceof PlayerInteractEvent.RightClickBlock||
     event instanceof PlayerInteractEvent.EntityInteract||event instanceof PlayerInteractEvent.EntityInteractSpecific||
     event instanceof PlayerInteractEvent.LeftClickBlock)event.setCanceled(true);
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void nativeMelee(net.minecraftforge.event.entity.living.LivingHurtEvent event){
  var src=event.getSource();
  if(PactGearCombat.ownDamage()||PactTreeEffects.originalPactStrike()||!(src.m_7639_() instanceof ServerPlayer p))return;
  var main=p.m_21205_();
  if(PactStaffSpell.available(PactGearAffixes.family(main),PactGearAffixes.grade(main))&&PactGearAffixes.directNative(p,src,main))event.setCanceled(true);
 }
 private static final String RMB_READY="staffRmbReady040";
 record Pending(net.minecraft.world.item.ItemStack item,int f,int g,long until,boolean ultimate,Vec3 point,net.minecraft.server.level.ServerLevel level,Isekai.Room room,int phase,float hp){}
 static final Map<ServerPlayer,Pending> PENDING=new WeakHashMap<>();
 static boolean pending(ServerPlayer p){return PENDING.containsKey(p);}
 record Flight(net.minecraft.world.item.ItemStack item,int f,int g,boolean secondary,Vec3 position,Vec3 direction,double remaining,net.minecraft.server.level.ServerLevel level,Isekai.Room room,int phase){}
 static final Map<ServerPlayer,Flight> FLIGHTS=new WeakHashMap<>();
 static boolean flying(ServerPlayer p){return FLIGHTS.containsKey(p);}
 static boolean launchPrimary(ServerPlayer p,net.minecraft.world.item.ItemStack item,int f,int g){
  launch(p,item,f,g,false);return true;
 }
 static void launch(ServerPlayer p,net.minecraft.world.item.ItemStack item,int f,int g,boolean secondary){
  var room=PactEncounter.room(p);
  FLIGHTS.put(p,new Flight(item,f,g,secondary,p.m_146892_(),p.m_20154_().m_82541_(),PactGearCatalog.normalRange(f,g),p.m_284548_(),room,room==null?0:room.phase));
  // Launch packet carries only a short muzzle cue; projectile positions and
  // actual impact follow the authoritative server simulation.
  PactGearVisualFx.normalSwing(p,f,g,p.m_146892_(),true);
 }
 static void advance(ServerPlayer p){
  var f=FLIGHTS.get(p);if(f==null)return;
  if(!PactJobCombat.canCast(p)||p.m_21205_()!=f.item||PactGearAffixes.family(f.item)!=f.f||PactGearAffixes.grade(f.item)!=f.g||p.m_284548_()!=f.level||PactEncounter.room(p)!=f.room||f.room!=null&&f.room.phase!=f.phase||PactShadowVeil.active(p)){FLIGHTS.remove(p);return;}
  double length=Math.min(f.remaining,f.secondary?2.2:3);
  var desired=f.position.m_82549_(f.direction.m_82490_(length));
  var block=f.level.m_45547_(new net.minecraft.world.level.ClipContext(f.position,desired,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
  Vec3 end=block.m_82450_();double nearest=f.position.m_82554_(end);
  Mob first=null;
  for(Mob mob:f.level.m_6443_(Mob.class,new net.minecraft.world.phys.AABB(f.position,end).m_82400_(1),m->PactGearAffixes.hostile(p,m))){
   double distance=PactGearCombat.rayHit(f.position,f.direction,mob.m_20191_().m_82400_(f.secondary?.22:.13),nearest);
   if(!Double.isFinite(distance))continue;
   if(distance<nearest){first=mob;nearest=distance;}
  }
  Vec3 at=f.position.m_82549_(f.direction.m_82490_(nearest));var profile=PactStaffSpell.profile(f.f);
  for(var viewer:PactGearVisualFx.audience(p)){
   PactSignals.particle(viewer,PactSignals.dust(profile.color(),f.secondary?1.5f:.9f),at.f_82479_,at.f_82480_,at.f_82481_,2);
   PactSignals.particle(viewer,PactSignals.dust(profile.core(),f.secondary?1f:.65f),at.f_82479_,at.f_82480_,at.f_82481_,1);
  }
  boolean impact=first!=null||block.m_6662_()==net.minecraft.world.phys.HitResult.Type.BLOCK;
  if(impact||f.remaining<=length+.0001){
   FLIGHTS.remove(p);
   if(f.secondary&&impact)burst(p,f.item,f.f,f.g,at.m_82549_(f.direction.m_82490_(-.025)),first);
   else if(first!=null)primaryHit(p,f,first,at);
   PactGearVisualFx.ordinary(p,f.f,f.g,at,true,false);
   f.item.m_41622_(1,p,player->{});return;
  }
  FLIGHTS.put(p,new Flight(f.item,f.f,f.g,f.secondary,at,f.direction,f.remaining-length,f.level,f.room,f.phase));
 }
 private static void primaryHit(ServerPlayer p,Flight flight,Mob first,Vec3 at){
  var profile=PactStaffSpell.primary(flight.f);var targets=new ArrayList<Mob>();targets.add(first);
  if(profile.targets()>1){
   final double r=profile.splash();final Mob origin=first;
   flight.level.m_6443_(Mob.class,origin.m_20191_().m_82400_(r),m->m!=origin&&PactGearAffixes.hostile(p,m)&&p.m_142582_(m)&&origin.m_142582_(m)&&m.m_20280_(origin)<=r*r)
    .stream().sorted(Comparator.comparingDouble(origin::m_20280_)).limit(profile.targets()-1).forEach(targets::add);
  }
  PactGearCombat.normalHit(p,flight.item,flight.f,flight.g,targets);
 }
 static boolean cast(ServerPlayer p,int requestedFamily,int requestedGrade){return begin(p,requestedFamily,requestedGrade,false,null);}
 static boolean ultimate(ServerPlayer p,int requestedFamily,int requestedGrade){return begin(p,requestedFamily,requestedGrade,true,null);}
 static boolean ultimate(ServerPlayer p,int requestedFamily,int requestedGrade,double x,double y,double z){
  if(!PactGearFxPlan.finite(x,y,z))return false;
  return begin(p,requestedFamily,requestedGrade,true,new Vec3(x,y,z));
 }
 static boolean begin(ServerPlayer p,int requestedFamily,int requestedGrade,boolean ultimate,Vec3 expected){
  if(p==null||!PactJobCombat.canCast(p)||p.m_5833_()||PactGearCombat.busy(p)||p.m_6117_())return false;
  var item=p.m_21205_();int f=PactGearAffixes.family(item),g=PactGearAffixes.grade(item);
  if(f!=requestedFamily||g!=requestedGrade||!PactStaffSpell.available(f,g)||ultimate&&!PactGearCatalog.hasG(f,g))return false;
  var profile=PactStaffSpell.profile(f);long now=System.nanoTime();long until=Pact.d(p).m_128454_(RMB_READY);
  if(ultimate?PactGearCombat.ready(p)>0:System.currentTimeMillis()<until)return PactGearCombat.fail(p,"Phép còn hồi chiêu.");
  if(!PactStaffSpell.ready(now,PactGearCombat.NORMAL_READY.get(p)))return false;
  if(!ultimate&&!PactCharacterMana.canSpend(p,profile.mana()))return PactGearCombat.fail(p,"Thiếu mana nhân vật để vận phép.");
  Vec3 point=null;
  if(ultimate){
   var eye=p.m_146892_();var end=eye.m_82549_(p.m_20154_().m_82541_().m_82490_(PactGearCatalog.range(f,g)));
   var hit=p.m_284548_().m_45547_(new net.minecraft.world.level.ClipContext(eye,end,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
   if(hit.m_6662_()!=net.minecraft.world.phys.HitResult.Type.BLOCK||hit.m_82434_()!=net.minecraft.core.Direction.UP)return PactGearCombat.fail(p,"Chọn vùng đất hợp lệ.");
   point=hit.m_82450_();
   // Server derives the actual ground point. Client target is used only to
   // reject a stale/rotated aim, never as damage coordinates.
   if(expected!=null&&expected.m_82554_(point)>.75)return PactGearCombat.fail(p,"Vùng nhắm chưa đồng bộ, thử lại.");
  }
  var room=PactEncounter.room(p);int duration=ultimate?PactStaffSpell.ultimate(f).cast():PactStaffSpell.secondaryCast(f);
  PENDING.put(p,new Pending(item,f,g,PactGearAffixes.ticks(p)+duration,ultimate,point,p.m_284548_(),room,room==null?0:room.phase,p.m_21223_()));
  p.m_6674_(net.minecraft.world.InteractionHand.MAIN_HAND);Pact.combat(p);pose(p,ultimate?3:2,duration);
  if(p.f_8906_!=null)Isekai.bar(p,ultimate?"§d"+PactStaffSpell.ultimate(f).name()+" • vận phép "+duration/20f+"s":"§d"+profile.name()+" • tụ lực "+duration/20f+"s");
  return true;
 }
 static void tick(ServerPlayer p){
  advance(p);
  var c=PENDING.get(p);if(c==null)return;
  if(!PactJobCombat.canCast(p)||PactJobCombat.busyForWeapon(p)||PactShadowVeil.active(p)||p.m_5833_()||p.m_6117_()||!p.m_6084_()||p.m_21223_()<c.hp||p.m_21205_()!=c.item||PactGearAffixes.family(c.item)!=c.f||PactGearAffixes.grade(c.item)!=c.g||p.m_284548_()!=c.level||PactEncounter.room(p)!=c.room||c.room!=null&&c.room.phase!=c.phase){PENDING.remove(p);pose(p,0,0);return;}
  if(PactGearAffixes.ticks(p)<c.until)return;
  PENDING.remove(p);pose(p,0,0);
  if(c.ultimate){releaseUltimate(p,c);return;}
  release(p,c);
 }
 static boolean release(ServerPlayer p,Pending c){
  var item=c.item;int f=c.f,g=c.g;var profile=PactStaffSpell.profile(f);long now=System.nanoTime();
  if(!PactCharacterMana.spend(p,profile.mana()))return PactGearCombat.fail(p,"Thiếu mana nhân vật cho phép phụ.");
  p.m_6674_(net.minecraft.world.InteractionHand.MAIN_HAND);pose(p,5,10);
  Pact.d(p).m_128356_(RMB_READY,System.currentTimeMillis()+profile.ticks()*50L);
  PactGearCombat.NORMAL_READY.put(p,now+PactStaffSpell.recoveryTicks(f)*50_000_000L);
  Pact.combat(p);
  if(p.f_8906_!=null)Isekai.bar(p,"§dChuột phải • "+profile.name()+" • "+profile.ticks()/20f+"s");
  launch(p,item,f,g,true);return true;
 }
 private static void burst(ServerPlayer p,net.minecraft.world.item.ItemStack item,int f,int g,Vec3 at,Mob first){
  var profile=PactStaffSpell.profile(f);double r=profile.radius();var targets=new ArrayList<Mob>();if(first!=null)targets.add(first);
  var nearby=p.m_284548_().m_6443_(Mob.class,new net.minecraft.world.phys.AABB(at.f_82479_-r,at.f_82480_-r,at.f_82481_-r,at.f_82479_+r,at.f_82480_+r,at.f_82481_+r),m->{
   if(m==first||!PactGearAffixes.hostile(p,m))return false;
   var center=m.m_20182_().m_82520_(0,m.m_20206_()*.5,0);
   if(center.m_82554_(at)>r)return false;
   // Exact collision point to mob ray stops explosions crossing solid walls.
   return p.m_284548_().m_45547_(new net.minecraft.world.level.ClipContext(at,center,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p)).m_6662_()!=net.minecraft.world.phys.HitResult.Type.BLOCK;
  });
  nearby.stream().sorted(Comparator.comparingDouble(m->m.m_20182_().m_82554_(at))).limit(profile.targets()-targets.size()).forEach(targets::add);
  double yaw=Math.atan2(p.m_20154_().f_82481_,p.m_20154_().f_82479_);
  PactGearVisualFx.cast(p,new PactGearFxPlan.Cast(PactGearFxPlan.STAFF_SECONDARY,p.m_19879_(),PactGearVisualFx.dimension(p),f,g,false,at.f_82479_,at.f_82480_,at.f_82481_,yaw,0,0,0));
  PactGearAffixes.ensure(item);var stats=PactGearAffixes.totals(p,item);
  float base=PactGearCatalog.normalPower(f,g,PactAwake.tier(item))*(1+PactGearAffixes.val(stats,Stat.MAGIC)/100f)*profile.power();
  float drained=0;
  for(int i=0;i<targets.size();i++){
   Mob target=targets.get(i);float hit=base*PactStaffSpell.weight(i);
   if(f==19)hit=PactJobCombat.piercing(hit,target.m_21230_(),(float)target.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22285_),Math.min(30,14+g));
   if(!PactGearCombat.deal(p,target,hit))continue;
   if(!Titan.alive.containsKey(target)){
    int slow=f==8?40+2*g:f==41?16+g:0;
    if(slow>0)target.m_7292_(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.f_19597_,slow,0));
    if(f==40)target.m_20254_(3);
   }
   if(f==9)drained+=hit*.06f;
   PactGearCombat.trace(p,f,g,target.m_20182_(),true);
  }
  if(drained>0)p.m_5634_(Math.min(p.m_21233_()*.025f,drained));
 }
 private static void releaseUltimate(ServerPlayer p,Pending c){
  if(PactGearCombat.ready(p)>0||p.m_146892_().m_82554_(c.point)>PactGearCatalog.range(c.f,c.g)+1)return;
  var eye=p.m_146892_();var wall=p.m_284548_().m_45547_(new net.minecraft.world.level.ClipContext(eye,c.point,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
  if(wall.m_82450_().m_82554_(c.point)>.35)return;
  var ground=net.minecraft.core.BlockPos.m_274561_(c.point.f_82479_,c.point.f_82480_-.025,c.point.f_82481_);
  if(!p.m_284548_().m_46805_(ground)||p.m_284548_().m_8055_(ground).m_60795_())return;
  var u=PactStaffSpell.ultimate(c.f);PactGearCooldown.start(p,c.item,u.cooldown());Pact.combat(p);
  PactGearCombat.NORMAL_READY.put(p,System.nanoTime()+PactStaffSpell.primary(c.f).ticks()*50_000_000L);
  p.m_6674_(net.minecraft.world.InteractionHand.MAIN_HAND);pose(p,6,14);PactGearCombat.effect(p,c.f,c.g,c.point);
  PactGearAffixes.ensure(c.item);var stats=PactGearAffixes.totals(p,c.item);
  float power=PactGearCatalog.power(c.f,c.g,PactAwake.tier(c.item))*(1+Math.min(20,PactGearAffixes.val(stats,Stat.MAGIC))/100f);
  double r=u.radius();var all=p.m_284548_().m_6443_(Mob.class,new net.minecraft.world.phys.AABB(c.point.f_82479_-r,c.point.f_82480_-r,c.point.f_82481_-r,c.point.f_82479_+r,c.point.f_82480_+r,c.point.f_82481_+r),m->{
    if(!PactGearAffixes.hostile(p,m)||!p.m_142582_(m)||m.m_20182_().m_82554_(c.point)>r)return false;
    var to=m.m_20182_().m_82520_(0,m.m_20206_()*.5,0);
    return p.m_284548_().m_45547_(new net.minecraft.world.level.ClipContext(c.point.m_82520_(0,.05,0),to,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p)).m_6662_()!=net.minecraft.world.phys.HitResult.Type.BLOCK;
   });
  var ordered=all.stream().sorted(Comparator.comparingDouble(m->m.m_20182_().m_82554_(c.point))).toList();
  var targets=c.f==41&&!ordered.isEmpty()?PactGearGTargets.secondary(41,ordered.get(0),ordered,u.targets(),3.1,Mob::m_20280_,Mob::m_142582_):ordered.stream().limit(u.targets()).toList();
  float drained=0;
  for(int i=0;i<targets.size();i++){
   var m=targets.get(i);float hit=power*PactStaffSpell.ultimateWeight(c.f,i,m.m_20182_().m_82554_(c.point));
   if(c.f==19)hit=PactJobCombat.piercing(hit,m.m_21230_(),(float)m.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22285_),Math.min(38,18+c.g));
   if(!PactGearCombat.deal(p,m,hit))continue;
   if(c.f==9)drained+=hit*.10f;
   if(c.f==8&&!Titan.alive.containsKey(m))m.m_7292_(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.f_19597_,70+3*c.g,1));
   else PactGearCombat.castStatus(m,c.f,c.g,false,i);
   PactGearCombat.trace(p,c.f,c.g,m.m_20182_(),true);
  }
  if(drained>0)p.m_5634_(Math.min(p.m_21233_()*.06f,drained));
  c.item.m_41622_(1,p,q->{});if(p.f_8906_!=null)Isekai.bar(p,"§d"+u.name()+" • "+u.cooldown()+"s");
 }
 static void pose(ServerPlayer p,int kind,int ticks){
  if(PactWire.channel==null)return;
  var message=new PactWire.Book("~S"+p.m_19879_()+":"+kind+":"+ticks);
  for(var q:PactGearVisualFx.audience(p))PactWire.channel.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(()->q),message);
 }
 private PactStaffMagic(){}
}
