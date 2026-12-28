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
  int r=(roll+region(biome).ordinal()*7)%100;
  if(night)return r<35?Kind.METEOR:r<63?Kind.PORTAL:r<88?Kind.INVASION:Kind.MERCHANT;
  return r<40?Kind.MERCHANT:r<67?Kind.INVASION:r<87?Kind.PORTAL:Kind.METEOR;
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
