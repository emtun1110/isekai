package vn.isekai;

/** Tower kill rewards, separate from the existing floor-clear payout. */
final class PactTowerXpModel {
 private PactTowerXpModel(){}
 static int pool(double base,double perLevel,int floor,int waves,double species,boolean boss,boolean elite,boolean red,boolean risk){
  if(!Double.isFinite(base)||!Double.isFinite(perLevel)||base<0||perLevel<0||floor<1)return 0;
  double threat=Double.isFinite(species)&&species>0?species:1;
  if(boss)threat=Math.max(8,threat);
  else if(elite)threat=Math.max(2,threat)*1.35;
  // Use a smooth floor-level budget instead of stepped wave-count bands.
  // floor*scale = .35*floor + .65*83.8*floor/(floor+83.8), strictly increasing.
  // The default floor-100 payout is preserved; extra waves never cut XP per kill.
  double scale=.35+.65*83.8/(floor+83.8);
  double danger=risk?1.25:red?1.15:1;
  double raw=(base+perLevel*floor*scale)*threat*danger;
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
