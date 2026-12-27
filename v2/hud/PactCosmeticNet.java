package vn.isekai;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
@Mod.EventBusSubscriber(modid="isekai",bus=Mod.EventBusSubscriber.Bus.MOD)
public final class PactCosmeticNet {
 static SimpleChannel channel;
 static final Map<Object,Long> rate=Collections.synchronizedMap(new WeakHashMap<>());
 record Request(int op,int index,int serial,long nonce){
  boolean valid(){return serial>0&&op>=0&&op<=4&&(op==0||op==4?index==-1:index>=0&&index<PactCosmeticCatalog.models().size())&&(op==2?nonce>0:nonce==0);}
 }
 record State(int serial,int index,long available,long owned,String result,long nonce){}
 record Quote(int index,long nonce,long deadline){
  boolean matches(Request request,long now){return request.op()==2&&request.index()==index&&request.nonce()==nonce&&now-deadline<0;}
 }
 static final Map<Object,Quote> quotes=new WeakHashMap<>(); // server thread only
 static boolean allow(Object conn){
  if(conn==null)return false;long now=System.nanoTime();
  synchronized(rate){Long old=rate.get(conn);if(old!=null&&now-old<250_000_000L)return false;rate.put(conn,now);return true;}
 }
 static void request(int op,int index,int serial,long nonce){if(channel!=null)channel.sendToServer(new Request(op,index,serial,nonce));}
 @SubscribeEvent public static void setup(FMLCommonSetupEvent e){
  channel=NetworkRegistry.newSimpleChannel(new ResourceLocation("isekai:cosmetic_shop"),()->"1","1"::equals,"1"::equals);
  channel.registerMessage(0,Request.class,(r,b)->{b.m_130130_(r.op());b.m_130130_(r.index());b.m_130130_(r.serial());b.writeLong(r.nonce());},b->new Request(b.m_130242_(),b.m_130242_(),b.m_130242_(),b.readLong()),(r,c)->{
   var ctx=c.get();var p=ctx.getSender();Object conn=p==null?null:p.f_8906_;
   if(r.valid()&&allow(conn))ctx.enqueueWork(()->{if(PactWire.uiCurrent(p,conn)){
    String result="STATUS";long nonce=0;
    if(r.op()==1){
     quotes.remove(conn);long bit=1L<<r.index();
     if((PactCosmeticServer.availableMask(p)&bit)==0)result="UNAVAILABLE";
     else if((PactCosmeticServer.ownedMask(p)&bit)!=0)result="OWNED";
     else{nonce=java.util.concurrent.ThreadLocalRandom.current().nextLong(1,Long.MAX_VALUE);quotes.put(conn,new Quote(r.index(),nonce,System.nanoTime()+15_000_000_000L));result="QUOTE";}
    }else if(r.op()==2){
     var q=quotes.remove(conn);result=q!=null&&q.matches(r,System.nanoTime())?PactCosmeticServer.buy(p,r.index()):"EXPIRED";
    }else if(r.op()==3){quotes.remove(conn);result=PactCosmeticServer.equip(p,r.index());}
    else if(r.op()==4){quotes.remove(conn);result=PactCosmeticServer.reset(p);}
    else quotes.remove(conn);
    channel.send(PacketDistributor.PLAYER.with(()->p),new State(r.serial(),r.index(),PactCosmeticServer.availableMask(p),PactCosmeticServer.ownedMask(p),result,nonce));
   }});ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_SERVER));
  channel.registerMessage(1,State.class,(r,b)->{b.m_130130_(r.serial());b.m_130130_(r.index());b.writeLong(r.available());b.writeLong(r.owned());b.m_130072_(r.result(),24);b.writeLong(r.nonce());},b->new State(b.m_130242_(),b.m_130242_(),b.readLong(),b.readLong(),b.m_130136_(24),b.readLong()),(r,c)->{var ctx=c.get();ctx.enqueueWork(()->PactCosmeticScreen.receive(r));ctx.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_CLIENT));
 }
}
