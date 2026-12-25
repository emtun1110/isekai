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
 private static final Map<ServerPlayer,Long> READY=new WeakHashMap<>();
 static boolean cast(ServerPlayer p,int requestedFamily,int requestedGrade){
  if(p==null||!PactJobCombat.canCast(p)||p.m_5833_()||PactGearCombat.busy(p)||p.m_6117_())return false;
  var item=p.m_21205_();int f=PactGearAffixes.family(item),g=PactGearAffixes.grade(item);
  if(f!=requestedFamily||g!=requestedGrade||!PactStaffSpell.available(f,g))return false;
  var profile=PactStaffSpell.profile(f);long now=System.nanoTime();Long until=READY.get(p);
  if(!PactStaffSpell.ready(now,until))return PactGearCombat.fail(p,"Phép phụ còn "+((until-now+999_999_999L)/1_000_000_000L)+" giây.");
  // LMB and RMB are different spells, not two attack timers to alternate.
  // The shared launcher gate follows the player across every held-slot swap.
  if(!PactStaffSpell.ready(now,PactGearCombat.NORMAL_READY.get(p)))return false;
  if(Pact.n(p,"mana")<profile.mana())return PactGearCombat.fail(p,"Thiếu mana cho phép phụ.");
  // The existing launcher determines the first visible target and clips the
  // aim at solid blocks. The secondary area never reaches behind the caster's
  // walls; only eligible hostile mobs in the same encounter qualify.
  var aim=PactGearCombat.normalAim(p,f,g);Vec3 at=aim.end();
  Mob first=aim.targets().isEmpty()?null:aim.targets().get(0);
  var targets=new ArrayList<Mob>();if(first!=null)targets.add(first);
  int range=PactGearCatalog.normalRange(f,g);double r=profile.radius();
  var nearby=p.m_284548_().m_6443_(Mob.class,p.m_20191_().m_82400_(range),m->m!=first&&PactGearAffixes.hostile(p,m)&&p.m_142582_(m)&&p.m_20280_(m)<=range*range&&m.m_20182_().m_82520_(0,m.m_20206_()*.5,0).m_82554_(at)<=r&&(first==null||first.m_142582_(m)));
  nearby.stream().sorted(Comparator.comparingDouble(m->m.m_20182_().m_82554_(at))).limit(profile.targets()-targets.size()).forEach(targets::add);
  READY.put(p,now+profile.ticks()*50_000_000L);
  PactGearCombat.NORMAL_READY.put(p,now+PactStaffSpell.recoveryTicks(f)*50_000_000L);
  Pact.inc(p,"mana",-profile.mana());Pact.combat(p);
  if(p.f_8906_!=null)Isekai.bar(p,"§dChuột phải • "+profile.name()+" • "+profile.ticks()/20f+"s");
  var o=p.m_20182_();var look=p.m_20154_();double yaw=Math.atan2(look.f_82481_,look.f_82479_);
  PactGearVisualFx.cast(p,new PactGearFxPlan.Cast(PactGearFxPlan.STAFF_SECONDARY,p.m_19879_(),PactGearVisualFx.dimension(p),f,g,false,o.f_82479_,o.f_82480_,o.f_82481_,yaw,at.f_82479_-o.f_82479_,at.f_82480_-o.f_82480_,at.f_82481_-o.f_82481_));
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
  item.m_41622_(1,p,player->{});return true;
 }
 private PactStaffMagic(){}
}
