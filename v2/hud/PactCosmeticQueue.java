package vn.isekai;
import java.util.*;

/** Single server-thread FIFO. Acceptance does not debit money or grant a model. */
final class PactCosmeticQueue {
 static final int CAPACITY=16,RECEIPTS=256;
 static final long INTERVAL=2_000_000_000L,MAX_AGE=45_000_000_000L;
 record Ticket(UUID player,int index,long nonce,long acceptedAt){
  boolean expired(long now){return now-acceptedAt>=MAX_AGE;}
 }
 private record Key(UUID player,long nonce){}
 record Receipt(int index,String result,long nonce){}
 private final LinkedHashMap<UUID,Ticket> waiting=new LinkedHashMap<>();
 private final LinkedHashMap<Key,Receipt> receipts=new LinkedHashMap<>();
 private Ticket active;
 private boolean paced;
 private long lastDone;
 int size(){return waiting.size()+(active==null?0:1);}
 Ticket pendingTicket(UUID id){return active!=null&&active.player().equals(id)?active:waiting.get(id);}
 boolean pending(UUID id){return pendingTicket(id)!=null;}
 Receipt latest(UUID id){
  Receipt result=null;
  for(var e:receipts.entrySet())if(e.getKey().player().equals(id))result=e.getValue();
  return result;
 }
 String lookup(UUID id,int index,long nonce){
  var receipt=receipts.get(new Key(id,nonce));
  if(receipt!=null)return receipt.index()==index?receipt.result():"EXPIRED";
  var t=active!=null&&active.player().equals(id)?active:waiting.get(id);
  if(t!=null&&t.nonce()==nonce)return t.index()==index?"PENDING":"EXPIRED";
  return null;
 }
 String offer(UUID id,int index,long nonce,long now){
  if(id==null||index<0||index>=58||nonce<=0)return "EXPIRED";
  var prior=lookup(id,index,nonce);
  if(prior!=null)return prior;
  if((active!=null&&active.player().equals(id))||waiting.containsKey(id)||size()>=CAPACITY)return "BUSY";
  waiting.put(id,new Ticket(id,index,nonce,now));return "PENDING";
 }
 Ticket take(long now){
  if(active!=null||waiting.isEmpty()||paced&&now-lastDone<INTERVAL)return null;
  var it=waiting.values().iterator();active=it.next();it.remove();return active;
 }
 void finish(Ticket t,String result,long now){
  if(t==null||!t.equals(active)||result==null||result.equals("PENDING"))throw new IllegalArgumentException("purchase completion");
  remember(t,result);active=null;paced=true;lastDone=now;
 }
 private void remember(Ticket t,String result){
  receipts.put(new Key(t.player(),t.nonce()),new Receipt(t.index(),result,t.nonce()));
  while(receipts.size()>RECEIPTS)receipts.remove(receipts.keySet().iterator().next());
 }
 void cancel(UUID id){
  var t=waiting.remove(id);if(t!=null)remember(t,"CANCELLED");
 }
 void clear(){waiting.clear();receipts.clear();active=null;paced=false;lastDone=0;}
}
