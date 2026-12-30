package vn.isekai;

/** Tower kill rewards, separate from the existing floor-clear payout. */
final class PactTowerXpModel {
 private PactTowerXpModel(){}
 static int pool(double base,double perLevel,int floor,int waves,double species,boolean boss,boolean elite,boolean red,boolean risk){
  return pool(floor,boss,elite);
 }
 static int pool(int floor,boolean boss,boolean elite){
  if(floor<1)return 0;
  double t=floor;
  long raw=Math.round(100+10*t+24*t*t/(t+500));
  return (int)Math.min(Integer.MAX_VALUE,raw*(boss?10:elite?3:1));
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
