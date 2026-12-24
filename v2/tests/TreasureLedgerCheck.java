package vn.isekai;
import java.util.*;
public class TreasureLedgerCheck{
 static void check(boolean x,String s){if(!x)throw new AssertionError(s);}
 static void rejects(Runnable x){try{x.run();throw new AssertionError("accepted invalid request");}catch(IllegalArgumentException expected){}}
 public static void main(String[] args)throws Exception{
  var d=TreasureConfig.parse(TreasureConfig.DEFAULT).get("gift_v");
  UUID owner=UUID.randomUUID(),other=UUID.randomUUID();
  var l=new TreasureLedger(owner);
  var a=l.issue("gift:VIP2026",d);
  check(a.equals(l.issue("gift:VIP2026",d))&&l.size()==1,"idempotent source");
  var b=l.issue("gift:ISEKAI2026",d);var c=l.issue("gift:VONGTINH",d);
  rejects(()->l.reveal(other,a,new Random(1),e->new byte[]{1}));
  var p=l.reveal(owner,c,new Random(7),e->new byte[]{(byte)e.entry().id()});
  check(p.size()==1&&p.get(0).grade()==5,"right click reserves V");
  var resume=l.reveal(owner,c,new Random(99),e->{throw new AssertionError("reroll");});
  check(resume.equals(p),"same reward on reopen");
  check(!l.claim(owner,c,0,false).isPresent(),"mail full leaves pending");
  check(l.claim(owner,c,0,true).isPresent(),"explicit accept");
  check(l.claim(owner,c,0,true).isEmpty(),"repeat claim rejected");
  var pa=l.reveal(owner,a,new Random(7),e->new byte[]{(byte)e.entry().id()});
  var pb=l.reveal(owner,b,new Random(7),e->new byte[]{(byte)e.entry().id()});
  check(Set.of(p.get(0).entry().type(),pa.get(0).entry().type(),pb.get(0).entry().type()).size()==3,"group type non-repeat");
  var choice=TreasureConfig.parse(TreasureConfig.DEFAULT).get("armor_v");
  var q=l.issue("quest:week:42",choice);check(l.reveal(owner,q,new Random(4),e->new byte[]{1,2}).size()==1,"exactly one random item");
  rejects(()->l.claim(owner,q,1,true));
  check(l.claim(owner,q,0,true).isPresent(),"only random reward");
  var broken=l.issue("event:test",d);rejects(()->l.reveal(owner,broken,new Random(1),e->new byte[0]));check(l.options(broken).isEmpty(),"failed native build doesn't consume chest");
  var frozen=new TreasureLedger(owner);var mergeId=frozen.issue("gift:new:0",d);
  l.mergeIssued(frozen);
  check(l.view(mergeId).options().isEmpty()&&l.view(mergeId).definition().equals(d),"frozen issue merges");
  int size=l.size();l.mergeIssued(frozen);check(l.size()==size,"issue replay does not duplicate");
  rejects(()->l.mergeIssued(new TreasureLedger(other)));
  var encoded=l.encode();var restored=TreasureLedger.decode(owner,encoded);
  check(restored.view(q).claimed()==0&&restored.claim(owner,q,0,true).isEmpty(),"restart claimed receipt");
  check(restored.reveal(owner,b,new Random(222),e->{throw new AssertionError("restart reroll");}).equals(pb),"restart exact pending");
  check(Arrays.equals(encoded,restored.encode()),"canonical roundtrip");
  try{TreasureLedger.decode(other,encoded);throw new AssertionError("owner spoof accepted");}catch(java.io.IOException expected){}
  try{TreasureLedger.decode(owner,Arrays.copyOf(encoded,encoded.length-1));throw new AssertionError("truncated accepted");}catch(java.io.IOException expected){}
  System.out.println("TREASURE LEDGER PASS");
 }
}
