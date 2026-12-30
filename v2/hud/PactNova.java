package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import static vn.isekai.PactStatus.*;
import static vn.isekai.Star.*;
import static vn.isekai.Pact.*;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactNova {
 static final class State {
  int stamina=100,rage,chain;
  long dodge,block,ready,until,aid;
 }
 static final Map<UUID,State> states=new HashMap<>();
 static State state(ServerPlayer p){return states.computeIfAbsent(id(p),u->new State());}
 static boolean foe(Mob m){return m.m_19880_().contains("i2foe")||m.m_19880_().contains("i2boss");}
 static boolean fighting(ServerPlayer p){return p.m_19880_().contains("i2den")||p.m_19880_().contains("i2party");}
 static long time(ServerPlayer p){return p.m_284548_().m_46467_();}
 static String status(ServerPlayer p){
  State s=state(p);
  return "Thể lực "+s.stamina+" • Nộ "+s.rage+" • Chuỗi "+(time(p)<s.until?s.chain:0);
 }
 static void regen(ServerPlayer p){State s=state(p);s.stamina=Math.min(100,s.stamina+12);}
 static void credit(ServerPlayer p){
  var b=p.m_20194_().m_129896_();
  boolean maze=p.m_19880_().contains("i2den");
  int value=score(p,maze?"#den":"#world",maze?"room":"fight");
  if(value<=0)return;
  if(maze&&(personal(p,"run")!=score(p,"#den","run")||personal(p,"step")!=value||score(p,"#den","pause")>0))return;
  if(!maze&&(score(p,"#world","limit")==0||p.m_20275_(0,1,0)>2304))return;
  b.m_83471_(name(p),b.m_83477_(maze?"i2hit":"i2strike")).m_83402_(value);
 }
 static int act(ServerPlayer p,int key){
  if(!fighting(p)){say(p,"Dùng trong Hầm Sao hoặc tổ tháp.");return 0;}
  State s=state(p);long t=time(p);
  if(key==4)return aid(p,s,t,all());
  if(t<s.ready)return 0;
  if(key==3&&s.rage>=100){s.rage=0;fx(p,"strength",8);fx(p,"resistance",8);say(p,"Bùng nộ • 8s");}
  else if(key==1&&s.stamina>=35){
   var v=p.m_20154_();p.m_5997_(v.f_82479_*1.45,.22,v.f_82481_*1.45);p.f_19864_=true;
   s.stamina-=35;s.dodge=t+6;
  }else if(key==2&&s.stamina>=25){s.stamina-=25;s.block=t+9;say(p,"Đỡ đòn!");}
  else return 0;
  s.ready=t+14;return 1;
 }
 static int aid(ServerPlayer p,State s,long t,Iterable<ServerPlayer> candidates){
   if(t<s.aid||!PactCharacterMana.canSpend(p,20))return 0;
   ServerPlayer ally=null;
   for(var q:candidates)if(q!=p&&p.m_284548_()==q.m_284548_()&&q.m_6084_()&&fighting(q)&&p.m_20280_(q)<=64&&q.m_21223_()<q.m_21233_()&&
    (ally==null||q.m_21223_()/q.m_21233_()<ally.m_21223_()/ally.m_21233_()))ally=q;
   if(ally==null){say(p,"Cần đồng đội bị thương trong 8 ô.");return 0;}
   float before=ally.m_21223_();ally.m_5634_(6);
   if(ally.m_21223_()<=before)return 0;
   if(!PactCharacterMana.spend(p,20)){ally.m_21153_(before);return 0;}
   s.aid=t+120;
   boolean maze=p.m_19880_().contains("i2den");
   if(personal(ally,maze?"hit":"strike")==score(p,maze?"#den":"#world",maze?"room":"fight"))credit(p);
   say(p,"Đã hồi máu cho "+name(ally));return 1;
  }
 @SubscribeEvent public static void hit(LivingHurtEvent e){
  if(e.getAmount()<=0||e.getSource().m_276093_(net.minecraft.world.damagesource.DamageTypes.f_268440_))return;
  if(e.getEntity() instanceof ServerPlayer p&&fighting(p)&&e.getSource().m_7639_() instanceof Mob m&&foe(m)){
   var s=state(p);long t=time(p);
   if(t<s.dodge)e.setCanceled(true);
   else if(t<s.block){e.setCanceled(true);s.block=0;s.rage=Math.min(100,s.rage+30);debuff(m,"weakness",3,1);credit(p);}
  }
  if(e.getEntity() instanceof Mob m&&foe(m)&&e.getSource().m_7639_() instanceof ServerPlayer p&&fighting(p)){
   State s=state(p);long t=time(p);
   s.chain=t<s.until?Math.min(5,s.chain+1):1;s.until=t+50;
   s.rage=Math.min(100,s.rage+8);e.setAmount(e.getAmount()*(1+.04f*(s.chain-1)));
   if(s.chain==5){debuff(m,"slowness",2,2);debuff(m,"weakness",3,0);s.chain=0;}
  }
 }
 @SubscribeEvent public static void scale(EntityJoinLevelEvent e){
  if(!(e.getEntity() instanceof Mob mob)||!mob.m_19880_().contains("stellar")||mob.m_20194_()==null||mob.m_19880_().contains("scaled230"))return;
  var board=mob.m_20194_().m_129896_();
  if(board.m_83477_("i2level")==null)return;
  int team=board.m_83471_("#den",board.m_83477_("i2team")).m_83400_();
  int level=board.m_83471_("#den",board.m_83477_("i2level")).m_83400_();
  int wave=board.m_83471_("#den",board.m_83477_("i2wave")).m_83400_();
  var hp=mob.m_21051_(Attributes.f_22276_);var atk=mob.m_21051_(Attributes.f_22281_);
  double factor=1+.22*Math.min(level,3)+.1*Math.min(20,wave);
  hp.m_22100_(Math.min(1000,mob.m_21233_()*factor*(1+.5*Math.max(0,team-1))));
  mob.m_21153_(mob.m_21233_());if(atk!=null)atk.m_22100_(Math.max(4,atk.m_22115_())*factor);
  mob.m_19880_().add("scaled230");
 }
}
