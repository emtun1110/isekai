package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import vn.isekai.PactGearCatalog.Shape;
/** Server-owned casts, shared cooldown, no equipment swap exploit. */
final class PactGearCombat{
 static final String READY="gearReady37",SHIELD="gearShield37";
 static final ThreadLocal<Boolean> OWN=ThreadLocal.withInitial(()->false);
 static boolean ownDamage(){return OWN.get();}
 record Chain(Mob target,ItemStack item,int family,int grade,int remaining,float per,long next,net.minecraft.server.level.ServerLevel level,Isekai.Room room,int phase){}
 static final Map<ServerPlayer,Chain> CHAINS=new WeakHashMap<>();
 static ItemStack selected(ServerPlayer p){
  var main=p.m_21205_();int f=PactGearAffixes.family(main);
  if(f>0&&PactGearCatalog.family(f).active()!=null)return main;
  var off=p.m_21206_();return PactGearAffixes.family(off)==12?off:ItemStack.f_41583_;
 }
 static boolean busy(ServerPlayer p){return PactJobCombat.busyForWeapon(p)||PactShadowVeil.active(p)||PactShadowDash.pending(p)||PactShadowMark.pending(p)||PactShadowUltimate.active(p)||PactCareerRuntime.bursting(p)||CHAINS.containsKey(p);}
 static boolean shielded(ServerPlayer p){return Pact.d(p).m_128454_(SHIELD)>System.currentTimeMillis()&&PactGearAffixes.family(selected(p))==12;}
 static long ready(ServerPlayer p){return Math.max(0,Pact.d(p).m_128454_(READY)-System.currentTimeMillis());}
 static List<Mob> targets(ServerPlayer p,int f,int g){
  int range=PactGearCatalog.range(f,g);var ac=PactGearCatalog.family(f).active();if(ac.shape()==Shape.SHIELD)return List.of();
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
 static boolean cast(ServerPlayer p){
  if(p==null||!PactJobCombat.canCast(p)||p.m_5833_()||busy(p))return fail(p,"Không thể dùng kỹ năng trang bị lúc này.");
  var item=selected(p);int f=PactGearAffixes.family(item),g=PactGearAffixes.grade(item);
  if(f==0||g==0)return fail(p,"Cần cầm vũ khí hoặc khiên có kỹ năng.");
  var ac=PactGearCatalog.family(f).active();if(ac==null)return false;
  if(ready(p)>0)return fail(p,"Kỹ năng G còn "+((ready(p)+999)/1000)+" giây.");
  int mana=PactGearCatalog.mana(f,g),cd=PactGearCatalog.cd(f,g);
  if(Pact.n(p,"mana")<mana)return fail(p,"Thiếu "+mana+" mana.");
  var targets=targets(p,f,g);
  if(targets.isEmpty()&&ac.shape()!=Shape.SHIELD)return fail(p,"Chưa có mục tiêu hợp lệ.");
  PactGearAffixes.ensure(item);int power=PactGearCatalog.power(f,g,PactAwake.tier(item));
  if(ac.shape()!=Shape.SHIELD){var stats=PactGearAffixes.totals(p,item);power=Math.round(power*(1+Math.min(20,PactGearAffixes.val(stats,PactGearCatalog.family(f).base()))/100f));}
  Pact.inc(p,"mana",-mana);Pact.d(p).m_128356_(READY,System.currentTimeMillis()+cd*1000L);
  Pact.combat(p);if(p.f_8906_!=null)Isekai.bar(p,"§dG • "+ac.name()+" • "+cd+"s");
  if(ac.shape()==Shape.SHIELD){
   Pact.d(p).m_128356_(SHIELD,System.currentTimeMillis()+1000L*(5+g/3));
   effect(p,f,g,p.m_20182_());return true;
  }
  effect(p,f,g,targets.get(0).m_20182_());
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
  var c=CHAINS.get(p);if(c==null)return;
  if(!PactJobCombat.canCast(p)||PactShadowVeil.active(p)||selected(p)!=c.item||p.m_284548_()!=c.level||PactEncounter.room(p)!=c.room||c.room!=null&&c.room.phase!=c.phase||
    !PactGearAffixes.hostile(p,c.target)||!p.m_142582_(c.target)||p.m_20280_(c.target)>64){CHAINS.remove(p);return;}
  if(PactGearAffixes.ticks(p)<c.next)return;
  deal(p,c.target,c.per);effect(p,c.family,c.grade,c.target.m_20182_());
  if(c.remaining<=1)CHAINS.remove(p);else CHAINS.put(p,new Chain(c.target,c.item,c.family,c.grade,c.remaining-1,c.per,c.next+11,c.level,c.room,c.phase));
 }
 static final int[] FAMILY_COLOR={0,0xffc76a,0xab9bff,0xb0ffed,0xff753a,0x55cffe,0xbb66ff,0xffe7a3,0x7ce7ff,0xff5368,0xe2e9fc,0xaa7460,0x73ddff,0,0,0,0,0,0xeddc65,0x79b1ff,0,0,0,0,0,0,0xff6a2b,0xdfffff,0xcc9963,0x3dd8b7,0xff9bd9,0x9c7dff,0xe45355,0xb3f0fc,0xe7dfff};
 static void effect(ServerPlayer p,int family,int grade,Vec3 at){
  var a=PactGearCatalog.family(family).active();if(a==null)return;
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
     double rad=a.shape()==Shape.SHIELD?1.45:(1.0+Math.min(4,a.range())*.6);
     if(family==4)rad*=i%2==0?.8:1.15;
     if(grade==10)rad*=1+.12*Math.sin(ang*3);
     if(grade==11)rad*=1+.15*Math.cos(ang*4);
     if(grade==12)rad*=1+.18*Math.sin(ang*7);
     var center=a.shape()==Shape.BURST?at:from; x=center.f_82479_+rad*Math.cos(angle);z=center.f_82481_+rad*Math.sin(angle);y=center.f_82480_+(family==8?.20+.50*Math.abs(Math.sin(ang*3)):a.shape()==Shape.SHIELD?.15+2*t:.75+.45*Math.sin(ang));
    }
    int color=grade==12?PactGearCatalog.nameColor(12,i):grade>=10&&i%2==0?PactGearCatalog.palette(grade).glow():base;
    PactSignals.particle(q,PactSignals.dust(color,grade>=10?1.2f:.8f),x,y,z,1);
   }
  }
  if(p.f_8906_!=null)Isekai.cmd(p,"playsound minecraft:"+switch(family){case 4,11,28->"block.anvil.land";case 8,33->"block.glass.break";case 7,18,34->"block.amethyst_block.chime";case 12->"item.shield.block";default->"block.note_block.chime";}+" hostile @s ~ ~ ~ 0.55 1.1");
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
