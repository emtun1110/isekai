package vn.isekai;
import static vn.isekai.PactTreeBalance.*;
import static vn.isekai.PactTreeOffenseMath.*;
final class SkillTreeOffenseMathCheck{
 static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
 static boolean same(double a,double b){return Math.abs(a-b)<.000001;}
 public static void main(String[] args){
  int[] ranks=new int[COUNT];ranks[1]=ranks[45]=ranks[51]=ranks[57]=ranks[69]=1;
  var s=new State(60,ranks,1);
  var c=critical(s,false);
  check(same(c.proc(),.0005)&&same(c.naturalScale(),1.0005),"routes increase actual probability and natural crit damage");
  check(c.force(0)&&!c.force(.0005)&&!c.force(-1)&&!c.force(Double.NaN),"exact probability boundary; malformed draws refused");
  check(riposteFactor(s)>1&&boss(s,10,100,120)>10&&boss(s,0,100,120)==0,"situational and no zero damage bypass");
  check(boss(s,39.99f,100,120)==40,"world-boss phase threshold remains intact");
  check(boss(s,41,100,120)==41,"phase crossing from ordinary damage stays unchanged");
  for(int id=1;id<COUNT;id++)ranks[id]=5;
  var full=new State(2000,ranks,3);
  for(boolean riposte:new boolean[]{false,true}){
   var cap=critical(full,riposte);
   double regular=1+cap.base();
   check(regular*cap.naturalScale()<=1.0500001&&regular*(1+.5*cap.proc())<=1.0500001,"shared expected PvE offense cap");
  }
  check(critical(full,false).proc()>0&&critical(full,false).naturalScale()>1,"late-game allocations still have room for independent crit perks");
  int[] early=new int[COUNT];early[1]=early[2]=1;
  check(same(flatBasis(new State(100,early,1),false,false),140),"exact early +1% Đòn chuẩn");
  check(spellRange(5,5)>5&&spellRange(5,100000)<=5.25&&spellRange(0,500)==0,"continuous range growth and range clamp");
  System.out.println("SKILL TREE OFFENSE MATH PASS");
 }
}
