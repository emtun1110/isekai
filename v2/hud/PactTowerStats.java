package vn.isekai;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraftforge.event.entity.living.*;

/** New ordinary/elite tower actors only; bosses keep their Titan life pool. */
final class PactTowerStats {
 static final String MAX="ikTowerLogicalMax051",HP="ikTowerLogicalHp051",ATTACK="ikTowerAttack051",STAMP="ikTowerStats051";
 private PactTowerStats(){}
 // A malformed giant jump must not generate another 100k for every spawn
 // attempt. One admission gets one bounded migration step.
 private static final java.util.Set<Isekai.Room> attempted=java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
 static boolean reach(ServerLevel l,Isekai.Room r){
  if(!Isekai.dim(l).equals("isekai:tower"))return true;
  var data=PactTowerProgressionData.get(l);
  if(data.ready(r.plan.depth))return PactTowerProgressionData.prepare(l,r.plan.depth);
  return attempted.add(r)&&PactTowerProgressionData.prepare(l,r.plan.depth);
 }
 static void waitNotice(ServerLevel l,Isekai.Room r){
  var through=PactTowerProgressionData.get(l).generatedThrough();
  String msg="§eĐang đồng bộ dữ liệu Tháp đến tầng "+Journey.fmt(through)+". Tiến trình cũ vẫn nguyên; hãy vào lại để đồng bộ tiếp.";
  for(var p:l.m_6907_())if(r.party.contains(Isekai.id(p)))Isekai.say(p,msg);
 }
 static double nativeSpeed(LivingEntity e){var a=e.m_21051_(Attributes.f_22279_);return a==null?0:a.m_22115_();}
 static void stat(LivingEntity e,Attribute attribute,double value){
  var a=e.m_21051_(attribute);if(a!=null)a.m_22100_(value);
 }
 static double member(Isekai.Room r){
  int n=Math.max(1,Math.min(5,r.party.size()));
  int solo=r.plan.groupSize(1,r.phase),actual=r.plan.groupSize(n,r.phase);
  if(r.plan.bossWave(r.phase)){solo--;actual--;}
  // The only elite slot has twice the base HP. Weight both rosters so
  // the aggregate remains exact even when there are fewer elites per capita.
  else if(r.spire.elite>0){solo++;actual++;}
  // A boss-only solo wave may acquire party adds; they retain baseline HP.
  return solo<=0||actual<=0?1:PactTowerProgression.memberStrength(n,solo,actual);
 }
 static void apply(ServerLevel l,Isekai.Room r,LivingEntity e,boolean elite,double originalSpeed){
  if(!PactTowerXp.actor(e)||e.m_19880_().contains("ik_chief"))return;
  var d=e.getPersistentData();if(d.m_128471_(STAMP))return;
  var s=PactTowerProgressionData.floor(l,r.plan.depth);
  double hp=PactTowerProgression.targetHp(s,member(r),elite),attack=PactTowerProgression.targetAttack(s,elite),armor=PactTowerProgression.targetArmor(s,elite);
  // The RangedAttribute clamp is authoritative in the running Forge build.
  stat(e,Attributes.f_22276_,hp);
  float max=e.m_21233_();
  if(hp>max+Math.max(1e-6,Math.ulp(max))){d.m_128347_(MAX,hp);d.m_128347_(HP,hp);}
  d.m_128347_("ikTowerNativeSpeed051",originalSpeed);
  stat(e,Attributes.f_22281_,attack);d.m_128347_(ATTACK,attack);
  stat(e,Attributes.f_22284_,armor);
  if(originalSpeed>0)stat(e,Attributes.f_22279_,originalSpeed*(1+s.speedBonus()));
  e.m_21153_(max);
  d.m_128379_(STAMP,true);
 }
 static boolean managed(LivingEntity e){
  return PactTowerXp.actor(e)&&!e.m_19880_().contains("ik_chief")&&e.getPersistentData().m_128471_(STAMP);
 }
 static void reconcile(LivingEntity e){
  if(!logical(e)||!e.m_6084_())return;
  var d=e.getPersistentData();double hp=d.m_128459_(HP);
  if(hp<=0)return;
  float proxy=PactTowerProgression.proxy(hp,d.m_128459_(MAX),e.m_21233_());
  if(Math.abs(e.m_21223_()-proxy)>.001f)e.m_21153_(proxy);
 }
 static boolean logical(LivingEntity e){return managed(e)&&e.getPersistentData().m_128459_(MAX)>0;}
 /** One event owns logical debit and returns actual contribution before proxy scaling. */
 static double damage(LivingDamageEvent event){
  var e=event.getEntity();double raw=event.getAmount();
  if(!logical(e))return Math.min(raw,e.m_21223_());
  var d=e.getPersistentData();
  double hp=d.m_128459_(HP),max=d.m_128459_(MAX),credit=PactTowerProgression.damageCredit(hp,raw);
  if(credit<=0)return 0;
  hp=Math.max(0,hp-credit);d.m_128347_(HP,hp);
  float proxy=PactTowerProgression.proxy(hp,max,e.m_21233_());
  event.setAmount(hp==0?e.m_21223_()+1:Math.max(0,e.m_21223_()-proxy));
  return credit;
 }
 static void heal(LivingHealEvent event){
  var e=event.getEntity();if(!logical(e)||event.getAmount()<=0||!Float.isFinite(event.getAmount()))return;
  var d=e.getPersistentData();double max=d.m_128459_(MAX),hp=d.m_128459_(HP);
  if(hp<=0){event.setAmount(0);return;}
  hp=Math.min(max,hp+event.getAmount());d.m_128347_(HP,hp);
  event.setAmount(Math.max(0,PactTowerProgression.proxy(hp,max,e.m_21233_())-e.m_21223_()));
 }
 /** Native melee and native projectile sources use the shared attack stat;
  * scripted room hazards/telegraphs and boss behavior are deliberately separate. */
 static void hurt(LivingHurtEvent event){
  var source=event.getSource().m_7639_();
  if(!(source instanceof LivingEntity e)||!managed(e)||!(event.getEntity() instanceof ServerPlayer p)||event.getAmount()<=0)return;
  var r=PactEncounter.room(p);
  if(r==null||!e.m_19880_().contains("ik_room_"+r.id)||!PactTowerVariety.participant(p.m_284548_(),r,p))return;
  double attack=e.getPersistentData().m_128459_(ATTACK);
  if(Double.isFinite(attack)&&attack>0)event.setAmount((float)Math.min(Float.MAX_VALUE,attack));
 }
}
