package vn.isekai;
/** Legacy careers paid 1/1/2 (ult 2/2/2); store actual spend, not new catalog price retroactively. */
final class PactCareerLedger {
 private PactCareerLedger(){}
 static int legacy(int slot,int rank){
  int r=Math.max(0,Math.min(3,rank));
  return slot==4?2*r:r==3?4:r;
 }
 static int paid(int slot,int rank,Integer stored){
  int r=Math.max(0,Math.min(10,rank));
  if(r==0)return 0;
  int full=PactShadowCatalog.spent(r);
  if(stored==null)return r<=3?legacy(slot,r):full;
  int old=Math.min(3,r);
  int floor=Math.min(full,legacy(slot,old)+full-PactShadowCatalog.spent(old));
  // Old ultimate rank 1 cost 2 (one higher than the new 1). The +1 may survive any later upgrade.
  int ceiling=full+(slot==4?1:0);
  return stored<floor||stored>ceiling?full:stored;
 }
 static int advance(int slot,int rank,Integer stored){
  if(rank<0||rank>=10)throw new IllegalArgumentException("Rank cannot advance");
  return paid(slot,rank,stored)+PactShadowCatalog.cost(rank);
 }
}
