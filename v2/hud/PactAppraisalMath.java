package vn.isekai;
final class PactAppraisalMath {
 // I–V unchanged. High-tier salvage should grow with scarce equipment, not
 // flatten at the old low buyback caps.
 private static final int[] SALVAGE={0,42,70,120,200,360,1080,1750,2890,4500,7000,11500,18000};
 // Units are hundredths of one xu, same as the rest of the price calculation.
 // Market stock can be bought at 55% off. Keep high-tier repurchase <=90%
 // of that cheapest possible purchase (10% loss), lower tiers at old 70%.
 // Authenticated earned loot has no cash-purchase route and gets a 75%
 // list-price ceiling. Wheel rewards use the paid/unknown ceiling because
 // old and new market rolls share the exact Bazaar origin.
 static int rarityCap(int rank,int listPrice,boolean earned){
  if(rank<1||rank>12||listPrice<0)throw new IllegalArgumentException("rarity value");
  if(rank==11)return earned?1_260_000:1_200_000;
  if(rank==12)return earned?1_995_000:1_900_000;
  return (int)Math.min(Integer.MAX_VALUE,(long)listPrice*(rank<6?45*70:earned?75*100:45*90)/100);
 }
 // Only genuine TowerKit identity + unchanged numeric reward floor, or a
 // genuine native armor rarity + origin, are allowed above market ceilings.
 // The old "Chợ đen", "Tinh lộ", missing or malformed provenance never
 // receives the earned ceiling. No item tag is rewritten by this test.
 static boolean earnedOrigin(boolean tower,String floor,boolean relic,String origin){
  return tower&&floor!=null&&floor.length()<=128&&floor.matches("[1-9][0-9]*")
      ||relic&&origin!=null&&origin.length()<=128&&(origin.matches("[1-9][0-9]*")||origin.matches("[1-9][0-9]{6}…[0-9]{8} \\([0-9]+ số\\)"));
 }
 // Only permanent drops qualify. One bounded bonus per unit before durability.
 static int earnedBase(int base,int rank,boolean earned){
  return earned&&rank>=6&&rank<=12?base+rarityValue(rank)/10:base;
 }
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
