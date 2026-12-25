package vn.isekai;

import java.util.*;
import java.io.IOException;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** Client only requests confirm and claim. Server session binds owner, token,
 * single reserved reward and minimum reveal duration. No client payload is a reward. */
final class TreasureNet {
 static final long REVEAL_NANOS=3_400_000_000L;
 record Request(UUID id,int op){}
 record Reply(UUID id,int phase,int grade,String title,String detail,List<ItemStack> items){}
 record Session(UUID id,long ready,long last){}
 static final Map<ServerPlayer,Session> sessions=new WeakHashMap<>();
 static final Map<ServerPlayer,Long> ackTimes=new WeakHashMap<>();
 static final Map<ServerPlayer,LinkedHashSet<UUID>> durableAcks=new WeakHashMap<>();
 static void rememberAck(ServerPlayer p,UUID id){
  var ids=durableAcks.computeIfAbsent(p,k->new LinkedHashSet<>());
  ids.add(id);while(ids.size()>64)ids.remove(ids.iterator().next());
 }
 static void ack(ServerPlayer p,UUID id)throws IOException{
  var known=durableAcks.get(p);
  if(known==null||!known.contains(id)){
   // A prior claim might be loaded from disk or have succeeded in memory but
   // failed its first flush. Verify the saved receipt before acknowledging.
   if(!TreasurePersistence.claimSaved(p,id))TreasurePersistence.flush(p);
   rememberAck(p,id);
  }
  send(p,new Reply(id,CLAIMED,0,"Đã nhận","Phần thưởng đã được trao.",List.of()));
 }
 static final int PREVIEW=0, REVEAL=1, CLAIMED=2, ERROR=3;
 static boolean ready(long unlock,long now){return unlock>0&&now>=unlock;}
 static boolean held(ServerPlayer p,UUID id){return id.equals(TreasureToken.id(p.m_21205_(),p.m_20148_()))||id.equals(TreasureToken.id(p.m_21206_(),p.m_20148_()));}
 static boolean valid(Request r){return r.id()!=null&&r.op()>=0&&r.op()<=1;}
 static void send(ServerPlayer p,Reply r){
  if(PactWire.channel!=null&&p.f_8906_!=null)PactWire.channel.send(PacketDistributor.PLAYER.with(()->p),r);
 }
 static String detail(TreasureConfig.Definition d){
  if(d.fixed()>0)return "Ngẫu nhiên một trang bị bậc "+TreasureConfig.ROMAN.get(d.fixed()-1)+(d.fixed()>10?" • Không gồm áo giáp (tối đa X)":"");
  long total=d.weights().stream().mapToLong(Integer::longValue).sum();var s=new StringJoiner(" • ");
  for(int n=0;n<12;n++)if(d.weights().get(n)>0){
   double probability=100d*d.weights().get(n)/total;
   s.add(TreasureConfig.ROMAN.get(n)+" "+(probability<.01?"<0.01%":String.format(Locale.ROOT,"%.2f%%",probability)));
  }
  return s.toString()+(d.weights().get(10)>0||d.weights().get(11)>0?" • XI/XII không gồm áo giáp":"");
 }
 static Reply revealReply(TreasureLedger.View view)throws IOException{
  var items=new ArrayList<ItemStack>();for(var o:view.options())items.add(TreasureItems.decode(o.payload()));
  if(items.size()!=1)throw new IOException("Rương phải có đúng một phần thưởng");
  int g=view.options().get(0).grade();
  return new Reply(view.id(),REVEAL,g,"RƯƠNG BÁU • "+TreasureConfig.ROMAN.get(g-1),"Phần thưởng đã được giữ an toàn",List.copyOf(items));
 }
 static void preview(ServerPlayer p,UUID id)throws IOException{
  if(!held(p,id))throw new IllegalArgumentException("Hãy cầm đúng rương.");
  var view=PactTreasure.live(p).view(id);
  if(view.claimed()>=0)throw new IllegalArgumentException("Rương đã nhận.");
  long now=System.nanoTime();
  if(view.options().isEmpty()){
   sessions.put(p,new Session(id,0,now));
   send(p,new Reply(id,PREVIEW,view.definition().fixed(),"RƯƠNG BÁU DỊ GIỚI",detail(view.definition()),List.of()));
  }else{
   TreasurePersistence.flush(p);sessions.put(p,new Session(id,now+REVEAL_NANOS,now));
   send(p,revealReply(view));
  }
 }
 static void request(ServerPlayer p,Request r){
  if(!valid(r))return;
  var current=sessions.get(p);long now=System.nanoTime();
  if(current==null||!current.id().equals(r.id())){
   if(r.op()==1)try{
    Long last=ackTimes.get(p);if(last!=null&&now-last<200_000_000L)return;ackTimes.put(p,now);
    var known=durableAcks.get(p);if(known!=null&&known.contains(r.id())||PactTreasure.live(p).view(r.id()).claimed()>=0)ack(p,r.id());
   }catch(IOException|IllegalArgumentException ignored){}
   return;
  }
  if(now-current.last()<200_000_000L)return;
  sessions.put(p,new Session(current.id(),current.ready(),now));
  try{
   if(r.op()==0){
    if(current.ready()>0){TreasurePersistence.flush(p);send(p,revealReply(PactTreasure.live(p).view(r.id())));return;}
    if(!held(p,r.id()))throw new IllegalArgumentException("Hãy cầm đúng rương.");
    PactTreasure.confirm(p,r.id(),ThreadLocalRandom.current());TreasurePersistence.flush(p);
    var view=PactTreasure.live(p).view(r.id());
    sessions.put(p,new Session(r.id(),now+REVEAL_NANOS,now));
    send(p,revealReply(view));
   }else{
    if(!ready(current.ready(),now))throw new IllegalArgumentException("Chờ rương mở hoàn tất.");
    if(PactTreasure.live(p).view(r.id()).claimed()<0&&!PactTreasure.claim(p,r.id(),0))throw new IllegalArgumentException("Kho quà đầy.");
    ack(p,r.id());sessions.remove(p);ackTimes.put(p,now);
   }
  }catch(IOException|IllegalArgumentException ex){
   send(p,new Reply(r.id(),ERROR,0,"Chưa thể xử lý",ex instanceof IllegalArgumentException&&ex.getMessage()!=null?ex.getMessage():"Hãy báo quản trị viên.",List.of()));
  }
 }
 static void encode(Reply r,FriendlyByteBuf b){
  b.m_130077_(r.id());b.m_130130_(r.phase());b.m_130130_(r.grade());b.m_130072_(r.title(),128);b.m_130072_(r.detail(),512);
  b.m_130130_(r.items().size());for(ItemStack x:r.items())b.writeItemStack(x,false);
 }
 static Reply decode(FriendlyByteBuf b){
  UUID id=b.m_130259_();int phase=b.m_130242_(),grade=b.m_130242_();
  String title=b.m_130136_(128),detail=b.m_130136_(512);int n=b.m_130242_();
  if(phase<0||phase>3||grade<0||grade>12||n<0||n>1)throw new IllegalArgumentException("Invalid treasure frame");
  var items=new ArrayList<ItemStack>();for(int i=0;i<n;i++)items.add(b.m_130267_());
  return new Reply(id,phase,grade,title,detail,List.copyOf(items));
 }
 static void register(SimpleChannel channel){
  channel.registerMessage(15,Request.class,(r,b)->{b.m_130077_(r.id());b.m_130130_(r.op());},b->new Request(b.m_130259_(),b.m_130242_()),(r,c)->{
   var ctx=c.get();var p=ctx.getSender();if(p!=null)ctx.enqueueWork(()->request(p,r));ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_SERVER));
  channel.registerMessage(16,Reply.class,TreasureNet::encode,TreasureNet::decode,(r,c)->{
   var ctx=c.get();ctx.enqueueWork(()->TreasureScreen.receive(r));ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_CLIENT));
 }
}
