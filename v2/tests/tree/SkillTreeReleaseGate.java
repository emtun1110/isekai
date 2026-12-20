package vn.isekai;

import java.util.EnumMap;
/** Full release gate: a 400-node advertised game cannot deduct for placeholders or lock off real branches. */
final class SkillTreeReleaseGate {
 public static void main(String[] args){
  var missing=new EnumMap<PactTreeBalance.Stat,Integer>(PactTreeBalance.Stat.class);
  for(int i=1;i<PactTreeBalance.COUNT;i++)if(!PactTreeTxn.enabled(i))
   missing.merge(PactTreeBalance.node(i).stat(),1,Integer::sum);
  if(!missing.isEmpty())throw new AssertionError("Unsupported skill-tree nodes: "+missing);
  var server=new PactTreeTxn.Session();
  var s=new PactTreeBalance.State(3000,new int[PactTreeBalance.COUNT],0);
  int spent=0,unlocked=0;
  for(int id=1;id<PactTreeBalance.COUNT;id++){
   int ranks=PactTreeBalance.node(id).mastery()?PactTreeBalance.MASTERY_RANKS:1;
   for(int i=0;i<ranks;i++){
    spent+=PactTreeBalance.price(id,i);
    var response=server.request(s,PactTreeTxn.BUY,id,s.revision(),0,10000+id,k->false,true);
    if(response.state().rank(id)!=i+1)throw new AssertionError("Server cannot buy stable node "+id+": "+response.status());
    s=response.state();
   }
   unlocked++;
  }
  if(unlocked!=400||s.spent()!=spent||s.available()!=2999-spent)throw new AssertionError("Server count or points inconsistent");
  var quote=server.request(s,PactTreeTxn.PREVIEW,0,s.revision(),0,200000,k->false,true);
  if(quote.refund()!=spent||quote.quote()<=0)throw new AssertionError("Release reset preview");
  var expectedWallet=new java.util.concurrent.atomic.AtomicInteger(12345);
  var result=server.request(s,PactTreeTxn.CONFIRM,0,s.revision(),quote.quote(),200001,
     fee->{if(fee!=10_000)return false;expectedWallet.addAndGet(-fee);return true;},true);
  if(result.state().highest()!=3000||result.state().available()!=2999||expectedWallet.get()!=2345)
   throw new AssertionError("Release reset must return all allocations and exactly one 10,000 xu");
  System.out.println("SKILL TREE ALL 400 EFFECT GATES READY");
 }
}
