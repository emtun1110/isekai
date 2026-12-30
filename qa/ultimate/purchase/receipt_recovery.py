"""Extract actual receipt + server transaction methods into a detached fault injection harness.
No Forge/real saves; native fixture verifies the real save/read path separately."""
from pathlib import Path
import tempfile, subprocess
r=Path(__file__).resolve().parents[3]
s=(r/'v2/hud/PactCosmeticServer.java').read_text()
a=s.index(' static boolean persistReceipt(');b=s.index(' static String equip(',a)
methods=s[a:b]
t=(r/'v2/hud/PactCosmeticReceiptStore.java').read_text()
a=t.index(' static final String KEY=');b=t.index(' static java.nio.file.Path path(',a)
store=t[a:b]
fixture=r"""package vn.isekai;
import java.math.BigInteger;
import java.io.IOException;
import java.util.*;
class CompoundTag {
 final Map<String,Object> m=new HashMap<>();
 boolean m_128441_(String k){return m.containsKey(k);}
 boolean m_128425_(String k,int t){var v=m.get(k);return t==8?v instanceof String:t==10?v instanceof CompoundTag:t==3?v instanceof Integer:false;}
 CompoundTag m_128469_(String k){return m.get(k) instanceof CompoundTag t?t:new CompoundTag();}
 String m_128461_(String k){return m.get(k) instanceof String s?s:"";}
 int m_128451_(String k){return m.get(k) instanceof Integer i?i:0;}
 Set<String> m_128431_(){return m.keySet();}
 void m_128359_(String k,String v){m.put(k,v);}
 void m_128405_(String k,int v){m.put(k,v);}
 void m_128365_(String k,CompoundTag v){m.put(k,v);}
 void m_128473_(String k){m.remove(k);}
 CompoundTag m_6426_(){var n=new CompoundTag();m.forEach((k,v)->n.m.put(k,v instanceof CompoundTag t?t.m_6426_():v));return n;}
}
class ServerPlayer{
 final UUID id=UUID.randomUUID();CompoundTag live=new CompoundTag(),disk;
 int saves,failSaveAt,grants,removes;
 boolean grantOK=true,removeOK,wearOK,granted,loaded=true;
 ServerPlayer(){live.m.put("coin",BigInteger.valueOf(100000));disk=live.m_6426_();}
 UUID m_20148_(){return id;}
}
class PactGift3{
 static CompoundTag wallet(ServerPlayer p){return p.live;}
 static void save(ServerPlayer p,CompoundTag t){p.live=t;}
}
class PactCosmeticReceiptStore{
 BODY_STORE
 static void flush(ServerPlayer p)throws IOException{
  if(++p.saves==p.failSaveAt)throw new IOException("simulated failure");
  p.disk=p.live.m_6426_();
 }
}
class ReceiptRecoveryProbe {
 static final Set<UUID> dirtyReceipts=new HashSet<>();
 static long lastSave;static boolean saved;
 static PactCosmeticAuthority.Entry catalog=new PactCosmeticAuthority.Entry("C005","fixture",50000,"fixture");
 static boolean safe(ServerPlayer p){return p!=null;}
 static PactCosmeticAuthority.Entry entry(ServerPlayer p,String code){return code.equals(catalog.code())?catalog:null;}
 static Set<String> loadedModels(ServerPlayer p){return p.loaded?Set.of(catalog.modelId()):Set.of();}
 static boolean owned(CompoundTag w,String c){return Boolean.TRUE.equals(w.m.get(PactCosmeticAuthority.ownershipKey(c)));}
 static String selector(ServerPlayer p){return "QA";}
 static String modelArgument(PactCosmeticAuthority.Entry e){return e.modelId();}
 static boolean authorize(ServerPlayer p,PactCosmeticAuthority.Entry e){p.grants++;if(p.grantOK)p.granted=true;return p.grantOK;}
 static boolean command(ServerPlayer p,String cmd){p.removes++;if(p.removeOK)p.granted=false;return p.removeOK;}
 static boolean wear(ServerPlayer p,PactCosmeticAuthority.Entry e){return p.wearOK&&p.granted;}
 static final class DetachedWallet implements PactCosmeticAuthority.Wallet{
  final CompoundTag w;DetachedWallet(CompoundTag w){this.w=w;}
  public BigInteger balance(){return (BigInteger)w.m.get("coin");}
  public boolean owned(String key){return Boolean.TRUE.equals(w.m.get(key));}
  public void setBalance(BigInteger b){w.m.put("coin",b);}
  public void setOwned(String key,boolean value){w.m.put(key,value);}
 }
 static void need(boolean b,String message){if(!b)throw new AssertionError(message);}
 static BigInteger coins(CompoundTag w){return new DetachedWallet(w).balance();}
 static void reset(){saved=false;lastSave=0;dirtyReceipts.clear();}
 static void crash(ServerPlayer p){p.live=p.disk.m_6426_();reset();}
 static void malformed(Runnable r){try{r.run();throw new AssertionError("expected malformed");}catch(IllegalArgumentException|IllegalStateException expected){}}
 public static void main(String[] args){
  reset();var p=new ServerPlayer();p.live.m_128359_("unrelated","preserve");
  need(buy(p,0,1).equals("PURCHASED")&&p.saves==2&&p.grants==1,"verified debit and terminal");
  need(coins(p.disk).equals(BigInteger.valueOf(50000))&&PactCosmeticReceiptStore.get(p.disk,0).stage()==PactCosmeticReceipt.Stage.GRANTED,"durable terminal");
  crash(p);need(buy(p,0,1).equals("PURCHASED")&&buy(p,0,2).equals("OWNED")&&p.grants==1&&coins(p.live).equals(BigInteger.valueOf(50000)),"replay after crash");
  need(p.live.m_128461_("unrelated").equals("preserve"),"unrelated data");

  reset();p=new ServerPlayer();p.failSaveAt=1;
  need(buy(p,0,11).equals("SAVE_WAIT")&&p.grants==0&&coins(p.disk).equals(BigInteger.valueOf(100000)),"no entitlement before verified debit");
  need(purchaseBlock(p).equals("SAVE_WAIT"),"block unverified new purchase");
  p.live.m.put("coin",BigInteger.valueOf(50123));p.failSaveAt=0;reconcile(p);
  need(receiptResult(p,0,11).equals("PURCHASED")&&coins(p.disk).equals(BigInteger.valueOf(50123))&&p.grants==1,"recover without overwriting progress");

  reset();p=new ServerPlayer();p.failSaveAt=2;
  need(buy(p,0,21).equals("SAVE_WAIT")&&p.granted&&PactCosmeticReceiptStore.get(p.disk,0).stage()==PactCosmeticReceipt.Stage.PENDING,"interrupted final receipt");
  crash(p);p.grantOK=false;reconcile(p);
  need(receiptResult(p,0,21).equals("GRANT_WAIT")&&p.removes==0&&p.granted,"ambiguous recovery never revokes/refunds");
  p.wearOK=true;need(settleReceipt(p,PactCosmeticReceiptStore.pending(p.live),false,false,true).equals("PURCHASED"),"explicit native wear proof finalizes");
  need(coins(p.disk).equals(BigInteger.valueOf(50000)),"no second debit");

  reset();p=new ServerPlayer();p.grantOK=false;p.removeOK=true;
  need(buy(p,0,31).equals("REFUNDED")&&coins(p.disk).equals(BigInteger.valueOf(100000))&&!owned(p.disk,"C005"),"proven revoke exact refund");
  crash(p);need(buy(p,0,31).equals("REFUNDED")&&p.removes==1&&coins(p.live).equals(BigInteger.valueOf(100000)),"no second refund");

  reset();p=new ServerPlayer();p.grantOK=false;
  need(buy(p,0,41).equals("GRANT_WAIT")&&coins(p.disk).equals(BigInteger.valueOf(50000)),"uncertain grant stays pending");
  int attempts=p.grants;
  var previous=catalog;catalog=new PactCosmeticAuthority.Entry("C005","changed",50000,"fixture");reconcile(p);
  need(p.grants==attempts&&purchaseBlock(p).equals("GRANT_WAIT"),"wrong catalog never granted");catalog=previous;
  var corrupt=p.live.m_6426_();corrupt.m_128469_(PactCosmeticReceiptStore.KEY).m_128473_("pending");
  malformed(()->PactCosmeticReceiptStore.pending(corrupt));
  var p2=p;malformed(()->PactCosmeticReceiptStore.put(p2.live,PactCosmeticReceipt.pending(42,0,catalog)));
  System.out.println("Receipt recovery: fault injection, pending, reconnect, proven refund, malformed and data safety PASS");
 }
 BODY_SERVER
}
""".replace("BODY_STORE",store).replace("BODY_SERVER",methods)
with tempfile.TemporaryDirectory() as d:
 p=Path(d)/'ReceiptRecoveryProbe.java';p.write_text(fixture)
 sources=[r/'v2/hud'/f'PactCosmetic{x}.java' for x in ('Authority','Catalog','Receipt')]
 subprocess.run(['java','-m','jdk.compiler/com.sun.tools.javac.Main','-encoding','UTF-8','-d',d,*map(str,sources),str(p)],check=True)
 subprocess.run(['java','-ea','-cp',d,'vn.isekai.ReceiptRecoveryProbe'],check=True)
