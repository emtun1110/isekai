package vn.isekai;
import java.util.*;import java.math.BigInteger;import java.nio.file.*;
import net.minecraft.nbt.*;import net.minecraft.world.item.ItemStack;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.fml.common.Mod;import net.minecraftforge.eventbus.api.SubscribeEvent;import net.minecraftforge.event.server.ServerStartedEvent;import com.mojang.authlib.GameProfile;
@Mod.EventBusSubscriber(modid="isekai")
public class Audit0326Migration{
 static final UUID OWNER=UUID.fromString("05260325-0001-4000-8000-000000000001");
 static void req(boolean b,String m){if(!b)throw new AssertionError(m);}
 @SubscribeEvent public static void migrationTest(ServerStartedEvent e){
  String phase=System.getenv("AUDIT_0326_MIGRATION");if(phase==null)return;
  try{
   var s=e.getServer();var p=new ServerPlayer(s,s.m_129783_(),new GameProfile(OWNER,"Audit0326Migration"));
   var store=TreasureRestartForgeCheck.storage(s);var dir=s.m_129843_(LevelResource.f_78182_);var saved=dir.resolve("audit0326-migration-expected.dat");
   if(phase.equals("write")){
    Isekai.book(p).save("floor",new BigInteger("1075"));Isekai.book(p).save("best",new BigInteger("1090"));Isekai.book(p).save("coin",new BigInteger("1234567"));
    var wallet=PactGift3.wallet(p);wallet.m_128405_("level",85);PactGift3.save(p,wallet);
    var stage=new Stage(BigInteger.valueOf(1075),false,false);
    int slot=9;for(int family:new int[]{1,7,14,8,15}){
     var x=TowerKit.make(stage,family,12);PactGearAffixes.ensure(x);
     if(PactAwake.gear(x)){PactAwake.put(x,"L",20);PactAwake.put(x,"O",1);PactAwake.put(x,"G",2);PactAwake.put(x,"Q",3);}
     if(x.m_41776_()>0)x.m_41721_(Math.min(17,x.m_41776_()-1));
     if(slot==9)Dawn.put(x,"Lock",1);p.m_150109_().m_6836_(slot++,x);
    }
    var armor=TreasureItems.make(new TreasureLedger.Candidate(TreasureRules.standard().get(33),8));p.m_150109_().m_6836_(14,armor);
    var oldClaimed=PactTreasure.issue(p,"event:oldclaimed","gift_v");PactTreasure.confirm(p,oldClaimed,new Random(93));req(PactTreasure.claim(p,oldClaimed,0),"old chest claimed");
    var pending=PactTreasure.issue(p,"event:oldpending","gift_v");var reward=PactTreasure.confirm(p,pending,new Random(95)).get(0).payload();
    var expected=new CompoundTag();expected.m_128359_("oldClaimed",oldClaimed.toString());expected.m_128359_("pending",pending.toString());expected.m_128382_("payload",reward);for(int i=9;i<=14;i++){
      var x=p.m_150109_().m_8020_(i);expected.m_128365_("slot"+i,x.m_41739_(new CompoundTag()));expected.m_128359_("key"+i,CelestialForge.preview(x).map(CelestialForge.Key::id).orElse("native"));System.out.println("AUDIT OLD MODEL "+i+" "+PactGearIdentity.key(x)+" "+expected.m_128461_("key"+i));
     }
    NbtIo.m_128944_(expected,saved.toFile());store.m_78433_(p);
   }else{
    req(store.m_78435_(p)!=null,"old player.dat");
    req(Isekai.book(p).depth().intValue()==1075&&Isekai.book(p).coin().equals(new BigInteger("1234567"))&&PactGift3.wallet(p).m_128451_("level")==85,"progression and coins");
    var expected=NbtIo.m_128937_(saved.toFile());
    for(int i=9;i<=14;i++){
     var x=p.m_150109_().m_8020_(i);req(x.m_41739_(new CompoundTag()).equals(expected.m_128469_("slot"+i)),"exact legacy slot "+i);
     req(PactGearAffixes.grade(x)==(i==14?8:12),"grade "+i);
     var key=CelestialForge.preview(x).map(CelestialForge.Key::id).orElse("native");System.out.println("AUDIT NEW MODEL "+i+" "+PactGearIdentity.key(x)+" "+key);req(key.equals(expected.m_128461_("key"+i)),"exact old preview identity "+i);
    }
    var oldClaimed=UUID.fromString(expected.m_128461_("oldClaimed"));var pending=UUID.fromString(expected.m_128461_("pending"));
    req(PactTreasure.live(p).view(oldClaimed).claimed()>=0&&!PactTreasure.claim(p,oldClaimed,0),"old claimed replay denied");
    if(phase.equals("read")){req(Arrays.equals(PactTreasure.confirm(p,pending,new Random(100)).get(0).payload(),expected.m_128463_("payload")),"old pending payload exact");req(PactTreasure.claim(p,pending,0),"claim preserved pending");}
    req(PactTreasure.live(p).view(pending).claimed()>=0&&!PactTreasure.claim(p,pending,0),"pending claim once across restart");
    req(Pact.locked(p.m_150109_().m_8020_(9))&&PactAwake.tier(p.m_150109_().m_8020_(9))==20,"lock and forge");
    store.m_78433_(p);
   }
   System.out.println("AUDIT0326 MIGRATION "+phase.toUpperCase(Locale.ROOT)+" PASS exact gear NBT, progression, lock, forge, coin");
  }catch(Throwable t){System.out.println("AUDIT0326 MIGRATION FAIL");t.printStackTrace();}
 }
}
