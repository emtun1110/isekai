package vn.isekai;

import java.util.Locale;
/** Bounded, deterministic rules for the Overworld director; no world access. */
public final class PactWorldRules {
 enum Region {PLAIN,DESERT,FROST,WOOD,WET,MOUNTAIN}
 enum Kind {
  METEOR("Mưa sao",false), INVASION("Xâm lăng",true), MERCHANT("Thương nhân bí ẩn",false), PORTAL("Cổng dị giới",true);
  final String label;final boolean danger;
  Kind(String label,boolean danger){this.label=label;this.danger=danger;}
 }
 static Region region(String biome){
  String b=biome==null?"":biome.toLowerCase(Locale.ROOT);
  if(has(b,"desert","badlands","sandy","dune","mesa"))return Region.DESERT;
  if(has(b,"snow","ice","frozen","tundra","glacier"))return Region.FROST;
  if(has(b,"swamp","river","marsh","mangrove","bog"))return Region.WET;
  if(has(b,"mountain","peak","slope","alpine","highland","cliff"))return Region.MOUNTAIN;
  if(has(b,"forest","jungle","grove","taiga","wood"))return Region.WOOD;
  return Region.PLAIN;
 }
 static boolean has(String s,String... words){for(String p:words)if(s.contains(p))return true;return false;}
 static Kind choose(String biome,long dayTime,int roll){
  if(roll<0||roll>=100)throw new IllegalArgumentException("roll");
  boolean night=Math.floorMod(dayTime,24000)>=12000;
  // Actual regional weights, not an offset of a uniform roll. Every
  // region retains all kinds; daylight favors trade, night favors anomalies.
  int[] w=switch(region(biome)){
   case DESERT->night?new int[]{30,25,30,15}:new int[]{55,20,15,10};
   case FROST->night?new int[]{48,27,15,10}:new int[]{30,20,20,30};
   case WOOD->night?new int[]{30,20,35,15}:new int[]{30,40,15,15};
   case WET->night?new int[]{20,30,40,10}:new int[]{25,40,25,10};
   case MOUNTAIN->night?new int[]{35,40,15,10}:new int[]{25,20,35,20};
   default->night?new int[]{35,28,25,12}:new int[]{40,27,20,13};
  };
  Kind[] order=night?new Kind[]{Kind.METEOR,Kind.PORTAL,Kind.INVASION,Kind.MERCHANT}:new Kind[]{Kind.MERCHANT,Kind.INVASION,Kind.PORTAL,Kind.METEOR};
  int r=roll;
  for(int i=0;i<4;i++){if(r<w[i])return order[i];r-=w[i];}
  throw new AssertionError("invalid regional event weights");
 }
 static boolean safe(boolean danger,double distanceSpawn,boolean loaded,boolean claimed,boolean home,int active,int nearby,double tickMs){
  return loaded&&!claimed&&!home&&Double.isFinite(distanceSpawn)&&distanceSpawn>=(danger?300:160)
     &&active>=0&&active<2&&nearby>=0&&nearby<12&&Double.isFinite(tickMs)&&tickMs>=0&&tickMs<=50;
 }
 static int eventXp(int xp,int difficulty){
  if(xp<=0)return 0;
  if(difficulty<=0)return xp;
  int d=Math.min(5,difficulty);
  return (int)Math.min(Integer.MAX_VALUE,Math.round(xp*(1+.18*d)));
 }
 /** fish, naturally mined resources, distinct biome, collection targets;
  * fixed for each server-local calendar week. */
 static int[] weekly(long week){
  int r=Math.floorMod(week,6);
  return new int[]{8+r*2,18+r*3,3+r%3,5+r};
 }
 private PactWorldRules(){}
}
