package vn.isekai;
import java.util.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.authlib.GameProfile;

@Mod.EventBusSubscriber(modid="isekai")
public class TreasureServerForgeCheck {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 @SubscribeEvent public static void run(ServerStartedEvent event){
  try{
   var server=event.getServer();
   var p=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"TreasureTest"));
   var other=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"OtherTest"));
   UUID id=PactTreasure.issue(p,"event:forge:1","gift_v");
   check(id!=null&&id.equals(PactTreasure.issue(p,"event:forge:1","gift_v")),"issue once");
   var token=p.m_150109_().m_8020_(0);
   check(TreasureToken.id(token,p.m_20148_()).equals(id)&&TreasureToken.id(token,other.m_20148_())==null,"bound native item");
   check(PactTreasure.live(p).view(id).options().isEmpty(),"preview does not roll");
   var result=PactTreasure.confirm(p,id,new Random(1));
   check(result.size()==1&&result.get(0).grade()==5,"confirm reserves real reward");
   check(PactTreasure.confirm(p,id,new Random(2)).equals(result),"confirmation idempotent");
   check(PactTreasure.live(p).view(id).claimed()<0,"confirm never pays");
   TreasureNet.sessions.put(p,new TreasureNet.Session(id,System.nanoTime()+5_000_000_000L,0));
   TreasureNet.request(p,new TreasureNet.Request(id,1));
   check(PactTreasure.live(p).view(id).claimed()<0,"server rejects early claim independently of client");
   TreasureNet.request(p,new TreasureNet.Request(UUID.randomUUID(),1));
   check(PactTreasure.live(p).view(id).claimed()<0,"stale foreign id rejected");
   var expected=TreasureItems.decode(result.get(0).payload());
   for(int i=1;i<36;i++)p.m_150109_().m_6836_(i,new ItemStack(Economy.item("minecraft:stone"),64));
   check(PactTreasure.claim(p,id,0),"claim");
   check(!PactTreasure.claim(p,id,0),"duplicate blocked");
   check(PactTreasure.live(p).view(id).claimed()==0,"receipt persists");
   check(p.m_150109_().m_8020_(0).m_41619_()||ItemStack.m_150942_(p.m_150109_().m_8020_(0),expected),"token removed or reward inserted");
   check(PactTreasure.live(p).visible().isEmpty(),"no unopened chest");
   check(PactAppraisal.reason(p,1,token).contains("rương")||PactAppraisal.reason(p,1,token).contains("Rương"),"no appraisal");
   check(PactGearIdentity.protectRepair(token),"protected token");
   var gift=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"GiftChests"));
   var dir=java.nio.file.Files.createTempDirectory("gift-treasure");
   var file=dir.resolve("giftcode.txt");
   java.nio.file.Files.writeString(file,"VIP2026=3000 xu, 7 vethuong, 3 vecaocap, 1 chest:gift_v\nISEKAI2026=2000 xu, 5 vethuong, 2 vecaocap, 1 chest:gift_v\nVONGTINH=1000 xu, 4 vethuong, 2 vecaocap, 1 chest:gift_v\n");
   var journal=new PactGiftJournal(PactGiftJournal.path(dir));
   for(String code:List.of("VIP2026","ISEKAI2026","VONGTINH"))check(PactGift3.redeem(gift,code,file,journal,java.time.Instant.now()).startsWith("Đã nhận"),"gift chest "+code);
   check(PactTreasure.live(gift).visible().size()==3,"three chest receipts");
   var types=new HashSet<String>();
   for(var r:PactTreasure.live(gift).visible()){
    var options=PactTreasure.confirm(gift,r.id(),new Random(6));
    check(options.get(0).grade()==5&&types.add(options.get(0).entry().type()),"random V no shared type");
    check(PactTreasure.claim(gift,r.id(),0),"gift chest claim");
   }
   check(PactGift3.redeem(gift,"VIP2026",file,journal,java.time.Instant.now()).contains("đã dùng"),"gift not reset");
   check(PactGift3.wallet(gift).m_128461_("big_coin").equals("6000"),"gift currency preserved");
   var full=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"FullChestBag"));
   for(int i=0;i<36;i++)full.m_150109_().m_6836_(i,new ItemStack(Economy.item("minecraft:stone"),64));
   UUID fullId=PactTreasure.issue(full,"event:fullbag","gift_v");
   check(PactGift3.inbox(PactGift3.wallet(full)).size()==1,"full bag holds chest token in mail");
   check(PactTreasure.live(full).view(fullId).claimed()<0,"entitlement durable before token delivered");
   full.m_150109_().m_6836_(0,ItemStack.f_41583_);PactGift3.deliver(full);
   check(fullId.equals(TreasureToken.id(full.m_150109_().m_8020_(0),full.m_20148_())),"actual token delivered from mail");
   PactTreasure.confirm(full,fullId,new Random(2));check(PactTreasure.claim(full,fullId,0),"claim with full bag replaces token");
   check(PactGearAffixes.grade(full.m_150109_().m_8020_(0))==5,"reward real grade");
   System.out.println("TREASURE SERVER FORGE PASS");
  }catch(Throwable err){System.out.println("TREASURE SERVER FORGE FAIL");err.printStackTrace();}
 }
}
