package vn.isekai;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class Gift3ClientCheck {
 static int phase;static long at;
 static void step(int n){phase=n;at=System.nanoTime();}
 static boolean waited(double n){return System.nanoTime()-at>n*1e9;}
 static void require(boolean b,String m){if(!b)throw new AssertionError(m);}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.m_91087_();
  if(mc.m_91092_()==null||mc.f_91074_==null||mc.f_91073_==null)return;
  try{
   if(phase==0){step(1);}
   else if(phase==1&&waited(4)){
    PactAtlas.open(mc,0);
    require(mc.f_91080_ instanceof PactAtlas,"N menu");
    var atlas=(PactAtlas)mc.f_91080_;var entry=PactIndex.all.stream().filter(a->a.cmd().equals(PactGiftScreen.ENTRY)&&a.tab()==0).findFirst().orElseThrow();atlas.pick(entry);
    require(mc.f_91080_ instanceof PactGiftScreen,"gift menu");step(2);
   }else if(phase==2&&waited(2)&&mc.f_91080_ instanceof PactGiftScreen s&&s.waiting==0){
    require(s.state.contains("Đã nhận: 0"),"initial response: "+s.state);
    s.code.m_94144_("NOELQA");s.m_7933_(257,0,0);step(3);
   }else if(phase==3&&waited(2)&&mc.f_91080_ instanceof PactGiftScreen s&&s.waiting==0){
    require(s.notice.startsWith("Đã nhận ")&&s.state.contains("Đã nhận: 1"),s.notice+" "+s.state);
    System.out.println("GIFT3 CLIENT CAPTURE REDEEM");
    step(4);
   }else if(phase==4&&waited(3)&&mc.f_91080_ instanceof PactGiftScreen s){
    s.code.m_94144_("NOELQA");s.m_7933_(257,0,0);step(5);
   }else if(phase==5&&waited(2)&&mc.f_91080_ instanceof PactGiftScreen s&&s.waiting==0){
    require(s.notice.contains("đã dùng")&&s.state.contains("Đã nhận: 1"),s.notice+" "+s.state);
    System.out.println("GIFT3 CLIENT CAPTURE DUPLICATE");step(6);
   }else if(phase==6&&waited(3)){
    System.out.println("GIFT3 CLIENT PASS N-menu, actual packet, redeem, duplicate denial");step(99);mc.m_91395_();
   }
   if(phase<99&&waited(35))throw new AssertionError("timeout "+phase+" screen="+mc.f_91080_);
  }catch(Throwable t){System.out.println("GIFT3 CLIENT FAIL "+t);t.printStackTrace();step(99);mc.m_91395_();}
 }
}
