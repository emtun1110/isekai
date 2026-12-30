package vn.isekai;

import java.lang.ref.WeakReference;
import java.util.*;
import java.util.function.Supplier;

/** One-use, server-issued SP preview. All numeric fields come from the current profession/page. */
final class PactSkillQuote {
 static final String PREFIX="@spq1|";
 static final String STALE="Bản xem trước đã đổi • chọn lại chiêu.";
 record Snapshot(int kit,int page,int slot,int rank,int cap,int level,int required,int cost,int balance){
  Snapshot{
   if(kit<0||kit>=32||page<0||page>2||slot<1||slot>5||rank<0||cap<1||rank>cap||
      level<0||required<0||cost<0||balance<0||(rank==cap&&cost!=0))throw new IllegalArgumentException("skill quote");
  }
  boolean ready(){return rank<cap&&level>=required&&cost>0&&balance>=cost;}
  int remaining(){return ready()?balance-cost:balance;}
 }
 record Offer(int token,Snapshot data){
  Offer{if(token<=0||data==null)throw new IllegalArgumentException("skill token");}
  String wire(){var s=data;return PREFIX+token+"|"+s.kit+"|"+s.page+"|"+s.slot+"|"+s.rank+"|"+s.cap+"|"+s.level+"|"+s.required+"|"+s.cost+"|"+s.balance;}
  String preview(){
   var s=data;
   return s.rank==s.cap?"Bậc "+s.rank+"/"+s.cap+" • MAX":
    "Bậc "+s.rank+" → "+(s.rank+1)+" • Lv "+s.required+" • SP "+s.balance+" → "+(s.ready()?s.remaining():"chưa đủ")+" (phí "+s.cost+")";
  }
 }
 static Offer decode(String row){
  if(row==null||!row.startsWith(PREFIX)||row.length()>140)return null;
  var cells=row.substring(PREFIX.length()).split("\\|",-1);
  if(cells.length!=10)return null;
  int[] n=new int[10];
  for(int i=0;i<n.length;i++){if(!cells[i].matches("[0-9]{1,10}"))return null;try{n[i]=Integer.parseInt(cells[i]);}catch(NumberFormatException e){return null;}}
  try{return new Offer(n[0],new Snapshot(n[1],n[2],n[3],n[4],n[5],n[6],n[7],n[8],n[9]));}
  catch(IllegalArgumentException e){return null;}
 }
 static Offer find(List<String> lines){
  Offer found=null;
  for(String row:lines)if(row.startsWith(PREFIX)){var offer=decode(row);if(offer==null||found!=null)return null;found=offer;}
  return found;
 }
 static int sequence;
 static int token(){return sequence=sequence==Integer.MAX_VALUE?1:sequence+1;}
 // Access only on the server thread; each Ledger belongs to one authenticated connection.
 static final class Ledger{
  final Map<Integer,Offer> offers=new HashMap<>();
  final LinkedHashMap<Integer,String> receipts=new LinkedHashMap<>();
  Offer issue(Snapshot state){
   var prior=offers.get(state.slot);
   if(prior!=null&&prior.data.equals(state))return prior;
   var offer=new Offer(token(),state);offers.put(state.slot,offer);return offer;
  }
  String lookup(int id){return receipts.get(id);}
  String purchase(int id,int kit,int slot,Snapshot current,Supplier<String> apply){
   if(id<=0||slot<1||slot>5)return STALE;
   String receipt=lookup(id);
   if(receipt!=null)return receipt;
   var q=offers.get(slot);
   if(q==null||q.token!=id)return STALE;
   // Consume before executing, including a stale quote. Neither delayed clicks
   // nor two requests for the same rank can execute that quote twice.
   offers.remove(slot);
   String result=current==null||kit!=q.data.kit||!q.data.equals(current)||!current.ready()?STALE:apply.get();
   receipts.put(id,result);
   while(receipts.size()>32)receipts.remove(receipts.keySet().iterator().next());
   return result;
  }
 }
 // Client-only use, but no Minecraft class references in the state machine.
 static final class Client{
  private WeakReference<Object> session=new WeakReference<>(null);
  private Offer pending;
  private int consumed;
  private long queryAt;
  private String result="";
  void session(Object connection){
   if(connection==null||session.get()!=connection){session=new WeakReference<>(connection);pending=null;consumed=0;queryAt=0;result="";}
  }
  boolean waiting(){return pending!=null;}
  boolean canSubmit(Offer selected,Offer live){
   return !waiting()&&selected!=null&&selected.equals(live)&&selected.token!=consumed&&selected.data.ready();
  }
  boolean start(Offer selected,Offer live,long now){
   if(!canSubmit(selected,live))return false;
   pending=selected;queryAt=now+4_000_000_000L;return true;
  }
  int query(long now){
   if(pending==null||now<queryAt)return 0;
   queryAt=now+4_000_000_000L;return pending.token;
  }
  boolean receipt(int id,String text){
   if(pending==null||pending.token!=id||text==null||text.isBlank())return false;
   consumed=id;pending=null;result=text;return true;
  }
  int completedToken(){return consumed;}
  String takeResult(){String text=result;result="";return text;}
 }
 private PactSkillQuote(){}
}
