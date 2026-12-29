package vn.isekai;

import java.util.*;
import java.math.BigInteger;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import com.rpgleveling.config.PlayerConfig;
import net.minecraftforge.common.util.FakePlayer;
import vn.isekai.Isekai.Room;

/** Only genuine active Tower foes use this path. Floor rewards stay in the
 * existing Isekai/Checkpoint transaction; there is no floor/XP-table migration. */
final class PactTowerXp {
 static final String LEDGER="towerMobXp043";
 private PactTowerXp(){}
 static boolean actor(Entity m){
  return m.m_9236_() instanceof ServerLevel l&&Isekai.dim(l).equals("isekai:tower")&&
    m.m_19880_().contains("ik_foe")&&m.m_19880_().stream().anyMatch(t->t.startsWith("ik_room_"));
 }
 static Room room(Entity m){
  if(!actor(m))return null;
  var tags=m.m_19880_();
  if(tags.contains("ik_summon")||tags.contains("ik_guard")||tags.contains("ik_pet")||tags.contains("ik_npc")||tags.contains("scripted"))return null;
  for(var row:PactAscent.runs.entrySet()){
   Room r=row.getKey();var state=row.getValue();
   if(r!=null&&!r.training&&r.phase>0&&r.phase<=r.plan.waves&&!state.finished&&state.rest==0&&
       tags.contains("ik_room_"+r.id))return r;
  }
  return null;
 }
 static boolean participant(ServerPlayer p,Room r,ServerLevel l){
  return r!=null&&!(p instanceof FakePlayer)&&!p.m_7500_()&&!PactReturn.waiting(r,Isekai.id(p))&&PactTowerVariety.participant(l,r,p);
 }
 static boolean validHit(Entity m,ServerPlayer p){return m.m_9236_() instanceof ServerLevel l&&participant(p,room(m),l);}
 static boolean validSupport(Entity m,ServerPlayer a,ServerPlayer b){var r=room(m);return m.m_9236_() instanceof ServerLevel l&&participant(a,r,l)&&participant(b,r,l);}
 static int level(Room r){return r.plan.depth.min(BigInteger.valueOf(Integer.MAX_VALUE)).intValue();}
 static int playerLevel(ServerPlayer p){
  int raw=PactWild.playerLevel(p);
  if(raw<500)return Math.max(1,raw);
  return BigInteger.valueOf(500).add(Isekai.book(p).read("ascN")).max(BigInteger.ONE).min(BigInteger.valueOf(Integer.MAX_VALUE)).intValue();
 }
 static int pool(Room r,Entity m){
  double species=m instanceof Mob mob?PactWild.xpBaseSpecies(mob):1;
  boolean boss=m.m_19880_().contains("ik_chief"),elite=m.m_19880_().contains("ik_elite");
  return PactTowerXpModel.pool(PlayerConfig.XP_KILL_BASE.get(),PlayerConfig.XP_PER_MOB_LEVEL.get(),level(r),r.plan.waves,species,boss,elite,r.plan.red,r.plan.risk);
 }
 /** Bounded persistent ledger: frontier gets one counter per actual round
  * (max 40), old floors share a replay counter so alternating old floors
  * cannot reset the full reward. Only reset ledger when the frontier advances. */
 static double claim(ServerPlayer p,Room r){
  var run=PactAscent.runs.get(r);if(run==null||r.training||r.phase<1||r.phase>r.plan.waves)return 0;
  var next=Isekai.book(p).next();
  var ledger=Realm.child(Pact.d(p),LEDGER);
  if(!ledger.m_128461_("frontier").equals(next.toString())){
   ledger.m_128359_("frontier",next.toString());ledger.m_128473_("waves");ledger.m_128473_("replay");
  }
  boolean replay=!r.plan.depth.equals(next);
  var row=replay?Realm.child(ledger,"replay"):Realm.child(Realm.child(ledger,"waves"),"w"+r.phase);
  int attempt=Math.max(0,Math.min(30,row.m_128451_("repeat")));
  int count=Math.max(0,row.m_128451_("count"));
  String last=row.m_128461_("ticket");
  if(!last.equals(run.ticket)){
   if(!last.isEmpty())attempt=Math.min(30,attempt+1);
   count=0;
  }else if(!replay&&count>=Math.max(1,r.expected)){
   // A saved ticket can be recovered or its unfinished wave rebuilt.
   // Once a full roster has paid, further claims are discounted too.
   attempt=Math.min(30,attempt+1);count=0;
  }
  row.m_128359_("ticket",run.ticket);row.m_128405_("repeat",attempt);
  row.m_128405_("count",Math.min(1000000,count+1));
  return PactTowerXpModel.rate(attempt,replay);
 }
 static void death(LivingDeathEvent e){
  var mob=e.getEntity();var data=mob.getPersistentData();
  if(!(mob.m_9236_() instanceof ServerLevel l)||data.m_128471_(PactWild.PAID))return;
  var r=room(mob);if(r==null)return;
  Map<UUID,Double> weights=PactWild.hits.remove(mob);
  if(weights==null)weights=PactWild.Contributions.load(mob);
  var players=new HashMap<UUID,ServerPlayer>();
  for(var p:l.m_6907_())if(participant(p,r,l))players.put(Isekai.id(p),p);
  UUID finisher=null;
  if(e.getSource().m_7639_() instanceof ServerPlayer killer&&participant(killer,r,l)&&killer.f_8906_!=null){
   finisher=Isekai.id(killer);players.put(finisher,killer);weights.putIfAbsent(finisher,1d);
  }
  weights.keySet().retainAll(players.keySet());
  if(weights.isEmpty())return;
  data.m_128379_(PactWild.PAID,true);data.m_128473_(PactWild.CREDIT);
  final var credit=weights;
  int pool=pool(r,mob),floor=level(r);
  PactMobXp.shares(pool,credit,finisher).forEach((id,amount)->{
   if(amount<=0)return;
   var p=players.get(id);
   int xp=PactMobXp.award(PactTowerXpModel.discount(amount,claim(p,r)),floor,playerLevel(p),PactMobXp.participation(credit,id));
   PactWild.grantKillXp(p,xp);
  });
 }
}
