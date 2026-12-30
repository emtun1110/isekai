package vn.isekai;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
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
 static final PactCosmeticQueue purchases=new PactCosmeticQueue();
 record Pending(ServerPlayer player,Object connection,Request request){}
 static final Map<UUID,Pending> pending=new HashMap<>();
 static void resetPurchases(){purchases.clear();pending.clear();quotes.clear();rate.clear();}
 static void disconnected(ServerPlayer p){
  var waiting=pending.get(p.m_20148_());
  if(waiting!=null&&waiting.player()==p){pending.remove(p.m_20148_());purchases.cancel(p.m_20148_());}
  quotes.remove(p.f_8906_);
 }
 static String submitPurchase(ServerPlayer p,Object conn,Request r,long now){
  UUID id=p.m_20148_();
  String durable=PactCosmeticServer.receiptResult(p,r.index(),r.nonce());
  if(durable!=null)return durable;
  String replay=purchases.lookup(id,r.index(),r.nonce());
  if(replay!=null){
   if(replay.equals("PENDING")){
    var old=pending.get(id);
    if(old==null||old.player()!=p||old.connection()!=conn)return "BUSY";
    pending.put(id,new Pending(p,conn,r)); // retransmitted nonce, latest reply serial
   }
   return replay;
  }
  var q=quotes.remove(conn);
  if(q==null||!q.matches(r,now))return "EXPIRED";
  String result=purchases.offer(id,r.index(),r.nonce(),now);
  if(result.equals("PENDING"))pending.put(id,new Pending(p,conn,r));
  return result;
 }
 static void respond(ServerPlayer p,Object conn,Request r,String result,long nonce){
  if(channel!=null&&PactWire.uiCurrent(p,conn))try{
   channel.send(PacketDistributor.PLAYER.with(()->p),new State(r.serial(),r.index(),PactCosmeticServer.availableMask(p),PactCosmeticServer.ownedMask(p),result,nonce));
  }catch(RuntimeException ex){
   // Network loss cannot roll back an already completed purchase.
   System.err.println("[ISEKAI cosmetics] Purchase reply unavailable; query status after reconnect.");
  }
 }
 // One pending purchase per authenticated UUID. Revalidate connection and the
 // current price, balance, permission and model at execution, never at enqueue.
 static void drain(MinecraftServer server){
  if(!PactCosmeticServer.purchaseReady())return;
  var ticket=purchases.take(System.nanoTime());
  if(ticket==null)return;
  var job=pending.remove(ticket.player());
  String result="CANCELLED";
  try{
   if(ticket.expired(System.nanoTime()))result="EXPIRED";
   else if(job!=null&&job.request().nonce()==ticket.nonce()&&job.request().index()==ticket.index()&&job.player().m_20194_()==server&&PactWire.uiCurrent(job.player(),job.connection()))
    result=PactCosmeticServer.buy(job.player(),ticket.index(),ticket.nonce());
  }catch(RuntimeException ex){result="ERROR";}
  purchases.finish(ticket,result,System.nanoTime());
  if(job!=null)respond(job.player(),job.connection(),job.request(),result,ticket.nonce());
 }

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
     String blocked=PactCosmeticServer.purchaseBlock(p);
     if(purchases.pending(p.m_20148_()))result="BUSY";
     else if(blocked!=null)result=blocked;
     else if((PactCosmeticServer.availableMask(p)&bit)==0)result="UNAVAILABLE";
     else if((PactCosmeticServer.ownedMask(p)&bit)!=0)result="OWNED";
     else{nonce=java.util.concurrent.ThreadLocalRandom.current().nextLong(1,Long.MAX_VALUE);quotes.put(conn,new Quote(r.index(),nonce,System.nanoTime()+15_000_000_000L));result="QUOTE";}
    }else if(r.op()==2){
     result=submitPurchase(p,conn,r,System.nanoTime());nonce=r.nonce();
    }else if(r.op()==3){quotes.remove(conn);result=PactCosmeticServer.equip(p,r.index());}
    else if(r.op()==4){quotes.remove(conn);result=PactCosmeticServer.reset(p);}
    else {
     quotes.remove(conn);
     var waiting=purchases.pendingTicket(p.m_20148_());
     var last=purchases.latest(p.m_20148_());
     var durable=PactCosmeticServer.latestReceipt(p);
     if(waiting!=null){result="WAIT:"+waiting.index();nonce=waiting.nonce();}
     else if(durable!=null&&(durable.stage()==PactCosmeticReceipt.Stage.PENDING||last==null||last.nonce()==durable.nonce())){
      String state=PactCosmeticServer.receiptResult(p,durable.index(),durable.nonce());
      if(state!=null){result="LAST:"+state+":"+durable.index();nonce=durable.nonce();}
     }else if(last!=null){result="LAST:"+last.result()+":"+last.index();nonce=last.nonce();}
     else {String blocked=PactCosmeticServer.purchaseBlock(p);if(blocked!=null)result=blocked;}
    }
    respond(p,conn,r,result,nonce);
   }});ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_SERVER));
  channel.registerMessage(1,State.class,(r,b)->{b.m_130130_(r.serial());b.m_130130_(r.index());b.writeLong(r.available());b.writeLong(r.owned());b.m_130072_(r.result(),24);b.writeLong(r.nonce());},b->new State(b.m_130242_(),b.m_130242_(),b.readLong(),b.readLong(),b.m_130136_(24),b.readLong()),(r,c)->{var ctx=c.get();ctx.enqueueWork(()->PactCosmeticScreen.receive(r));ctx.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_CLIENT));
 }
}
