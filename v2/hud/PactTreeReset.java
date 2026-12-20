package vn.isekai;

import java.util.function.IntPredicate;

/** Reset only the skill-tree allocation. Preview is read-only; the server commits serially. */
final class PactTreeReset {
 static final int FEE=10_000;
 enum Status { APPLIED, NOTHING, STALE, NOT_ENOUGH }
 record Quote(int revision,int highest,int refund,int before,int after){
  int cost(){return FEE;}
 }
 record Result(Status status,PactTreeBalance.State state){}
 static Quote quote(PactTreeBalance.State state){
  long spent=state.spent();
  if(spent==0||spent>state.highest()-1L||state.revision()==Integer.MAX_VALUE)return null;
  return new Quote(state.revision(),state.highest(),(int)spent,state.available(),state.highest()-1);
 }
 // 'confirmed' must be the server-owned quote selected by the explicit confirmation event,
 // never an amount or allocated-point set supplied by the client.
 static Result commit(PactTreeBalance.State current, Quote confirmed, IntPredicate chargeXu){
  if(current.spent()==0)return new Result(Status.NOTHING,current);
  Quote preview=quote(current);
  if(preview==null||!preview.equals(confirmed))return new Result(Status.STALE,current);
  var cleared=new PactTreeBalance.State(current.highest(),new int[PactTreeBalance.COUNT],current.revision()+1);
  if(!chargeXu.test(FEE))return new Result(Status.NOT_ENOUGH,current);
  return new Result(Status.APPLIED,cleared);
 }
}
