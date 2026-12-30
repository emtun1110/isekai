package vn.isekai;
import java.util.*;
final class QueueProbe {
 static final long SEC=1_000_000_000L;
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 static UUID player(int i){return new UUID(42,i);}
 public static void main(String[] args){
  for(int n:new int[]{2,4,5}){
   var q=new PactCosmeticQueue();
   for(int i=0;i<n;i++)need(q.offer(player(i),i,100+i,0).equals("PENDING"),"enqueue");
   need(q.offer(player(0),0,100,0).equals("PENDING")&&q.size()==n&&q.pendingTicket(player(0)).nonce()==100&&q.pendingTicket(player(99))==null,"duplicate idempotent and private pending status");
   need(q.offer(player(0),1,100,0).equals("EXPIRED"),"same nonce cannot change model");
   need(q.offer(player(0),1,999,0).equals("BUSY"),"one in-flight per owner");
   for(int i=0;i<n;i++){
    long now=2*SEC*i;
    var t=q.take(now);
    need(t!=null&&t.player().equals(player(i))&&t.index()==i,"FIFO");
    need(q.take(now)==null,"one executor");
    q.finish(t,"PURCHASED",now);
    need(q.lookup(player(i),i,100+i).equals("PURCHASED")&&q.latest(player(i)).nonce()==100+i,"same receipt");
    need(q.offer(player(i),i,100+i,now).equals("PURCHASED"),"duplicate cannot execute");
    need(q.take(now+SEC)==null,"save cadence");
    if(i==0)need(q.offer(player(0),57,800,now).equals("PENDING"),"new request joins tail");
   }
   var tail=q.take(2*SEC*n);need(tail!=null&&tail.player().equals(player(0))&&tail.index()==57,"no starvation");
   q.finish(tail,"OWNED",2*SEC*n);
   need(q.size()==0&&q.latest(player(0)).index()==57&&q.latest(player(999))==null,"drained and latest receipt isolated");
  }
  var q=new PactCosmeticQueue();
  for(int i=0;i<PactCosmeticQueue.CAPACITY;i++)need(q.offer(player(i),i,100+i,0).equals("PENDING"),"bounded capacity");
  need(q.offer(player(99),0,999,0).equals("BUSY"),"overflow fails without mutation");
  q.cancel(player(0));
  need(q.lookup(player(0),0,100).equals("CANCELLED")&&q.size()==PactCosmeticQueue.CAPACITY-1,"logout before debit");
  var t=q.take(46*SEC);need(t.expired(46*SEC)&&t.player().equals(player(1)),"expired ticket detected");
  q.finish(t,"EXPIRED",46*SEC);
  need(q.lookup(player(1),1,101).equals("EXPIRED"),"expired status retained");
  q.clear();need(q.size()==0&&q.lookup(player(1),1,101)==null,"server isolation");
  System.out.println("Purchases FIFO 2/4/5, duplicate, capacity, expiry, logout and replay PASS");
 }
}
