package vn.isekai;
import java.io.IOException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.PlayerDataStorage;

/** Receipt, ownership and coin are persisted in the same vanilla player.dat. */
final class PactCosmeticReceiptStore {
 static final String KEY="isekaiCosmeticReceiptV1";
 private static CompoundTag rows(CompoundTag w){
  if(w.m_128441_(KEY)&&!w.m_128425_(KEY,10))throw new IllegalArgumentException("cosmetic receipt type");
  return w.m_128469_(KEY);
 }
 private static String name(int index){return "model_"+index;}
 private static PactCosmeticReceipt row(CompoundTag rows,int index){
  String key=name(index);
  if(!rows.m_128441_(key))return null;
  if(!rows.m_128425_(key,8))throw new IllegalArgumentException("cosmetic receipt row");
  var r=PactCosmeticReceipt.decode(rows.m_128461_(key));
  if(r.index()!=index)throw new IllegalArgumentException("cosmetic receipt index");
  return r;
 }
 static PactCosmeticReceipt get(CompoundTag w,int index){return row(rows(w),index);}
 private static PactCosmeticReceipt pointer(CompoundTag rows,String key){
  if(!rows.m_128441_(key))return null;
  if(!rows.m_128425_(key,3))throw new IllegalArgumentException("cosmetic receipt pointer");
  int index=rows.m_128451_(key);
  if(index<0||index>=PactCosmeticCatalog.models().size())throw new IllegalArgumentException("cosmetic receipt pointer index");
  var r=row(rows,index);
  if(r==null)throw new IllegalArgumentException("cosmetic receipt pointer missing");
  return r;
 }
 static PactCosmeticReceipt latest(CompoundTag w){return pointer(rows(w),"latest");}
 static PactCosmeticReceipt pending(CompoundTag w){
  var all=rows(w);var r=pointer(all,"pending");
  if(r!=null&&r.stage()!=PactCosmeticReceipt.Stage.PENDING)throw new IllegalArgumentException("pending receipt state");
  // A lost/corrupt pointer cannot permit a second debit.
  for(String key:all.m_128431_()){
   if(key.equals("latest")||key.equals("pending"))continue;
   if(!key.matches("model_[0-9]{1,2}"))throw new IllegalArgumentException("cosmetic receipt key");
   int index=Integer.parseInt(key.substring(6));
   if(index<0||index>=PactCosmeticCatalog.models().size()||!key.equals(name(index)))throw new IllegalArgumentException("cosmetic receipt key index");
   var entry=row(all,index);
   if(entry.stage()==PactCosmeticReceipt.Stage.PENDING&&!entry.equals(r))throw new IllegalArgumentException("orphan pending receipt");
  }
  return r;
 }
 static void put(CompoundTag w,PactCosmeticReceipt r){
  var all=rows(w);
  var prior=row(all,r.index());var unresolved=pending(w);
  if(r.stage()==PactCosmeticReceipt.Stage.PENDING){
   if(unresolved!=null||prior!=null&&prior.stage()!=PactCosmeticReceipt.Stage.REFUNDED)throw new IllegalStateException("purchase already recorded");
  }else if(unresolved==null||!unresolved.equals(prior)||prior.nonce()!=r.nonce()||prior.price()!=r.price()||!prior.modelHash().equals(r.modelHash())){
   throw new IllegalStateException("receipt transition mismatch");
  }
  all.m_128359_(name(r.index()),r.encode());all.m_128405_("latest",r.index());
  if(r.stage()==PactCosmeticReceipt.Stage.PENDING)all.m_128405_("pending",r.index());else all.m_128473_("pending");
  w.m_128365_(KEY,all);
 }
 static java.nio.file.Path path(ServerPlayer p){return p.m_20194_().m_129843_(LevelResource.f_78182_).resolve("playerdata").resolve(p.m_20148_()+".dat");}
 static CompoundTag disk(ServerPlayer p)throws IOException{
  return NbtIo.m_128937_(path(p).toFile()).m_128469_("ForgeData").m_128469_("PlayerPersisted").m_128469_("isekai");
 }
 static void flush(ServerPlayer p)throws IOException{
  try{
   var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("f_11204_");
   field.setAccessible(true);
   var storage=(PlayerDataStorage)field.get(p.m_20194_().m_6846_());
   storage.m_78433_(p);
   try(var out=java.nio.channels.FileChannel.open(path(p),java.nio.file.StandardOpenOption.WRITE)){out.force(true);}
   // Vanilla can report an I/O error without propagating it. Read back the
   // exact wallet; do not grant or report success on an uncertain write.
   if(!disk(p).equals(PactGift3.wallet(p)))throw new IOException("cosmetic wallet save verification failed");
  }catch(ReflectiveOperationException|RuntimeException e){throw new IOException("cosmetic wallet save unavailable",e);}
 }
}
