package vn.isekai;
/** Pure bounded search for a safe position near the actual participant. */
final class PactBossRecovery {
 static final int WARN=16, COOLDOWN=160, RETRY=40;
 record Spot(double x,double z){}
 @FunctionalInterface interface Eligible{boolean test(double x,double z);}
 static boolean blocked(double distance,boolean sight,double movement){
  return blocked(distance,sight,movement,false);
 }
 static boolean blocked(double distance,boolean sight,double movement,boolean wallPressure){
  return Double.isFinite(distance)&&Double.isFinite(movement)&&movement<.30
    &&(!sight||distance>3.0||wallPressure&&distance<=3.6);
 }
 static boolean due(int stalled,long now,long ready){return stalled>=3&&now>=ready;}
 static Spot choose(double bx,double bz,double tx,double tz,Eligible eligible){
  Spot best=null;double score=Double.POSITIVE_INFINITY;
  double base=Math.atan2(bz-tz,bx-tx);
  // Approach from a readable 5-7 block gap, not directly on the player or
  // the old corner. Only the authoritative callback can approve a candidate.
  for(double radius:new double[]{5,7})for(int i=0;i<12;i++){
   double a=base+i*Math.PI/6,x=tx+radius*Math.cos(a),z=tz+radius*Math.sin(a);
   double jump=Math.hypot(x-bx,z-bz);
   if(jump<2.5||jump>24||!eligible.test(x,z))continue;
   double s=jump+.2*Math.abs(radius-5);
   if(s<score){best=new Spot(x,z);score=s;}
  }
  if(best!=null)return best;
  // Large rooms: a target may be more than one bounded jump away. Advance
  // toward them without demanding an impossible cross-room teleport.
  double direction=Math.atan2(tz-bz,tx-bx),original=Math.hypot(tx-bx,tz-bz);
  if(original>12)for(double step:new double[]{6,12,18,24})for(int i:new int[]{0,1,-1,2,-2,3,-3}){
   double a=direction+i*Math.PI/6,x=bx+step*Math.cos(a),z=bz+step*Math.sin(a);
   double remaining=Math.hypot(x-tx,z-tz);
   if(remaining<4||remaining>original-3||!eligible.test(x,z))continue;
   if(remaining<score){best=new Spot(x,z);score=remaining;}
  }
  return best;
 }
 static int damage(int floor,int phase,int trait,boolean king){
  int baseline=king?6+phase*2:2+Math.min(8,Math.max(0,floor/55))+phase+(trait==8?2:0);
  // Preserve tutorial floors; moderate, capped bonus on already telegraphed
  // strikes. No multiplier to native melee or persistent hazards.
  return baseline+(floor<50?0:Math.min(3,Math.max(1,baseline/8)));
 }
 private PactBossRecovery(){}
}
