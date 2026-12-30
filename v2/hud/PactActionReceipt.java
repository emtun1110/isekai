package vn.isekai;
import java.io.IOException;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Latest private appraisal/spin receipt. The wallet, items and result share one player.dat. */
final class PactActionReceipt {
 static final String KEY="isekaiActionReceiptV1";
 static final String APPRAISAL="appraisal",ORBIT="orbit",SKILL="skill";
 static final String WAIT="Đang đối soát giao dịch; không xác nhận lại.";
 enum Stage{PAID,COMMITTED,DONE}
 record Entry(String token,int kind,int amount,int cost,long time,Stage stage,String detail){
  Entry {
   if(token==null||!token.matches("[0-9a-f]{32}")||kind<0||kind>31||amount<1||amount>2304||cost<0||
       time<=0||stage==null||detail==null||detail.length()>1800||detail.chars().anyMatch(c->c<32))
    throw new IllegalArgumentException("invalid action receipt");
  }
  Entry result(Stage next,String text){return new Entry(token,kind,amount,cost,time,next,PactGearDetail.clean(text,1800));}
 }
 static boolean validKey(String key){return APPRAISAL.equals(key)||ORBIT.equals(key)||SKILL.equals(key);}
 static Entry get(ServerPlayer p,String key){
  if(!validKey(key))throw new IllegalArgumentException("action receipt type");
  var w=PactGift3.wallet(p);
  if(w.m_128441_(KEY)&&!w.m_128425_(KEY,10))throw new IllegalArgumentException("action receipt root");
  var root=w.m_128469_(KEY);
  if(!root.m_128441_(key))return null;
  if(!root.m_128425_(key,10))throw new IllegalArgumentException("action receipt row");
  var t=root.m_128469_(key);
  for(String name:List.of("kind","amount","cost","stage"))if(!t.m_128425_(name,3))throw new IllegalArgumentException("action receipt integer");
  if(!t.m_128425_("time",4)||!t.m_128425_("token",8)||!t.m_128425_("detail",8))throw new IllegalArgumentException("action receipt field");
  int stage=t.m_128451_("stage");if(stage<0||stage>=Stage.values().length)throw new IllegalArgumentException("action receipt stage");
  var entry=new Entry(t.m_128461_("token"),t.m_128451_("kind"),t.m_128451_("amount"),t.m_128451_("cost"),t.m_128454_("time"),Stage.values()[stage],t.m_128461_("detail"));
  if(APPRAISAL.equals(key)&&(entry.kind!=0||entry.stage==Stage.PAID)||ORBIT.equals(key)&&(entry.kind>19||entry.amount!=1&&entry.amount!=5&&entry.amount!=10)||
      SKILL.equals(key)&&(entry.amount>10||entry.cost<=0||entry.stage==Stage.PAID))
   throw new IllegalArgumentException("action receipt mismatch");
  return entry;
 }
 static void put(ServerPlayer p,String key,Entry e){
  if(!validKey(key))throw new IllegalArgumentException("action receipt type");
  var w=PactGift3.wallet(p);var root=w.m_128469_(KEY);var t=new CompoundTag();
  t.m_128359_("token",e.token);t.m_128405_("kind",e.kind);t.m_128405_("amount",e.amount);t.m_128405_("cost",e.cost);
  t.m_128356_("time",e.time);t.m_128405_("stage",e.stage.ordinal());t.m_128359_("detail",e.detail);
  root.m_128365_(key,t);w.m_128365_(KEY,root);
 }
 static void verifyInventory(ServerPlayer p)throws IOException{
  var full=NbtIo.m_128937_(PactCosmeticReceiptStore.path(p).toFile());
  if(!full.m_128425_("Inventory",9))throw new IOException("saved inventory missing");
  var saved=new ItemStack[41];Arrays.fill(saved,ItemStack.f_41583_);
  var seen=new BitSet();
  for(var raw:full.m_128437_("Inventory",10)){
   var tag=(CompoundTag)raw;int n=tag.m_128451_("Slot")&255;
   int slot=n>=0&&n<36?n:n>=100&&n<=103?36+n-100:n==150?40:-1;
   if(slot<0||seen.get(slot))throw new IOException("unexpected saved inventory slot");
   seen.set(slot);saved[slot]=ItemStack.m_41712_(tag);
  }
  for(int i=0;i<41;i++)if(!ItemStack.m_41728_(saved[i],p.m_150109_().m_8020_(i)))throw new IOException("inventory readback slot "+i);
 }
 static boolean persist(ServerPlayer p,String key,Entry e){
  try{
   put(p,key,e);PactCosmeticReceiptStore.flush(p);verifyInventory(p);return true;
  }catch(IOException|RuntimeException ex){
   com.mojang.logging.LogUtils.getLogger().warn("Player action receipt not verified: "+key,ex);return false;
  }
 }
 static boolean settle(ServerPlayer p,String key,Entry e){
  if(e.stage==Stage.DONE)return true;
  if(e.stage!=Stage.COMMITTED)return false;
  var done=e.result(Stage.DONE,e.detail);
  if(persist(p,key,done))return true;
  put(p,key,e);return false; // No repeated mutation, only a later save verification.
 }
 static boolean available(ServerPlayer p,String key){
  try{var e=get(p,key);if(e==null||e.stage==Stage.DONE)return true;if(e.stage==Stage.COMMITTED)settle(p,key,e);return false;}catch(RuntimeException bad){return false;}
 }
 static String label(Entry e){
  return e==null?"Chưa có giao dịch":"Mã "+e.token.substring(0,12)+" • "+PactCollection.shopTime(e.time)+" • "+switch(e.stage){
   case PAID->"Đang chờ kết quả";case COMMITTED->"Đang đối soát";case DONE->"Đã lưu biên nhận";}+" • "+e.detail;
 }
 static String appraisalSummary(PactAppraisal.Quote q){
  var out=new StringJoiner(" • ","Đã bán "+q.rows().stream().mapToInt(PactAppraisal.Row::qty).sum()+" món • +"+q.coins()+" xu • ","");
  for(var r:q.rows())out.add(PactGearDetail.clean(r.saved().m_41786_().getString(),64)+" ×"+r.qty());
  return PactGearDetail.clean(out.toString(),1800);
 }
}
