package vn.isekai;
final class SkillTreeCadenceCheck {
 static void require(boolean ok,String m){if(!ok)throw new AssertionError(m);}
 public static void main(String[]a){
  var c=new PactTreeCadenceMath();
  double fee=PactTreeCadenceMath.repair(.92);
  require(fee>0&&fee<.15,"near-ready weapon swing has an actual missing multiplier");
  require(PactTreeCadenceMath.repair(.50)==0&&PactTreeCadenceMath.repair(1)==0,"no rapid spam or bonus to a full hit");
  require(c.offer(.92)==0,"no free first swing");
  for(int i=0;i<17;i++)c.earn(87);
  double repaired=c.offer(.92);
  require(Math.abs(repaired-fee)<1e-10&&c.offer(.92)==0,"one early full-charge swing from earned bank");
  double paid=0;
  for(int i=0;i<1000;i++){c.earn(87);paid+=c.offer(.92);}
  require(paid<8.72,"average multiplier budget");
  c.clear();require(c.offer(.96)==0,"weapon or target context change discards credit");
  System.out.println("SKILL TREE PVE CADENCE PASS");
 }
}
