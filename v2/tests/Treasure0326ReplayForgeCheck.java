package vn.isekai;
import java.util.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import com.mojang.authlib.GameProfile;
@Mod.EventBusSubscriber(modid="isekai")
public class Treasure0326ReplayForgeCheck {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 @SubscribeEvent public static void probe0326Replay(ServerStartedEvent e){
  try{
   var s=e.getServer();var p=new ServerPlayer(s,s.m_129783_(),new GameProfile(UUID.randomUUID(),"ReplayWriteCheck"));
   var id=PactTreasure.issue(p,"event:replay:one","mystery");PactTreasure.confirm(p,id,new Random(123));check(PactTreasure.claim(p,id,0),"initial actual reward");TreasureNet.request(p,new TreasureNet.Request(id,1));check(TreasurePersistence.claimSaved(p,id),"first acknowledgement persists actual claim");
   var path=s.m_129843_(LevelResource.f_78182_).resolve("playerdata").resolve(p.m_20148_()+".dat");
   var before=p.m_150109_().m_8020_(0).m_41777_();byte[] ledger=PactGift3.wallet(p).m_128463_(PactTreasure.LEDGER);
   var attr=Files.readAttributes(path,BasicFileAttributes.class);int replaced=0,modified=0;long start=System.nanoTime();
   // Bounded isolated replay probe: twelve duplicate confirmations, no real socket, no external server.
   for(int i=0;i<12;i++){
    TreasureNet.ackTimes.remove(p);TreasureNet.request(p,new TreasureNet.Request(id,1));
    var next=Files.readAttributes(path,BasicFileAttributes.class);
    if(!Objects.equals(attr.fileKey(),next.fileKey()))replaced++;
    if(!attr.lastModifiedTime().equals(next.lastModifiedTime()))modified++;
    attr=next;check(ItemStack.m_150942_(before,p.m_150109_().m_8020_(0)),"reward exactly unchanged");
   }
   check(Arrays.equals(ledger,PactGift3.wallet(p).m_128463_(PactTreasure.LEDGER)),"ledger unchanged, no double pay");
   check(replaced==0&&modified==0,"duplicate acknowledgements do not write player.dat");
   System.out.printf(Locale.ROOT,"TREASURE 0326 REPLAY FORGE PASS repeats=12 replaced=%d modified=%d elapsedMs=%.3f noDoublePay=true%n",replaced,modified,(System.nanoTime()-start)/1e6);
  }catch(Throwable t){t.printStackTrace();System.out.println("TREASURE 0326 REPLAY FORGE FAIL");}
 }
}
