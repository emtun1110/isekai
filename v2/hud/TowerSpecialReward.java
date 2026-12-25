package vn.isekai;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
/** At most one earned special chest per first-cleared floor; lower grades than boss rewards. */
final class TowerSpecialReward {
 static boolean eligible(boolean training,boolean contributed,boolean chosen,boolean first){return !training&&contributed&&chosen&&first;}
 static String source(BigInteger floor){
  if(floor.signum()<1)throw new IllegalArgumentException("floor");
  String depth=floor.toString();
  return "tower:special:"+(depth.length()<=200?depth:UUID.nameUUIDFromBytes(depth.getBytes(StandardCharsets.UTF_8)));
 }
 static String key(int floor){return floor>=2500?"grade_iii":floor>=500?"grade_ii":"grade_i";}
}
