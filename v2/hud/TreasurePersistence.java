package vn.isekai;
import java.io.IOException;
import java.util.Arrays;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.PlayerDataStorage;

/** Persist the exact current player data before reporting a successful reveal
 * or claim on the real network. This uses vanilla's atomic player.dat save,
 * not a separate payout file that could diverge from the inventory. */
final class TreasurePersistence {
 static boolean claimSaved(ServerPlayer p,java.util.UUID id){
  try{
   var path=p.m_20194_().m_129843_(LevelResource.f_78182_).resolve("playerdata").resolve(p.m_20148_()+".dat");
   var saved=NbtIo.m_128937_(path.toFile()).m_128469_("ForgeData").m_128469_("PlayerPersisted").m_128469_("isekai");
   return PactTreasure.book(p.m_20148_(),saved).view(id).claimed()>=0;
  }catch(IOException|RuntimeException ex){return false;}
 }
 static void flush(ServerPlayer p)throws IOException{
  try{
   var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("f_11204_");
   field.setAccessible(true);
   var storage=(PlayerDataStorage)field.get(p.m_20194_().m_6846_());
   storage.m_78433_(p);
   var path=p.m_20194_().m_129843_(LevelResource.f_78182_).resolve("playerdata").resolve(p.m_20148_()+".dat");
   var saved=NbtIo.m_128937_(path.toFile()).m_128469_("ForgeData").m_128469_("PlayerPersisted").m_128469_("isekai");
   var live=PactGift3.wallet(p);
   if(!Arrays.equals(saved.m_128463_(PactTreasure.LEDGER),live.m_128463_(PactTreasure.LEDGER))||
      !PactGift3.inbox(saved).equals(PactGift3.inbox(live)))throw new IOException("Treasure save verification failed");
  }catch(ReflectiveOperationException ex){throw new IOException("Unable to verify player save",ex);}
 }
}
