package vn.isekai;
final class PactAppraisalMath {
 private static final int[] SALVAGE={0,42,70,120,200,360,590,980,1650,2800,4500,7600,12500};
 static int rarityValue(int rank){return SALVAGE[Math.max(0,Math.min(12,rank))];}
 static int price(String key,int base,int rarity,int quality,int enchant,int condition,int cap100,int count){
  if(count<1||count>64)return 0;
  return (int)((long)unitCents(key,base,rarity,quality,enchant,condition,cap100,false)*count/100);
 }
 static int unitCents(String key,int base,int rarity,int quality,int enchant,int condition,int cap100,boolean maxRoll){
  long premium=Math.max(0L,(long)base)+rarityValue(rarity)+Math.min(180,Math.max(0,quality))+Math.min(60,Math.max(0,enchant)*3L);
  int roll=maxRoll?105:95+Math.floorMod(key.hashCode(),11);
  long cents=premium*roll*Math.max(15,Math.min(100,condition))/100;
  return (int)Math.min(Math.max(0,cap100),cents);
 }
 // Daily buy cost is strictly above this threshold. Retain sub-coin precision
 // until applying the 5% margin; combining/splitting stacks cannot create profit.
 static int dailyResaleGuard(int legacy,int unitCents,int count){
  if(legacy<0||unitCents<0||count<1||count>64)throw new IllegalArgumentException("Daily resale value");
  return (int)Math.max(legacy,Math.min(Integer.MAX_VALUE,(long)unitCents*count*105/10000));
 }
}
