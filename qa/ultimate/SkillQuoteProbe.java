package vn.isekai;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
public final class SkillQuoteProbe {
 static void need(boolean b,String msg){if(!b)throw new AssertionError(msg);}
 static PactSkillQuote.Snapshot s(int kit,int page,int slot,int rank,int sp){return new PactSkillQuote.Snapshot(kit,page,slot,rank,10,500,5,rank==10?0:5,sp);}
 public static void main(String[] args){
  var book=new PactSkillQuote.Ledger();var other=new PactSkillQuote.Ledger();
  var before=s(17,0,1,1,100);
  var q=book.issue(before);
  need(book.issue(before).equals(q),"refresh preserves exact quote");
  need(PactSkillQuote.decode(q.wire()).equals(q),"wire round trip");
  need(PactSkillQuote.decode(q.wire()+"|0")==null,"extra field");
  need(PactSkillQuote.find(List.of(q.wire(),q.wire()))==null,"ambiguous offer");
  need(before.ready()&&before.remaining()==95&&q.preview().contains("100 → 95"),"exact after balance");
  var paid=new AtomicInteger();
  java.util.function.Supplier<String> debit=()->{paid.incrementAndGet();return "Granted";};
  need(other.purchase(q.token(),17,1,before,debit).equals(PactSkillQuote.STALE)&&paid.get()==0,"other account cannot use token");
  need(book.purchase(q.token(),17,1,s(17,1,1,1,100),debit).equals(PactSkillQuote.STALE)&&paid.get()==0,"same kit other loadout blocked");
  need(book.purchase(q.token(),17,1,before,debit).equals(PactSkillQuote.STALE)&&paid.get()==0,"old offer cannot rearm");
  q=book.issue(before);var parallel=book.issue(s(17,0,2,0,100));
  need(book.purchase(q.token(),17,1,before,debit).equals("Granted")&&paid.get()==1,"exact confirmed purchase");
  need(book.purchase(q.token(),17,1,s(17,0,1,2,95),debit).equals("Granted")&&paid.get()==1,"duplicate returns receipt");
  need(book.lookup(q.token()).equals("Granted"),"lost reply lookup");
  need(book.purchase(parallel.token(),17,2,s(17,0,2,0,95),debit).equals(PactSkillQuote.STALE)&&paid.get()==1,"concurrent different skill stale balance");
  var client=new PactSkillQuote.Client();var connection=new Object();client.session(connection);
  var current=book.issue(s(17,0,1,2,95));
  need(!client.start(q,current,0),"old view cannot submit new rank");
  need(client.start(current,current,0),"deliberate reselect");
  need(!client.start(current,current,100),"double click pending blocked");
  need(!client.receipt(q.token(),"wrong")&&client.waiting(),"delayed different reply ignored");
  need(client.query(1)==0&&client.query(4_000_000_000L)==current.token(),"read-only timeout lookup");
  need(client.receipt(current.token(),"Granted")&&!client.waiting()&&client.takeResult().equals("Granted"),"matching receipt");
  need(!client.start(current,current,5_000_000_000L),"consumed offer cannot submit again");
  var next=book.issue(s(17,0,1,3,90));need(client.start(next,next,6_000_000_000L),"explicit next rank");
  client.session(new Object());need(!client.waiting()&&client.takeResult().isEmpty(),"disconnect discards pending UI");
  need(!s(0,0,1,2,3).ready()&&!s(0,0,1,10,99).ready(),"insufficient or max");
  // Every kit and skill slot can round-trip; this is a quote-model test, not
  // the required native 32-career/160-skill effect and progression tests.
  for(int kit=0;kit<32;kit++)for(int slot=1;slot<=5;slot++){
   var o=book.issue(s(kit,2,slot,0,50));
   need(PactSkillQuote.decode(o.wire()).equals(o),"catalog slot "+kit+"/"+slot);
  }
  System.out.println("Skill quote: exact preview, page/rank/balance, one use, duplicate receipt, delayed response and 160 wire slots PASS");
 }
}
