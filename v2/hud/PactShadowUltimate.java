package vn.isekai;

import java.util.List;
import java.util.Comparator;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactShadowUltimate {
 private static final int SLOT=4;
 private static final UUID ANCHOR=UUID.fromString("dd463a94-f684-4118-bcf8-f4977af0ad6f");
 private static final DustParticleOptions SHADOW=new DustParticleOptions(new Vector3f(.13f,.065f,.22f),1.65f);
 private static final DustParticleOptions VIOLET=new DustParticleOptions(new Vector3f(.65f,.3f,.98f),1.3f);
 private static final DustParticleOptions SILVER=new DustParticleOptions(new Vector3f(.85f,.87f,.99f),.95f);
 private static final Map<ServerPlayer,Cast> CASTS=new WeakHashMap<>();
 private static final class Cast {
  final int tier,start,page,phase;
  final ServerLevel world;
  final Isekai.Room room;
  final ItemStack blade;
  Vec3[] path;
  List<Mob> targets=List.of();
  int release,held,nextEdge;
  boolean paid,completed;
  Cast(ServerPlayer p,int tier){
   this.tier=tier;start=Star.tick;world=p.m_284548_();room=PactEncounter.room(p);phase=room==null?0:room.phase;page=Pact.n(p,"page");blade=p.m_21205_();
  }
 }
 static boolean active(ServerPlayer p){return CASTS.containsKey(p);}
 static int effectTicks(ServerPlayer p){var c=CASTS.get(p);return c==null||!c.paid?0:Math.max(0,PactShadowUltimateMath.END-(Star.tick-c.release));}
 static boolean holding(ServerPlayer p){var c=CASTS.get(p);return c!=null&&!c.paid;}
 static boolean scene(ServerPlayer p){var c=CASTS.get(p);return c!=null&&c.paid&&valid(p,c);}
 @SubscribeEvent public static void preventAttack(AttackEntityEvent event){
  if(event.getEntity() instanceof ServerPlayer p&&scene(p))event.setCanceled(true);
 }
 @SubscribeEvent public static void protect(LivingAttackEvent event){
  if(!(event.getEntity() instanceof ServerPlayer p)||!scene(p))return;
  var c=CASTS.get(p);
  if(c.targets.isEmpty())return;
  var src=event.getSource();
  // Same void and administrative kill exceptions as the built-in retreat protection.
  if(src.m_276093_(DamageTypes.f_286979_)||src.m_276093_(DamageTypes.f_268724_))return;
  if(src.m_7639_() instanceof Player||src.m_7640_() instanceof Player
    ||src.m_7639_() instanceof TamableAnimal t&&t.m_269323_() instanceof Player)return;
  event.setCanceled(true);
 }
 private static boolean usable(ServerPlayer p){
  var kit=PactJobCombat.kit(p);
  return kit!=null&&kit.id()==26&&!PactShadowVeil.active(p)&&PactJobCombat.canCast(p)&&PactJobCombat.shadowWeapon(p)
    &&p.m_21124_(MobEffects.f_19609_)==null&&!p.m_20159_();
 }
 private static boolean context(ServerPlayer p,Cast c){
  return p.m_284548_()==c.world&&PactEncounter.room(p)==c.room&&(c.room==null||c.room.phase==c.phase)&&Pact.n(p,"page")==c.page;
 }
 private static boolean valid(ServerPlayer p,Cast c){return usable(p)&&context(p,c)&&p.m_21205_()==c.blade;}
 static boolean press(ServerPlayer p,int tier){
  if(active(p))return true;
  if(tier<1||tier>PactShadowCatalog.MAX||!usable(p)||PactJobCombat.shadowCooldownTicks(p,SLOT)>0)return false;
  CASTS.put(p,new Cast(p,tier));
  PactShadowFxServer.play(p,PactShadowFxPlan.CHARGE,p.m_20182_(),p.m_20182_(),p.m_19879_(),300,0);
  Isekai.bar(p,"§dNgũ Tinh • Giữ 1–3 giây rồi thả");
  return true;
 }
 private static void finish(ServerPlayer p,Cast c){
  if(!CASTS.remove(p,c))return;
  if(!c.paid)PactShadowFxServer.stop(p,PactShadowFxPlan.CHARGE);
  if(c.paid){
   var speed=p.m_21051_(Attributes.f_22279_);
   if(speed!=null)speed.m_22120_(ANCHOR);
   if(p.f_8906_!=null)PactWire.shadowScene(p,false,c.completed?-1:0);
  }
  if(c.paid)PactJobCombat.shadowCooldownStart(p,SLOT,PactShadowUltimateMath.cooldown(c.tier,c.targets.size()));
  else PactJobCombat.shadowCooldownRaw(p,SLOT,60);
 }
 static boolean cancel(ServerPlayer p){
  var c=CASTS.get(p);
  if(c==null||c.paid)return false;
  finish(p,c);
  Isekai.bar(p,"§7Đã hủy Ngũ Tinh");
  return true;
 }
 static void abort(ServerPlayer p){var c=CASTS.get(p);if(c!=null)finish(p,c);}
 static boolean release(ServerPlayer p){
  var c=CASTS.get(p);
  if(c==null)return false;
  if(c.paid)return true;
  c.held=Star.tick-c.start;
  if(c.held<PactShadowUltimateMath.MIN||!valid(p,c)||Pact.n(p,"mana")<PactShadowCatalog.stats(4,c.tier).mana()||!p.m_20096_()){cancel(p);return true;}
  c.path=star(p);
  if(!anchorLoaded(c)){cancel(p);return true;}
  Vec3 eye=p.m_146892_(), aim=p.m_20154_();
  var inCone=c.world.m_6443_(Mob.class,p.m_20191_().m_82400_(7),
    m->eligible(p,c,m)&&cone(eye,aim,m.m_146892_()));
  c.targets=inCone.stream().sorted(Comparator.comparingDouble(m->p.m_20280_(m))).limit(4).toList();
  Pact.inc(p,"mana",-PactShadowCatalog.stats(4,c.tier).mana());
  PactEvolution.paid(p,4);
  Pact.combat(p);
  c.paid=true;c.release=Star.tick;
  PactShadowFxServer.stop(p,PactShadowFxPlan.CHARGE);
  var speed=p.m_21051_(Attributes.f_22279_);
  if(speed!=null){
   speed.m_22120_(ANCHOR);
   speed.m_22118_(new AttributeModifier(ANCHOR,"ISEKAI shadow anchor",-1,AttributeModifier.Operation.MULTIPLY_TOTAL));
  }
  if(p.f_8906_!=null)PactWire.shadowScene(p,true,PactShadowUltimateMath.END);
  for(var m:c.targets)if(!scripted(m))Pact.debuff(m,"slowness",2,6);
  return true;
 }
 private static boolean scripted(Mob m){
  var tags=m.m_19880_();
  return m instanceof WitherBoss||tags.contains("ik_chief")||tags.contains("scripted")||tags.contains("ik_boss");
 }
 private static boolean eligible(ServerPlayer p,Cast c,Mob m){
  return m instanceof net.minecraft.world.entity.monster.Enemy&&!m.m_19880_().contains("ally6")&&m.m_6084_()&&m.m_9236_()==c.world&&p.m_142582_(m)&&p.m_20280_(m)<=49
    &&(c.room==null?!m.m_19880_().contains("ik_foe"):m.m_19880_().contains("ik_foe")&&m.m_19880_().contains("ik_room_"+c.room.id));
 }
 private static boolean cone(Vec3 eye,Vec3 aim,Vec3 point){
  double x=point.f_82479_-eye.f_82479_,y=point.f_82480_-eye.f_82480_,z=point.f_82481_-eye.f_82481_;
  double len=Math.sqrt(x*x+y*y+z*z);
  return len<=7.2&&(len<.001||(x*aim.f_82479_+y*aim.f_82480_+z*aim.f_82481_)/len>=.64);
 }
 private static Vec3[] star(ServerPlayer p){
  var a=p.m_20182_();var dir=p.m_20154_();double start=Math.atan2(dir.f_82481_,dir.f_82479_)+Math.PI,r=1.65;
  double x=a.f_82479_-r*Math.cos(start),z=a.f_82481_-r*Math.sin(start);
  var path=new Vec3[6];path[0]=a;path[5]=a;
  for(int i=1;i<5;i++){
   double angle=start+i*Math.PI*4/5;
   path[i]=new Vec3(x+r*Math.cos(angle),a.f_82480_,z+r*Math.sin(angle));
  }return path;
 }
 private static Vec3 mix(Vec3 a,Vec3 b,double t){return new Vec3(a.f_82479_+(b.f_82479_-a.f_82479_)*t,a.f_82480_+(b.f_82480_-a.f_82480_)*t,a.f_82481_+(b.f_82481_-a.f_82481_)*t);}
 private static boolean anchorLoaded(Cast c){
  var anchor=c.path[0];
  var q=BlockPos.m_274561_(anchor.f_82479_,anchor.f_82480_,anchor.f_82481_);
  return c.world.m_46805_(q)&&c.world.m_6857_().m_61937_(q)
    &&(c.room==null||anchor.f_82479_>=c.room.x+PactTerrain.lo(c.room)&&anchor.f_82479_<=c.room.x+PactTerrain.hi(c.room)+1
      &&anchor.f_82481_>=PactTerrain.lo(c.room)&&anchor.f_82481_<=PactTerrain.hi(c.room)+1
      &&anchor.f_82480_>=79.75&&anchor.f_82480_<89);
 }
 private static void standIn(ServerLevel l,Vec3 v){
  var where=BlockPos.m_274561_(v.f_82479_,v.f_82480_,v.f_82481_);
  if(!l.m_46805_(where)||!l.m_6857_().m_61937_(where)||!l.m_8055_(where).m_60795_())return;
  l.m_8767_(SHADOW,v.f_82479_,v.f_82480_+.8,v.f_82481_,4,.20,.37,.19,.01);
  l.m_8767_(SILVER,v.f_82479_,v.f_82480_+1.27,v.f_82481_,2,.13,.06,.13,.01);
 }
 private static void trace(ServerLevel l,Vec3 a,Vec3 b,boolean impact){
  for(int j=0;j<=10;j++){
   var v=mix(a,b,j/10d);
   var cell=BlockPos.m_274561_(v.f_82479_,v.f_82480_,v.f_82481_);
   if(!l.m_46805_(cell)||!l.m_6857_().m_61937_(cell)||!l.m_8055_(cell).m_60795_())continue;
   l.m_8767_(j%3==0?SILVER:VIOLET,v.f_82479_,v.f_82480_+(impact?.65:.12),v.f_82481_,1,0,0,0,0);
  }
 }
 private static void outline(ServerPlayer p,Cast c,int held){
  var from=p.m_20182_();var aim=p.m_20154_();
  double heading=Math.atan2(aim.f_82481_,aim.f_82479_),spread=Math.acos(.64);
  double reach=7*Math.hypot(aim.f_82479_,aim.f_82481_);
  int samples=12;
  for(int j=0;j<=samples;j++){
   double a=heading-spread+2*spread*j/samples;
   double x=from.f_82479_+Math.cos(a)*reach,z=from.f_82481_+Math.sin(a)*reach;
   var b=BlockPos.m_274561_(x,from.f_82480_,z);
   if(c.world.m_46805_(b)&&c.world.m_6857_().m_61937_(b)&&c.world.m_8055_(b).m_60795_())
    c.world.m_8767_(held>=60||j==0||j==samples?SILVER:VIOLET,x,from.f_82480_+.12,z,1,0,0,0,0);
  }
  for(int side:new int[]{-1,1}){
   double a=heading+side*spread;
   trace(c.world,from,new Vec3(from.f_82479_+Math.cos(a)*reach,from.f_82480_,from.f_82481_+Math.sin(a)*reach),false);
  }
 }
 static void tick(ServerPlayer p){
  var c=CASTS.get(p);if(c==null)return;
  if(!valid(p,c)){finish(p,c);return;}
  if(!c.paid){
   int elapsed=Star.tick-c.start;
   // The client renders the visible aim cone and charging glyph.
   if(elapsed%10==0)Isekai.bar(p,elapsed<20?"§dNgũ Tinh • Giữ đủ 1 giây":"§dNgũ Tinh • +"+Math.round(100*PactShadowUltimateMath.bonus(elapsed))+"% • Thả để tung chiêu");
   return;
  }
  int age=Star.tick-c.release;
  // Damage and knockback still work. If displaced, end the scene without rubber-banding,
  // moving the real player across a wall, or snapping them across dimensions.
  if(!anchorLoaded(c)||p.m_20182_().m_82554_(c.path[0])>.16){finish(p,c);return;}
  if(age%6==0)standIn(c.world,c.path[0]);
  if(age<PactShadowUltimateMath.DRAW){
   if(age==0)for(int i=0;i<5;i++)trace(c.world,c.path[i],c.path[i+1],false);
   return;
  }
  if(age>=PactShadowUltimateMath.END){
   if(c.nextEdge==5){
    float finale=PactShadowUltimateMath.finisher(c.tier,c.targets.size(),c.held);
    for(var m:c.targets)if(eligible(p,c,m))Pact.strike(p,m,finale);
    finisher(c.world,c.path);c.completed=true;
    if(p.f_8906_!=null)Isekai.cmd(p,"playsound minecraft:entity.evoker.cast_spell master @s ~ ~ ~ 0.9 0.65");
   }
   finish(p,c);return;
  }
  if(age>110)return;
  int draw=Math.max(0,Math.min(4,(age-PactShadowUltimateMath.DRAW)/14));
  if(age%2==0)standIn(c.world,mix(c.path[draw],c.path[draw+1],((age-PactShadowUltimateMath.DRAW)%14)/14d));
  int edge=PactShadowUltimateMath.edge(age);
  if(edge<0||edge!=c.nextEdge)return;
  trace(c.world,c.path[edge],c.path[edge+1],true);
  float power=PactShadowUltimateMath.pulse(c.tier,c.targets.size(),c.held);
  for(var m:c.targets)if(eligible(p,c,m))Pact.strike(p,m,power);
  c.nextEdge++;

 }
 private static void finisher(ServerLevel l,Vec3[] path){
  double x=0,z=0;
  for(int i=0;i<5;i++){x+=path[i].f_82479_;z+=path[i].f_82481_;}
  x/=5;z/=5;double y=path[0].f_82480_+.15;
  for(int j=0;j<8;j++){
   double a=j*Math.PI/4;
   double xx=x+Math.cos(a)*3,zz=z+Math.sin(a)*3;
   var b=BlockPos.m_274561_(xx,y,zz);
   if(l.m_46805_(b)&&l.m_6857_().m_61937_(b)&&l.m_8055_(b).m_60795_())
     l.m_8767_(j%3==0?SILVER:VIOLET,xx,y,zz,1,0,0,0,0);
  }
  l.m_8767_(VIOLET,x,y+.6,z,15,.35,.5,.35,.04);
 }
 private PactShadowUltimate(){}
}
