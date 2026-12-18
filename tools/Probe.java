package vn.isekai;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.nbt.*;
@Mod.EventBusSubscriber(modid="isekai")
public class Probe {
 static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
 @SubscribeEvent public static void run(ServerStartedEvent event){
 try{
 var server=event.getServer();
 var p=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.fromString("77700000-0000-4000-8000-000000000000"),"TestBuyer")){
 public void m_5661_(Component c, boolean b){}
 };
 System.out.println("TEST start ready="+Realm.ready7(p));
 var g=Catalog.ALL[24];
 int count=0;
 for(var goods:Catalog.ALL)for(int lots:new int[]{1,5,10,64}){
   boolean fit=Capacity.fits(goods,lots,36);
   if(!fit && lots==1)System.out.println("TEST unavailable "+goods.key());
   if(goods.id()==24)check(fit==(lots<=36),"torch capacity");
   count++;
 }
 System.out.println("TEST catalog="+count);
 Realm.credit(p,10000);
 var initial=Isekai.book(p).coin();
 Shop14.detail(p,g);
 int price=Shop14.price(p,g);
 Shop14.trade(p,g,64,false,price);
 check(Isekai.book(p).coin().equals(initial),"overfill");
 Shop14.trade(p,g,1,false,price+1);
 check(Isekai.book(p).coin().equals(initial),"price");
 Shop14.route(p,"vbb24_1");
 String code=Shop14.quotes.get(p).code();
 Shop14.route(p,code);
 Shop14.route(p,code);
 check(initial.subtract(Isekai.book(p).coin()).intValueExact()==price,"one payment");
 check(Isekai.freeSlots(p)==35 && p.m_150109_().f_35974_.get(0).m_41613_()==64,"delivery");
 Shop14.route(p,"vbb24_1");
 code=Shop14.quotes.get(p).code();
 for(int i=1;i<36;i++) Realm.deliver(p,i,new ItemStack(Economy.item("minecraft:stone"),64));
 Shop14.route(p,code);
 check(initial.subtract(Isekai.book(p).coin()).intValueExact()==price,"full");
 for(int i=0;i<200;i++){
    p.m_150109_().m_6836_(0,ItemStack.f_41583_);
    Shop14.route(p,"vbb24_1");
    code=Shop14.quotes.get(p).code();
    Shop14.route(p,code);
    Shop14.route(p,code);
    check(initial.subtract(Isekai.book(p).coin()).intValueExact()==price*(i+2),"loop payment");
    check(p.m_150109_().f_35974_.get(0).m_41613_()==64,"loop delivery");
 }
 System.out.println("TEST loop 200 OK");
 var file=new java.io.File("probe.nbt");
 NbtIo.m_128944_(p.m_20240_(new CompoundTag()),file);
 var copy=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.fromString("77700000-0000-4000-8000-000000000000"),"TestBuyer")){
 public void m_5661_(Component c, boolean b){}
 };
 copy.m_20258_(NbtIo.m_128937_(file));
 check(Isekai.book(copy).coin().equals(Isekai.book(p).coin()),"saved coins");
 check(Isekai.freeSlots(copy)==0 && copy.m_150109_().f_35974_.get(0).m_41613_()==64,"saved bag");
 System.out.println("TEST NBT OK");
 System.out.println("TEST PASS balance="+Isekai.book(p).coin());
 }catch(Throwable e){System.out.println("TEST FAIL "+e);e.printStackTrace();}
 }
}
