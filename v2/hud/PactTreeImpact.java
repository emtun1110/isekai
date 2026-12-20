package vn.isekai;
import static vn.isekai.PactTreeBalance.*;

/** Shared arithmetic; platform adapters can only select one real eligible encounter. */
final class PactTreeImpact {
 enum Kind { EXCLUDED, MELEE, PROJECTILE }
 static final double LIMIT=500;
 static float outgoing(State state,float amount,Kind kind){
  if(state==null||kind==Kind.EXCLUDED||!eligible(amount))return amount;
  return (float)(amount*(1+bonus(PactTreeOffenseMath.flatBasis(state,kind==Kind.PROJECTILE,false))));
 }
 static float incoming(State state,float amount,Kind kind){
  if(state==null||kind==Kind.EXCLUDED||!eligible(amount))return amount;
  return (float)(amount*(1-bonus(state.guardBasis(id->kind==Kind.MELEE?id==75:id==81))));
 }
 static float heal(State state,float amount,boolean actualTeammate){
  if(state==null||!actualTeammate||!eligible(amount))return amount;
  return (float)(amount*(1+bonus(state.basis(Stat.SUPPORT_HEAL,id->id==159))));
 }
 private static boolean eligible(float value){return value>0&&Float.isFinite(value);}
 private static double bonus(double basis){return Math.max(0,Math.min(LIMIT,basis))/10_000;}
}
