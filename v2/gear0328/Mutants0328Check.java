package vn.isekai;
import java.math.BigInteger;
import java.util.*;
public class Mutants0328Check {
 public static void main(String[] args) {
  Set<String> all=new HashSet<>();int accepted=0;
  for(int f=1;f<=1000;f++)for(int phase=1;phase<=6;phase++){
   String s=PactMutants.pick(BigInteger.valueOf(f),phase);
   if(f<100&&s!=null)throw new AssertionError("beginner tower");
   if(s!=null){accepted++;all.add(s);}
  }
  if(all.size()!=4||accepted<1000||accepted>1600)throw new AssertionError(all+" "+accepted);
  var high=BigInteger.TEN.pow(100).add(BigInteger.valueOf(105));
  for(int p=0;p<4;p++)PactMutants.pick(high,p);
  System.out.println("MUTANTS 0328 SELECTION PASS "+all+" candidates="+accepted);
 }
}
