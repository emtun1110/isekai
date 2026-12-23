package vn.isekai;

import java.math.BigInteger;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.server.ServerStartedEvent;

// Inject only into the disposable 0.3.10 and candidate QA jars.
@Mod.EventBusSubscriber(modid="isekai")
public class Legacy033 {
 @SubscribeEvent public static void verify(ServerStartedEvent event){
  try{
   var server=event.getServer();
   var p=new ServerPlayer(server,server.m_129783_(),new com.mojang.authlib.GameProfile(new UUID(33,1075),"Legacy033"));
   var world=Pact.world(p);
   boolean write="seed".equals(System.getenv("ISEKAI_LEGACY_QA"));
   var floor=BigInteger.valueOf(1075);
   var coins=new BigInteger("456789000000");
   var level=p.getCapability(com.rpgleveling.player.PlayerLevelProvider.PLAYER_LEVEL).resolve().orElseThrow();
   if(write){
    if(world.m_128441_("qaLegacy033"))throw new AssertionError("expected fresh world");
    level.setLevel(85);
    level.addXp(17);
    Isekai.set(p,"job",2);
    Isekai.book(p).save("floor",floor);
    Isekai.book(p).save("best",floor);
    Isekai.book(p).save("coin",coins);
    Pact.d(p).m_128405_("skyEpoch",2);
    Pact.d(p).m_128359_("endless/paid","1075");
    Shop14.bag(p).m_128405_("ticket",7);
    Realm.child(Isekai.data(p),"giftcode1").m_128379_("QA033",true);
    p.m_21008_(net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(Economy.item("minecraft:diamond"),3));
    world.m_128365_("qaLegacy033",p.m_20240_(new CompoundTag()));
   }else{
    if(!world.m_128441_("qaLegacy033"))throw new AssertionError("missing marker");
    p.m_20258_(world.m_128469_("qaLegacy033"));
    PactFrontier.migrate(p);
   }
   if(!Isekai.book(p).depth().equals(floor)||!Isekai.book(p).best().equals(floor)
     ||!"1075".equals(Pact.d(p).m_128461_("endless/paid")))throw new AssertionError("floor "+Isekai.book(p).depth());
   if(level.getLevel()!=85||level.getXp()!=17||Isekai.val(p,"job")!=2||!Isekai.book(p).coin().equals(coins)
      ||Realm.get(Shop14.bag(p),"ticket")!=7||!Realm.child(Isekai.data(p),"giftcode1").m_128471_("QA033")
      ||p.m_21205_().m_41613_()!=3||p.m_21205_().m_41720_()!=Economy.item("minecraft:diamond"))
    throw new AssertionError("legacy character "+level.getLevel()+" xp="+level.getXp()+" item="+p.m_21205_());
   System.out.println("LEGACY033 "+System.getenv("ISEKAI_LEGACY_QA")+" FLOOR 1075 LEVEL 85 PASS");
  }catch(Throwable t){System.out.println("LEGACY033 FAIL "+t);t.printStackTrace();}
 }
}
