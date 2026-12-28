package vn.isekai;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class WorldExploreClientQA{
 static int stage,ticks;static final Path OUT=Path.of("world-explore-evidence");
 static void need(boolean yes,String s){if(!yes)throw new AssertionError(s);}
 static void shot(String name)throws Exception{Files.createDirectories(OUT);try(var img=Screenshot.m_92279_(Minecraft.m_91087_().m_91385_())){img.m_85066_(OUT.resolve(name+".png"));}}
 static void fail(Throwable e){e.printStackTrace();try{Files.createDirectories(OUT);Files.writeString(OUT.resolve("FAILED.txt"),e.toString());}catch(Exception ignored){}stage=99;}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!Boolean.getBoolean("isekai.worldclient.qa")||stage==99)return;
  var mc=Minecraft.m_91087_();
  try{
   if(stage==0&&mc.f_91080_ instanceof TitleScreen&&++ticks>60){PactAtlas.open(mc,0);stage=1;}
   else if(stage==2&&mc.f_91080_ instanceof PactAtlas a){
    var entry=a.shownRows.stream().filter(x->x.cmd().equals(PactWorldExploreScreen.ENTRY)).findFirst().orElseThrow();
    need(PactIndex.all.stream().filter(x->x.cmd().equals(PactWorldExploreScreen.ENTRY)).count()==2,"home/world entries");
    a.pick(entry);need(mc.f_91080_ instanceof PactWorldExploreScreen,"actual route");
    var w=(PactWorldExploreScreen)mc.f_91080_;w.waiting=11;w.last=System.nanoTime();
    PactWorldExploreScreen.receive(new PactWorldExploreNet.State(10,"stale"));need(!w.detail.equals("stale"),"stale ignored");
    PactWorldExploreScreen.receive(new PactWorldExploreNet.State(11,"THẾ GIỚI • SỰ KIỆN GẦN BẠN\nVùng: Rừng Cổ\nMưa sao • Còn 180s\nX 540 • Z 287 • Thu thập dấu tích\nNHIỆM VỤ CHILL TUẦN • Làm mới thứ Hai 00:00 VN\nCâu cá • 2/8\nKhai thác quặng tự nhiên • 3/18\nKhám phá biome mới • 2/3\nGhi nhận bộ sưu tập • 4/5\nHoàn tất cả 4 • Rương tuần\nLỊCH & BÍ ẨN\nSự kiện được xét mỗi phút; theo vùng, giờ và độ an toàn.\nDi tích mới chỉ sinh ở vùng chưa khám phá."));
    need(w.detail.contains("Mưa sao"),"snapshot accepted");stage=3;
   }else if(stage==4&&mc.f_91080_ instanceof PactWorldExploreScreen w){
    w.m_6050_(0,0,-1);need(w.scroll>=0,"scroll valid");w.m_6375_(w.x()+15,w.buttonY()+8,0);need(mc.f_91080_ instanceof PactAtlas,"back click");
    Files.writeString(OUT.resolve("PASS.txt"),"Native title-screen Atlas home -> Khám Phá route, real screen rendering with QA-only snapshot, stale reply rejected, back PASS.");stage=99;
   }
  }catch(Throwable ex){fail(ex);}
 }
 @SubscribeEvent public static void render(ScreenEvent.Render.Post e){
  if(!Boolean.getBoolean("isekai.worldclient.qa")||stage==99)return;
  try{if(stage==1&&e.getScreen() instanceof PactAtlas){shot("home-explore");stage=2;}else if(stage==3&&e.getScreen() instanceof PactWorldExploreScreen){shot("explore-snapshot");stage=4;}}catch(Throwable t){fail(t);}
 }
}
