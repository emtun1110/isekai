package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import vn.isekai.PactGearCatalog.Shape;
/** Server-owned casts, shared cooldown, no equipment swap exploit. */
final class PactGearCombat{
 static final String READY="gearReady37";
 static final ThreadLocal<Boolean> OWN=ThreadLocal.withInitial(()->false);
 static boolean ownDamage(){return OWN.get();}
 record Chain(Mob target,ItemStack item,int family,int grade,int remaining,float per,long next,net.minecraft.server.level.ServerLevel level,Isekai.Room room,int phase){}
 static final Map<ServerPlayer,Chain> CHAINS=new WeakHashMap<>();
 static ItemStack selected(ServerPlayer p){
  var main=p.m_21205_();int f=PactGearAffixes.family(main);
  return PactGearCatalog.hasG(f,PactGearAffixes.grade(main))?main:ItemStack.f_41583_;
 }
 static boolean busy(ServerPlayer p){return PactJobCombat.busyForWeapon(p)||PactShadowVeil.active(p)||PactShadowDash.pending(p)||PactShadowMark.pending(p)||PactShadowUltimate.active(p)||PactCareerRuntime.bursting(p)||CHAINS.containsKey(p);}
 static long ready(ServerPlayer p){return PactGearCooldown.ready(p);}
 static List<Mob> targets(ServerPlayer p,int f,int g){
  int range=PactGearCatalog.range(f,g);var ac=PactGearCatalog.active(f,g);if(ac==null)return List.of();
  Vec3 eye=p.m_146892_(),look=p.m_20154_();double dx=look.f_82479_,dy=look.f_82480_,dz=look.f_82481_;
  var all=p.m_284548_().m_6443_(Mob.class,p.m_20191_().m_82400_(range),m->PactGearAffixes.hostile(p,m)&&p.m_142582_(m)&&p.m_20280_(m)<=range*range);
  record Target(Mob m,double dot,double dist){}
  var valid=new ArrayList<Target>();
  for(Mob m:all){double x=m.m_20185_()-eye.f_82479_,y=m.m_20186_()+m.m_20206_()*.5-eye.f_82480_,z=m.m_20189_()-eye.f_82481_;
   double dist=Math.sqrt(x*x+y*y+z*z),dot=dist<.01?1:(dx*x+dy*y+dz*z)/dist;
   if(ac.shape()==Shape.RING||dot>=(ac.shape()==Shape.LINE?.88:(ac.shape()==Shape.FOCUS||ac.shape()==Shape.BURST)?.72:.18))valid.add(new Target(m,dot,dist));
  }
  valid.sort(ac.shape()==Shape.FOCUS||ac.shape()==Shape.BURST?Comparator.comparingDouble(Target::dot).reversed().thenComparingDouble(Target::dist):Comparator.comparingDouble(Target::dist));
  if(ac.shape()==Shape.BURST&&!valid.isEmpty()){
   Mob center=valid.get(0).m();var result=new ArrayList<Mob>();result.add(center);
   all.stream().filter(m->m!=center&&m.m_20280_(center)<=9&&center.m_142582_(m)).sorted(Comparator.comparingDouble(center::m_20280_)).limit(ac.targets()-1).forEach(result::add);
   return List.copyOf(result);
  }
  return valid.stream().limit(ac.targets()).map(Target::m).toList();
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
  if(a.shape()==Shape.BURST){
   // A short bounded travel cue for an aimed burst into open air. Its
   // existing ring is still centered at the ray endpoint, not a fake mob.
   Vec3 eye=p.m_146892_();var room=PactEncounter.room(p);
   int color=f<FAMILY_COLOR.length?FAMILY_COLOR[f]:PactGearCatalog.palette(g).glow();
   var dust=PactSignals.dust(color,.85f);
   for(var q:p.m_284548_().m_6907_()){
    if(q.f_8906_==null||q.m_20280_(p)>1024||PactEncounter.room(q)!=room)continue;
    for(int i=1;i<=8;i++){double t=i/8.;var point=eye.m_165921_(end,t);PactSignals.particle(q,dust,point.f_82479_,point.f_82480_,point.f_82481_,1);}
   }
  }
 }
 static boolean cast(ServerPlayer p){
  if(p==null)return false;
  // Observe even rejected attempts, including a transient passive/empty selection
  // between player ticks, without ever starting a cooldown for an unready cast.
  long remaining=ready(p);
  if(!PactJobCombat.canCast(p)||p.m_5833_()||busy(p))return fail(p,"Không thể dùng kỹ năng trang bị lúc này.");
  var item=selected(p);int f=PactGearAffixes.family(item),g=PactGearAffixes.grade(item);
  if(f==0||g==0)return fail(p,"Cần vũ khí tay chính có chiêu G.");
  var ac=PactGearCatalog.active(f,g);if(ac==null)return false;
  if(remaining>0)return fail(p,"Kỹ năng G còn "+((remaining+999)/1000)+" giây.");
  int cd=PactGearCatalog.cd(f,g);
  var targets=targets(p,f,g);
  if(targets.isEmpty()){
   if(requiresTarget(f,g))return fail(p,"Chưa có mục tiêu hợp lệ cho liên kích.");
   // A real directional/area cast can miss. Use the same shared timer and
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
  effect(p,f,g,targets.get(0).m_20182_());
  if(charged)signatureBurst(p,f,g,targets.get(0).m_20182_());
  if(PactGearCatalog.hits(f,g)>1){
   int hits=PactGearCatalog.hits(f,g);float per=(float)power/hits;var m=targets.get(0);
   deal(p,m,per);var room=PactEncounter.room(p);
   CHAINS.put(p,new Chain(m,item,f,g,hits-1,per,PactGearAffixes.ticks(p)+11,p.m_284548_(),room,room==null?0:room.phase));
  }else for(int i=0;i<targets.size();i++){
   var m=targets.get(i);float weight=targets.size()==1?1:targets.size()==2?(i==0?.75f:.25f):(i==0?.60f:i==1?.25f:.15f);
   float hit=power*weight;
   if(f==3||f==28)hit=PactJobCombat.piercing(hit,m.m_21230_(),(float)m.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22285_),Math.min(45,10+g*2));
   boolean landed=deal(p,m,hit);
   if(landed&&(f==4||f==8||f==33)&&!Titan.alive.containsKey(m))m.m_7292_(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.f_19597_,30+g*3,0));
   if(landed&&charged&&f==26&&!Titan.alive.containsKey(m))m.m_20254_(2);
   if(landed&&charged)trace(p,f,g,m.m_20182_(),true);
   if(landed&&(f==6||f==9))p.m_5634_(Math.min(p.m_21233_()*.025f,hit*(.03f+g*.003f)));
  }
  return true;
 }
 static boolean fail(ServerPlayer p,String s){if(p!=null&&p.f_8906_!=null)Isekai.bar(p,s);return false;}
 static boolean deal(ServerPlayer p,Mob m,float amount){
  if(amount<=0||!PactGearAffixes.hostile(p,m))return false;
  var life=Titan.alive.get(m);long prior=life==null?0:life.hp;float hp=m.m_21223_();
  boolean previous=OWN.get();OWN.set(true);try{Pact.strike(p,m,amount);}finally{OWN.set(previous);}
  return life!=null?life.hp<prior:m.m_21223_()<hp||!m.m_6084_();
 }
 static void tick(ServerPlayer p){
  ready(p); // catch hotbar, item replacement and unequip even when G is not pressed
  var c=CHAINS.get(p);if(c==null)return;
  if(!PactJobCombat.canCast(p)||PactShadowVeil.active(p)||selected(p)!=c.item||p.m_284548_()!=c.level||PactEncounter.room(p)!=c.room||c.room!=null&&c.room.phase!=c.phase||
    !PactGearAffixes.hostile(p,c.target)||!p.m_142582_(c.target)||p.m_20280_(c.target)>64){CHAINS.remove(p);return;}
  if(PactGearAffixes.ticks(p)<c.next)return;
  deal(p,c.target,c.per);effect(p,c.family,c.grade,c.target.m_20182_());
  if(c.remaining<=1)CHAINS.remove(p);else CHAINS.put(p,new Chain(c.target,c.item,c.family,c.grade,c.remaining-1,c.per,c.next+11,c.level,c.room,c.phase));
 }
 static final int[] FAMILY_COLOR={0,0xffc76a,0xab9bff,0xb0ffed,0xff753a,0x55cffe,0xbb66ff,0xffe7a3,0x7ce7ff,0xff5368,0xe2e9fc,0xaa7460,0x73ddff,0,0,0,0,0,0xeddc65,0x79b1ff,0,0,0,0,0,0,0xff6a2b,0xdfffff,0xcc9963,0x3dd8b7,0xff9bd9,0x9c7dff,0xe45355,0xb3f0fc,0xe7dfff};
 static void effect(ServerPlayer p,int family,int grade,Vec3 at){
  var a=PactGearCatalog.active(family,grade);if(a==null)return;
  Vec3 from=p.m_20182_(),look=p.m_20154_();int base=family<FAMILY_COLOR.length?FAMILY_COLOR[family]:PactGearCatalog.palette(grade).glow();
  int points=grade>=10?30:grade>=5?22:14;
  for(var q:p.m_284548_().m_6907_()){
   if(q.f_8906_==null||q.m_20280_(p)>1024||PactEncounter.room(q)!=PactEncounter.room(p))continue;
   for(int i=0;i<points;i++){
    double t=i/(double)(points-1),ang=t*Math.PI*2;double x,y,z;
    if(a.shape()==Shape.LINE||a.shape()==Shape.FOCUS){
     x=from.f_82479_+(at.f_82479_-from.f_82479_)*t;y=from.f_82480_+1.1+(at.f_82480_-from.f_82480_)*t+(.17*Math.sin(ang*3));z=from.f_82481_+(at.f_82481_-from.f_82481_)*t;
    }else{
     double yaw=Math.atan2(look.f_82481_,look.f_82479_);double angle=a.shape()==Shape.ARC?yaw+(t-.5)*Math.PI:ang;
     double rad=1.0+Math.min(4,a.range())*.6;
     if(family==4)rad*=i%2==0?.8:1.15;
     if(grade==10)rad*=1+.12*Math.sin(ang*3);
     if(grade==11)rad*=1+.15*Math.cos(ang*4);
     if(grade==12)rad*=1+.18*Math.sin(ang*7);
     var center=a.shape()==Shape.BURST?at:from; x=center.f_82479_+rad*Math.cos(angle);z=center.f_82481_+rad*Math.sin(angle);y=center.f_82480_+(family==8?.20+.50*Math.abs(Math.sin(ang*3)):.75+.45*Math.sin(ang));
    }
    int color=grade==12?PactGearCatalog.nameColor(12,i):grade>=10&&i%2==0?PactGearCatalog.palette(grade).glow():base;
    PactSignals.particle(q,PactSignals.dust(color,grade>=10?1.2f:.8f),x,y,z,1);
   }
  }
  if(p.f_8906_!=null)Isekai.cmd(p,"playsound minecraft:"+switch(family){case 4,11,28->"block.anvil.land";case 8,33->"block.glass.break";case 7,18,34->"block.amethyst_block.chime";case 12->"item.shield.block";default->"block.note_block.chime";}+" hostile @s ~ ~ ~ 0.55 1.1");
 }
 // Actual charged form: descending starlight for the bow, a flame spiral for Long Hỏa.
 static void signatureBurst(ServerPlayer p,int family,int grade,Vec3 at){
  var room=PactEncounter.room(p);
  var viewers=p.m_284548_().m_6907_().stream().filter(q->q.f_8906_!=null&&q.m_20280_(p)<=1024&&PactEncounter.room(q)==room).limit(5).toList();
  for(int i=0;i<18;i++){
   double t=i/17.,a=i*2.39996323,r=family==7?1.65*Math.sqrt(t):.25+1.5*t;
   double x=at.f_82479_+Math.cos(a)*r,z=at.f_82481_+Math.sin(a)*r,
    y=at.f_82480_+(family==7?3.4-3*t:.3+1.3*t);
   var dust=PactSignals.dust(family==7?(i%3==0?0xffefb0:0x8be8ff):(i%3==0?0xffbf4d:0xff4720),1.15f);
   for(var q:viewers)PactSignals.particle(q,dust,x,y,z,1);
  }
 }
 static final Map<ServerPlayer,Long> LAST_TRACE=new WeakHashMap<>();
 static void trace(ServerPlayer p,int family,int grade,Vec3 at,boolean proc){
  int n=PactGearCatalog.impactPoints(grade,proc);
  if(n==0||!PactGearCatalog.valid(family,grade)||p.m_20145_()||PactShadowVeil.active(p))return;
  long now=PactGearAffixes.ticks(p);var last=LAST_TRACE.get(p);
  if(last!=null&&now>=last&&now-last<6)return; // multi-hit, cleave, reflect all share one budget
  LAST_TRACE.put(p,now);
  var room=PactEncounter.room(p);
  var recipients=p.m_284548_().m_6907_().stream().filter(q->q.f_8906_!=null&&q.m_20280_(p)<=1024&&PactEncounter.room(q)==room)
   .sorted(Comparator.comparingDouble(p::m_20280_)).limit(5).toList();
  if(recipients.isEmpty())return;
  for(int i=0;i<n;i++){
   var pt=PactGearCatalog.signaturePoint(family,grade,i,n,now*.04);
   double scale=proc?1.9:1.2;
   double x=at.f_82479_+pt.x()*scale,y=at.f_82480_+.8+pt.y()*scale,z=at.f_82481_+pt.z()*scale;
   var dust=PactSignals.dust(pt.color(),proc?1.1f:.72f);
   for(var q:recipients)PactSignals.particle(q,dust,x,y,z,1);
  }
 }
 static void reveal(ServerPlayer p,int grade){
  if(p.f_8906_==null||grade<5)return;
  for(int i=0;i<30;i++){
   var at=PactGearCatalog.revealPoint(grade,i,30,0);
   PactSignals.particle(p,PactSignals.dust(at.color(),grade>=10?1.5f:1),p.m_20185_()+at.x(),p.m_20186_()+at.y(),p.m_20189_()+at.z(),1);
  }
  Isekai.bar(p,"§6✦ "+PactGearCatalog.rarity(grade)+" • Trang bị quý");
 }
}
