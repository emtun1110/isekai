package vn.isekai;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.registries.ForgeRegistries;
import static vn.isekai.PactJobSkills.Effect.*;
import static vn.isekai.Star.*;

/** Server-owned profession spellbook. Legacy progression tags are never written here. */
final class PactJobCombat {
 static PactJobSkills.Kit kit(ServerPlayer p){
  var actual=PactJobSkills.journey(Isekai.val(p,"job"));
  return actual!=null?actual:PactJobSkills.kit(Pact.n(p,"base"),Pact.job(p));
 }
 static int branch(ServerPlayer p){
  var kit=kit(p);
  if(kit==null)return -1;
  return kit.id()>=24?new int[]{0,3,6,9,15,12,2,16}[kit.id()-24]:Math.max(0,kit.id()<6?kit.id()*3:kit.id()-6);
 }
 private static String role(ServerPlayer p){return Pact.profileRole(p);}
 static String skillRole(ServerPlayer p){return role(p);}
 record Charge(int kit,int tick,net.minecraft.server.level.ServerLevel level,net.minecraft.world.phys.Vec3 origin){}
 private static final Map<ServerPlayer,Charge> charging=new WeakHashMap<>();
 static boolean cancelCharge(ServerPlayer p){return charging.remove(p)!=null;}
 static boolean canCast(ServerPlayer p){
  return p.m_6084_()&&!p.m_5803_()&&!PactRescue.fallen(p)&&!Pact.games.containsKey(id(p))&&
   (Isekai.val(p,"inside")==0?free(p):Pact.inSkillTower(p));
 }
 static void pulse(){
  for(var p:new ArrayList<>(charging.keySet())){
   var c=charging.get(p);if(c==null)continue;
   var k=kit(p);
   if(!canCast(p)||k==null||k.id()!=c.kit||!active(p,4)||p.m_284548_()!=c.level||p.m_20182_().m_82554_(c.origin)>4){
    charging.remove(p);Isekai.bar(p,"Đã ngắt tụ lực.");continue;
   }
   if(Star.tick-c.tick>=20){charging.remove(p);cast(p,15,true,5);}
  }
 }
 static void oldShortcut(ServerPlayer p){
  if(active(p,bound(p,0)-1)){Pact.cast(p,bound(p,0)-1,false,1);return;}
  if(p.f_8906_!=null&&PactWire.channel!=null)
   PactWire.channel.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(()->p),new PactWire.Book("@atlas1"));
 }

 static String prefix(ServerPlayer p,PactJobSkills.Kit k){return "career1."+k.id()+"."+Pact.n(p,"page")+".";}
 static int rank(ServerPlayer p,int i){
  var k=kit(p);return k==null||i<0||i>4?0:Math.max(0,Math.min(3,Pact.n(p,prefix(p,k)+"r"+i)));
 }
 static int spare(ServerPlayer p){
  var k=kit(p);if(k==null)return 0;
  int points=Math.min(30,Pact.lv(p)/5+1);
  for(int i=0;i<5;i++)for(int j=0;j<rank(p,i);j++)points-=k.skills().get(i).cost(j);
  return Math.max(0,points);
 }
 static int bound(ServerPlayer p,int physical){
  var k=kit(p);if(k==null||physical<0||physical>4)return 0;
  return physical==4?5:PactSkillSlots.effective(physical,Pact.n(p,prefix(p,k)+"key"+physical));
 }
 static boolean active(ServerPlayer p,int i){
  var k=kit(p);int r=rank(p,i);
  return k!=null&&r>0&&Pact.lv(p)>=k.skills().get(i).level(r-1);
 }
 static int expiry(ServerPlayer p,int i){return Pact.n(p,"career1.cd"+i);}
 static int cooldown(ServerPlayer p,int i){return Math.max(0,expiry(p,i)-now());}
 static List<Mob> targets(ServerPlayer p,PactJobSkills.Skill skill){
  int r=skill.range(), b=branch(p);
  if(skill.targets()==0)return List.of();
  var room=Pact.inSkillTower(p)?PactEncounter.room(p):null;
  return PactTreeRange.targets(p,r,b,skill.ultimate(),true).stream()
   .filter(m->room==null||m.m_19880_().contains("ik_room_"+room.id)).limit(skill.targets()).toList();
 }
 static String buy(ServerPlayer p,int quoteKit,int id,int expected){
  var k=kit(p);
  if(k==null||k.id()!=quoteKit||id<1||id>5)return "Nghề hoặc chiêu đã đổi. Mở lại bảng.";
  int slot=id-1,r=rank(p,slot);var s=k.skills().get(slot);
  return switch(PactJobSkills.check(s,r,expected,Pact.lv(p),spare(p))){
   case MAX -> "Chiêu đã đạt bậc tối đa.";
   case LEVEL -> "Chưa đủ cấp "+s.level(r)+".";
   case SP -> "Cần "+s.cost(r)+" SP để nâng.";
   case STALE -> "Bậc chiêu đã đổi. Xem lại trước khi nâng.";
   case OK -> {Pact.set(p,prefix(p,k)+"r"+slot,r+1);yield (r==0?"Đã học ":"Đã nâng ")+s.name()+" • Bậc "+(r+1);}
  };
 }
 static boolean bind(ServerPlayer p,int quoteKit,int id,int slot){
  var k=kit(p);
  if(k==null||k.id()!=quoteKit||id<1||id>4||slot<1||slot>4||!Pact.idle(p)||!active(p,id-1))return false;
  int[] current=new int[4];
  for(int i=0;i<4;i++)current[i]=bound(p,i);
  int[] next=PactSkillSlots.rebind(current,slot-1,id);
  for(int i=0;i<4;i++)Pact.set(p,prefix(p,k)+"key"+i,next[i]);
  return true;
 }
 static void reset(ServerPlayer p){
  var k=kit(p);if(k==null)return;
  String prefix=prefix(p,k);
  for(int i=0;i<5;i++)Pact.set(p,prefix+"r"+i,0);
  for(int i=0;i<4;i++)Pact.d(p).m_128473_(prefix+"key"+i);
 }
 static String detail(ServerPlayer p,int i){
  var k=kit(p);if(k==null||i<0||i>4)return "";
  var s=k.skills().get(i);int r=rank(p,i);var rows=new ArrayList<String>();
  rows.add(role(p)+" • "+(s.ultimate()?"Chiêu cuối":"Chủ động")+" • Bậc "+r+"/3");
  rows.add(s.effect().label+".");
  if(s.effect()==WARD&&branch(p)==14)rows.add("Nghề Kết giới còn tạo lớp hấp thụ sát thương.");
  if(s.base()>0)rows.add((s.effect()==HEAL||s.effect()==CLEANSE?"Hồi máu gốc: ":"Lực gốc: ")+preview(r,j->s.stats(j).power()));
  if(s.duration()>0)rows.add("Thời gian: "+preview(r,j->s.stats(j).seconds()+(s.effect()==PET?6:0))+" giây");
  if(s.effect()==SACRIFICE)rows.add("Chỉ thi triển khi còn trên 2 máu.");
  if(s.effect()==DETONATE||s.effect()==SHATTER||s.effect()==CORRODE||s.effect()==HUNT||s.effect()==AMBUSH||s.effect()==EXECUTE)
   rows.add("Đủ điều kiện: +25% lực; không tự cộng dồn.");
  if(s.effect()==VENOM)rows.add("Cấp Độc: "+preview(r,j->Math.min(2,j)));
  rows.add("Mana: "+preview(r,j->s.stats(j).mana()));
  rows.add("Hồi chiêu: "+preview(r,j->s.stats(j).cooldown())+" giây");
  rows.add(s.range()==0?"Tác dụng lên bản thân":"Tầm "+s.range()+" ô"+(s.targets()>0?" • Tối đa "+s.targets()+" quái":" • Đồng đội trong tầm"));
  if(s.ultimate())rows.add("Tụ lực khoảng 1 giây • Phím chiêu cuối");
  else if(r>0){for(int j=0;j<4;j++)if(bound(p,j)==i+1)rows.add("Ô đang gán: "+(j+1));}
  rows.add(r==3?"Đã đạt bậc tối đa.":"Bậc "+(r+1)+": Cấp "+s.level(r)+" • "+s.cost(r)+" SP (còn "+spare(p)+")");
  return PactSkillInfo.encode(s.name(),rows);
 }
 private static String preview(int rank,java.util.function.IntFunction<Number> value){
  Number current=value.apply(Math.max(1,rank));
  if(rank<=0||rank>=3)return current.toString();
  Number next=value.apply(rank+1);
  return current+(current.equals(next)?"":" → "+next);
 }
 static String label(ServerPlayer p,int i){
  var s=kit(p).skills().get(i);int r=rank(p,i);
  return s.name()+" • "+(r==3?"Tối đa":Pact.lv(p)<s.level(r)?"Khóa Lv"+s.level(r):r==0?"Học · "+s.cost(r)+" SP":"Bậc "+r+"/3");
 }
 static String lock(ServerPlayer p,int i){
  var s=kit(p).skills().get(i);int r=rank(p,i);
  return r==3?"Tối đa":Pact.lv(p)<s.level(r)?"Cần Lv"+s.level(r):spare(p)<s.cost(r)?"Thiếu SP":(r==0?"Học":"Nâng")+" · "+s.cost(r)+" SP";
 }
 static boolean has(Mob m,String name){var fx=ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("minecraft",name));return fx!=null&&m.m_21124_(fx)!=null;}
 static void cast(ServerPlayer p,int slot,boolean release,int key){
  if(!canCast(p)||PactFlow.charging.containsKey(id(p))||charging.containsKey(p))return;
  if(Star.srv==null)Star.srv=p.m_20194_();
  var k=kit(p);
  int i=slot==15?4:slot;
  if(k==null||!active(p,i)){PactWire.skillFailure(p,key,"Chưa học kỹ năng hoặc chưa thể thi triển ở đây.");return;}
  var s=k.skills().get(i);var e=s.effect();int r=rank(p,i),branch=branch(p);var stats=s.stats(r);int duration=stats.seconds();
  var mobs=targets(p,s);
  int expiry=expiry(p,i);
  boolean treeTarget=branch>=0&&PactTreeCooldown.exactTargets(p,slot,branch,s.ultimate(),mobs);
  if(expiry>now()&&e==CLEANSE&&PactTreeRemaining.earlyAllyCleanse(p,slot,stats.mana())){Isekai.bar(p,"Đã thanh tẩy độc cho đồng đội");return;}
  if(expiry>now()&&!(treeTarget&&PactTreeCooldown.candidate(p,slot,expiry))){PactWire.skillFailure(p,key,"Hồi chiêu còn "+(expiry-now())+" giây");return;}
  if(e.needsMob()&&mobs.isEmpty()){PactWire.skillFailure(p,key,"Không có quái trong tầm.");return;}
  if(e==SACRIFICE&&p.m_21223_()<=2){PactWire.skillFailure(p,key,"Cần trên 2 máu để dùng chiêu.");return;}
  var technique=treeTarget?PactTreeTechnique.prepare(p,branch,s.ultimate(),mobs):null;
  var payment=technique==null?null:technique.plan(stats.mana());
  int mana=payment==null?stats.mana():payment.paid();
  if(Pact.n(p,"mana")<mana){PactWire.skillFailure(p,key,"Thiếu mana");return;}
  if(s.ultimate()&&!release){
   if(k.id()>=6&&k.id()<24){PactFlow.charge(p);PactTreeCharge.begin(p,branch,mobs);}
   else{charging.put(p,new Charge(k.id(),Star.tick,p.m_284548_(),p.m_20182_()));Isekai.bar(p,"Đang tụ lực • "+s.name());}
   return;
  }
  boolean accelerated=s.ultimate()&&PactTreeCharge.matchingRelease(p,branch,mobs);
  int next=now()+stats.cooldown();
  Pact.set(p,"career1.cd"+i,next);Pact.inc(p,"mana",-mana);if(technique!=null)technique.pay(payment);
  Pact.combat(p);
  if(e==SACRIFICE)p.m_21153_(p.m_21223_()-2);
  if(e==VEIL){fx(p,"invisibility",duration);Pact.set(p,"shade",1);}
  if(e==DASH){var v=p.m_20154_();p.m_5997_(v.f_82479_*.85,.15,v.f_82481_*.85);p.f_19864_=true;}
  if(e==FOCUS)fx(p,"strength",duration);
  if(e==TAUNT||e==RESOLVE)fx(p,"resistance",duration);
  int art=branch;
  if(e==PET){Pact.set(p,"pet",now()+duration+6);Pact.set(p,"petType",art==10?10:art==15?15:16);}
  float power=stats.power();
  var room=Pact.inSkillTower(p)?PactEncounter.room(p):null;
  boolean teamEffect=e==HEAL||e==CLEANSE||e==WARD||e==HASTE||e==INSPIRE;
  var party=!teamEffect?List.<ServerPlayer>of():room==null?Pact.team(p,false).isEmpty()?List.of(p):Pact.mates(p):
   room.party.stream().map(id->p.m_20194_().m_6846_().m_11259_(id)).filter(Objects::nonNull).toList();
  var friends=party.stream().filter(q->p.m_20280_(q)<=s.range()*s.range()&&
   (room==null?Pact.close(p,q):q.m_6084_()&&!PactRescue.fallen(q)&&q.m_284548_()==p.m_284548_())).toList();
  for(var q:friends){
   if(e==HEAL||e==CLEANSE){
    if(e==CLEANSE)PactTreeRemaining.careerCleanse(p,q,slot,stats.cooldown());
    PactFlow.heal(p,q,PactTreeEffects.allyHeal(p,q,power));
   }else if(e==WARD||e==HASTE||e==INSPIRE){
    fx(q,e==WARD?"resistance":e==HASTE?"speed":"strength",duration);
    if(e==WARD&&q!=p){Pact.set(q,"ward",now()+duration);Pact.d(q).m_128359_("by",Pact.uuid(p));}
   }
  }
  if(e==WARD&&art==14)PactTreeAid.support(p,friends,14);
  if(e==HEAL)for(var q:PactTreeRemaining.extendedHeal(p,friends,party))PactFlow.heal(p,q,power);
  boolean hidden=p.m_21124_(MobEffects.f_19609_)!=null;
  int cycle=Math.floorMod(Pact.n(p,"career1.element"),3);
  if(e==ELEMENT)Pact.set(p,"career1.element",(cycle+1)%3);
  boolean landed=false;
  for(var m:mobs){
   boolean bonus=switch(e){
    case DETONATE -> m.m_6060_();
    case SHATTER -> has(m,"slowness");
    case CORRODE -> has(m,"poison");
    case HUNT -> has(m,"glowing");
    case AMBUSH -> hidden;
    case EXECUTE -> m.m_21223_()<m.m_21233_()*.35f;
    default -> false;
   };
   if(e==BURN||e==ELEMENT&&cycle==0)m.m_20254_(duration);
   if(e==FROST||e==ROOT||e==ELEMENT&&cycle==1)PactTreeTechnique.debuff(technique,p,m,"slowness",duration,e==ROOT?5:1);
   if(e==VENOM)PactTreeTechnique.debuff(technique,p,m,"poison",duration,Math.min(1,r-1));
   if(e==MARK)Pact.debuff(m,"glowing",duration,0);
   if(e==WEAKEN||e==ELEMENT&&cycle==2)Pact.debuff(m,"weakness",duration,0);
   if(e==TAUNT)m.m_6710_(p);
   if(e==PUSH||e==PULL){
    double dx=m.m_20185_()-p.m_20185_(),dz=m.m_20189_()-p.m_20189_(),len=Math.max(1,Math.hypot(dx,dz)),force=(e==PUSH?.60:-.48)/len;
    m.m_5997_(dx*force,.13,dz*force);m.f_19864_=true;
   }
   float before=m.m_21223_();
   // Bounded armor penetration: reduce the damage lost to armor, not an unbounded bypass.
   float armor=e==PIERCE?1f+Math.min(.22f,m.m_21230_()*.011f):1f;
   Pact.strike(p,m,power*armor*(bonus?1.25f:1));
   landed|=m.m_21223_()<before;
  }
  if(e==AMBUSH&&hidden)p.m_21195_(MobEffects.f_19609_);
  if(e==DRAIN&&landed)PactFlow.heal(p,p,Math.min(5,power*.23f));
  if(landed&&technique!=null)technique.landed(stats.mana());
  PactTreeCooldown.castDone(p,slot,next,treeTarget&&landed);
  if(s.ultimate())PactTreeCharge.landed(p,accelerated,landed);
  PactArt.play(p,art,Math.min(3,i),s.ultimate(),false,mobs.isEmpty()?p.m_20182_():mobs.get(0).m_20182_());
  if(p.f_8906_!=null){Guild.hit(p,24);if(Pact.inSkillTower(p))Guild.hit(p,67);}
  Isekai.bar(p,s.name());
 }
}
