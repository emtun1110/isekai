package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import vn.isekai.PactGearCatalog.Shape;
/** Server-owned casts with per-weapon cooldowns. */
final class PactGearCombat{
 static final String READY="gearReady37";
 static final ThreadLocal<Boolean> OWN=ThreadLocal.withInitial(()->false);
 static boolean ownDamage(){return OWN.get();}
 record Chain(Mob target,ItemStack item,int family,int grade,int remaining,int hits,float power,long next,net.minecraft.server.level.ServerLevel level,Isekai.Room room,int phase){}
 static final Map<ServerPlayer,Chain> CHAINS=new WeakHashMap<>();
 static ItemStack selected(ServerPlayer p){
  var main=p.m_21205_();int f=PactGearAffixes.family(main);
  return PactGearCatalog.hasG(f,PactGearAffixes.grade(main))?main:ItemStack.f_41583_;
 }
 static boolean busy(ServerPlayer p){return PactJobCombat.busyForWeapon(p)||PactShadowVeil.active(p)||PactShadowDash.pending(p)||PactShadowMark.pending(p)||PactShadowUltimate.active(p)||PactCareerRuntime.bursting(p)||CHAINS.containsKey(p)||PactStaffMagic.pending(p)||PactStaffMagic.flying(p);}
 static long ready(ServerPlayer p){return PactGearCooldown.ready(p);}
 static List<Mob> targets(ServerPlayer p,int f,int g){
  int range=PactGearCatalog.range(f,g);var ac=PactGearCatalog.active(f,g);if(ac==null)return List.of();
  Vec3 eye=p.m_146892_(),look=p.m_20154_();double dx=look.f_82479_,dy=look.f_82480_,dz=look.f_82481_;
  var all=p.m_284548_().m_6443_(Mob.class,p.m_20191_().m_82400_(range),m->PactGearAffixes.hostile(p,m)&&p.m_142582_(m)&&p.m_20280_(m)<=range*range);
  record Target(Mob m,double dot,double dist){}
  var valid=new ArrayList<Target>();
  for(Mob m:all){double x=m.m_20185_()-eye.f_82479_,y=m.m_20186_()+m.m_20206_()*.5-eye.f_82480_,z=m.m_20189_()-eye.f_82481_;
   double dist=Math.sqrt(x*x+y*y+z*z),dot=dist<.01?1:(dx*x+dy*y+dz*z)/dist;
   if(aimFamily(f,ac.shape(),dot,dist,m.m_20205_()))valid.add(new Target(m,dot,dist));
  }
  if(f==38)valid.sort(Comparator.comparingDouble((Target t)->t.m.m_21223_()/Math.max(1f,t.m.m_21233_())).thenComparingDouble(Target::dist));
  else if(ac.shape()==Shape.LINE)valid.sort(Comparator.comparingDouble((Target t)->t.dist()*t.dot()).thenComparingDouble(Target::dist));
  else valid.sort(ac.shape()==Shape.FOCUS||ac.shape()==Shape.BURST?Comparator.comparingDouble(Target::dot).reversed().thenComparingDouble(Target::dist):Comparator.comparingDouble(Target::dist));
  if(ac.shape()==Shape.BURST&&!valid.isEmpty()){
   Mob center=valid.get(0).m();
   return PactGearGTargets.secondary(f,center,all,ac.targets(),PactGearCatalog.castCluster(f),Mob::m_20280_,Mob::m_142582_);
  }
  return valid.stream().limit(ac.targets()).map(Target::m).toList();
 }
 // LINE is a true corridor, not a wide cone at long range. Account for
 // target width, while retaining the existing ARC/RING/FOCUS roles.
 static boolean aim(Shape shape,double dot,double distance,double width){
  if(shape==null||!Double.isFinite(dot)||!Double.isFinite(distance)||!Double.isFinite(width)||distance<0)return false;
  if(shape==Shape.RING)return true;
  if(shape==Shape.LINE){double lateral=distance*Math.sqrt(Math.max(0,1-Math.min(1,dot*dot)));return dot>=.88&&lateral<=1.15+Math.min(1,Math.max(0,width)*.5);}
  return dot>=(shape==Shape.FOCUS||shape==Shape.BURST?.72:.18);
 }
 static boolean aimFamily(int f,Shape shape,double dot,double distance,double width){
  if(shape==null||!Double.isFinite(dot)||!Double.isFinite(distance)||!Double.isFinite(width)||distance<0)return false;
  if(shape==Shape.RING)return true;
  if(shape==Shape.LINE){double lateral=distance*Math.sqrt(Math.max(0,1-Math.min(1,dot*dot)));return dot>=.88&&lateral<=PactGearCatalog.castLineWidth(f)+Math.min(1,Math.max(0,width)*.5);}
  return dot>=PactGearCatalog.castAimDot(f);
 }
 // FOCUS is a target-selection shape, not inherently a lock-on. The
 // two multi-hit chains really retain a target; the uncharged bow does not.
 static boolean requiresTarget(int f,int g){return PactGearCatalog.hits(f,g)>1;}
 static Vec3 emptyAim(ServerPlayer p,int f,int g){
  Vec3 eye=p.m_146892_(),look=p.m_20154_().m_82541_();
  Vec3 end=eye.m_82549_(look.m_82490_(PactGearCatalog.range(f,g)));
  // Visual endpoint only; no projectile, block damage or synthetic target.
  // Stop the directional cue at the first real solid collision.
  return p.m_284548_().m_45547_(new ClipContext(eye,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).m_82450_();
 }
 static void missEffect(ServerPlayer p,int f,int g){
  var a=PactGearCatalog.active(f,g);if(a==null)return;
  if(a.shape()==Shape.ARC||a.shape()==Shape.RING){effect(p,f,g,p.m_20182_());return;}
  Vec3 end=emptyAim(p,f,g);
  // LINE and FOCUS use the historical feet-based effect coordinate (+1.1
  // during rendering). Convert the eye ray's endpoint to the same space.
  if(a.shape()==Shape.LINE||a.shape()==Shape.FOCUS){effect(p,f,g,end.m_82520_(0,-1.1,0));return;}
  effect(p,f,g,end);
 }
 static boolean cast(ServerPlayer p){
  if(p==null)return false;
  // Cancel a retained target sequence immediately when another physical weapon
  // is selected, even when the G packet arrives before the next player tick.
  var chain=CHAINS.get(p);if(chain!=null&&selected(p)!=chain.item)CHAINS.remove(p);
  long remaining=ready(p);
  if(!PactJobCombat.canCast(p)||p.m_5833_()||busy(p))return fail(p,"Không thể dùng kỹ năng trang bị lúc này.");
  var item=selected(p);int f=PactGearAffixes.family(item),g=PactGearAffixes.grade(item);
  if(f==0||g==0)return fail(p,"Cần vũ khí tay chính có chiêu G.");
  var ac=PactGearCatalog.active(f,g);if(ac==null)return false;
  if(PactStaffSpell.available(f,g))return PactGearCombat.fail(p,"Giữ và thả G để chọn vùng phép.");
  if(remaining>0)return fail(p,"Kỹ năng G còn "+((remaining+999)/1000)+" giây.");
  int cd=PactGearCatalog.cd(f,g);
  var targets=targets(p,f,g);
  if(targets.isEmpty()){
   if(requiresTarget(f,g))return fail(p,"Chưa có mục tiêu hợp lệ cho liên kích.");
   // A real directional/area cast can miss. Use the selected weapon timer and
   // visible cue, but never synthesize a hit, chain, charge spend or target.
   PactGearCooldown.start(p,item,cd);Pact.combat(p);
   if(p.f_8906_!=null)Isekai.bar(p,"§dG • "+ac.name()+" • "+cd+"s");
   missEffect(p,f,g);return true;
  }
  PactGearAffixes.ensure(item);int power=PactGearCatalog.power(f,g,PactAwake.tier(item));
  var stats=PactGearAffixes.totals(p,item);power=Math.round(power*(1+Math.min(20,PactGearAffixes.val(stats,PactGearCatalog.family(f).base()))/100f));
  boolean charged=PactGearCatalog.charged(f,g,PactGearAffixes.charge(p,targets.get(0),item));
  if(charged){
   PactGearAffixes.COMBOS.remove(p);power=Math.round(power*(PactGearCatalog.awakened(f,g,PactAwake.tier(item))?1.18f:1.10f));
   if(f==7){
    Mob center=targets.get(0);var burst=new ArrayList<Mob>();burst.add(center);
    p.m_284548_().m_6443_(Mob.class,center.m_20191_().m_82400_(3),m->m!=center&&PactGearAffixes.hostile(p,m)&&p.m_142582_(m)&&center.m_142582_(m)&&m.m_20280_(center)<=9)
      .stream().sorted(Comparator.comparingDouble(center::m_20280_)).limit(2).forEach(burst::add);
    targets=List.copyOf(burst);
   }
  }
  PactGearCooldown.start(p,item,cd);
  Pact.combat(p);if(p.f_8906_!=null)Isekai.bar(p,"§dG • "+(charged?(f==7?"Mưa Sao Băng":"Long Viêm"):ac.name())+" • "+cd+"s");
  effect(p,f,g,targets.get(0).m_20182_(),charged);
  if(PactGearCatalog.hits(f,g)>1){
   int hits=PactGearCatalog.hits(f,g);var m=targets.get(0);
   chainHit(p,m,f,g,power*PactGearCatalog.chainWeight(f,hits,0));var room=PactEncounter.room(p);
   CHAINS.put(p,new Chain(m,item,f,g,hits-1,hits,power,PactGearAffixes.ticks(p)+PactGearCatalog.chainTicks(f),p.m_284548_(),room,room==null?0:room.phase));
  }else for(int i=0;i<targets.size();i++){
   var m=targets.get(i);float weight=PactGearCatalog.castWeight(f,targets.size(),i);
   float hit=power*weight*PactGearCatalog.castExecute(f,m.m_21223_()/Math.max(1f,m.m_21233_()))*PactGearCatalog.castSelf(f,p.m_21223_()/Math.max(1f,p.m_21233_()));
   int pierce=PactGearCatalog.castPierce(f,g);if(pierce>0)hit=PactJobCombat.piercing(hit,m.m_21230_(),(float)m.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22285_),pierce);
   boolean landed=deal(p,m,hit);
   if(landed){castStatus(m,f,g,charged,i);castDisplace(p,m,f,i);}
   if(landed&&charged)trace(p,f,g,m.m_20182_(),true);
   if(landed&&PactGearCatalog.castLeech(f,g)>0)p.m_5634_(Math.min(p.m_21233_()*.04f,hit*PactGearCatalog.castLeech(f,g)));
  }
  return true;
 }
 static void castStatus(Mob m,int f,int g,boolean charged){castStatus(m,f,g,charged,0);}
 static void castStatus(Mob m,int f,int g,boolean charged,int index){
  if(Titan.alive.containsKey(m))return;
  int slow=PactGearCatalog.castSlow(f,g,index);if(slow>0)m.m_7292_(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.f_19597_,slow,0));
  int burn=PactGearCatalog.castBurn(f,charged,index);if(burn>0)m.m_20254_(burn);
  int weakness=PactGearCatalog.castWeakness(f,g);if(weakness>0)Pact.debuff(m,"weakness",weakness,0);
 }
 static void castDisplace(ServerPlayer p,Mob m,int f,int index){
  double push=PactGearCatalog.castPush(f,index);
  if(push<=0||Titan.alive.containsKey(m)||PactEncounter.room(p)!=null||m.m_19880_().contains("ik_chief")||m.m_19880_().contains("ik_boss"))return;
  double x=m.m_20185_()-p.m_20185_(),z=m.m_20189_()-p.m_20189_(),len=Math.max(1,Math.hypot(x,z));
  m.m_5997_(x*push/len,.08,z*push/len);m.f_19864_=true;
 }
 // Normal launcher input contains no target or coordinates. The server derives the ray, held item and damage.
 record NormalAim(Vec3 end,List<Mob> targets){}
 static double rayHit(Vec3 eye,Vec3 look,AABB b,double range){
  return PactNormalAim.hit(eye.f_82479_,eye.f_82480_,eye.f_82481_,look.f_82479_,look.f_82480_,look.f_82481_,
   b.f_82288_,b.f_82289_,b.f_82290_,b.f_82291_,b.f_82292_,b.f_82293_,range);
 }
 static NormalAim normalAim(ServerPlayer p,int f,int g){
  var profile=PactGearCatalog.normalLaunch(f);int range=PactGearCatalog.normalRange(f,g);
  Vec3 eye=p.m_146892_(),look=p.m_20154_().m_82541_();
  Vec3 end=p.m_284548_().m_45547_(new ClipContext(eye,eye.m_82549_(look.m_82490_(range)),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).m_82450_();
  // SRG m_82554_ returns distance (not squared distance).
  double limit=Math.min(range,eye.m_82554_(end));
  if(profile==null||range<=0||limit<.01)return new NormalAim(end,List.of());
  var all=p.m_284548_().m_6443_(Mob.class,p.m_20191_().m_82400_(range),m->PactGearAffixes.hostile(p,m)&&p.m_142582_(m));
  Mob first=null;double nearest=limit;
  for(Mob m:all){double at=rayHit(eye,look,m.m_20191_().m_82400_(.16),limit);if(Double.isFinite(at)&&(first==null||at<nearest)){first=m;nearest=at;}}
  if(first==null)return new NormalAim(end,List.of());
  var targets=new ArrayList<Mob>();targets.add(first);final Mob center=first;
  if(profile.targets()>1&&!PactStaffSpell.available(f,g))all.stream().filter(m->m!=center&&m.m_20280_(center)<=6.25&&center.m_142582_(m)&&p.m_20280_(m)<=range*range)
    .sorted(Comparator.comparingDouble(center::m_20280_)).limit(profile.targets()-1).forEach(targets::add);
  return new NormalAim(eye.m_82549_(look.m_82490_(nearest)),List.copyOf(targets));
 }
 static final Map<ServerPlayer,Long> NORMAL_READY=new WeakHashMap<>();
 static boolean normalPress(ServerPlayer p){
  if(p==null)return false;
  var held=p.m_21205_();return normalPress(p,false,PactGearAffixes.family(held),PactGearAffixes.grade(held));
 }
 static boolean normalPress(ServerPlayer p,boolean offhand,int requestedFamily,int requestedGrade){
  if(p==null||!PactJobCombat.canCast(p)||p.m_5833_()||busy(p)||p.m_6117_())return false;
  ItemStack item=offhand?p.m_21206_():p.m_21205_();int f=PactGearAffixes.family(item),g=PactGearAffixes.grade(item);
  if(f!=requestedFamily||g!=requestedGrade||!PactOrdinaryInput.actual(true,PactGearCatalog.weapon(f)&&PactGearCatalog.valid(f,g),PactGearVisualProfile.bow(f),offhand,PactGearCatalog.hasNormalLaunch(f)))return false;
  if(!PactGearCatalog.hasNormalLaunch(f)){
   PactGearVisualFx.normalSwing(p,f,g,p.m_20182_(),false,offhand);return true;
  }
  var profile=PactGearCatalog.normalLaunch(f);
  long now=System.nanoTime();Long ready=NORMAL_READY.get(p);if(ready!=null&&now<ready)return false;
  boolean staff=PactStaffSpell.available(f,g);
  if(staff&&!PactCharacterMana.spend(p,PactStaffSpell.primary(f).mana()))return fail(p,"Thiếu mana nhân vật cho "+PactStaffSpell.primary(f).name()+".");
  NORMAL_READY.put(p,now+(staff?PactStaffSpell.primary(f).ticks():profile.ticks())*50_000_000L);
  if(staff){Pact.combat(p);p.m_6674_(InteractionHand.MAIN_HAND);PactStaffMagic.pose(p,1,8);return PactStaffMagic.launchPrimary(p,item,f,g);}
  var aim=normalAim(p,f,g);PactGearVisualFx.normalSwing(p,f,g,aim.end(),true);
  normalHit(p,item,f,g,aim.targets());
  item.m_41622_(1,p,player->{});return true;
 }
 static void normalHit(ServerPlayer p,ItemStack item,int f,int g,List<Mob> targets){
  var profile=PactGearCatalog.normalLaunch(f);PactGearAffixes.ensure(item);var stats=PactGearAffixes.totals(p,item);
  if(!targets.isEmpty()){
   Pact.combat(p);
   for(int i=0;i<targets.size();i++){
    Mob target=targets.get(i);boolean magic=profile.magic(),ranged=!magic;
    int hits=PactGearAffixes.combo(p,target,item);
    var proc=PactGearCatalog.evaluate(f,g,PactGearAffixes.context(p,target,hits,ranged,magic));
    float hit=PactGearCatalog.normalPower(f,g,PactAwake.tier(item))*(1+PactGearAffixes.val(stats,magic?PactGearCatalog.Stat.MAGIC:PactGearCatalog.Stat.RANGED)/100f);
    if(java.util.concurrent.ThreadLocalRandom.current().nextInt(100)<PactGearAffixes.val(stats,PactGearCatalog.Stat.CRIT))hit*=1.25f+PactGearAffixes.val(stats,PactGearCatalog.Stat.CRIT_POWER)/100f;
    hit*=1+PactGearCatalog.normalBonus(f,g)/100f;
    hit*=1+(proc.bonus()+PactGearCatalog.resonance(f,g,PactGearAffixes.lines(item))+PactGearAffixes.supportResonance(p,f,g)+PactGearCatalog.signaturePower(f,g,PactAwake.tier(item),hits))/100f;
    if(i>0)hit*=f==41?.30f:f==40?.25f:.40f;
    int pierce=Math.min(40,PactGearAffixes.val(stats,magic?PactGearCatalog.Stat.SPELL_PIERCE:PactGearCatalog.Stat.PIERCE)+proc.pierce());
    if(pierce>0)hit=PactJobCombat.piercing(hit,target.m_21230_(),(float)target.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22285_),pierce);
    if(!deal(p,target,hit))continue;
    if(!Titan.alive.containsKey(target)){
     int slow=Math.max(proc.slowTicks(),f==8?16+g:f==41?10+g:0);if(slow>0)target.m_7292_(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.f_19597_,slow,0));
     if(f==40)target.m_20254_(1);
    }
    int leech=PactGearCatalog.leechPercent(PactGearAffixes.val(stats,PactGearCatalog.Stat.LEECH)+proc.leech());
    if(leech>0&&Pact.n(p,"gearMend37")<=Star.now()){Pact.set(p,"gearMend37",Star.now()+3);p.m_5634_(Math.min(p.m_21233_()*.03f,hit*leech/100f));}
    trace(p,f,g,target.m_20182_(),proc.triggered());
   }
  }
 }
 static boolean fail(ServerPlayer p,String s){if(p!=null&&p.f_8906_!=null)Isekai.bar(p,s);return false;}
 static boolean deal(ServerPlayer p,Mob m,float amount){
  if(amount<=0||!PactGearAffixes.hostile(p,m))return false;
  var life=Titan.alive.get(m);long prior=life==null?0:life.hp;float hp=m.m_21223_();
  boolean previous=OWN.get();OWN.set(true);try{Pact.strike(p,m,amount);}finally{OWN.set(previous);}
  return life!=null?life.hp<prior:m.m_21223_()<hp||!m.m_6084_();
 }
 static void tick(ServerPlayer p){
  PactStaffMagic.tick(p);
  ready(p); // catch hotbar, item replacement and unequip even when G is not pressed
  var c=CHAINS.get(p);if(c==null)return;
  if(!PactJobCombat.canCast(p)||PactShadowVeil.active(p)||selected(p)!=c.item||p.m_284548_()!=c.level||PactEncounter.room(p)!=c.room||c.room!=null&&c.room.phase!=c.phase||
    !PactGearAffixes.hostile(p,c.target)||!p.m_142582_(c.target)||p.m_20280_(c.target)>64){CHAINS.remove(p);return;}
  if(PactGearAffixes.ticks(p)<c.next)return;
  chainHit(p,c.target,c.family,c.grade,c.power*PactGearCatalog.chainWeight(c.family,c.hits,c.hits-c.remaining));effect(p,c.family,c.grade,c.target.m_20182_());
  if(c.remaining<=1)CHAINS.remove(p);else CHAINS.put(p,new Chain(c.target,c.item,c.family,c.grade,c.remaining-1,c.hits,c.power,c.next+PactGearCatalog.chainTicks(c.family),c.level,c.room,c.phase));
 }
 static void chainHit(ServerPlayer p,Mob mob,int f,int g,float hit){
  if(deal(p,mob,hit)&&f==30)p.m_5634_(Math.min(p.m_21233_()*.012f,hit*PactGearCatalog.castLeech(f,g)));
 }
 static void effect(ServerPlayer p,int family,int grade,Vec3 at){effect(p,family,grade,at,false);}
 static void effect(ServerPlayer p,int family,int grade,Vec3 at,boolean charged){
  if(PactGearCatalog.active(family,grade)==null||PactWire.channel==null)return;
  Vec3 from=p.m_20182_(),look=p.m_20154_();double yaw=Math.atan2(look.f_82481_,look.f_82479_);
  var event=new PactGearFxPlan.Cast(PactGearFxPlan.G,p.m_19879_(),PactGearVisualFx.dimension(p),family,grade,charged,from.f_82479_,from.f_82480_,from.f_82481_,yaw,at.f_82479_-from.f_82479_,at.f_82480_-from.f_82480_,at.f_82481_-from.f_82481_);
  PactGearVisualFx.cast(p,event);
 }
 static final Map<ServerPlayer,Long> LAST_TRACE=new WeakHashMap<>();
 static void trace(ServerPlayer p,int family,int grade,Vec3 at,boolean proc){
  int n=PactGearCatalog.impactPoints(grade,proc);
  if(n==0||!PactGearCatalog.valid(family,grade)||p.m_20145_()||PactShadowVeil.active(p))return;
  long now=PactGearAffixes.ticks(p);var last=LAST_TRACE.get(p);
  if(last!=null&&now>=last&&now-last<6)return; // multi-hit, cleave, reflect all share one budget
  LAST_TRACE.put(p,now);
  var recipients=PactGearVisualFx.audience(p);
  if(recipients.isEmpty())return;
  for(var pt:PactGearFxPlan.trace(family,grade,proc,now*.04)){
   var dust=PactSignals.dust(pt.color(),pt.size());
   for(var q:recipients)PactSignals.particle(q,dust,at.f_82479_+pt.x(),at.f_82480_+pt.y(),at.f_82481_+pt.z(),1);
  }
 }
 static void reveal(ServerPlayer p,int grade){
  if(p.f_8906_==null||grade<5)return;
  for(var at:PactGearFxPlan.reveal(grade))PactSignals.particle(p,PactSignals.dust(at.color(),at.size()),p.m_20185_()+at.x(),p.m_20186_()+at.y(),p.m_20189_()+at.z(),1);
  Isekai.bar(p,"§6✦ "+PactGearCatalog.rarity(grade)+" • Trang bị quý");
 }
}
