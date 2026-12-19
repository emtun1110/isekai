package vn.isekai;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.authlib.GameProfile;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.server.ServerStartedEvent;

@Mod.EventBusSubscriber(modid="isekai")
public class Upgrade222 {
 @SubscribeEvent public static void verify(ServerStartedEvent event){
  try{
   var server=event.getServer();
   var p=new ServerPlayer(server,server.m_129783_(),new GameProfile(new UUID(222,1),"Check222")){
    @Override public void m_213846_(net.minecraft.network.chat.Component message){System.out.println("Test chat: "+message.getString());}
   };
   var sb=server.m_129896_();
   server.m_129892_().m_230957_(server.m_129893_(),"function i2:load");
   sb.m_83471_("Check222",sb.m_83477_("i2coin")).m_83402_(337);
   var names=new java.util.HashSet<String>();
   for(int fl=5;fl<=500;fl+=5){
    var st=new Stage(java.math.BigInteger.valueOf(fl),false,false);
    if(!names.add(Rift.title(st).split(" • ")[0]))throw new AssertionError("boss name");
    if(Titan.total(st,1)!=Math.round(Titan.solo(st)*(fl<=400?1.2:1.0)))throw new AssertionError("HP "+fl);
   }
   System.out.println("BOSS310 PASS");
   String data=PactStatus.summary(p);
   if(!data.contains("337 Tinh sa"))throw new AssertionError(data);
   for(int i=1;i<=17;i++)Pact.panel(p,i,true);
   if(PactIndex.valid("rut kho",0)||PactIndex.raid(99,9))throw new AssertionError("range");
   if(PactMarket.valid(1,10,2,5,60)||PactMarket.valid(1,10,1,10,60)||PactMarket.valid(1,10,1,5,0)||!PactMarket.valid(1,10,1,5,10))throw new AssertionError("price");
   for(int type=0;type<2;type++){
    for(int roll=0;roll<100;roll++)if(Luck.draw(type,Luck.guarantee[type]-1,roll)<5)throw new AssertionError("guarantee");
    var bag=new net.minecraft.nbt.CompoundTag();
    if(Luck.spin(bag,type,0)!=-1)throw new AssertionError("empty");
    Shop14.add(bag,Luck.key[type],1);
    if(Luck.spin(bag,type,0)!=0||Luck.spin(bag,type,0)!=-1||Realm.get(bag,"total")!=1)throw new AssertionError("ticket");
   }
   for(var odds:Luck.crates)if(java.util.Arrays.stream(odds).sum()!=100)throw new AssertionError("crate");
   PactStatus.watch(p,29);
   if(!PactStatus.summary(p).contains("Vé thường"))throw new AssertionError("wallet");
   PactStatus.watch(p,16);
   PactStatus.summary(p);
   System.out.println("LUCK300 PASS");
   var level=Isekai.tower(server);
   var cache=new ArenaCache();
   for(int floor:new int[]{5,15,55,105,500,525}){
    var stage=new Stage(java.math.BigInteger.valueOf(floor),false,false);
    var room=new Isekai.Room(7,stage,true);
    if(!cache.prepare(level,room))throw new AssertionError("build "+floor);
    String wall=PactSummit.walls[PactSummit.theme(stage)];
    if(Isekai.at(level,room,"execute if block ~15 80 ~ "+wall)==0||
       Isekai.at(level,room,"execute if block ~14 80 ~ air")==0||
       Isekai.at(level,room,"execute if block ~14 79 ~ air")!=0)throw new AssertionError("ring "+floor);
    if(!cache.prepare(level,room))throw new AssertionError("repeat");
    System.out.println("SUMMIT300 "+floor+" "+Rift.title(stage)+" "+wall);
   }
   System.out.println("CACHE300 "+cache.hits);
   if(cache.hits<1)throw new AssertionError("cache");
   if(Boolean.getBoolean("testAuction230")){
    var board=server.m_129896_();
    board.m_83471_("#world",board.m_83477_("i2auction")).m_83402_(60);
    board.m_83471_("#world",board.m_83477_("i2lot")).m_83402_(123);
    board.m_83471_("#world",board.m_83477_("i2bid")).m_83402_(0);
    board.m_83471_("Check222",board.m_83477_("i2held")).m_83402_(0);
    if(PactMarket.bid(p,123,5)!=1||PactStatus.personal(p,"coin")!=332)throw new AssertionError("hold");
    if(PactMarket.bid(p,123,5)!=0||PactStatus.personal(p,"coin")!=332)throw new AssertionError("duplicate");
    if(PactMarket.bid(p,122,10)!=0||PactStatus.personal(p,"coin")!=332)throw new AssertionError("lot");
    if(PactMarket.bid(p,123,10)!=1||PactStatus.personal(p,"coin")!=327)throw new AssertionError("increment");
    System.out.println("AUCTION230 PASS");
   }
   var buyer=new ServerPlayer(server,server.m_129783_(),new GameProfile(new UUID(300,1),"Forge300")){
    @Override public void m_213846_(net.minecraft.network.chat.Component message){}
   };
   var scores=server.m_129896_();
   scores.m_83471_("Forge300",scores.m_83477_("i2coin")).m_83402_(14);
   for(String key:new String[]{"i2pending","i2qforge0"})scores.m_83471_("Forge300",scores.m_83477_(key)).m_83402_(0);
   var source=server.m_129893_().m_81329_(buyer).m_81324_();
   if(scores.m_83477_("i2qforge0")==null){
    server.m_129892_().m_230957_(source,"function i2:try/201");
    if(PactStatus.personal(buyer,"coin")!=14||PactStatus.personal(buyer,"pending")!=0)throw new AssertionError("missing queue");
    server.m_129892_().m_230957_(source,"function i2:load");
   }
   for(int id:new int[]{248,201,201})server.m_129892_().m_230957_(source,"function i2:try/"+id);
   if(PactStatus.personal(buyer,"coin")!=0||PactStatus.personal(buyer,"pending")!=1||
      PactStatus.personal(buyer,"qforge0")!=1||!PactMarket.mailbox(buyer).contains("Ban Mai"))throw new AssertionError("purchase "+PactStatus.summary(buyer)+" "+PactMarket.mailbox(buyer));
   System.out.println("FORGE300 PASS");
   Realm.credit(p,5000);
   var wallet=Isekai.book(p).coin();
   if(PactStore.buy(p,0,0)!=0||PactStore.buy(p,0,65)!=0||PactStore.buy(p,0,5)!=1||
      !Isekai.book(p).coin().equals(wallet.subtract(java.math.BigInteger.valueOf(86)))||PactStatus.personal(p,"qshop0")<5)throw new AssertionError("basket");
   int before=Realm.get(Shop14.bag(p),"total");
   if(PactStore.spin(p,2,10)!=1||PactStore.buy(p,21,5)!=1||PactStore.spin(p,1,5)!=1||Realm.get(Shop14.bag(p),"total")!=before+15)throw new AssertionError("spin");
   System.out.println("STORE310 PASS");
   System.out.println("UPGRADE300 PASS "+data);
  }catch(Throwable t){System.out.println("UPGRADE300 FAIL "+t);t.printStackTrace();}
 }
}
