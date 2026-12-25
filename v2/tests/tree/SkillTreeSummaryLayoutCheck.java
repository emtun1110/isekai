package vn.isekai;
import java.math.BigInteger;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import static vn.isekai.PactTreeBalance.Stat.*;
final class SkillTreeSummaryLayoutCheck {
 static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
 static PactTreeReply reply(int[] ranks,Set<PactTreeBalance.Stat> enabled){
  return new PactTreeReply(new PactTreeBalance.State(5000,ranks,17),BigInteger.ZERO,0,0,"",enabled,Set.of());
 }
 static double value(PactTreeReply r,PactTreeBalance.Stat stat){
  return PactTreeSummary.rows(r).stream().filter(x->x.stat()==stat).findFirst().orElseThrow().percent();
 }
 static void equal(double a,double b,String msg){check(Math.abs(a-b)<1e-4,msg+" "+a+" vs "+b);}
 public static void main(String[] args){
  for(int w:new int[]{160,280,500,900})for(int h:new int[]{120,220,450}){
   var v=new PactTreeMap.View(6,20,w,h);v.focus(-1);
   for(int id:new int[]{0,1,9,17,25}){
    var q=v.position(id);check(v.inside(q.x(),q.y())&&v.hit(q.x(),q.y())==id,"overview hit "+id);
   }
   for(int b=0;b<4;b++){
    v.focus(b);var positions=new HashSet<PactTreeMap.Point>();
    for(int id=0;id<PactTreeBalance.COUNT;id++)if(id==0||PactTreeBalance.branch(id)==b){
     var q=v.position(id);
     check(positions.add(q)&&v.inside(q.x(),q.y())&&v.hit(q.x(),q.y())==id,"focus hit "+id);
    }
    check(positions.size()==101,"all 100 branch nodes and root visible");
    var focus=v.position(33+42*b);v.zoomAt(focus.x(),focus.y(),1.3);
    check(v.position(33+42*b).distance(focus)<1e-6,"focused zoom retains pointer");
   }
  }
  var icons=new HashSet<PactTreeScreen.Icon>();
  for(var stat:PactTreeBalance.Stat.values())check(icons.add(PactTreeScreen.icon(stat)),"distinct icon per stat: "+stat);
  var enabled=EnumSet.allOf(PactTreeBalance.Stat.class);
  int[] ranks=new int[PactTreeBalance.COUNT];var empty=reply(ranks,enabled);
  check(PactTreeSummary.rows(empty).size()==28,"all actual stats including zeros");
  for(var row:PactTreeSummary.rows(empty))equal(row.percent(),0,"zero rank "+row.stat());
  java.util.Arrays.fill(ranks,5);
  var full=reply(ranks,enabled);var state=full.state();
  equal(value(full,DAMAGE),PactTreeOffenseMath.flatBasis(state,false,false)/100,"actual capped melee");
  equal(value(full,RANGED_DAMAGE),PactTreeOffenseMath.flatBasis(state,true,false)/100,"actual ranged");
  equal(value(full,MAX_HEALTH),PactTreeRemainingMath.hp(state)*100,"actual conditional HP");
  equal(value(full,RECOVERY),-state.careerRecovery()/100.0,"exact career cooldown");
  equal(value(full,GUARD),PactTreeImpact.incoming(state,100,PactTreeImpact.Kind.MELEE)-100,"actual guard");
  for(var row:PactTreeSummary.rows(full))check(Double.isFinite(row.percent())&&!row.qualification().isBlank(),"complete contribution and qualification: "+row.stat());
  equal(value(full,RIPOSTE_DAMAGE),(PactTreeOffenseMath.riposteFactor(state)-1)*100,"route competition preserved");
  enabled.remove(MAX_HEALTH);equal(value(reply(ranks,enabled),MAX_HEALTH),0,"server-disabled ranks excluded");
  System.out.println("SKILL TREE ALIGNED LAYOUT & ALL 28 STATS PASS");
 }
}
