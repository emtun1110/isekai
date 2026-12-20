package vn.isekai;

import static vn.isekai.PactTreeBalance.*;

/** Shared PvE budget: plain amplified hits + any critical specialization average at most +5%. */
final class PactTreeOffenseMath {
 static final double MELEE_PIVOT=250,MELEE_RESERVE=150,LIMIT=.05;
 record Critical(double base,double proc,double naturalScale){
  boolean force(double roll){return roll>=0&&roll<proc;}
 }
 static double flatBasis(State s,boolean projectile,boolean riposte){
  double raw=s.damageBasis(id->projectile?id==39:id==33||riposte&&id==69);
  // +1% Đòn chuẩn is exact on the early path. The smooth, monotone,
  // nonzero tail leaves a full percentage point for independent crit effects.
  return raw<=MELEE_PIVOT?raw:MELEE_PIVOT-MELEE_RESERVE*Math.expm1(-(raw-MELEE_PIVOT)/MELEE_RESERVE);
 }
 static Critical critical(State state,boolean riposte){
  double base=flatBasis(state,false,riposte)/10_000;
  double available=Math.max(0,(LIMIT-base)/(1+base));
  double proc=Math.min(available/.5,state.basis(Stat.CRIT_CHANCE,id->id==51)/10_000);
  double naturalScale=1+Math.min(available,state.basis(Stat.CRIT_DAMAGE,id->id==57)/10_000);
  return new Critical(base,proc,naturalScale);
 }
 static double riposteFactor(State state){
  double original=flatBasis(state,false,false)/10_000,extra=flatBasis(state,false,true)/10_000;
  return (1+extra)/(1+original);
 }
 static float boss(State state,float amount,float health,float max){
  if(!(amount>0&&health>0&&max>0)||!Float.isFinite(amount)||!Float.isFinite(health)||!Float.isFinite(max))return amount;
  float boost=(float)Math.min(Float.MAX_VALUE,amount*(1+Math.min(LIMIT,state.basis(Stat.BOSS_DAMAGE,id->id==45)/10_000)));
  // Star.wild switches cadence at half health. The new passive cannot switch it
  // earlier or amplify the hit that crosses the original half-HP boundary.
  float untilFrenzy=health-max/2f;
  if(untilFrenzy<=0)return boost;
  if(amount>=untilFrenzy)return amount;
  return Math.min(boost,untilFrenzy);
 }
 static double spellRange(double range,double basis){
  if(!(range>0)||!Double.isFinite(range)||!Double.isFinite(basis))return range;
  return range*(1+Math.min(LIMIT,Math.max(0,basis/10_000)));
 }
}
