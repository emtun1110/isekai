package vn.isekai;
import java.math.BigInteger;
public final class TowerProgressionCheck{
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 static final class Roll extends java.util.Random{
  final double branch;final int value;int calls;
  Roll(double branch,int value){this.branch=branch;this.value=value;}
  @Override public double nextDouble(){return branch;}
  @Override public int nextInt(int bound){return calls++==0?0:value%bound;}
 }
 static PactTowerProgression.Stats expected(PactTowerProgression.Stats prev,double branch,int value){
  return PactTowerProgression.next(prev,BigInteger.TEN,new Roll(branch,value));
 }
 public static void main(String[] args){
  // First assert known exact new XP formula against released binary.
  int normal=PactTowerXpModel.pool(6,2.5,100,7,1,false,false,false,false);
  need(normal==1500,"floor100 normal XP should be 1500, was "+normal);
  need(PactTowerXpModel.pool(0,0,100,99,99,true,true,true,true)==15000,"boss x10, role only");
  need(PactTowerXpModel.pool(0,0,100,1,99,false,true,true,true)==4500,"elite x3, role only");
  need(PactTowerXpModel.pool(0,0,1,1,1,false,false,false,false)==110,"floor1");
  for(int i=2,prev=110;i<100000;i++){int x=PactTowerXpModel.pool(0,0,i,1,1,false,false,false,false);need(x>prev,"XP monotonic "+i);prev=x;}
  var first=PactTowerProgression.FIRST;
  for(int[] pair:new int[][]{{0,1},{44,1},{45,2},{89,2},{90,3},{134,3},{135,4},{179,4},{180,8},{199,8}})
   need(expected(first,.01,pair[0]).attackQuarters()==4+pair[1],"exact attack roll "+pair[0]);
  for(int[] pair:new int[][]{{0,1},{29,1},{30,2},{54,2},{55,3},{74,3},{75,4},{89,4},{90,5},{99,5}})
   need(expected(first,.5,pair[0]).armorTenths()==pair[1],"exact armor roll "+pair[0]);
  for(int value=0;value<5;value++)need(expected(first,.99,value).speedTenths()==value+1,"speed discrete increments");
  var streak=new PactTowerProgression.Stats(1,4,0,0,0,2);
  need(expected(streak,.23,0).last()==0&&expected(streak,.24,0).last()==1,"two repeats remove 10 percentage points");
  need(expected(streak,.24,0).streak()==1,"switch resets streak");
  var capped=new PactTowerProgression.Stats(1,4,300,500,0,100);
  need(expected(capped,.99,0).last()==0&&expected(capped,.99,0).attackQuarters()==5,"exclude capped stats");
  var near=new PactTowerProgression.Stats(1,4,299,499,-1,0);
  need(expected(near,.5,99).armorTenths()==300&&expected(near,.99,4).speedTenths()==500,"cap overshoot clamped");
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
   double weighted=PactTowerProgression.memberStrength(p,solo+1,actual+1);
   need(Math.abs(weighted*(actual+1)/(solo+1)-PactTowerProgression.PARTY[p-1])<1e-9,"elite weighted aggregate");
   need(PactTowerProgression.targetHp(last,member,true)==2*PactTowerProgression.targetHp(last,member,false),"elite HP");
   need(PactTowerProgression.targetAttack(last,true)==1.3*PactTowerProgression.targetAttack(last,false),"elite attack");
  }
  need(PactTowerProgression.proxy(5000,10000,1024)==512&&PactTowerProgression.damageCredit(80,200)==80,"logical proxy/damage");
  System.out.println("TOWER XP 051 MODEL PASS upgrades="+upgrades+" HP roll="+java.util.Arrays.toString(hops));
 }
}
