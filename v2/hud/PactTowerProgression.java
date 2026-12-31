package vn.isekai;
import java.math.BigInteger;
import java.util.Random;

/** Fixed server-wide cumulative floor values in exact integer units. */
final class PactTowerProgression {
 record Stats(long hp,long attackQuarters,int armorTenths,int speedTenths,int last,int streak) {
  double attack(){return attackQuarters*.25;}
  double armor(){return armorTenths*.1;}
  double speedBonus(){return speedTenths*.001;}
 }
 static final Stats FIRST=new Stats(1,4,0,0,-1,0);
 static final double[] PARTY={1,1.75,2.5,3.25,4.5};
 private PactTowerProgression(){}
 static long sat(long x,long y){return x>Long.MAX_VALUE-y?Long.MAX_VALUE:x+y;}
 static Stats next(Stats s,BigInteger floor,Random random){
  int roll=random.nextInt(100),hp=roll<15?1:roll<35?2:roll<65?3:roll<85?4:5;
  long a=s.attackQuarters;int armor=s.armorTenths,speed=s.speedTenths,last=s.last,streak=s.streak;
  if(floor.mod(BigInteger.TEN).signum()==0){
   boolean[] eligible={true,armor<300,speed<500};int choices=1+(eligible[1]?1:0)+(eligible[2]?1:0);
   double[] weight=new double[3];for(int i=0;i<3;i++)if(eligible[i])weight[i]=100.0/choices;
   if(last>=0&&eligible[last]&&choices>1){
    double shift=Math.min(weight[last],5.0*streak);
    weight[last]-=shift;for(int i=0;i<3;i++)if(i!=last&&eligible[i])weight[i]+=shift/(choices-1);
   }
   double ticket=random.nextDouble()*100;int pick=0;
   for(int i=0;i<3;i++)if(weight[i]>0){pick=i;if(ticket<weight[i])break;ticket-=weight[i];}
   if(pick==0){int r=random.nextInt(200);a=sat(a,r<45?1:r<90?2:r<135?3:r<180?4:8);}
   if(pick==1){int r=random.nextInt(100);armor=Math.min(300,armor+(r<30?1:r<55?2:r<75?3:r<90?4:5));}
   if(pick==2)speed=Math.min(500,speed+1+random.nextInt(5));
   streak=pick==last?Math.min(100,streak+1):1;last=pick;
  }
  return new Stats(sat(s.hp,hp),a,armor,speed,last,streak);
 }
 static double memberStrength(int players,int soloCount,int actualCount){
  if(players<1||players>5||soloCount<1||actualCount<1)throw new IllegalArgumentException();
  return PARTY[players-1]*soloCount/actualCount;
 }
 static double targetHp(Stats s,double member,boolean elite){return s.hp*member*(elite?2:1);}
 static double targetAttack(Stats s,boolean elite){return s.attack()*(elite?1.3:1);}
 static double targetArmor(Stats s,boolean elite){return Math.min(30,s.armor()+(elite?2:0));}
 static double damageCredit(double remaining,double damage){return Double.isFinite(damage)&&damage>0?Math.min(remaining,damage):0;}
 static float proxy(double remaining,double total,float nativeMax){
  return remaining<=0?0:(float)Math.max(.01,Math.min(nativeMax,nativeMax*(remaining/total)));
 }
}
