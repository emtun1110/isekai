package vn.isekai;

/** Integer quanta retain payable mana and sub-tick effects without changing Pact's integer MP bar. */
final class PactTreeTechniqueMath {
 static final int Q=10_000;
 record Payment(int paid,int discount,int reserve,int residue){}
 record Duration(int slot,int extra,int residue){}
 static double rate(double b){return Double.isFinite(b)?Math.max(0,Math.min(500,b)):0;}
 static final class Gauge {
  int reserve,discount,residue;
  final int[] effects=new int[2];
  void restore(int gained,boolean full,double capacity,double regeneration){
   int buffer=(int)Math.round(100*rate(capacity)),extra=(int)Math.round(Math.min(5,Math.max(0,gained))*rate(regeneration));
   int limit=buffer+(rate(regeneration)>0?Q:0);
   reserve=Math.min(limit,reserve+extra+(full?Math.min(Q,buffer):0));
  }
  void landed(int cost,double basis){discount=Math.min(2*Q,discount+(int)Math.round(cost*rate(basis)));}
  Payment plan(int cost){
   int eligible=(cost-1)*Q,balance=Math.min(eligible,residue),d=Math.min(eligible-balance,discount),
     r=Math.min(eligible-balance-d,reserve),remaining=cost*Q-balance-d-r,charge=(remaining+Q-1)/Q;
   return new Payment(charge,discount-d,reserve-r,residue-balance+charge*Q-remaining);
  }
  void apply(Payment p){discount=p.discount;reserve=p.reserve;residue=p.residue;}
  Duration duration(int slot,int base,double basis){
   int requested=(int)Math.round(base*rate(basis))+effects[slot];
   int max=base/20;
   return new Duration(slot,Math.min(max,requested/Q),requested%Q);
  }
  void apply(Duration d){effects[d.slot]=d.residue;}
 }
}
