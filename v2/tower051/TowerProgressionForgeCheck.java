package vn.isekai;
import java.math.BigInteger;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.*;

final class TowerProgressionForgeCheck {
 static void need(boolean value,String reason){if(!value)throw new AssertionError(reason);}
 static LivingEntity spawn(ServerLevel l,Isekai.Room r,boolean elite){
  r.spire.elite=elite?1:0;
  need(Isekai.spawn(l,r,false,0),"real spawn floor="+r.plan.depth);
  var list=l.m_6443_(LivingEntity.class,new AABB(r.x-52,74,-52,r.x+52,92,52),e->e.m_19880_().contains("ik_foe")&&e.m_19880_().contains("ik_room_"+r.id));
  need(list.size()==1,"one actor");return list.get(0);
 }
 static void verify(MinecraftServer s,Isekai game,ServerLevel l){
  var data=PactTowerProgressionData.get(l);
  var first=data.at(BigInteger.ONE);
  need(first.hp()==1&&first.attack()==1&&first.armor()==0&&first.speedBonus()==0,"persistent floor1");
  need(data==PactTowerProgressionData.get(s.m_129783_()),"one overworld ledger independent of dimension");
  var d1000=data.at(BigInteger.valueOf(1000));var d10000=data.at(BigInteger.valueOf(10000));
  var copy=new PactTowerProgressionData(data.m_7176_(new CompoundTag()));
  need(copy.at(BigInteger.valueOf(1000)).equals(d1000)&&copy.at(BigInteger.valueOf(10000)).equals(d10000),"saved/reloaded rows identical");
  need(copy.at(BigInteger.valueOf(10001)).equals(data.at(BigInteger.valueOf(10001))),"future row deterministic after restart");
  var p=PactTowerXpForgeCheck.player(s,l,1,0,30);
  var team=List.of(p);var r=PactTowerXpForgeCheck.open(game,l,1,false,false,team);
  LivingEntity actor=null;
  try{
   actor=spawn(l,r,false);
   need(actor.m_21233_()==1&&actor.m_21223_()==1,"actual floor1 HP "+actor.m_21233_());
   need(actor.m_21051_(Attributes.f_22281_).m_22115_()==1&&actor.m_21051_(Attributes.f_22284_).m_22115_()==0,"actual floor1 attack/armor");
  }finally{if(actor!=null)actor.m_146870_();PactTowerXpForgeCheck.close(game,l,r,team);}
  var veteran=PactTowerXpForgeCheck.player(s,l,100,9999,31);team=List.of(veteran);r=PactTowerXpForgeCheck.open(game,l,10000,false,false,team);
  actor=null;
  try{
   actor=spawn(l,r,true);
   need(PactTowerStats.logical(actor),"native capped deeper elite logical HP");
   double max=actor.getPersistentData().m_128459_(PactTowerStats.MAX);
   need(Math.abs(max-d10000.hp()*2)<1e-6,"elite HP exact "+max);
   need(Math.abs(actor.getPersistentData().m_128459_(PactTowerStats.ATTACK)-d10000.attack()*1.3)<1e-6,"elite attack exact");
   need(Math.abs(actor.m_21051_(Attributes.f_22284_).m_22115_()-Math.min(30,d10000.armor()+2))<1e-6,"elite armor exact");
   var event=new LivingDamageEvent(actor,veteran.m_269291_().m_269075_(veteran),2000);
   PactWild.damage(event);
   need(actor.getPersistentData().m_128459_(PactTowerStats.HP)==max-2000,"logical damage exact");
   need(PactWild.hits.get(actor).get(veteran.m_20148_())==2000,"XP contribution actual not capped proxy");
   actor.m_21153_(actor.m_21223_()-event.getAmount());
   var saved=actor.m_20240_(new CompoundTag());
   need(saved.m_128469_("ForgeData").m_128459_(PactTowerStats.HP)==max-2000,"saved actor logical HP");
   var heal=new LivingHealEvent(actor,100);PactTowerStats.heal(heal);
   need(actor.getPersistentData().m_128459_(PactTowerStats.HP)==max-1900,"logical heal");
   actor.m_21153_(actor.m_21223_()+heal.getAmount());
   need(actor.m_6469_(veteran.m_269291_().m_269075_(veteran),(float)(max*100))&&!actor.m_6084_(),"real logical HP depletion kills");
  }finally{if(actor!=null)actor.m_146870_();PactTowerXpForgeCheck.close(game,l,r,team);}
  System.out.println("TOWER PROGRESSION NATIVE PASS floor1000="+d1000+" floor10000="+d10000);
 }
}
