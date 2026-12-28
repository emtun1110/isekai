package vn.isekai;
import java.util.*;
public final class PactWorldRulesCheck {
 static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] args){
  var types=new HashSet<PactWorldRules.Kind>();
  for(String biome:List.of("minecraft:plains","minecraft:desert","minecraft:snowy_plains","minecraft:forest","terralith:alpine_grove","minecraft:swamp"))
   for(int time:new int[]{1000,13000})for(int roll=0;roll<100;roll++)types.add(PactWorldRules.choose(biome,time,roll));
  int desertMerchants=0,forestMerchants=0;
  for(int roll=0;roll<100;roll++){
   if(PactWorldRules.choose("minecraft:desert",1000,roll)==PactWorldRules.Kind.MERCHANT)desertMerchants++;
   if(PactWorldRules.choose("minecraft:forest",1000,roll)==PactWorldRules.Kind.MERCHANT)forestMerchants++;
  }
  check(desertMerchants>forestMerchants,"desert trade differs from forest, not just shifted random roll");
  check(types.size()==4,"four real event kinds available across biome/time");
  check(PactWorldRules.choose("minecraft:desert",1000,0)!=PactWorldRules.choose("minecraft:desert",13000,0),"time variation");
  check(PactWorldRules.region("minecraft:desert")!=PactWorldRules.region("minecraft:snowy_plains"),"distinct regional biome");
  check(PactWorldRules.safe(true,350,true,false,false,0,0,20),"safe event eligible");
  check(!PactWorldRules.safe(true,299,true,false,false,0,0,20),"spawn sanctuary");
  check(!PactWorldRules.safe(true,350,true,true,false,0,0,20),"claim");
  check(!PactWorldRules.safe(true,350,true,false,true,0,0,20),"home");
  check(!PactWorldRules.safe(true,350,false,false,false,0,0,20),"unloaded");
  check(!PactWorldRules.safe(true,350,true,false,false,2,0,20),"global two active bound");
  check(!PactWorldRules.safe(true,350,true,false,false,0,12,20),"crowd cap");
  check(!PactWorldRules.safe(true,350,true,false,false,0,0,65),"tick backpressure");
  int previous=100;
  for(int i=1;i<=5;i++){int next=PactWorldRules.eventXp(100,i);check(next>previous,"difficulty XP monotonic");previous=next;}
  check(PactWorldRules.eventXp(Integer.MAX_VALUE,5)==Integer.MAX_VALUE,"saturated not overflow");
  check(PactWorldRules.eventXp(100,0)==100,"normal XP unchanged");
  check(PactWorldRules.weekly(100).length==4,"four chill objectives");
  check(!Arrays.equals(PactWorldRules.weekly(100),PactWorldRules.weekly(101)),"rotate each week");
  check(Arrays.equals(PactWorldRules.weekly(100),PactWorldRules.weekly(100)),"stable on restart");
  System.out.println("WORLD RULES PASS");
 }
}
