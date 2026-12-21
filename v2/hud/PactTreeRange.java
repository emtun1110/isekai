package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import static vn.isekai.PactTreeBalance.*;

/** Only the geometric fringe of verified solo Pact damage casts changes. */
final class PactTreeRange {
 static List<Mob> targets(ServerPlayer p,int range,int branch,boolean ultimate){
  return targets(p,range,branch,ultimate,false);
 }
 static List<Mob> targets(ServerPlayer p,int range,int branch,boolean ultimate,boolean spherical){
  var allStock=Pact.targets(p,range);
  var existing=spherical?allStock.stream().filter(m->p.m_20280_(m)<=range*range).toList():allStock;
  if(ultimate||!(branch==0||branch==3||branch==4||branch==7)||existing.size()>=8||
    !PactTreeEffects.overworldPve(p)||!Pact.team(p,false).isEmpty()||existing.stream().anyMatch(m->!PactTreeEffects.ordinary(m)))return existing;
  var ledger=PactTreeServer.allocation(p);
  if(ledger==null)return existing;
  var bonus=PactTreeOffenseMath.spellRange(range,ledger.basis(Stat.SPELL_RANGE,id->id==123));
  if(!(bonus>range))return existing;
  // Keep vanilla lane/LOS filters and each already selected mob's priority.
  // Newly reachable targets are appended in distance order, never replacing a
  // nearer primary target or bypassing the original per-cast target count.
  var fringe=p.m_284548_().m_6443_(Mob.class,p.m_20191_().m_82400_(bonus),m->m.m_6084_()&&
    !existing.contains(m)&&PactTreeEffects.ordinary(m)&&p.m_142582_(m)&&(!spherical||p.m_20280_(m)<=bonus*bonus));
  if(fringe.isEmpty())return existing;
  var all=new ArrayList<>(existing);
  fringe.stream().sorted(Comparator.comparingDouble(p::m_20280_)).limit(8-existing.size()).forEach(all::add);
  return all;
 }
}
