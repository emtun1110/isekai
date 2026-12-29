package vn.isekai;
import java.math.BigInteger;
/** Read actual boss Life pool, including fallback, all difficulties and 5 party sizes. */
final class PactBossPartyHpForgeCheck {
 static void verify(){
  int[] quarters={4,7,10,13,18};
  int tests=0;
  for(int floor:new int[]{5,25,100,101,500,1000,2500,2505}){
   for(int mode=0;mode<3;mode++){
    var s=new Stage(BigInteger.valueOf(floor),mode!=0,mode==2);
    int difficulty=s.risk?114:s.red?108:100,solo=Titan.solo(s);
    for(int n=1;n<=5;n++){
     long expected=((long)solo*quarters[n-1]*difficulty+200)/400;
     var life=new Titan.Life(s,n);
     if(Titan.pool(s,n)!=expected||life.max!=expected||life.hp!=expected||Titan.total(s,n)!=(int)Math.min(Integer.MAX_VALUE,expected))
      throw new AssertionError("boss HP floor="+floor+" party="+n+" difficulty="+difficulty+" hp="+life.max+" expected="+expected);
     tests++;
    }
   }
  }
  var s=new Stage(BigInteger.valueOf(100),false,false);
  String result="";
  for(int n=1;n<=5;n++)result+=(n==1?"":",")+Titan.pool(s,n);
  System.out.println("BOSS PARTY NATIVE PASS cases="+tests+" floor100="+result);
 }
}
