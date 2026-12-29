package vn.isekai;

/** Tower kill rewards, separate from the existing floor-clear payout. */
final class PactTowerXpModel {
 private PactTowerXpModel(){}
 static int pool(double base,double perLevel,int floor,int waves,double species,boolean boss,boolean elite,boolean red,boolean risk){
  if(!Double.isFinite(base)||!Double.isFinite(perLevel)||base<0||perLevel<0||floor<1)return 0;
  double threat=Double.isFinite(species)&&species>0?species:1;
  if(boss)threat=Math.max(8,threat);
  else if(elite)threat=Math.max(2,threat)*1.35;
  // Waves grow from 3 up to 40. A damped per-kill rate prevents long
  // floors from multiplying a world-level payout hundreds of times.
  double scale=Math.max(.35,Math.min(1,Math.sqrt(3d/Math.max(3,waves))));
  double danger=risk?1.25:red?1.15:1;
  double raw=(base+perLevel*floor)*threat*scale*danger;
  int seed=(int)Math.min(Integer.MAX_VALUE,Math.max(0L,Math.round(raw)));
  return PactMobXp.boostPool(seed,boss?Math.max(8,species):species,elite&&!boss);
 }
 static double rate(int repeat,boolean replay){
  double initial=replay?.25:1,minimum=replay?.025:.05;
  return Math.max(minimum,Math.scalb(initial,-Math.min(30,Math.max(0,repeat))));
 }
 static int discount(int xp,double rate){
  if(xp<=0||!Double.isFinite(rate)||rate<=0)return 0;
  return (int)Math.max(1L,Math.round(xp*Math.min(1,rate)));
 }
}
