package vn.isekai;
import java.util.HashSet;
final class SkillTreeWideCheck{
 static void check(boolean x,String why){if(!x)throw new AssertionError(why);}
 public static void main(String[]a){
  int n=PactTreeBalance.COUNT;
  check(n==401,"400 upgrades plus a separate root");
  int[] branches=new int[4];var names=new HashSet<String>();
  var s=new PactTreeBalance.State(5000,new int[n],0);
  for(int id=1;id<n;id++){
   var p=PactTreeBalance.node(id);branches[PactTreeBalance.branch(id)]++;
   check(p.parent()>=0&&p.parent()<id,"acyclic prerequisite "+id);
   var prerequisites=PactTreeBalance.prerequisites(id);
   check(prerequisites.length>=1&&prerequisites.length<=3,"one, two or three parents");
   if(prerequisites.length>1)for(int missing:prerequisites){
    int[] ranks=s.ranks();ranks[missing]=0;
    var incomplete=new PactTreeBalance.State(5000,ranks,s.revision());
    check(!incomplete.can(id)&&incomplete.buy(id,s.revision())==incomplete,"all exact parents required, no charge");
   }
   check(names.add(p.name()),"unique node title");
   check(s.can(id),"every node reachable in topological order "+id);
   s=s.buy(id,s.revision());
  }
  for(int b:branches)check(b==100,"100 upgrades per branch");
  for(int b=0;b<4;b++){
   var stats=new HashSet<PactTreeBalance.Stat>();
   for(int id=1;id<n;id++)if(PactTreeBalance.branch(id)==b&&PactTreeBalance.node(id).stat()!=PactTreeBalance.Stat.MAP_PRESET)stats.add(PactTreeBalance.node(id).stat());
   check(stats.size()==7,"a branch must not be one stat repeated: "+b+" "+stats);
  }
  for(var stat:PactTreeBalance.Stat.values()){
   double base=s.basis(stat), all=s.basis(stat,k->true);
   check(all>=base&&all-base<=90&&all<600,"conditional paths do not stack past threshold");
  }
  for(var stat:new PactTreeBalance.Stat[]{PactTreeBalance.Stat.CRIT_CHANCE,PactTreeBalance.Stat.CRIT_DAMAGE,PactTreeBalance.Stat.ATTACK_SPEED})
   check(s.basis(stat,k->true)>0&&s.basis(stat,k->true)<90,"separate and bounded attack specializations");
  // A broad offensive envelope. At the full existing crit baseline, factor the extra
  // chance and extra payoff conservatively, before existing attack-speed caps.
  java.util.function.IntPredicate eligible = k -> true;
  double chance=s.basis(PactTreeBalance.Stat.CRIT_CHANCE,eligible)/10_000;
  double payoff=s.basis(PactTreeBalance.Stat.CRIT_DAMAGE,eligible)/10_000;
  double speed=s.basis(PactTreeBalance.Stat.ATTACK_SPEED,eligible)/10_000;
  double power=s.damageBasis(eligible)/10_000;
  check(s.damageBasis(eligible)-s.basis(PactTreeBalance.Stat.DAMAGE)<90,"damage kinds share one situational budget");
  check(s.guardBasis(eligible)-s.basis(PactTreeBalance.Stat.GUARD)<90,"mitigation kinds share one situational budget");
  check((1+power)*(1+speed)*(1+chance+payoff)<1.09,"stacked DPS has narrow envelope");
  check(PactTreeBalance.node(2).effect()==100,"existing Đòn chuẩn remains 1%");
  for(int id:new int[]{202,204,250})check(PactTreeBalance.prerequisites(id).length>=2,"woven routes");
  check(PactTreeBalance.prerequisites(250).length==3,"confluence uses exactly three nodes");
  check(PactTreeBalance.routeName(33).contains("Cận chiến"),"visible themed subpaths");
  var map=new PactTreeMap.View(10,30,840,530);
  for(int i=0;i<n;i++){var p=map.position(i);check(map.inside(p.x(),p.y()),"all nodes show on overview");}
  System.out.println("SKILL TREE 400 NODES PASS");
 }
}
