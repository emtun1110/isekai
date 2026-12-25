package vn.isekai;
import java.math.BigInteger;
final class TowerSpecialRewardCheck {
 static void req(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  for(int n=0;n<16;n++)req(TowerSpecialReward.eligible((n&1)!=0,(n&2)!=0,(n&4)!=0,(n&8)!=0)==(n==14));
  req(TowerSpecialReward.key(499).equals("grade_i")&&TowerSpecialReward.key(500).equals("grade_ii")&&TowerSpecialReward.key(2500).equals("grade_iii")&&TowerSpecialReward.key(Integer.MAX_VALUE).equals("grade_iii"));
  var huge=BigInteger.TEN.pow(2047);req(TowerSpecialReward.source(huge).length()<240&&!TowerSpecialReward.source(huge).equals(TowerSpecialReward.source(huge.add(BigInteger.ONE))));
  System.out.println("TOWER SPECIAL REWARD MATH PASS");
 }
}
