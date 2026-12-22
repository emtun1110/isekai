package vn.isekai;
/** Shared per-client, per-game-tick budget; reserves capacity for Ảnh Bộ. */
final class PactClientFxBudget {
 private static Object world;
 private static long tick;
 private static int total,generic;
 private PactClientFxBudget(){}
 static synchronized boolean claim(Object level,long age,boolean shadow){
  if(level!=world||age!=tick){world=level;tick=age;total=generic=0;}
  if(total>=240||!shadow&&generic>=144)return false;
  total++;if(!shadow)generic++;return true;
 }
}
