package vn.isekai;
import java.util.*;
final class CombatBalance0326Check {
 static void check(boolean yes,String why){if(!yes)throw new AssertionError(why);}
 public static void main(String[]args){
  check(PactGearCooldown.afterChange(6000,1000,2000,15)==16000,"short to long original clock");
  check(PactGearCooldown.afterChange(16000,1000,15999,15)==16000,"repeat swap never refreshes");
  check(PactGearCooldown.afterChange(6000,1000,6000,15)==6000,"expired cast not resurrected");
  UUID a=new UUID(1,1),b=new UUID(1,2),c=new UUID(1,3),idle=new UUID(1,4);
  var w=Map.of(a,1800d,b,15d,c,3d,idle,0d);
  var result=PactWild.split(1256,w);
  check(result.get(b)>=70&&result.get(c)>=70,"meaningful contribution floor; pool "+result);
  check(result.get(a)>result.get(b)&&!result.containsKey(idle)&&result.values().stream().mapToInt(i->i).sum()==1256,"weighted conservation");
  var asc=PactWild.split(75,w);
  check(asc.get(c)>=5&&asc.get(b)>=5&&asc.values().stream().mapToInt(i->i).sum()==75,"Ascension conservation and support");
  check(PactWild.split(75,Map.of(a,1d)).get(a)==75,"solo unchanged");
  for(int n=1;n<=256;n++){var weights=new TreeMap<UUID,Double>();for(int j=0;j<n;j++)weights.put(new UUID(2,j),(double)(j+1));
   for(int pool:new int[]{1,5,75,1256,Integer.MAX_VALUE})check(PactWild.split(pool,weights).values().stream().mapToLong(i->i).sum()==pool,"conservation "+n+"/"+pool);}
  System.out.println("COMBAT BALANCE 0326 SHARE PASS");
 }
}
