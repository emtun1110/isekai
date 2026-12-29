package vn.isekai;
/** Side-effect-free overworld balance, independent from Champions and tower stats. */
public final class PactWildBalance {
 private static final double[] HP={1,1.2,1.4,1.65,1.9,2.2};
 private static final double[] DAMAGE={1,1.10,1.20,1.30,1.42,1.55};
 private static final double[] ARMOR={0,1,2,3,4,5};
 private PactWildBalance(){}
 static int level(int reference,double distance,int roll){
  if(roll<0||roll>=100000)throw new IllegalArgumentException("roll");
  int floor=distance<256?1:distance<1024?5:20;
  if(reference<=0)return floor;
  // Spawn sanctuary protects new players even on the rare roll.
  if(distance<256&&reference<=8)return Math.max(1,Math.min(10,(int)Math.round(reference*(.9+.5*roll/99999d))));
  long low=Math.max(floor,reference-Math.min(500,Math.max(1,Math.round(reference*.1))));
  long high=Math.max(low,Math.min(Integer.MAX_VALUE,(long)reference+Math.min(500,Math.max(1,Math.round(reference*.15)))));
  if(roll<85000)return (int)Math.round(low+(high-low)*roll/84999d);
  if(roll<98000){
   long top=Math.max(high,Math.min(Integer.MAX_VALUE,(long)reference+Math.min(500,Math.max(1,Math.round(reference*.7)))));
   return (int)Math.round(Math.min(high,top)+Math.max(0,top-high)*(roll-85000)/12999d);
  }
  if(distance<256)return (int)high; // rare encounters remain outside the sanctuary
  long rareStart=Math.max(1000L,(long)reference+501);
  double excess=-Math.log1p(-(roll-98000)/2000d)*500;
  return (int)Math.min(Integer.MAX_VALUE,Math.round(rareStart+excess));

 }
 static int migrate(int saved,int candidate){return Math.max(Math.max(1,saved),candidate);}
 static double healthBonus(int level,double levels,double rate,int stars){
  double curve=1+Math.min(2,Math.max(0,level-25)/250d);
  return (1+levels*rate*curve)*HP[stars]-1;
 }
 static double damageBonus(int level,double levels,double rate,int stars){
  double curve=1+Math.min(.5,Math.max(0,level-25)/500d);
  return (1+levels*rate*curve)*DAMAGE[stars]-1;
 }
 // Ranged attackers threaten at distance and often attack in groups. Start from
 // existing melee RPG growth, retaining every star tier but soften the slope
 // and impose independent ceilings on multiplier and final hit.
 static double rangedMultiplier(int level,double levels,double rate,int stars){
  if(level<1||stars<0||stars>5||!Double.isFinite(levels)||!Double.isFinite(rate)||levels<0||rate<0)return 1;
  return rangedFromBonus(damageBonus(level,levels,rate,stars),stars);
 }
 static double rangedFromBonus(double bonus,int stars){
  if(stars<0||stars>5||!Double.isFinite(bonus)||bonus<=0)return 1;
  double room=11+3*stars;
  return 1+room*(-Math.expm1(-bonus*.40/room));
 }
 static double rangedHit(double original,double multiplier,int stars){
  if(!Double.isFinite(original)||original<=0||!Double.isFinite(multiplier)||multiplier<=1||stars<0||stars>5)return original;
  double limit=96+24*stars;
  return Math.max(original,Math.min(limit,original*Math.min(multiplier,12+3*stars)));
 }
 // Minecraft caps generic max_health at 1024. Smoothly approach different
 // ceilings per star without letting all advanced mobs flatten at 1024.
 static double boundedHealthBonus(int level,double levels,double rate,int stars,double base,double cap){
  return soften(healthBonus(level,levels,rate,stars),base,cap*(.625+.07*stars));
 }
 static double boundedDamageBonus(int level,double levels,double rate,int stars,double base,double cap){
  return soften(damageBonus(level,levels,rate,stars),base,cap*(.60+.07*stars));
 }
 static double soften(double raw,double base,double ceiling){
  if(base<=0||!Double.isFinite(base)||!Double.isFinite(ceiling))return raw;
  double room=Math.max(0,ceiling-base);
  if(room==0)return 0;
  return room*(-Math.expm1(-raw*base/room))/base;
 }
 // Soft ceilings also keep armor and knockback differentiated rather than
 // immediately pinning every advanced mob at vanilla's 30 and 1.
 static double armorBonus(double levels,double rate,int stars){return armorBonus(levels,rate,stars,0,30);}
 static double armorBonus(double levels,double rate,int stars,double base,double cap){
  double room=Math.max(0,cap*.73-base);
  double growth=room==0?0:room*(-Math.expm1(-levels*rate/room));
  return growth+ARMOR[stars]*Math.min(2,cap/30);
 }
 static double knockbackBonus(double levels,double rate,int stars,double cap){
  double room=cap*.75;
  return room*(-Math.expm1(-levels*rate/room))+.025*stars*cap;
 }
}
