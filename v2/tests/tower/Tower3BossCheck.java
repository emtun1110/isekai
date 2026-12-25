package vn.isekai;
import java.math.BigInteger;
import java.util.*;
public final class Tower3BossCheck {
 static void req(boolean yes,String m){if(!yes)throw new AssertionError(m);}
 public static void main(String[]a){
  req(PactBossScale.solo(2500)<3_000_000,"no billion health grind");
  int prior=0;var nativeKinds=new HashSet<String>();var roles=new HashSet<TowerCombatRoles.Role>();
  for(int f=5;f<=50000;f+=5){int hp=PactBossScale.solo(f);req(hp>=prior&&hp<=3_000_000,"bounded monotonic "+f+":"+hp);prior=hp;
   BigInteger n=BigInteger.valueOf(f);String kind=PactMutants.bossSpecies(n);
   if(kind!=null){req(f%25!=0&&f%5==0,"native never overrides chapter milestone");nativeKinds.add(kind);req(PactTowerVariety.forecast(n).contains(PactMutants.bossName(kind)),"authoritative native forecast");}
   for(int slot=0;slot<8;slot++)roles.add(TowerCombatRoles.pick(n,2,slot,slot==0));
  }
  req(nativeKinds.size()==4&&roles.size()==7,"all native families and tactical roles");
  req(PactBossScale.endless(Integer.MAX_VALUE)<=3_000_000,"extreme bounded");
  req(PactBossScale.total(2505,5,114)<30_000_000L,"5 party bounded");
  var origin=BigInteger.TEN.pow(90);var huge=origin.subtract(origin.mod(BigInteger.valueOf(70))).add(BigInteger.valueOf(15));while(huge.mod(BigInteger.valueOf(25)).signum()==0)huge=huge.add(BigInteger.valueOf(70));req(PactMutants.bossSpecies(huge)!=null,"biginteger native selection");
  int old=PactBossScale.solo(2500),newHp=PactBossScale.solo(2505);
  req(newHp>=old&&(double)newHp/old<1.01,"continuity 2500 -> 2505");
  System.out.println("TOWER3 BOSS HP PASS old="+old+" new="+newHp+" extreme="+PactBossScale.endless(Integer.MAX_VALUE)+" nativeKinds="+nativeKinds+" roles="+roles);
 }
}
