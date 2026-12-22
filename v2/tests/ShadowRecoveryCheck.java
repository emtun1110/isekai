package vn.isekai;
import java.util.Arrays;
final class ShadowRecoveryCheck {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] a){
  int[] r=new int[PactTreeBalance.COUNT];
  var empty=new PactTreeBalance.State(1,r,0);
  check(empty.careerRecovery()==0,"no allocation no recovery");
  r[17]=1;
  var partial=new PactTreeBalance.State(10,r,1);
  check(partial.careerRecovery()>0&&partial.careerRecovery()<1500,"partial allocation");
  Arrays.fill(r,5);
  var full=new PactTreeBalance.State(10000,r,1);
  check(full.careerRecovery()==1500,"full tree max 15 percent");
  check(PactTreeBalance.careerCooldownTicks(2000,1500)==1700,"100s becomes 85s");
  check(PactTreeBalance.careerCooldownTicks(1000,1500)==850,"after half refund 50s becomes 42.5s");
  check(PactTreeBalance.careerCooldownTicks(140,1500)==119,"7s becomes 5.95s");
  check(PactTreeBalance.careerCooldownTicks(1,1500)==1,"round up to avoid zero cooldown");
  System.out.println("SHADOW TREE RECOVERY 15 PERCENT PASS");
 }
}
