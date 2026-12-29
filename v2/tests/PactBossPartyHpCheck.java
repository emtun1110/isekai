package vn.isekai;
public final class PactBossPartyHpCheck {
 static void need(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
  for(int floor:new int[]{5,25,100,500,1000,1500,2500,2505,100000000}){
   int base=PactBossScale.solo(floor);need(base>0,"solo > 0");
   for(int difficulty:new int[]{100,108,114})for(int n=1;n<=5;n++){
    int[] quarters={4,7,10,13,18};
    long want=((long)base*quarters[n-1]*difficulty+200)/400;
    long actual=PactBossScale.total(floor,n,difficulty);
    need(want==actual,"floor="+floor+" party="+n+" difficulty="+difficulty+" got="+actual+" expected="+want);
   }
  }
  int base=PactBossScale.solo(100);
  System.out.println("BOSS PARTY MODEL PASS floor100 solo="+base+" party5="+PactBossScale.total(100,5,100));
 }
}
