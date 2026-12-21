package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import static vn.isekai.PactTreeBalance.Stat.CAST_SPEED;

/** Only the existing, stationary 20-tick charge of three solo damage ultimates. */
final class PactTreeCharge {
 private static final int WHOLE_TICK=10_000, NORMAL_TICKS=20;
 private static final class Charge {
  final PactFlow.Charge vanilla;
  final int job;
  final List<Mob> mobs;
  Charge(PactFlow.Charge c,int j,List<Mob> targets){vanilla=c;job=j;mobs=List.copyOf(targets);}
 }
 private static final class Player {
  final int revision;
  int credit;
  Charge charge;
  Player(int rev){revision=rev;}
 }
 private static final Map<ServerPlayer,Player> peers=new WeakHashMap<>();
 private static final Set<ServerPlayer> active=Collections.newSetFromMap(new WeakHashMap<>());
 private static boolean eligible(ServerPlayer p,int b,List<Mob> mobs){
  return (b==3||b==4||b==7)&&PactTreeTechnique.eligible(p,b,false,mobs);
 }
 static void begin(ServerPlayer p,int job,List<Mob> mobs){
  var vanilla=PactFlow.charging.get(Star.id(p));if(vanilla==null||!eligible(p,job,mobs))return;
  var ledger=PactTreeServer.allocation(p);if(ledger==null||ledger.basis(CAST_SPEED,route->route==153)<=0)return;
  var s=peers.get(p);
  if(s==null||s.revision!=ledger.revision()){s=new Player(ledger.revision());peers.put(p,s);}
  s.charge=new Charge(vanilla,job,mobs);
  active.add(p);
 }
 /** Return false if anything has changed: the stock update then owns cancellation/release. */
 private static boolean same(ServerPlayer p,Player s,Charge c,int job,List<Mob> mobs){
  if(job!=c.job||!eligible(p,job,mobs)||!c.mobs.equals(mobs))return false;
  var ledger=PactTreeServer.allocation(p);return ledger!=null&&ledger.revision()==s.revision;
 }
 static boolean matchingRelease(ServerPlayer p,int job,List<Mob> mobs){
  var s=peers.get(p);return s!=null&&s.charge!=null&&same(p,s,s.charge,job,mobs);
 }
 static void landed(ServerPlayer p,boolean matched,boolean damage){
  var s=peers.get(p);if(s==null)return;
  s.charge=null;active.remove(p);
  if(!matched||!damage)return;
  var ledger=PactTreeServer.allocation(p);
  if(ledger!=null&&ledger.revision()==s.revision)
   s.credit=Math.min(2*WHOLE_TICK-1,s.credit+(int)Math.round(NORMAL_TICKS*PactTreeTechniqueMath.rate(ledger.basis(CAST_SPEED,route->route==153))));
 }
 static void pulse(){
  if(active.isEmpty())return;
  for(var p:new ArrayList<>(active)){
   if(p==null)continue;
   var s=peers.get(p);var c=s==null?null:s.charge;var u=Star.id(p);
   if(c==null||PactFlow.charging.get(u)!=c.vanilla){active.remove(p);if(s!=null)s.charge=null;continue;}
   if(s.credit<WHOLE_TICK||Star.tick-c.vanilla.start()!=NORMAL_TICKS-1)continue;
   if(!Star.free(p)||Pact.job(p)!=c.job||p.m_284548_()!=c.vanilla.level()||
      Pact.runs.get(u)!=c.vanilla.room()||Pact.games.containsKey(u)||p.m_20182_().m_82554_(c.vanilla.origin())>4||
      p.m_5803_()||PactJobCombat.cooldown(p,4)>0||Pact.lv(p)<100||Pact.n(p,"base")==0)continue;
   var kit=PactJobCombat.kit(p);if(kit==null||!PactJobCombat.active(p,4)||
       Pact.n(p,"mana")<kit.skills().get(4).stats(PactJobCombat.rank(p,4)).mana())continue;
   var mobs=PactJobCombat.targets(p,kit.skills().get(4));
   if(!same(p,s,c,c.job,mobs))continue;
   // Exact same targets and same server tick. Remove the actual vanilla charge once, then call normal release.
   if(PactFlow.charging.remove(u,c.vanilla)){s.credit-=WHOLE_TICK;Pact.cast(p,15,true);}
  }
 }
}
