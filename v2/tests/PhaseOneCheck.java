package vn.isekai;

import java.nio.file.*;
import java.math.BigInteger;

final class PhaseOneCheck {
 public static void main(String[] args) throws Exception {
  int floor=0, transitions=0;long priorLegacy=0;
  long[] prev=new long[5];
  for(String row:Files.readAllLines(Path.of("v2/tests/phase1-hp.csv")).subList(1,501)){
   String[] fields=row.split(",");
   floor+=5;
   var stage=new Stage(BigInteger.valueOf(floor),false,false);
   if(stage.n!=Integer.parseInt(fields[0])||!stage.boss)throw new AssertionError(floor);
   // Independently derive expected new health from the historical CSV:
   // preserve the phase rows and team ratios, remove old post-milestone
   // dips and compress the legacy curve above 100k.
   priorLegacy=Math.max(priorLegacy,Long.parseLong(fields[2]));
   long solo=priorLegacy<=100000?priorLegacy:100000+Math.round(45*Math.sqrt(priorLegacy-100000));
   int[] twice={2,3,6,9,11};
   for(int i=0;i<5;i++){
    var life=new Titan.Life(stage,i+1);
    long h=(solo*twice[i]+1)/2;
    if(life.max!=h||life.hp!=h||life.participants!=i+1)throw new AssertionError(row);
    if(life.phases!=Integer.parseInt(fields[1]))throw new AssertionError(floor);
    if(floor>5&&floor%500==5){
     if(h<prev[i])throw new AssertionError(floor);
     transitions++;
    }else if(h<prev[i])throw new AssertionError(floor);
    prev[i]=h;
    long dealt=0;
    for(int p=1;p<=life.phases;p++){
     if(life.phase!=p||life.ceiling()!=life.hp)throw new AssertionError(floor);
     life.lock=0;
     dealt+=life.take(Long.MAX_VALUE);
     if(life.take(1)!=0)throw new AssertionError("skip");
    }
    if(dealt!=h||life.hp!=0)throw new AssertionError("damage "+floor);
   }
  }
  if(floor!=2500||transitions!=20||prev[4]!=(1522954L*11+1)/2)throw new AssertionError();
  for(int p=1;p<=20;p++){
   if(p<=10&&PactEncounter.checkpoint(p,10)!=(p%2==0?p-1:p))throw new AssertionError("Tinh De");
   if(PactEncounter.checkpoint(p,20)!=new int[]{1,6,11,16}[(p-1)/5])throw new AssertionError("Origin");
  }
  System.out.println("PHASE1 PASS 2500 pools, 20 noncollapse transitions, damage conservation, phase lock");
 }
}
