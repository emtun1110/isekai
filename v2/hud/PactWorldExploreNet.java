package vn.isekai;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Read-only server snapshot; never accepts coordinates, rewards or arbitrary commands from client. */
@Mod.EventBusSubscriber(modid="isekai",bus=Mod.EventBusSubscriber.Bus.MOD)
public final class PactWorldExploreNet{
 static SimpleChannel channel;
 static final Map<Object,Long> rate=Collections.synchronizedMap(new WeakHashMap<>());
 record Request(int serial){}
 record State(int serial,String text){}
 static boolean allow(Object c){
  if(c==null)return false;long now=System.nanoTime();
  synchronized(rate){Long last=rate.get(c);if(last!=null&&now-last<1_000_000_000L)return false;rate.put(c,now);return true;}
 }
 static String snapshot(ServerPlayer p){
  var w=PactWorldChill.state(p);var l=p.m_284548_();StringBuilder s=new StringBuilder();
  s.append("THẾ GIỚI • SỰ KIỆN GẦN BẠN\n");
  if(l!=l.m_7654_().m_129783_())s.append("Trở về thế giới chính để tham gia.\n");
  else{
   String region=PactWorldDirector.regionName(PactWorldRules.region(PactWildEvents.biome(l,p.m_20183_())));
   s.append("Vùng: ").append(region).append('\n');
   var events=PactWorldEventData.get(l).events().stream().filter(e->PactWorldEventData.close(e.pos(),p.m_20183_(),160)).toList();
   if(events.isEmpty())s.append("Chưa có sự kiện gần đây. Tiếp tục khám phá.\n");
   for(var e:events){
    long seconds=Math.max(0,((e.active()?e.expires():e.due())-l.m_46467_()+19)/20);
    s.append(e.kind().label).append(" • ").append(e.active()?"Còn ":"Mở sau ").append(seconds).append("s\n");
    s.append("X ").append(e.pos().m_123341_()).append(" • Z ").append(e.pos().m_123343_()).append(" • ").append(e.kind().danger?"Tinh anh "+e.difficulty()+"/5":"Thu thập dấu tích").append('\n');
   }
  }
  s.append("NHIỆM VỤ CHILL TUẦN • Làm mới thứ Hai 00:00 VN\n");
  String[] names={"Câu cá","Khai thác quặng tự nhiên","Khám phá biome mới","Ghi nhận bộ sưu tập"};
  for(int i=0;i<4;i++){
   s.append(names[i]).append(" • ").append(w.count(i)).append('/').append(w.goals[i]).append((w.paid&(1<<i))!=0?" · Đã nhận":"").append('\n');
  }
  s.append("Hoàn tất cả 4 • Rương tuần").append((w.paid&16)!=0?" · Đã nhận":"").append('\n');
  s.append("LỊCH & BÍ ẨN\n");
  s.append("Sự kiện được xét mỗi phút; theo vùng, giờ và độ an toàn.\n");
  s.append("Di tích và hầm ngục nhỏ sinh ở vùng đất mới. Rương bí mật chỉ nhận khi khám phá.");
  return s.toString();
 }
 static void request(int serial){if(channel!=null)channel.sendToServer(new Request(serial));}
 @SubscribeEvent public static void setup(FMLCommonSetupEvent e){
  channel=NetworkRegistry.newSimpleChannel(new ResourceLocation("isekai:world_explore0334"),()->"1","1"::equals,"1"::equals);
  channel.registerMessage(0,Request.class,(r,b)->b.m_130130_(r.serial()),b->new Request(b.m_130242_()),(r,c)->{
   var ctx=c.get();var p=ctx.getSender();Object conn=p==null?null:p.f_8906_;
   if(r.serial()>0&&allow(conn))ctx.enqueueWork(()->{if(PactWire.uiCurrent(p,conn))channel.send(PacketDistributor.PLAYER.with(()->p),new State(r.serial(),snapshot(p)));});
   ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_SERVER));
  channel.registerMessage(1,State.class,(r,b)->{b.m_130130_(r.serial());b.m_130072_(r.text(),4096);},b->new State(b.m_130242_(),b.m_130136_(4096)),(r,c)->{
   var ctx=c.get();ctx.enqueueWork(()->PactWorldExploreScreen.receive(r));ctx.setPacketHandled(true);
  },Optional.of(NetworkDirection.PLAY_TO_CLIENT));
 }
}
