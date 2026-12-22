package vn.isekai;
final class CareerLedgerTenCheck {
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] args){
  for(int slot=0;slot<5;slot++)for(int r=0;r<=3;r++){
   int old=slot==4?r*2:r==3?4:r;
   ok(PactCareerLedger.paid(slot,r,null)==old,"old payment "+slot+"/"+r);
   int paid=old;
   for(int next=r+1;next<=10;next++){
    paid=PactCareerLedger.advance(slot,next-1,paid);
    ok(paid==old+PactShadowCatalog.spent(next)-PactShadowCatalog.spent(r),"no retrocharge");
    ok(PactCareerLedger.paid(slot,next,paid)==paid,"reopen ledger");
   }
  }
  ok(PactCareerLedger.paid(0,10,null)==1261,"unknown high rank conservative");
  ok(PactCareerLedger.paid(0,0,1261)==0,"reset stale payment ignored");
  ok(PactCareerLedger.paid(0,10,-1)==1261&&PactCareerLedger.paid(0,10,9999)==1261,"corrupt ledger conservative");
  ok(PactCareerLedger.paid(4,1,1)==1&&PactCareerLedger.paid(4,1,2)==2,"legacy ultimate fee retained");
  System.out.println("ALL CAREER LEGACY SP PAYMENT MIGRATION PASS");
 }
}
