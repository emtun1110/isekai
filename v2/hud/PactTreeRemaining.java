package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import static vn.isekai.PactTreeRemainingMath.*;

/** Scoped vitality/footing and ally-only extensions; never alters a baseline spell target set. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactTreeRemaining {
 private static final UUID MAX_HP=UUID.fromString("c3d5d976-ea3e-4d13-863a-34d7b174361a");
 private static final StackWalker DAMAGE_STACK=StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
 private record Vitality(ServerLevel level,long until,int revision){}
 private record Melee(ServerLevel level,long tick,UUID attacker,double dx,double dz,float factor){}
 private record EarlyCleanse(ServerLevel level,int slot,int rev,int normalSecs,int window,long armed,long ready,String cooldown){}
 private static final Map<ServerPlayer,Vitality> vitality=new WeakHashMap<>();
 private static final Map<ServerPlayer,Melee> footing=new WeakHashMap<>();
 private static final Map<ServerPlayer,EarlyCleanse> cleanses=new WeakHashMap<>();
 private static final Map<ServerPlayer,Long> playerContact=new WeakHashMap<>();
 private static long tick(ServerPlayer p){return p.m_284548_().m_46467_();}
 private static Player playerOwner(Entity owner){
  if(owner instanceof Player p)return p;
  if(owner instanceof OwnableEntity tame&&tame.m_269323_() instanceof Player p)return p;
  if(owner instanceof Projectile missile&&missile.m_19749_() instanceof Player p)return p;
  return null;
 }
 static boolean pve(ServerPlayer p){
  return PactTreeEffects.overworldPve(p)&&playerOwner(p.m_21188_())==null&&
     playerContact.getOrDefault(p,Long.MIN_VALUE)<=tick(p);
 }
 private static void strip(ServerPlayer p){
  vitality.remove(p);footing.remove(p);cleanses.remove(p);
  var attr=p.m_21051_(Attributes.f_22276_);
  if(attr!=null&&attr.m_22111_(MAX_HP)!=null){
   attr.m_22120_(MAX_HP);
   if(p.m_21223_()>p.m_21233_())p.m_21153_(p.m_21233_());
  }
 }
 private static void pvp(Player p){
  if(p instanceof ServerPlayer q){playerContact.put(q,tick(q)+300);strip(q);}
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST,receiveCanceled=true)
 public static void earlyPvp(AttackEntityEvent e){
  if(e.getTarget() instanceof Player other&&e.getEntity()!=other){pvp(e.getEntity());pvp(other);}
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST,receiveCanceled=true)
 public static void attackBoundary(LivingAttackEvent e){
  if(!(e.getEntity() instanceof Player victim))return;
  if(victim instanceof ServerPlayer q)footing.remove(q);
  var attack=e.getSource();
  Player actor=playerOwner(attack.m_7639_());
  if(actor==null)actor=playerOwner(attack.m_7640_());
  if(actor!=null&&actor!=victim){pvp(actor);pvp(victim);}
 }
 private static void activate(ServerPlayer p,PactTreeBalance.State state){
  double fraction=hp(state);
  if(fraction<=0)return;
  var attr=p.m_21051_(Attributes.f_22276_);
  if(attr==null)return;
  var current=attr.m_22111_(MAX_HP);
  if(current==null||Double.compare(current.m_22218_(),fraction)!=0){
   if(current!=null)attr.m_22120_(MAX_HP);
   attr.m_22118_(new AttributeModifier(MAX_HP,"ISEKAI ordinary PvE vitality",fraction,AttributeModifier.Operation.MULTIPLY_TOTAL));
   // Never grant current health. After replacing a changed modifier, honor the newly lowered cap.
   if(p.m_21223_()>p.m_21233_())p.m_21153_(p.m_21233_());
  }
  vitality.put(p,new Vitality(p.m_284548_(),tick(p)+100,state.revision()));
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void hostileHit(LivingHurtEvent e){
  if(!(e.getAmount()>0)||!Float.isFinite(e.getAmount()))return;
  var source=e.getSource();var attacker=source.m_7639_();var direct=source.m_7640_();
  if(attacker instanceof ServerPlayer p&&PactTreeEffects.ordinary(e.getEntity())&&pve(p)){
   activate(p,PactTreeServer.allocation(p));return;
  }
  if(!(e.getEntity() instanceof ServerPlayer p)||!pve(p)||!PactTreeEffects.ordinary(attacker))return;
  boolean melee=direct==attacker&&(source.m_276093_(DamageTypes.f_268566_)||source.m_276093_(DamageTypes.f_268511_));
  if(!melee&&!(direct instanceof AbstractArrow))return;
  var ledger=PactTreeServer.allocation(p);
  activate(p,ledger);
  float factor=knockback(ledger,1.0f);
  if(melee&&factor<1.0f)footing.put(p,new Melee(p.m_284548_(),tick(p),attacker.m_20148_(),
     attacker.m_20185_()-p.m_20185_(),attacker.m_20189_()-p.m_20189_(),factor));
 }
 private static boolean sameVanillaHurt(){
  // Forge's knockback event has no source. Require provenance from a real damage call;
  // a concurrent shatter / explosion / standalone scripted impulse must not inherit the bonus.
  return DAMAGE_STACK.walk(stack->stack.limit(24).anyMatch(frame->frame.getDeclaringClass()==LivingEntity.class&&
    (frame.getMethodName().equals("m_6469_")||frame.getMethodName().equals("hurt"))));
 }
 static int knockbackUses;
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void footing(LivingKnockBackEvent e){
  if(!(e.getEntity() instanceof ServerPlayer p)||!pve(p))return;
  var hit=footing.get(p);var attacker=p.m_21188_();
  if(hit==null||hit.level()!=p.m_284548_()||hit.tick()!=tick(p)||attacker==null||!hit.attacker().equals(attacker.m_20148_())||
     !direction(hit.dx(),hit.dz(),e.getRatioX(),e.getRatioZ())||!sameVanillaHurt())return;
  footing.remove(p);
  e.setStrength(e.getStrength()*hit.factor());
  knockbackUses++;
 }
 @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p))return;
  var active=vitality.get(p);if(active==null)return;
  var ledger=PactTreeServer.allocation(p);
  if(active.until()<=tick(p)||active.level()!=p.m_284548_()||!pve(p)||ledger==null||ledger.revision()!=active.revision())strip(p);
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void die(LivingDeathEvent e){if(e.getEntity() instanceof ServerPlayer p)strip(p);}
 @SubscribeEvent public static void quit(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p){strip(p);playerContact.remove(p);}}
 @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)strip(p);}
 @SubscribeEvent public static void stop(ServerStoppedEvent e){vitality.clear();footing.clear();cleanses.clear();playerContact.clear();}

 private static boolean teammate(ServerPlayer caster,ServerPlayer q){
  if(caster==q||caster.m_284548_()!=q.m_284548_()||!pve(caster)||!pve(q)||!caster.m_142582_(q))return false;
  var party=Pact.team(caster,false);
  return !party.isEmpty()&&party.equals(Pact.team(q,false));
 }
 private static boolean naturalCombat(ServerPlayer p){return Pact.targets(p,12).stream().anyMatch(PactTreeEffects::ordinary);}
 static List<ServerPlayer> extendedHeal(ServerPlayer caster,List<ServerPlayer> already,List<ServerPlayer> party){
  var ledger=PactTreeServer.allocation(caster);
  if(PactTreeProtection.basis(ledger,PactTreeBalance.Stat.AID_RANGE,171)<=0||!pve(caster)||!naturalCombat(caster))return List.of();
  int remaining=5-already.size();if(remaining<=0)return List.of();
  var extra=new LinkedHashSet<ServerPlayer>();
  for(var q:party){
   if(extra.size()>=remaining)break;
   if(q!=null&&!already.contains(q)&&q.m_21223_()<q.m_21233_()&&inAid(ledger,caster.m_20280_(q))&&teammate(caster,q))extra.add(q);
  }
  return List.copyOf(extra);
 }
 private static boolean poison(ServerPlayer p){return p.m_21124_(MobEffects.f_19614_)!=null;}
 static void recordAllyCleanse(ServerPlayer caster,ServerPlayer q,int slot,int seconds){
  boolean afflicted=poison(q);
  Isekai.cmd(q,"effect clear @s minecraft:poison");
  armCleanse(caster,q,slot,seconds,afflicted,"cd"+slot);
 }
 static void careerCleanse(ServerPlayer caster,ServerPlayer q,int slot,int seconds){
  armCleanse(caster,q,slot,seconds,q.m_21195_(MobEffects.f_19614_),"career1.cd"+(slot==15?4:slot));
 }
 private static void armCleanse(ServerPlayer caster,ServerPlayer q,int slot,int seconds,boolean afflicted,String cooldown){
  var ledger=PactTreeServer.allocation(caster);int window=cleanseWindow(ledger,seconds);
  if(!afflicted||poison(q)||window==0||!Pact.close(caster,q)||!teammate(caster,q)||!naturalCombat(caster))return;
  cleanses.put(caster,new EarlyCleanse(caster.m_284548_(),slot,ledger.revision(),seconds,window,
    System.currentTimeMillis(),1000L*Pact.n(caster,cooldown),cooldown));
 }
 static boolean earlyAllyCleanse(ServerPlayer caster,int slot,int cost){
  return earlyAllyCleanse(caster,slot,cost,System.currentTimeMillis(),Pact.mates(caster));
 }
 static boolean earlyAllyCleanse(ServerPlayer caster,int slot,int cost,long time,List<ServerPlayer> teammates){
  var lease=cleanses.get(caster);
  if(lease==null||lease.slot()!=slot||lease.level()!=caster.m_284548_()||cost<=0||
     !early(lease.armed(),lease.ready(),time,lease.window())||Pact.n(caster,"mana")<cost||
     1000L*Pact.n(caster,lease.cooldown())!=lease.ready()||!pve(caster)||!naturalCombat(caster))return false;
  var ledger=PactTreeServer.allocation(caster);
  if(ledger==null||ledger.revision()!=lease.rev())return false;
  for(var q:teammates){
   if(q==null||!Pact.close(caster,q)||!teammate(caster,q)||!poison(q)||!q.m_21195_(MobEffects.f_19614_)||poison(q))continue;
   cleanses.remove(caster);
   Pact.inc(caster,"mana",-cost);
   Pact.set(caster,lease.cooldown(),Star.now()+lease.normalSecs());
   Pact.combat(caster);
   return true;
  }
  return false;
 }
}
