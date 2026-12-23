package vn.isekai;
import com.mojang.authlib.GameProfile;
import java.util.*;
import java.math.BigInteger;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public class AppraisalShopForgeCheck {
 static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
 static PactAppraisalShop.Frame f(ServerPlayer p){return Objects.requireNonNull(PactAppraisalShop.frame(p));}
 static String command(ServerPlayer p,String op,String tail){var f=f(p);return "appraisal "+op+" "+f.session()+" "+f.revision()+tail;}
 static int doIt(ServerPlayer p,String op,String tail){return PactAppraisal.action(p,command(p,op,tail));}
 static ItemStack item(String id,int n){return new ItemStack(Economy.item("minecraft:"+id),n);}
 static ItemStack rare(int r){return TowerKit.make(new Stage(BigInteger.ONE,false,false),1,r);}
 static void pick(ServerPlayer p,int i,boolean add){check(doIt(p,"pick"," "+i+" "+(add?1:0))==1,"pick "+i);}
 static void sell(ServerPlayer p){check(doIt(p,"sell"," "+f(p).quote())==1,"sell");}
 @SubscribeEvent public static void run(ServerStartedEvent e){
  var server=e.getServer();var previous=Star.srv;var players=new ArrayList<ServerPlayer>();
  try{
   Star.srv=server;
   for(int i=0;i<5;i++){
    var p=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"ModernShop"+i));players.add(p);
    var inv=p.m_150109_();inv.m_6836_(0,item("iron_ingot",8));inv.m_6836_(1,item("iron_ingot",12));inv.m_6836_(2,item("diamond",3));
    inv.m_6836_(9,rare(5));inv.m_6836_(10,rare(6));inv.m_6836_(11,rare(12));
    p.m_8061_(EquipmentSlot.FEET,item("diamond_boots",1));p.m_8061_(EquipmentSlot.OFFHAND,item("shield",1));
    check(PactAppraisal.action(p,"appraisal open "+(100+i))==1,"open distinct session");
    var snapshot=f(p);check(snapshot.views().size()>=41&&snapshot.client()==100+i&&snapshot.views().get(0).reason().equals("Đang cầm trên tay"),"full grid and held protected");
    check(snapshot.views().get(36).reason().equals("Đang trang bị")&&snapshot.views().get(40).reason().equals("Đang trang bị"),"equipment and offhand protected");
    for(int j=0;j<36;j++)check(snapshot.views().get(j).slot()==j,"exact inventory IDs");
    check(doIt(p,"pick"," 0 0")==0&&doIt(p,"pick"," 36 0")==0&&doIt(p,"pick"," 40 0")==0,"cannot select held/equipped/offhand");
   }
   check(players.stream().map(p->f(p).session()).distinct().count()==5,"five private sessions");
   var p=players.get(0);var inv=p.m_150109_();
   // Full native ItemStack codec: preserves count, exact item ID, full damage/tag/model/affixes.
   var buf=new FriendlyByteBuf(Unpooled.buffer());try{PactAppraisalShop.encode(f(p),buf);var decoded=PactAppraisalShop.decode(buf);
    check(decoded.views().size()==f(p).views().size(),"packet number of slots");
    for(int i=0;i<decoded.views().size();i++)check(ItemStack.m_41728_(decoded.views().get(i).item(),f(p).views().get(i).item()),"packet exact stack "+i);
   }finally{buf.release();}
   // Multiple large normal stacks split into bounded packets; giant single NBT is refused before send.
   var hugeViews=new ArrayList<>(f(p).views());
   for(int i=12;i<16;i++){var big=item("iron_ingot",1);big.m_41784_().m_128385_("Payload",new int[40000]);
    hugeViews.set(i,new PactAppraisalShop.View(i,big,1,0,"",""));}
   var live=f(p);var bigFrame=new PactAppraisalShop.Frame(live.client(),live.session(),live.revision(),live.quote(),false,0,"large",List.of(),hugeViews);
   var packets=PactAppraisalShop.packets(bigFrame);check(packets.size()>1,"large inventory chunked");int offset=0;
   for(var packet:packets){var bytes=new FriendlyByteBuf(Unpooled.buffer());try{PactAppraisalShop.encode(packet,bytes);check(bytes.readableBytes()<=PactAppraisalShop.PACKET_LIMIT,"bounded packet");var piece=PactAppraisalShop.decode(bytes);check(piece.offset()==offset&&piece.total()==hugeViews.size(),"chunk order");for(var v:piece.views())check(ItemStack.m_41728_(v.item(),hugeViews.get(v.slot()).item()),"chunk keeps full NBT");offset+=piece.views().size();}finally{bytes.release();}}
   check(offset==hugeViews.size(),"all chunks complete");var giant=item("iron_ingot",1);giant.m_41784_().m_128385_("Payload",new int[150000]);hugeViews.set(12,new PactAppraisalShop.View(12,giant,1,0,"",""));
   check(PactAppraisalShop.packets(new PactAppraisalShop.Frame(live.client(),live.session(),live.revision(),0,false,0,"giant",List.of(),hugeViews)).isEmpty(),"pathological single item gracefully refused");
   var foreign=command(p,"pick"," 1 0");check(PactAppraisal.action(players.get(1),foreign)==0&&f(players.get(1)).selected().isEmpty(),"cross-player nonce rejected");
   // 1..5 independent buyers, normal click replaces, Ctrl toggles, ordinary sale is one action.
   for(var buyer:players){var cash=Isekai.book(buyer).coin();pick(buyer,1,false);pick(buyer,2,false);check(f(buyer).selected().equals(List.of(2)),"single selection replaces");pick(buyer,1,true);pick(buyer,1,true);check(f(buyer).selected().equals(List.of(2)),"Ctrl toggles off without duplicates");pick(buyer,1,true);
    var q=f(buyer);int expected=q.views().get(1).price()+q.views().get(2).price();check(q.coins()==expected&&expected>0,"server value sum");String replay=command(buyer,"sell"," "+q.quote());sell(buyer);
    check(buyer.m_150109_().m_8020_(1).m_41619_()&&buyer.m_150109_().m_8020_(2).m_41619_()&&Isekai.book(buyer).coin().equals(cash.add(BigInteger.valueOf(expected))),"exact ordinary batch credit");
    check(PactAppraisal.action(buyer,replay)==0&&Isekai.book(buyer).coin().equals(cash.add(BigInteger.valueOf(expected))),"double click/replay denied");
   }
   var cash=Isekai.book(p).coin();pick(p,9,false);pick(p,10,true);pick(p,11,true);var q=f(p);String oldSell=command(p,"sell"," "+q.quote());
   check(doIt(p,"confirm"," "+q.quote())==0,"cannot skip rare warning");sell(p);var warned=f(p);
   check(warned.confirm()&&warned.quote()!=q.quote()&&Isekai.book(p).coin().equals(cash)&&!inv.m_8020_(9).m_41619_(),"all rare items await confirmation");
   check(PactAppraisal.action(p,oldSell)==0,"old quote cannot confirm");
   check(doIt(p,"cancel","")==1&&!f(p).confirm()&&!inv.m_8020_(11).m_41619_()&&Isekai.book(p).coin().equals(cash),"cancellation safe");
   sell(p);var confirm=f(p);check(confirm.confirm(),"new confirmation");String finalCmd=command(p,"confirm"," "+confirm.quote());
   check(PactAppraisal.action(p,finalCmd)==1&&Isekai.book(p).coin().equals(cash.add(BigInteger.valueOf(confirm.coins()))),"one atomic rare confirmation");
   check(inv.m_8020_(9).m_41619_()&&inv.m_8020_(10).m_41619_()&&inv.m_8020_(11).m_41619_(),"all rare sold exactly");check(PactAppraisal.action(p,finalCmd)==0,"rare replay denied");
   // Live inventory changes revoke previous identity/revision. New identical copies cannot stand in for old refs.
   var iron=item("iron_ingot",8);inv.m_6836_(3,iron);doIt(p,"refresh","");pick(p,3,false);String moved=command(p,"sell"," "+f(p).quote());inv.m_6836_(4,iron);inv.m_6836_(3,iron.m_41777_());
   cash=Isekai.book(p).coin();check(PactAppraisal.action(p,moved)==0&&f(p).selected().isEmpty()&&Isekai.book(p).coin().equals(cash)&&inv.m_8020_(4).m_41613_()==8,"moved/replaced same-value item refused");
   pick(p,3,false);String locked=command(p,"sell"," "+f(p).quote());Dawn.put(inv.m_8020_(3),"Lock",1);
   check(PactAppraisal.action(p,locked)==0&&Pact.locked(inv.m_8020_(3))&&inv.m_8020_(3).m_41613_()==8,"locked after quote refused");
   check(doIt(p,"lock"," 3")==1&&!Pact.locked(inv.m_8020_(3)),"persistent lock unlock");check(doIt(p,"lock"," 3")==1&&Pact.locked(inv.m_8020_(3)),"persistent relock");
   pick(p,4,false);String held=command(p,"sell"," "+f(p).quote());inv.f_35977_=4;check(PactAppraisal.action(p,held)==0&&inv.m_8020_(4).m_41613_()==8,"became selected hand refused");inv.f_35977_=0;
   var quest=item("iron_ingot",2);quest.m_41784_().m_128405_("questItem",1);inv.m_6836_(5,quest);doIt(p,"refresh","");check(doIt(p,"pick"," 5 0")==0,"quest protected");
   var bag=item("shulker_box",1);inv.m_6836_(6,bag);doIt(p,"refresh","");check(doIt(p,"pick"," 6 0")==0,"container protected");
   check(doIt(p,"pick"," 999 0")==0&&doIt(p,"pick"," 3 9")==0,"malformed slot/ctrl rejected");
   int prior=0;for(int r=1;r<=12;r++){int price=PactAppraisal.price(rare(r),1);check(price>prior,"rare actual price grows "+r+" "+price+" vs "+prior);prior=price;}
   check(doIt(p,"close","")==1&&PactAppraisalShop.frame(p)==null,"close destroys session");
   System.out.println("APPRAISAL SHOP FORGE PASS 5 SESSIONS FULL NBT 27+9 B5+ SECURE SALE");
  }catch(Throwable t){System.out.println("APPRAISAL SHOP FORGE FAIL");t.printStackTrace();}finally{for(var p:players)PactAppraisalShop.close(p);Star.srv=previous;}
 }
}
