package vn.isekai;
import java.nio.file.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class PortraitStudio extends Screen {
 static final Path out=Path.of("portraits-out");
 static final boolean enabled=Files.isRegularFile(Path.of("ISEKAI-PORTRAIT-QA"));
 static volatile int slot=-2,ack=-2;
 static int ticks;
 static Object session;
 static final java.util.List<BufferedImage> taken=new java.util.ArrayList<>();
 final int index;
 int frames;
 long start=System.nanoTime();
 PortraitStudio(int i){super(net.minecraft.network.chat.Component.m_237113_("QA"));index=i;}
 public boolean m_7043_(){return false;}
 static void status(String msg){
  System.out.println("Portrait QA "+msg);
  try{Files.createDirectories(out);Files.writeString(out.resolve("progress.txt"),msg+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception ignored){}
 }
 @SubscribeEvent public static void server(TickEvent.PlayerTickEvent e){
  if(!enabled||e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p)||slot!=ack||slot>=58)return;
  var server=p.m_20194_();
  if(!(server instanceof net.minecraft.client.server.IntegratedServer)||server.m_6846_().m_11314_().size()!=1||!server.m_6846_().m_11314_().contains(p))return;
  var root=server.m_129843_(net.minecraft.world.level.storage.LevelResource.f_78182_).toAbsolutePath().normalize();
  if(!root.equals(Path.of("saves","ISEKAI-Portrait-QA").toAbsolutePath().normalize()))return;
  if(session!=null&&session!=server)return;session=server;
  if(++ticks%40!=0)return;
  if(slot==-2){
   if(ticks<400)return;
   if(Long.bitCount(PactCosmeticServer.availableMask(p))!=58){status("Waiting for 58 authorized models and locked YSM config");return;}
   slot=-1;return;
  }
  if(slot==57){status("Review images: "+(taken.size()-1)+"/58 accepted");slot=58;return;}
  int i=slot+1;
  var wallet=PactGift3.wallet(p).m_6426_();
  new Journey(wallet).save("coin",java.math.BigInteger.valueOf(30000000));
  PactGift3.save(p,wallet);
  String result=PactCosmeticServer.buy(p,i);
  if(!result.equals("OWNED")&&!result.equals("PURCHASED")){status("Buy "+i+" "+result);return;}
  if(!"EQUIPPED".equals(PactCosmeticServer.equip(p,i))){status("Equip failed "+i);return;}
  slot=i;
 }
 @SubscribeEvent public static void client(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;
  var mc=Minecraft.m_91087_();
  if(mc.f_91074_==null||mc.f_91080_!=null)return;
  if(enabled&&slot!=ack&&slot<58&&mc.m_91092_()!=null)mc.m_91152_(new PortraitStudio(slot));
  if(!enabled&&Boolean.getBoolean("isekai.captureTest")&&Files.exists(Path.of("capture-test"))&&!Files.exists(out.resolve("progress.txt")))mc.m_91152_(new PortraitStudio(-1));
 }
 public void m_88315_(GuiGraphics g,int mx,int my,float partial){
  try{
   int w=f_96543_,h=f_96544_,side=Math.min(w,h);
   g.m_280509_(0,0,w,h,0xff101d31);
   var mc=Minecraft.m_91087_();
   for(var m:InventoryScreen.class.getDeclaredMethods())if(java.lang.reflect.Modifier.isStatic(m.getModifiers())&&m.getParameterCount()==7&&m.getParameterTypes()[0]==GuiGraphics.class&&m.getParameterTypes()[4]==float.class){
    m.setAccessible(true);m.invoke(null,g,w/2,h/2+side*32/100,side*32/100,0f,0f,mc.f_91074_);break;
   }
   if(++frames<15||System.nanoTime()-start<4000000000L)return;
   Files.createDirectories(out);
   try(var im=Screenshot.m_92279_(mc.m_91385_())){
    Path temp=Files.createTempFile(out,"frame",".png");
    try{
     im.m_85066_(temp);var raw=ImageIO.read(temp.toFile());
     int n=Math.min(raw.getWidth(),raw.getHeight()),x=(raw.getWidth()-n)/2,y=(raw.getHeight()-n)/2;
     var pic=new BufferedImage(256,256,BufferedImage.TYPE_INT_RGB);var draw=pic.createGraphics();
     draw.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
     draw.drawImage(raw,0,0,256,256,x,y,x+n,y+n,null);draw.dispose();
     int visible=0,edge=0;
     for(int a=0;a<256;a++)for(int b=0;b<256;b++)if(pic.getRGB(a,b)!=pic.getRGB(0,0)){visible++;if(a==0||b==0||a==255||b==255)edge++;}
     boolean valid=visible>500&&edge<8;
     for(var old:taken){
      int diff=0;
      for(int a=0;a<256;a++)for(int b=0;b<256;b++)if(pic.getRGB(a,b)!=old.getRGB(a,b))diff++;
      if(diff<900)valid=false;
     }
     if(index==-1&&!valid)throw new Exception("baseline invalid "+visible+" edge "+edge);
     String name=index<0?"baseline":Integer.toString(PactCosmeticCatalog.models().get(index).image());
     if(valid){
      if(index>=0)ImageIO.write(pic,"png",out.resolve(name+".png").toFile());
      taken.add(pic);
     }
     status(name+(valid?" captured ":" rejected ")+visible+" edge "+edge);
    }finally{Files.deleteIfExists(temp);}
   }
   ack=index;mc.m_91152_(null);
  }catch(Exception ex){status("Stopped "+ex);slot=58;Minecraft.m_91087_().m_91152_(null);}
 }
}