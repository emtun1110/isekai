package vn.isekai;
import java.math.BigInteger;
public final class TowerProgressionCheck{
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] args){
  // First assert known exact new XP formula against released binary.
  int normal=PactTowerXpModel.pool(6,2.5,100,7,1,false,false,false,false);
  need(normal==1500,"floor100 normal XP should be 1500, was "+normal);
  need(PactTowerXpModel.pool(0,0,100,99,99,true,true,true,true)==15000,"boss x10, role only");
  need(PactTowerXpModel.pool(0,0,100,1,99,false,true,true,true)==4500,"elite x3, role only");
  need(PactTowerXpModel.pool(0,0,1,1,1,false,false,false,false)==110,"floor1");
  for(int i=2,prev=110;i<100000;i++){int x=PactTowerXpModel.pool(0,0,i,1,1,false,false,false,false);need(x>prev,"XP monotonic "+i);prev=x;}
  var random=new java.util.Random(7103);
  var last=PactTowerProgression.FIRST;int[] hops=new int[6];int upgrades=0;
  need(last.hp()==1&&last.attack()==1&&last.armor()==0&&last.speedBonus()==0,"floor1");
  for(int i=2;i<=100000;i++){
   var next=PactTowerProgression.next(last,BigInteger.valueOf(i),random);int hop=(int)(next.hp()-last.hp());
   need(hop>=1&&hop<=5,"HP increment");hops[hop]++;
   need(next.attack()>=last.attack()&&next.armor()>=last.armor()&&next.speedBonus()>=last.speedBonus(),"monotonic stats");
   need(next.armorTenths()<=300&&next.speedTenths()<=500,"caps");
   int changed=(next.attackQuarters()!=last.attackQuarters()?1:0)+(next.armorTenths()!=last.armorTenths()?1:0)+(next.speedTenths()!=last.speedTenths()?1:0);
   need(changed==(i%10==0?1:0),"exactly one stat every ten floors");
   if(changed>0)upgrades++;
   last=next;
  }
  int[] expected={0,15,20,30,20,15};
  for(int i=1;i<=5;i++)need(Math.abs(hops[i]/99999.0-expected[i]/100.0)<.005,"HP probability "+i);
  need(last.armorTenths()==300&&last.speedTenths()==500,"capped branches reached");
  for(int p=1;p<=5;p++)for(int solo=2;solo<=8;solo++){
   int actual=Math.min(8,solo+p-1);double member=PactTowerProgression.memberStrength(p,solo,actual);
   need(Math.abs(member*actual/solo-PactTowerProgression.PARTY[p-1])<1e-9,"aggregate party multiplier");
   need(PactTowerProgression.targetHp(last,member,true)==2*PactTowerProgression.targetHp(last,member,false),"elite HP");
   need(PactTowerProgression.targetAttack(last,true)==1.3*PactTowerProgression.targetAttack(last,false),"elite attack");
  }
  need(PactTowerProgression.proxy(5000,10000,1024)==512&&PactTowerProgression.damageCredit(80,200)==80,"logical proxy/damage");
  System.out.println("TOWER XP 051 MODEL PASS upgrades="+upgrades+" HP roll="+java.util.Arrays.toString(hops));
 }
}
