package vn.isekai;
/** Shared per-client, per-game-tick budget; reserves capacity for Ảnh Bộ. */
final class PactClientFxBudget {
 private static Object world;
 private static long tick;
 private static int total,generic,boss;
 private PactClientFxBudget(){}
 // A small independent warning reservation: other cosmetics cannot hide a fatal zone.
 static synchronized boolean claimBoss(Object level,long age){
  reset(level,age);
  if(boss>=40)return false;boss++;return true;
 }
 private static void reset(Object level,long age){
  if(level!=world||age!=tick){world=level;tick=age;total=generic=boss=0;}
 }
 // Read-only view of the current shared cosmetic budget used for fair distribution.
 static synchronized int availableGeneric(Object level,long age){reset(level,age);return Math.max(0,Math.min(240-total,144-generic));}
 static synchronized boolean claim(Object level,long age,boolean shadow){
  reset(level,age);
  if(total>=240||!shadow&&generic>=144)return false;
  total++;if(!shadow)generic++;return true;
 }
}
