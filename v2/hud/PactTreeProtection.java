package vn.isekai;

import static vn.isekai.PactTreeBalance.*;

/** Bounded tree arithmetic for qualified defensive encounters and direct ally effects. */
final class PactTreeProtection {
 enum Defense { EXCLUDED, FALL, HAZARD, WITHER }
 static final int ONE_MANA=10_000;
 static double basis(State state,Stat stat,int route){
  return state==null?0:Math.max(0,Math.min(500,state.basis(stat,id->id==route)));
 }
 static float incoming(State state,float value,Defense kind){
  if(state==null||kind==Defense.EXCLUDED||!(value>0)||!Float.isFinite(value))return value;
  double n=state.guardBasis(id->switch(kind){case FALL->id==105;case HAZARD->id==111;case WITHER->id==87;default->false;});
  return (float)(value*(1-Math.max(0,Math.min(500,n))/10_000));
 }
 static int rescue(State state,int ticks){
  double rate=basis(state,Stat.RESCUE_SPEED,189)/10_000;
  if(rate<=0||ticks<=1)return ticks;
  return Math.max(1,ticks-Math.min(ticks-1,Math.max(1,(int)Math.round(ticks*rate))));
 }
 /** Extra absorption on a real teammate shield; never installed in vanilla's global absorption. */
 static float shield(State state,float base){
  return !(base>0)||!Float.isFinite(base)?0:(float)(base*basis(state,Stat.SUPPORT_WARD,165)/10_000);
 }
 static int wardTicks(State state,int base){
  double rate=basis(state,Stat.WARD_DURATION,177)/10_000;
  return base+(rate>0?Math.max(1,(int)Math.round(Math.min(200,base)*rate)):0);
 }
 static boolean keep(float candidate,float remaining,long untilDifference){
  return candidate>remaining||candidate==remaining&&untilDifference>0;
 }
 static int mana(State state,int actual,int credit){
  return Math.max(0,Math.min(ONE_MANA-1,credit))+
    (int)Math.round(Math.max(0,Math.min(100,actual))*basis(state,Stat.ALLY_MANA,183));
 }
}
